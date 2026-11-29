package com.khti.fastikvpn.data.source

import com.khti.fastikvpn.BuildConfig
import com.khti.fastikvpn.data.vless.VlessLinkParser
import com.khti.fastikvpn.domain.model.VlessConfig
import javax.inject.Inject

// Ссылка из local.properties
class TestVlessSource @Inject constructor(
    private val parser: VlessLinkParser
) {
    fun getConfig(): Result<VlessConfig> {
        val link = BuildConfig.VLESS_TEST_LINK
        if (link.isBlank()) {
            return Result.failure(
                IllegalStateException("В local.properties не задана VLESS_TEST_LINK")
            )
        }
        return parser.parse(link)
    }
}
