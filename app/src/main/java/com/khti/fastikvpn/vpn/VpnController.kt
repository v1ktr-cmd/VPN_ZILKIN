package com.khti.fastikvpn.vpn

import android.content.Context
import androidx.core.content.ContextCompat
import com.khti.fastikvpn.core.model.ConnectionState
import com.khti.fastikvpn.core.model.SessionStats
import com.khti.fastikvpn.core.model.VpnError
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

// Управление VPN из остального приложения
@Singleton
class VpnController @Inject constructor(
    @ApplicationContext private val context: Context,
    private val statusHolder: VpnStatusHolder,
    private val xrayCore: XrayCore
) {

    val state: StateFlow<ConnectionState> = statusHolder.state

    // Адрес сервера
    val serverAddress: StateFlow<String?> = statusHolder.serverAddress

    // Последняя ошибка
    val error: StateFlow<VpnError?> = statusHolder.error

    // Статистика сессии
    val sessionStats: StateFlow<SessionStats> = statusHolder.sessionStats

    fun connect() {
        statusHolder.clearError()
        ContextCompat.startForegroundService(context, FastikVpnService.startIntent(context))
    }

    fun disconnect() {
        context.startService(FastikVpnService.stopIntent(context))
    }

    // Стереть ошибку
    fun clearError() {
        statusHolder.clearError()
    }

    // Настоящий пинг
    suspend fun measurePing(): Result<Int> = withContext(Dispatchers.IO) {
        runCatching { xrayCore.measureDelay(PING_URL).toInt() }
    }

    private companion object {
        // Адрес проверки
        const val PING_URL = "https://www.gstatic.com/generate_204"
    }
}
