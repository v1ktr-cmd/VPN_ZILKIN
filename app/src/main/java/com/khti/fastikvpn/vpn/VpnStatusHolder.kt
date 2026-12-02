package com.khti.fastikvpn.vpn

import com.khti.fastikvpn.core.model.ConnectionState
import com.khti.fastikvpn.core.model.SessionStats
import com.khti.fastikvpn.core.model.VpnError
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

// Общее состояние VPN для сервиса и экранов
@Singleton
class VpnStatusHolder @Inject constructor() {

    private val _state = MutableStateFlow(ConnectionState.DISCONNECTED)
    private val _serverAddress = MutableStateFlow<String?>(null)
    private val _error = MutableStateFlow<VpnError?>(null)
    private val _sessionStats = MutableStateFlow(SessionStats.EMPTY)

    val state: StateFlow<ConnectionState> = _state.asStateFlow()

    // Адрес сервера
    val serverAddress: StateFlow<String?> = _serverAddress.asStateFlow()

    // Последняя ошибка
    val error: StateFlow<VpnError?> = _error.asStateFlow()

    // Статистика сессии
    val sessionStats: StateFlow<SessionStats> = _sessionStats.asStateFlow()

    fun update(newState: ConnectionState) {
        _state.value = newState
    }

    // Запомнить адрес
    fun setServerAddress(address: String?) {
        _serverAddress.value = address
    }

    // Сообщить ошибку
    fun reportError(newError: VpnError) {
        _error.value = newError
    }

    // Стереть ошибку
    fun clearError() {
        _error.value = null
    }

    // Обновить статистику
    fun updateSession(stats: SessionStats) {
        _sessionStats.value = stats
    }

    // Сбросить статистику
    fun resetSession() {
        _sessionStats.value = SessionStats.EMPTY
    }
}
