package com.khti.fastikvpn.data.vless

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class XrayConfigBuilderTest {

    private val parser = VlessLinkParser()
    private val builder = XrayConfigBuilder()

    private val link =
        "vless://aaaaaaaa-bbbb-cccc-dddd-eeeeeeeeeeee@198.51.100.7:443" +
            "?flow=xtls-rprx-vision&fp=firefox&pbk=KEY123&security=reality" +
            "&sid=a1b2c3d4&sni=demo.example&spx=%2Fpath&type=tcp#Demo"

    @Test
    fun `в конфигурации есть вход tun и выход vless`() {
        val json = JSONObject(builder.build(parser.parse(link).getOrThrow()))

        val inbound = json.getJSONArray("inbounds").getJSONObject(0)
        assertEquals("tun", inbound.getString("protocol"))

        val outbound = json.getJSONArray("outbounds").getJSONObject(0)
        assertEquals("vless", outbound.getString("protocol"))
        assertEquals("proxy", outbound.getString("tag"))
    }

    @Test
    fun `параметры reality попадают в конфигурацию`() {
        val json = JSONObject(builder.build(parser.parse(link).getOrThrow()))
        val stream = json.getJSONArray("outbounds").getJSONObject(0)
            .getJSONObject("streamSettings")
        val reality = stream.getJSONObject("realitySettings")

        assertEquals("reality", stream.getString("security"))
        assertEquals("demo.example", reality.getString("serverName"))
        assertEquals("firefox", reality.getString("fingerprint"))
        assertEquals("KEY123", reality.getString("publicKey"))
        assertEquals("a1b2c3d4", reality.getString("shortId"))
        assertEquals("/path", reality.getString("spiderX"))
    }

    @Test
    fun `flow передаётся пользователю`() {
        val json = JSONObject(builder.build(parser.parse(link).getOrThrow()))
        val user = json.getJSONArray("outbounds").getJSONObject(0)
            .getJSONObject("settings").getJSONArray("vnext").getJSONObject(0)
            .getJSONArray("users").getJSONObject(0)

        assertEquals("xtls-rprx-vision", user.getString("flow"))
        assertEquals("none", user.getString("encryption"))
    }

    @Test
    fun `без flow поле не добавляется`() {
        val noFlow = link.replace("flow=xtls-rprx-vision&", "")
        val json = JSONObject(builder.build(parser.parse(noFlow).getOrThrow()))
        val user = json.getJSONArray("outbounds").getJSONObject(0)
            .getJSONObject("settings").getJSONArray("vnext").getJSONObject(0)
            .getJSONArray("users").getJSONObject(0)

        assertFalse(user.has("flow"))
    }

    @Test
    fun `неподдерживаемый транспорт даёт ошибку`() {
        val config = parser.parse(link.replace("type=tcp", "type=ws")).getOrThrow()
        assertTrue(runCatching { builder.build(config) }.isFailure)
    }
}
