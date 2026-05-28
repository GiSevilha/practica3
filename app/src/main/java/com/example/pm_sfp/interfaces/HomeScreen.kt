package com.example.pm_sfp.interfaces

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import kotlinx.coroutines.delay

@Composable
fun HomeScreen(navController: NavHostController) {
    var seconds by remember { mutableStateOf(0) }
    // Animación 3: aparición animada del contador
    var timerVisible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        timerVisible = true
        while (true) {
            delay(1000)
            seconds++
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Practica 3 - reproductor multimedia", style = MaterialTheme.typography.headlineSmall)

        AnimatedVisibility(visible = timerVisible, enter = fadeIn()) {
            Text("Tiempo en pantalla: ${seconds}s")
        }

        Button(onClick = { navController.navigate(Routes.AUDIO) }) { Text("Audio") }
        Button(onClick = { navController.navigate(Routes.CAMERA) }) { Text("Camera") }
        Button(onClick = { navController.navigate(Routes.IMAGE) }) { Text("Imagen") }
        Button(onClick = { navController.navigate(Routes.VIDEO) }) { Text("Video") }
    }
}
