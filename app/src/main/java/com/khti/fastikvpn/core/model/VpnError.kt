package com.khti.fastikvpn.core.model

// Ошибки VPN
enum class VpnError {
    // Ссылка сервера
    INVALID_SERVER_LINK,

    // Нет туннеля
    TUNNEL_NOT_CREATED,

    // Сбой ядра
    CORE_START_FAILED,

    // Сервер молчит
    SERVER_UNREACHABLE,

    // Прочая ошибка
    UNKNOWN
}
