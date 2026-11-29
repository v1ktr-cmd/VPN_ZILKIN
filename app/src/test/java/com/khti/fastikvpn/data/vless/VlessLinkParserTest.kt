package com.khti.fastikvpn.data.vless

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class VlessLinkParserTest {

    private val parser = VlessLinkParser()

    private val validLink =
        "vless://aaaaaaaa-bbbb-cccc-dddd-eeeeeeeeeeee@198.51.100.7:443" +
            "?encryption=none&flow=xtls-rprx-vision&fp=firefox&pbk=KEY123" +
            "&security=reality&sid=a1b2c3d4&sni=demo.example&spx=%2Fpath&type=tcp" +
            "&support-x25519mlkem768=true#Demo%20Server"

    @Test
    fun `корректная ссылка разбирается полностью`() {
        val config = parser.parse(validLink).getOrThrow()

        assertEquals("aaaaaaaa-bbbb-cccc-dddd-eeeeeeeeeeee", config.uuid)
        assertEquals("198.51.100.7", config.address)
        assertEquals(443, config.port)
        assertEquals("xtls-rprx-vision", config.flow)
        assertEquals("tcp", config.network)
        assertEquals("reality", config.security)
        assertEquals("demo.example", config.sni)
        assertEquals("firefox", config.fingerprint)
        assertEquals("KEY123", config.publicKey)
        assertEquals("a1b2c3d4", config.shortId)
        assertEquals("/path", config.spiderX)
        assertEquals("Demo Server", config.name)
    }

    @Test
    fun `неверная схема даёт ошибку`() {
        assertTrue(parser.parse("vmess://abc").isFailure)
    }

    @Test
    fun `неверный UUID даёт ошибку`() {
        val link = validLink.replace("aaaaaaaa-bbbb-cccc-dddd-eeeeeeeeeeee", "uuid")
        assertTrue(parser.parse(link).isFailure)
    }

    @Test
    fun `reality без публичного ключа даёт ошибку`() {
        val link = validLink.replace("pbk=KEY123&", "")
        assertTrue(parser.parse(link).isFailure)
    }

    @Test
    fun `порт вне диапазона даёт ошибку`() {
        assertTrue(parser.parse(validLink.replace(":443", ":99999")).isFailure)
    }

    @Test
    fun `IPv6 адрес в скобках разбирается`() {
        val link = validLink.replace("198.51.100.7", "[2001:db8::1]")
        assertEquals("2001:db8::1", parser.parse(link).getOrThrow().address)
    }

    @Test
    fun `пробелы по краям игнорируются`() {
        assertTrue(parser.parse("  $validLink  \n").isSuccess)
    }
}
