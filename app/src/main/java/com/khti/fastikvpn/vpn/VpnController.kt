package com.khti.fastikvpn.vpn

import android.content.Context
import androidx.core.content.ContextCompat
import com.khti.fastikvpn.core.model.ConnectionState
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject
import javax.inject.Singleton

// Управление VPN из остального приложения
@Singleton
class VpnController @Inject constructor(
    @ApplicationContext private val context: Context,
    statusHolder: VpnStatusHolder
) {

    val state: StateFlow<ConnectionState> = statusHolder.state

    fun connect() {
        ContextCompat.startForegroundService(context, FastikVpnService.startIntent(context))
    }

    fun disconnect() {
        context.startService(FastikVpnService.stopIntent(context))
    }
}
