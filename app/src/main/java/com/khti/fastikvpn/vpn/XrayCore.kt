package com.khti.fastikvpn.vpn

import android.content.Context
import android.util.Log
import dagger.hilt.android.qualifiers.ApplicationContext
import libv2ray.CoreCallbackHandler
import libv2ray.CoreController
import libv2ray.Libv2ray
import javax.inject.Inject
import javax.inject.Singleton

// Обёртка над ядром Xray
@Singleton
class XrayCore @Inject constructor(
    @ApplicationContext private val context: Context
) {

    private var controller: CoreController? = null

    private val callbackHandler = object : CoreCallbackHandler {
        override fun startup(): Long {
            Log.i(TAG, "Ядро Xray: запущено")
            return 0
        }

        override fun shutdown(): Long {
            Log.i(TAG, "Ядро Xray: остановлено")
            return 0
        }

        override fun onEmitStatus(code: Long, message: String?): Long {
            Log.i(TAG, "Ядро Xray: $message")
            return 0
        }
    }

    @Synchronized
    fun start(configJson: String, tunFd: Int) {
        if (controller != null) return

        Libv2ray.initCoreEnv(context.filesDir.absolutePath, "")

        val newController = Libv2ray.newCoreController(callbackHandler)
        newController.startLoop(configJson, tunFd)
        controller = newController
    }

    @Synchronized
    fun stop() {
        val current = controller ?: return
        controller = null
        try {
            current.stopLoop()
        } catch (e: Exception) {
            Log.w(TAG, "Ошибка остановки ядра: ${e.javaClass.simpleName}")
        }
    }

    // Замер задержки
    fun measureDelay(url: String): Long {
        val current = synchronized(this) { controller }
            ?: throw IllegalStateException("Ядро не запущено")
        return current.measureDelay(url)
    }

    // Счётчики трафика
    fun queryTraffic(): String {
        val current = synchronized(this) { controller } ?: return ""
        return current.queryAllOutboundTrafficStats()
    }

    private companion object {
        const val TAG = "FastikVPN"
    }
}
