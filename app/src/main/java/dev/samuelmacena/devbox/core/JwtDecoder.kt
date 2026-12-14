package dev.samuelmacena.devbox.core

import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.longOrNull
import java.time.Instant
import java.util.Base64

/**
 * Decodifica o header e o payload de um JWT.
 * A assinatura NÃO é verificada: o objetivo é inspecionar o conteúdo do token.
 */
object JwtDecoder {

    data class Content(
        val header: String,
        val payload: String,
        val expiresAt: Instant?,
        val isExpired: Boolean?,
    )

    fun decode(token: String, now: Instant = Instant.now()): Content {
        val parts = token.trim().removePrefix("Bearer").trim().split('.')
        require(parts.size == 3) {
            "Um JWT tem três partes separadas por ponto: header.payload.assinatura."
        }

        val header = decodeSegment(parts[0], "header")
        val payload = decodeSegment(parts[1], "payload")

        val exp = (JsonFormatter.parse(payload) as? JsonObject)
            ?.get("exp")
            ?.let { it as? JsonPrimitive }
            ?.longOrNull
        val expiresAt = exp?.let { Instant.ofEpochSecond(it) }

        return Content(
            header = JsonFormatter.format(header),
            payload = JsonFormatter.format(payload),
            expiresAt = expiresAt,
            isExpired = expiresAt?.isBefore(now),
        )
    }

    private fun decodeSegment(segment: String, name: String): String {
        val bytes = try {
            Base64.getUrlDecoder().decode(segment)
        } catch (e: IllegalArgumentException) {
            throw IllegalArgumentException("O $name não é Base64URL válido.")
        }
        val json = String(bytes, Charsets.UTF_8)
        try {
            JsonFormatter.parse(json)
        } catch (e: IllegalArgumentException) {
            throw IllegalArgumentException("O $name não contém um JSON válido.")
        }
        return json
    }
}
