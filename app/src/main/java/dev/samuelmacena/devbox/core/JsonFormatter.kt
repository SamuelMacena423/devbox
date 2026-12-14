package dev.samuelmacena.devbox.core

import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement

/** Formata, minifica e valida JSON. */
object JsonFormatter {

    private val pretty = Json { prettyPrint = true }

    fun format(input: String): String =
        pretty.encodeToString(JsonElement.serializer(), parse(input))

    fun minify(input: String): String =
        Json.encodeToString(JsonElement.serializer(), parse(input))

    fun parse(input: String): JsonElement {
        require(input.isNotBlank()) { "Cole um JSON para continuar." }
        return try {
            Json.parseToJsonElement(input)
        } catch (e: SerializationException) {
            val detail = e.message?.lineSequence()?.firstOrNull() ?: "verifique a sintaxe."
            throw IllegalArgumentException("JSON inválido: $detail")
        }
    }
}
