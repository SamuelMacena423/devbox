package dev.samuelmacena.devbox.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.time.ZoneOffset

class JsonFormatterTest {

    @Test
    fun `minifica removendo espacos`() {
        assertEquals("{\"a\":[1,2]}", JsonFormatter.minify("{ \"a\" : [1, 2] }"))
    }

    @Test
    fun `formata com quebras de linha`() {
        val formatted = JsonFormatter.format("{\"a\":1}")
        assertTrue(formatted.contains("\n"))
        assertEquals("{\"a\":1}", JsonFormatter.minify(formatted))
    }

    @Test
    fun `rejeita JSON invalido`() {
        assertThrows(IllegalArgumentException::class.java) { JsonFormatter.format("{a:") }
    }

    @Test
    fun `rejeita entrada vazia`() {
        assertThrows(IllegalArgumentException::class.java) { JsonFormatter.format("  ") }
    }
}

class JwtDecoderTest {

    private fun token(payload: String): String {
        val header = Base64Tool.encode("{\"alg\":\"HS256\",\"typ\":\"JWT\"}", urlSafe = true)
        val body = Base64Tool.encode(payload, urlSafe = true)
        return "$header.$body.assinatura"
    }

    @Test
    fun `decodifica header e payload`() {
        val result = JwtDecoder.decode(token("{\"sub\":\"123\"}"))
        assertTrue(result.header.contains("HS256"))
        assertTrue(result.payload.contains("\"sub\""))
        assertNull(result.expiresAt)
    }

    @Test
    fun `identifica token expirado`() {
        val result = JwtDecoder.decode(
            token("{\"exp\":1700000000}"),
            now = Instant.ofEpochSecond(1_800_000_000),
        )
        assertEquals(Instant.ofEpochSecond(1_700_000_000), result.expiresAt)
        assertEquals(true, result.isExpired)
    }

    @Test
    fun `aceita prefixo Bearer`() {
        val result = JwtDecoder.decode(
            "Bearer " + token("{\"exp\":1900000000}"),
            now = Instant.ofEpochSecond(1_800_000_000),
        )
        assertEquals(false, result.isExpired)
    }

    @Test
    fun `rejeita token sem tres partes`() {
        assertThrows(IllegalArgumentException::class.java) { JwtDecoder.decode("abc.def") }
    }
}

class Base64ToolTest {

    @Test
    fun `codifica e decodifica texto com acento`() {
        val original = "Olá, DevBox!"
        assertEquals(original, Base64Tool.decode(Base64Tool.encode(original)))
    }

    @Test
    fun `url safe nao usa padding`() {
        assertFalse(Base64Tool.encode("a", urlSafe = true).contains("="))
    }

    @Test
    fun `decodifica sem padding`() {
        assertEquals("Hello", Base64Tool.decode("SGVsbG8"))
    }

    @Test
    fun `rejeita base64 invalido`() {
        assertThrows(IllegalArgumentException::class.java) { Base64Tool.decode("@@@") }
    }
}

class HashToolTest {

    @Test
    fun `md5 conhecido`() {
        assertEquals("900150983cd24fb0d6963f7d28e17f72", HashTool.hash("abc", HashAlgorithm.MD5))
    }

    @Test
    fun `sha256 conhecido`() {
        assertEquals(
            "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad",
            HashTool.hash("abc", HashAlgorithm.SHA256),
        )
    }
}

class UuidToolTest {

    @Test
    fun `gera a quantidade pedida sem repeticao`() {
        val uuids = UuidTool.generate(10)
        assertEquals(10, uuids.size)
        assertEquals(10, uuids.toSet().size)
    }

    @Test
    fun `rejeita quantidade fora do limite`() {
        assertThrows(IllegalArgumentException::class.java) { UuidTool.generate(0) }
    }
}

class TimestampToolTest {

    @Test
    fun `epoch zero em segundos`() {
        val result = TimestampTool.fromEpoch("0", ZoneOffset.UTC)
        assertEquals("1970-01-01T00:00:00Z", result.utc)
        assertEquals("segundos", result.unit)
    }

    @Test
    fun `detecta milissegundos`() {
        val result = TimestampTool.fromEpoch("1700000000000", ZoneOffset.UTC)
        assertEquals("milissegundos", result.unit)
        assertEquals("2023-11-14T22:13:20Z", result.utc)
    }

    @Test
    fun `converte ISO para epoch`() {
        assertEquals(60L, TimestampTool.toEpochSeconds("1970-01-01T00:01:00Z"))
    }

    @Test
    fun `rejeita data invalida`() {
        assertThrows(IllegalArgumentException::class.java) { TimestampTool.toEpochSeconds("ontem") }
    }
}
