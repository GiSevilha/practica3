package com.example.pm_sfp.interfaces

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SplashScreen(onFinished: () -> Unit) {
    // Animación 1: fundido de entrada — parte desde 0f explícitamente
    val alpha = remember { Animatable(0f) }
    // Animación 2: escala con rebote — parte desde 0.3f explícitamente
    val scale = remember { Animatable(0.3f) }

    LaunchedEffect(Unit) {
        // Las dos animaciones corren en paralelo
        launch { alpha.animateTo(1f, animationSpec = tween(durationMillis = 900)) }
        launch {
            scale.animateTo(
                1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow
                )
            )
        }
        delay(2200)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.primary),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.graphicsLayer(
                alpha = alpha.value,
                scaleX = scale.value,
                scaleY = scale.value
            )
        ) {
            Text(
                text = "Practica 3",
                style = MaterialTheme.typography.displayLarge,
                color = Color.White
            )
            Text(
                text = "Reproductor multimedia",
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White
            )
        }
    }
}
