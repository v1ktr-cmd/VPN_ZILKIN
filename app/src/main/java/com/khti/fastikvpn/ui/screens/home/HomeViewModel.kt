package com.khti.fastikvpn.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.khti.fastikvpn.core.model.ConnectionState
import com.khti.fastikvpn.core.model.VpnError
import com.khti.fastikvpn.domain.repository.IpRepository
import com.khti.fastikvpn.vpn.VpnController
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val ipRepository: IpRepository,
    private val vpnController: VpnController
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private var ipJob: Job? = null
    private var pingJob: Job? = null
    private var errorJob: Job? = null

    init {
        refreshIp()

        // Следим за состоянием
        viewModelScope.launch {
            vpnController.state.collect { onVpnStateChanged(it) }
        }

        // Следим за ошибками
        viewModelScope.launch {
            vpnController.error.collect { error ->
                if (error != null) showError(error)
            }
        }

        // Следим за статистикой
        viewModelScope.launch {
            vpnController.sessionStats.collect { stats ->
                _uiState.update { it.copy(session = stats) }
            }
        }
    }

    fun onConnectClick() {
        if (!_uiState.value.isAuthorized) return

        when (_uiState.value.connectionState) {
            ConnectionState.DISCONNECTED -> vpnController.connect()
            ConnectionState.CONNECTED -> vpnController.disconnect()
            ConnectionState.CONNECTING -> Unit
        }
    }

    fun onIpCardClick() {
        _uiState.update { it.copy(isPingVisible = !it.isPingVisible) }
    }

    fun onPingRefreshClick() {
        val state = _uiState.value
        if (state.connectionState == ConnectionState.CONNECTED && !state.isPingLoading) {
            measurePing()
        }
    }

    private fun onVpnStateChanged(newState: ConnectionState) {
        val oldState = _uiState.value.connectionState
        _uiState.update { it.copy(connectionState = newState) }

        when {
            newState == ConnectionState.CONNECTED && oldState != ConnectionState.CONNECTED -> {
                refreshIp()
                measurePing()
            }

            newState == ConnectionState.DISCONNECTED && oldState != ConnectionState.DISCONNECTED -> {
                pingJob?.cancel()
                _uiState.update { it.copy(pingMs = null, isPingLoading = false) }
                refreshIp()
            }
        }
    }

    // Показать адрес
    private fun refreshIp() {
        ipJob?.cancel()

        val serverAddress = vpnController.serverAddress.value
        if (_uiState.value.connectionState == ConnectionState.CONNECTED && serverAddress != null) {
            _uiState.update { it.copy(ipAddress = serverAddress, isIpLoading = false) }
            return
        }

        _uiState.update { it.copy(isIpLoading = true) }

        ipJob = viewModelScope.launch {
            val ip = ipRepository.getPublicIp()
            _uiState.update { it.copy(ipAddress = ip, isIpLoading = false) }
        }
    }

    // Настоящий пинг
    private fun measurePing() {
        pingJob?.cancel()
        _uiState.update { it.copy(isPingLoading = true) }

        pingJob = viewModelScope.launch {
            vpnController.measurePing()
                .onSuccess { ms ->
                    _uiState.update { it.copy(pingMs = ms, isPingLoading = false) }
                }
                .onFailure {
                    _uiState.update { it.copy(pingMs = null, isPingLoading = false) }
                    showError(VpnError.SERVER_UNREACHABLE)
                }
        }
    }

    // Показать ошибку
    private fun showError(error: VpnError) {
        errorJob?.cancel()
        _uiState.update { it.copy(error = error) }

        errorJob = viewModelScope.launch {
            delay(ERROR_SHOW_MS)
            _uiState.update { it.copy(error = null) }
            vpnController.clearError()
        }
    }

    private companion object {
        // Время показа
        const val ERROR_SHOW_MS = 6_000L
    }
}
