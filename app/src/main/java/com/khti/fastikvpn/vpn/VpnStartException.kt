package com.khti.fastikvpn.vpn

import com.khti.fastikvpn.core.model.VpnError

// Ошибка запуска
class VpnStartException(
    val error: VpnError,
    cause: Throwable? = null
) : Exception(cause?.message, cause)
