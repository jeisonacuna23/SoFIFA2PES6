package com.sofifa2pes6

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    private var pendingText by mutableStateOf("")

    private val createFile = registerForActivityResult(
        ActivityResultContracts.CreateDocument("text/plain")
    ) { uri ->
        if (uri != null) {
            contentResolver.openOutputStream(uri)?.use {
                it.write(pendingText.toByteArray(Charsets.UTF_8))
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(13, 17, 23)
        window.navigationBarColor = android.graphics.Color.rgb(13, 17, 23)

        setContent {
            SoFIFA2PES6App(
                onPaste = {
                    val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    clipboard.primaryClip?.getItemAt(0)?.text?.toString() ?: ""
                },
                onCopy = { text ->
                    val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    clipboard.setPrimaryClip(ClipData.newPlainText("PES 6", text))
                },
                onSave = { fileName, text ->
                    pendingText = text
                    createFile.launch("$fileName.txt")
                }
            )
        }
    }
}

private val darkBackground = Color(0xFF0D1117)
private val darkSurface = Color(0xFF161B22)
private val yellow = Color(0xFFFACC15)

@Composable
private fun ButtonContent(icon: ImageVector, label: String) {
    Row(
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text(label)
    }
}

@Composable
fun SoFIFA2PES6App(
    onPaste: () -> String,
    onCopy: (String) -> Unit,
    onSave: (String, String) -> Unit
) {
    var input by remember { mutableStateOf("") }
    var output by remember { mutableStateOf("") }
    var fileName by remember { mutableStateOf("jugador_pes6") }
    var playerName by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("") }
    var showResults by remember { mutableStateOf(false) }

    MaterialTheme(
        colorScheme = darkColorScheme(
            background = darkBackground,
            surface = darkSurface,
            primary = yellow
        )
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing),
            color = darkBackground
        ) {
            if (showResults) {
                PlayerResultScreen(
                    playerName = playerName,
                    output = output,
                    onBack = { showResults = false },
                    onCopy = { onCopy(output) },
                    onSave = { onSave(fileName, output) }
                )
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp)
                ) {
                    Text(
                        "SoFIFA → PES 6 Converter",
                        color = yellow,
                        fontSize = 23.sp
                    )

                    Spacer(Modifier.height(18.dp))
                    Text("1. Pega aquí los datos de SoFIFA", color = Color.White)
                    Spacer(Modifier.height(8.dp))

                    OutlinedTextField(
                        value = input,
                        onValueChange = { input = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp),
                        placeholder = {
                            Text("Pega aquí el texto copiado de SoFIFA...")
                        },
                        maxLines = Int.MAX_VALUE
                    )

                    Spacer(Modifier.height(12.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = {
                                input = onPaste()
                                status = "Texto pegado."
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            ButtonContent(Icons.Default.ContentPaste, "Pegar")
                        }

                        Button(
                            onClick = {
                                if (input.isBlank()) {
                                    status = "Primero pega el texto de SoFIFA."
                                } else {
                                    val result = SoFIFAConverter.convert(input.trim())
                                    output = result.output
                                    fileName = result.fileName
                                    playerName = result.name
                                    showResults = true
                                }
                            },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = yellow,
                                contentColor = Color.Black
                            )
                        ) {
                            ButtonContent(Icons.Default.FlashOn, "Convertir")
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = {
                                if (output.isBlank()) {
                                    status = "No hay resultado para descargar."
                                } else {
                                    onSave(fileName, output)
                                    status = "Selecciona dónde guardar el archivo."
                                }
                            },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF16A34A)
                            )
                        ) {
                            ButtonContent(Icons.Default.FileDownload, "Descargar TXT")
                        }

                        Button(
                            onClick = {
                                input = ""
                                output = ""
                                fileName = "jugador_pes6"
                                playerName = ""
                                status = "Campos limpiados."
                            },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFDC2626)
                            )
                        ) {
                            ButtonContent(Icons.Default.Delete, "Limpiar")
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    Text(status, color = yellow, fontSize = 13.sp)
                }
            }
        }
    }
}

@Composable
private fun PlayerResultScreen(
    playerName: String,
    output: String,
    onBack: () -> Unit,
    onCopy: () -> Unit,
    onSave: () -> Unit
) {
    fun field(label: String): String =
        output.lines().firstOrNull { it.startsWith("$label:") }
            ?.substringAfter(":")?.trim().orEmpty()

    val stats = remember(output) {
        output.substringAfter("--------------------------------", "")
            .substringBefore("--------------------------------")
            .lines()
            .mapNotNull { line ->
                val match = Regex("^(.+?):\\s*(\\d+)$").find(line.trim())
                match?.let {
                    it.groupValues[1] to it.groupValues[2].toInt()
                }
            }
    }

    val secondary = field("Secondary Positions")
    val foot = field("Stronger Foot")
    val weakAccuracy = field("Weak Foot Accuracy")
    val weakFrequency = field("Weak Foot Frequency")
    val specials = field("Special Abilities")
        .split(",").map { it.trim() }.filter { it.isNotEmpty() }

    val position = field("Registered Position")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 10.dp, vertical = 5.dp)
    ) {
        Text(
            text = playerName,
            color = yellow,
            fontSize = 19.sp,
            maxLines = 1
        )
        Text(
            text = "PES 6  •  Posición: $position",
            color = Color.LightGray,
            fontSize = 11.sp
        )

        Spacer(Modifier.height(6.dp))

        Row(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(
                modifier = Modifier.weight(0.40f).fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text("DATOS DEL JUGADOR", color = yellow, fontSize = 11.sp)

                PlayerInfoRow("Pos. secundarias", secondary)
                PlayerInfoRow("Pie dominante", foot)
                PlayerInfoRow("Precisión pie débil", weakAccuracy)
                PlayerInfoRow("Frecuencia pie débil", weakFrequency)

                Spacer(Modifier.height(5.dp))
                Text("HABILIDADES ESPECIALES", color = yellow, fontSize = 11.sp)

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    specials.forEach { ability ->
                        Text(
                            text = "• $ability",
                            color = Color.White,
                            fontSize = 10.sp,
                            maxLines = 1
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.weight(0.60f).fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(1.dp)
            ) {
                Text("ATRIBUTOS", color = yellow, fontSize = 11.sp)

                stats.forEach { (label, value) ->
                    Row(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = label,
                            color = Color.White,
                            fontSize = 10.sp,
                            maxLines = 1,
                            modifier = Modifier.weight(1f)
                        )
                        Surface(
                            color = pesStatColor(value),
                            modifier = Modifier.width(34.dp).fillMaxHeight()
                        ) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = value.toString(),
                                    color = Color.Black,
                                    fontSize = 10.sp
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(5.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            Button(
                onClick = onBack,
                modifier = Modifier.weight(1f).height(34.dp),
                contentPadding = PaddingValues(2.dp)
            ) {
                Text("Volver", fontSize = 10.sp)
            }
            Button(
                onClick = onSave,
                modifier = Modifier.weight(1f).height(34.dp),
                contentPadding = PaddingValues(2.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF16A34A)
                )
            ) {
                Text("TXT", fontSize = 10.sp)
            }
            Button(
                onClick = onCopy,
                modifier = Modifier.weight(1f).height(34.dp),
                contentPadding = PaddingValues(2.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF374151)
                )
            ) {
                Text("Copiar", fontSize = 10.sp)
            }
        }
    }
}

@Composable
private fun PlayerInfoRow(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
        Text(label, color = Color.LightGray, fontSize = 9.sp)
        Text(
            text = value.ifBlank { "—" },
            color = Color.White,
            fontSize = 11.sp,
            maxLines = 2
        )
    }
}

private fun pesStatColor(value: Int): Color = when {
    value >= 95 -> Color(0xFFFF3030)
    value >= 80 -> Color(0xFFFFFF35)
    value >= 73 -> Color(0xFF9BD34A)
    else -> Color(0xFFF2F2F2)
}
