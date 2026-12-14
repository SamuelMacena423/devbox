package dev.samuelmacena.devbox.core

import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import kotlin.math.abs

/** Converte entre epoch (segundos ou milissegundos) e datas legíveis. */
object TimestampTool {

    /** A partir deste valor, o epoch é tratado como milissegundos (equivale ao ano 5138 em segundos). */
    private const val MILLIS_THRESHOLD = 100_000_000_000L

    data class Conversion(
        val instant: Instant,
        val unit: String,
        val utc: String,
        val local: String,
    )

    fun fromEpoch(input: String, zone: ZoneId = ZoneId.systemDefault()): Conversion {
        val value = input.trim().toLongOrNull()
            ?: throw IllegalArgumentException("Informe um número inteiro (segundos ou milissegundos).")
        val isMillis = abs(value) >= MILLIS_THRESHOLD
        val instant = if (isMillis) Instant.ofEpochMilli(value) else Instant.ofEpochSecond(value)
        return Conversion(
            instant = instant,
            unit = if (isMillis) "milissegundos" else "segundos",
            utc = DateTimeFormatter.ISO_INSTANT.format(instant),
            local = formatLocal(instant, zone),
        )
    }

    fun toEpochSeconds(isoInput: String): Long =
        try {
            Instant.parse(isoInput.trim()).epochSecond
        } catch (e: DateTimeParseException) {
            throw IllegalArgumentException("Use o formato ISO 8601 em UTC, por exemplo 2026-12-08T22:00:00Z.")
        }

    fun formatLocal(instant: Instant, zone: ZoneId = ZoneId.systemDefault()): String =
        DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss").withZone(zone).format(instant) + " ($zone)"
}
