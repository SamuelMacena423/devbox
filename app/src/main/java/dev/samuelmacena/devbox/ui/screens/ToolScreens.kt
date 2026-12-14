package dev.samuelmacena.devbox.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.samuelmacena.devbox.core.Base64Tool
import dev.samuelmacena.devbox.core.HashAlgorithm
import dev.samuelmacena.devbox.core.HashTool
import dev.samuelmacena.devbox.core.JsonFormatter
import dev.samuelmacena.devbox.core.JwtDecoder
import dev.samuelmacena.devbox.core.TimestampTool
import dev.samuelmacena.devbox.core.UuidTool
import dev.samuelmacena.devbox.ui.Tool
import dev.samuelmacena.devbox.ui.components.CodeInput
import dev.samuelmacena.devbox.ui.components.CodeOutput
import dev.samuelmacena.devbox.ui.components.ErrorText
import dev.samuelmacena.devbox.ui.components.HintText
import dev.samuelmacena.devbox.ui.components.ToolScaffold
import java.time.Instant

@Composable
fun JwtScreen(onBack: () -> Unit) {
    var token by rememberSaveable { mutableStateOf("") }
    val result = remember(token) {
        if (token.isBlank()) null else runCatching { JwtDecoder.decode(token) }
    }

    ToolScaffold(Tool.JWT.title, onBack) {
        CodeInput(token, { token = it }, "Cole o token JWT")
        result?.fold(
            onSuccess = { jwt ->
                jwt.expiresAt?.let { exp ->
                    val status = if (jwt.isExpired == true) "expirado" else "válido"
                    Text("Expira em ${TimestampTool.formatLocal(exp)} · $status")
                }
                CodeOutput("Header", jwt.header)
                CodeOutput("Payload", jwt.payload)
                HintText("A assinatura não é verificada: o app apenas decodifica o conteúdo.")
            },
            onFailure = { ErrorText(it.message ?: "Token inválido.") },
        )
    }
}

@Composable
fun JsonScreen(onBack: () -> Unit) {
    var input by rememberSaveable { mutableStateOf("") }
    var output by rememberSaveable { mutableStateOf("") }
    var error by rememberSaveable { mutableStateOf<String?>(null) }

    fun execute(operation: (String) -> String) {
        runCatching { operation(input) }
            .onSuccess { output = it; error = null }
            .onFailure { output = ""; error = it.message }
    }

    ToolScaffold(Tool.JSON.title, onBack) {
        CodeInput(input, { input = it }, "Cole o JSON", minLines = 6)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { execute(JsonFormatter::format) }) { Text("Formatar") }
            OutlinedButton(onClick = { execute(JsonFormatter::minify) }) { Text("Minificar") }
        }
        error?.let { ErrorText(it) }
        if (output.isNotEmpty()) CodeOutput("Resultado", output)
    }
}

@Composable
fun Base64Screen(onBack: () -> Unit) {
    var input by rememberSaveable { mutableStateOf("") }
    var urlSafe by rememberSaveable { mutableStateOf(false) }
    var output by rememberSaveable { mutableStateOf("") }
    var error by rememberSaveable { mutableStateOf<String?>(null) }

    fun execute(operation: () -> String) {
        runCatching(operation)
            .onSuccess { output = it; error = null }
            .onFailure { output = ""; error = it.message }
    }

    ToolScaffold(Tool.BASE64.title, onBack) {
        CodeInput(input, { input = it }, "Texto")
        Row(verticalAlignment = Alignment.CenterVertically) {
            Switch(checked = urlSafe, onCheckedChange = { urlSafe = it })
            Spacer(modifier = Modifier.width(8.dp))
            Text("URL-safe (sem padding)")
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { execute { Base64Tool.encode(input, urlSafe) } }) { Text("Codificar") }
            OutlinedButton(onClick = { execute { Base64Tool.decode(input) } }) { Text("Decodificar") }
        }
        error?.let { ErrorText(it) }
        if (output.isNotEmpty()) CodeOutput("Resultado", output)
    }
}

@Composable
fun HashScreen(onBack: () -> Unit) {
    var input by rememberSaveable { mutableStateOf("") }

    ToolScaffold(Tool.HASH.title, onBack) {
        CodeInput(input, { input = it }, "Texto", minLines = 3)
        if (input.isEmpty()) {
            HintText("Os hashes aparecem enquanto você digita.")
        } else {
            HashAlgorithm.entries.forEach { algorithm ->
                val hash = remember(input, algorithm) { HashTool.hash(input, algorithm) }
                CodeOutput(algorithm.label, hash)
            }
        }
    }
}

@Composable
fun UuidScreen(onBack: () -> Unit) {
    val options = listOf(1, 5, 10)
    var count by rememberSaveable { mutableStateOf(1) }
    var output by rememberSaveable { mutableStateOf("") }

    ToolScaffold(Tool.UUID.title, onBack) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            options.forEach { option ->
                FilterChip(
                    selected = count == option,
                    onClick = { count = option },
                    label = { Text("$option") },
                )
            }
        }
        Button(onClick = { output = UuidTool.generate(count).joinToString("\n") }) {
            Text("Gerar")
        }
        if (output.isNotEmpty()) CodeOutput("UUID v4", output)
    }
}

@Composable
fun TimestampScreen(onBack: () -> Unit) {
    var now by remember { mutableStateOf(Instant.now()) }
    var epochInput by rememberSaveable { mutableStateOf("") }
    var isoInput by rememberSaveable { mutableStateOf("") }

    val epochResult = remember(epochInput) {
        if (epochInput.isBlank()) null else runCatching { TimestampTool.fromEpoch(epochInput) }
    }
    val isoResult = remember(isoInput) {
        if (isoInput.isBlank()) null else runCatching { TimestampTool.toEpochSeconds(isoInput) }
    }

    ToolScaffold(Tool.TIMESTAMP.title, onBack) {
        CodeOutput("Agora (epoch em segundos)", now.epochSecond.toString())
        OutlinedButton(onClick = { now = Instant.now() }) { Text("Atualizar") }

        CodeInput(epochInput, { epochInput = it }, "Epoch (segundos ou milissegundos)", minLines = 1)
        epochResult?.fold(
            onSuccess = {
                HintText("Interpretado como ${it.unit}.")
                CodeOutput("UTC", it.utc)
                CodeOutput("Horário local", it.local)
            },
            onFailure = { ErrorText(it.message ?: "Valor inválido.") },
        )

        CodeInput(isoInput, { isoInput = it }, "Data ISO 8601 (ex.: 2026-12-08T22:00:00Z)", minLines = 1)
        isoResult?.fold(
            onSuccess = { CodeOutput("Epoch em segundos", it.toString()) },
            onFailure = { ErrorText(it.message ?: "Data inválida.") },
        )
    }
}
