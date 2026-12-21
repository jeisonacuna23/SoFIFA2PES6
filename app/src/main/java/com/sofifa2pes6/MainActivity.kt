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
    var status by remember { mutableStateOf("") }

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
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                Text("SoFIFA → PES 6 Converter", color = yellow, fontSize = 23.sp)

                Spacer(Modifier.height(18.dp))
                Text("1. Pega aquí los datos de SoFIFA", color = Color.White)
                Spacer(Modifier.height(8.dp))

                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    modifier = Modifier.fillMaxWidth().height(180.dp),
                    placeholder = { Text("Pega aquí el texto copiado de SoFIFA...") },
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
                                status = "Conversión lista para ${result.fileName}."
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
                Spacer(Modifier.height(12.dp))
                Text("2. Resultado en formato PES 6", color = Color.White)
                Spacer(Modifier.height(8.dp))

                OutlinedTextField(
                    value = output,
                    onValueChange = {},
                    readOnly = true,
                    modifier = Modifier.fillMaxWidth().height(220.dp),
                    placeholder = {
                        Text("Aquí aparecerán las estadísticas convertidas...")
                    },
                    maxLines = Int.MAX_VALUE
                )

                Spacer(Modifier.height(10.dp))

                Button(
                    onClick = {
                        if (output.isBlank()) {
                            status = "No hay resultado para copiar."
                        } else {
                            onCopy(output)
                            status = "Resultado copiado al portapapeles."
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF374151)
                    )
                ) {
                    ButtonContent(Icons.Default.ContentCopy, "Copiar resultado")
                }

                Spacer(Modifier.height(20.dp))
            }
        }
    }
}