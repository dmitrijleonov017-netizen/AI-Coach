package com.example.aicoach.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlin.random.Random

data class Particle(
    val color: Color,
    val offsetX: Float,
    val offsetY: Float,
    val velocityY: Float,
    val velocityX: Float,
    val size: Float
)

@Composable
fun Confetti(isActive: Boolean) {
    if (!isActive) return

    var particles by remember { mutableStateOf<List<Particle>>(emptyList()) }
    var progress by remember { mutableStateOf(0f) }

    LaunchedEffect(isActive) {
        particles = List(40) {
            Particle(
                color = Color(0xFF000000 + Random.nextLong(0xFFFFFF)),
                offsetX = Random.nextFloat() * 1000,
                offsetY = -50f,
                velocityY = Random.nextFloat() * 8 + 4,
                velocityX = (Random.nextFloat() - 0.5f) * 6,
                size = Random.nextFloat() * 6 + 3
            )
        }
        progress = 0f
        while (progress < 1.2f) {
            delay(16)
            progress += 0.015f
        }
        particles = emptyList()
    }

    Canvas(modifier = Modifier.fillMaxSize()) {
        particles.forEach { p ->
            val y = p.offsetY + p.velocityY * progress * 20
            val x = p.offsetX + p.velocityX * progress * 8
            drawCircle(color = p.color, radius = p.size, center = Offset(x, y))
        }
    }
}