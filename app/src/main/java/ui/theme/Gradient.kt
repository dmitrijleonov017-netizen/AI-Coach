package com.example.aicoach.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// ☀️ Светлый градиент (яркий)
val LightGradientBrush = Brush.verticalGradient(
    colors = listOf(
        Color(0xFF667eea),
        Color(0xFF764ba2)
    )
)

// 🌙 Тёмный градиент (глубокий)
val DarkGradientBrush = Brush.verticalGradient(
    colors = listOf(
        Color(0xFF0f0c29), // Очень тёмный фиолетовый
        Color(0xFF302b63), // Тёмный индиго
        Color(0xFF24243e)  // Тёмно-серый с оттенком
    )
)