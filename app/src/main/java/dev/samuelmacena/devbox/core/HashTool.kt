package dev.samuelmacena.devbox.core

import java.security.MessageDigest

enum class HashAlgorithm(val label: String, val javaName: String) {
    MD5("MD5", "MD5"),
    SHA1("SHA-1", "SHA-1"),
    SHA256("SHA-256", "SHA-256"),
    SHA512("SHA-512", "SHA-512"),
}

/** Gera hashes em hexadecimal minúsculo. */
object HashTool {

    fun hash(text: String, algorithm: HashAlgorithm): String =
        MessageDigest.getInstance(algorithm.javaName)
            .digest(text.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }
}
