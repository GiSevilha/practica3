package com.example.pm_sfp.interfaces

import android.graphics.Bitmap
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.pm_sfp.imageproc.GrayscaleProcessor
import com.example.pm_sfp.storage.AppFiles
import com.example.pm_sfp.storage.ImageStorage
import java.io.FileOutputStream

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ImageScreen() {
    val context = LocalContext.current
    val inputFile = AppFiles.latestPhotoFile(context)

    var status by remember { mutableStateOf("Listo") }
    var original by remember { mutableStateOf<Bitmap?>(null) }
    var processed by remember { mutableStateOf<Bitmap?>(null) }
    var filename by remember { mutableStateOf("foto_procesada") }

    val gray = remember { GrayscaleProcessor() }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("Imagen - Filtro y conversión de formato")
        Text("Entrada: ${inputFile.name} (${if (inputFile.exists()) "existe" else "no existe"})")
        Text("Estado: $status")

        // Input de texto para el nombre del archivo
        OutlinedTextField(
            value = filename,
            onValueChange = { filename = it },
            label = { Text("Nombre del archivo de salida") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = {
                original = ImageStorage.loadBitmap(inputFile)
                status = if (original != null) "Imagen cargada" else "Error: no hay foto"
                processed = null
            }) { Text("Cargar foto") }

            Button(onClick = {
                val src = original
                if (src != null) {
                    status = "Procesando (gris)..."
                    processed = gray.apply(src)
                    status = "Procesada: Gris"
                } else {
                    status = "Primero carga una imagen"
                }
            }) { Text("Aplicar gris") }
        }

        // Botones de conversión y guardado
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = {
                val bmp = processed ?: original
                if (bmp != null) {
                    try {
                        val file = AppFiles.processedPngFile(context)
                        FileOutputStream(file).use { out ->
                            bmp.compress(Bitmap.CompressFormat.PNG, 100, out)
                        }
                        status = "Guardado PNG: ${file.name} (${file.length() / 1024}KB)"
                    } catch (e: Exception) {
                        status = "Error guardando PNG: ${e.message}"
                    }
                } else {
                    status = "Nada que guardar"
                }
            }) { Text("Guardar PNG") }

            Button(onClick = {
                val bmp = processed ?: original
                if (bmp != null) {
                    try {
                        val file = AppFiles.processedJpgFile(context)
                        FileOutputStream(file).use { out ->
                            bmp.compress(Bitmap.CompressFormat.JPEG, 85, out)
                        }
                        status = "Guardado JPG: ${file.name} (${file.length() / 1024}KB)"
                    } catch (e: Exception) {
                        status = "Error guardando JPG: ${e.message}"
                    }
                } else {
                    status = "Nada que guardar"
                }
            }) { Text("Guardar JPG") }
        }

        Spacer(Modifier.height(8.dp))
        Text("Vista previa (pulsación larga en imagen procesada = resetear):")

        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            original?.let {
                Column(Modifier.weight(1f)) {
                    Text("Original")
                    Image(
                        bitmap = it.asImageBitmap(),
                        contentDescription = "Imagen original",
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            processed?.let {
                Column(
                    Modifier
                        .weight(1f)
                        .combinedClickable(
                            onClick = {},
                            onLongClick = {
                                processed = null
                                status = "Procesado reseteado (long press)"
                            }
                        )
                ) {
                    Text("Gris")
                    Image(
                        bitmap = it.asImageBitmap(),
                        contentDescription = "Imagen procesada",
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}
