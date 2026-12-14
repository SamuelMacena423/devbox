package dev.samuelmacena.devbox.core

import java.util.UUID

/** Gera UUIDs versão 4 (aleatórios). */
object UuidTool {

    const val MAX = 100

    fun generate(count: Int = 1): List<String> {
        require(count in 1..MAX) { "Escolha entre 1 e $MAX UUIDs." }
        return List(count) { UUID.randomUUID().toString() }
    }
}
