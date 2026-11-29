package com.khti.fastikvpn.domain.model

// Разобранные параметры сервера
data class VlessConfig(
    val name: String,
    val address: String,
    val port: Int,
    val uuid: String,
    val flow: String,
    val network: String,
    val security: String,
    val sni: String,
    val fingerprint: String,
    val publicKey: String,
    val shortId: String,
    val spiderX: String
) {
    // Секреты в логи не выводим
    override fun toString(): String =
        "VlessConfig(name=$name, address=$address:$port, network=$network, " +
                "security=$security, flow=${flow.ifBlank { "нет" }}, uuid=***, publicKey=***)"
}
