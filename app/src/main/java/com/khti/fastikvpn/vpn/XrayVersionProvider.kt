package com.khti.fastikvpn.vpn

import libv2ray.Libv2ray
import javax.inject.Inject

// Работа с ядром только здесь
class XrayVersionProvider @Inject constructor() {

    fun getVersion(): String = try {
        Libv2ray.checkVersionX()
    } catch (e: Throwable) {
        "недоступно: ${e.message}"
    }
}
