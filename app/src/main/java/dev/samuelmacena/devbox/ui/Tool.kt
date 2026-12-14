package dev.samuelmacena.devbox.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.ui.graphics.vector.ImageVector

/** Ferramentas disponíveis no app. A rota é usada na navegação. */
enum class Tool(
    val route: String,
    val title: String,
    val description: String,
    val icon: ImageVector,
) {
    JWT("jwt", "JWT Decoder", "Decodifica header e payload e mostra a expiração", Icons.Filled.Lock),
    JSON("json", "JSON Formatter", "Formata, minifica e valida JSON", Icons.Filled.Edit),
    BASE64("base64", "Base64", "Codifica e decodifica texto, inclusive URL-safe", Icons.Filled.Refresh),
    HASH("hash", "Hash Generator", "MD5, SHA-1, SHA-256 e SHA-512", Icons.Filled.Build),
    UUID("uuid", "UUID Generator", "Gera UUIDs v4 em lote", Icons.Filled.Star),
    TIMESTAMP("timestamp", "Timestamp", "Converte epoch em data e vice-versa", Icons.Filled.DateRange),
}
