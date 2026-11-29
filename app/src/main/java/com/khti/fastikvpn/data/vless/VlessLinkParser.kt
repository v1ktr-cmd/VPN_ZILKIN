package com.khti.fastikvpn.data.vless

import com.khti.fastikvpn.domain.model.VlessConfig
import java.net.URLDecoder
import javax.inject.Inject

// Парсер vless://
class VlessLinkParser @Inject constructor() {

    fun parse(rawLink: String): Result<VlessConfig> = runCatching {
        parseOrThrow(rawLink.trim())
    }

    private fun parseOrThrow(link: String): VlessConfig {
        require(link.startsWith(SCHEME, ignoreCase = true)) {
            "Ссылка должна начинаться с vless://"
        }

        val withoutScheme = link.substring(SCHEME.length)

        val hashIndex = withoutScheme.indexOf('#')
        val name = if (hashIndex >= 0) decode(withoutScheme.substring(hashIndex + 1)) else ""
        val beforeHash = if (hashIndex >= 0) withoutScheme.substring(0, hashIndex) else withoutScheme

        val queryIndex = beforeHash.indexOf('?')
        val authority = if (queryIndex >= 0) beforeHash.substring(0, queryIndex) else beforeHash
        val query = if (queryIndex >= 0) beforeHash.substring(queryIndex + 1) else ""

        val atIndex = authority.lastIndexOf('@')
        require(atIndex > 0) { "В ссылке нет UUID или адреса сервера" }

        val uuid = authority.substring(0, atIndex)
        require(UUID_REGEX.matches(uuid)) { "UUID имеет неверный формат" }

        val (host, port) = parseHostAndPort(authority.substring(atIndex + 1))
        val params = parseQuery(query)

        val security = params["security"]?.lowercase() ?: "none"
        require(security in SUPPORTED_SECURITY) { "Защита '$security' не поддерживается" }

        val network = params["type"]?.lowercase() ?: "tcp"
        val publicKey = params["pbk"].orEmpty()
        if (security == "reality") {
            require(publicKey.isNotBlank()) { "Для Reality нужен параметр pbk" }
        }

        return VlessConfig(
            name = name,
            address = host,
            port = port,
            uuid = uuid,
            flow = params["flow"].orEmpty(),
            network = network,
            security = security,
            sni = params["sni"] ?: host,
            fingerprint = params["fp"] ?: "chrome",
            publicKey = publicKey,
            shortId = params["sid"].orEmpty(),
            spiderX = params["spx"].orEmpty()
        )
    }

    private fun parseHostAndPort(hostPort: String): Pair<String, Int> {
        val host: String
        val portText: String

        if (hostPort.startsWith("[")) {
            val end = hostPort.indexOf(']')
            require(end > 0) { "Неверная запись IPv6-адреса" }
            host = hostPort.substring(1, end)
            portText = hostPort.substring(end + 1).removePrefix(":")
        } else {
            val colon = hostPort.lastIndexOf(':')
            require(colon > 0) { "В ссылке нет порта" }
            host = hostPort.substring(0, colon)
            portText = hostPort.substring(colon + 1)
        }

        val port = portText.toIntOrNull()
        require(port != null && port in 1..65535) { "Порт должен быть числом от 1 до 65535" }
        require(host.isNotBlank()) { "Пустой адрес сервера" }

        return host to port
    }

    private fun parseQuery(query: String): Map<String, String> {
        if (query.isBlank()) return emptyMap()

        return query.split('&')
            .filter { it.isNotBlank() }
            .associate { pair ->
                val eq = pair.indexOf('=')
                if (eq < 0) {
                    pair.lowercase() to ""
                } else {
                    pair.substring(0, eq).lowercase() to decode(pair.substring(eq + 1))
                }
            }
    }

    private fun decode(value: String): String =
        URLDecoder.decode(value, Charsets.UTF_8.name())

    private companion object {
        const val SCHEME = "vless://"
        val SUPPORTED_SECURITY = setOf("reality", "tls", "none")
        val UUID_REGEX = Regex(
            "^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$"
        )
    }
}
