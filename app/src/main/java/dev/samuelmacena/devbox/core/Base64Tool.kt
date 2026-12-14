package dev.samuelmacena.devbox.core

import java.util.Base64

/** Codifica e decodifica texto em Base64 (padrão e URL-safe). */
object Base64Tool {

    fun encode(text: String, urlSafe: Boolean = false): String {
        val bytes = text.toByteArray(Charsets.UTF_8)
        return if (urlSafe) {
            Base64.getUrlEncoder().withoutPadding().encodeToString(bytes)
        } else {
            Base64.getEncoder().encodeToString(bytes)
        }
    }

    fun decode(text: String): String {
        val clean = text.replace(Regex("\\s"), "")
        require(clean.isNotEmpty()) { "Cole um texto em Base64 para continuar." }
        val decoder = if (clean.contains('-') || clean.contains('_')) {
            Base64.getUrlDecoder()
        } else {
            Base64.getDecoder()
        }
        val bytes = try {
            decoder.decode(clean)
        } catch (e: IllegalArgumentException) {
            throw IllegalArgumentException("Texto Base64 inválido.")
        }
        return String(bytes, Charsets.UTF_8)
    }
}
