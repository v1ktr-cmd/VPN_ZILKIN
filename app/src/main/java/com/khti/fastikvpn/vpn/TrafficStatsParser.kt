package com.khti.fastikvpn.vpn

// Разбор счётчиков трафика
object TrafficStatsParser {

    // Приращение трафика
    data class Delta(val uploadBytes: Long, val downloadBytes: Long)

    // Разбор строки
    fun parse(raw: String, outboundTag: String = "proxy"): Delta {
        var upload = 0L
        var download = 0L

        raw.split(';')
            .filter { it.isNotBlank() }
            .forEach { entry ->
                val parts = entry.split(',')
                if (parts.size != 3) return@forEach
                if (parts[0] != outboundTag) return@forEach

                val value = parts[2].toLongOrNull() ?: return@forEach

                when (parts[1]) {
                    "uplink" -> upload += value
                    "downlink" -> download += value
                }
            }

        return Delta(upload, download)
    }
}
