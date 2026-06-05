package com.example.aicoach.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.aicoach.ui.theme.LightGradientBrush

@Composable
fun AnimatedButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    // Анимация нажатия (уменьшение)
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.95f else 1f,
        animationSpec = spring(stiffness = 300f, dampingRatio = 0.6f),
        label = "scale"
    )

    Button(
        onClick = onClick,
        modifier = modifier
            .scale(scale)
            .fillMaxWidth(),
        enabled = enabled,
        interactionSource = interactionSource,
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            disabledContainerColor = Color.Gray.copy(alpha = 0.3f)
        ),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp, pressedElevation = 4.dp),
        contentPadding = PaddingValues(0.dp) // Убираем стандартные отступы кнопки
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(brush = LightGradientBrush, shape = RoundedCornerShape(12.dp))
                .padding(vertical = 14.dp), // Высота кнопки зависит от этого отступа (стандарт ~48dp)
            contentAlignment = Alignment.Center
        ) {
            content()
        }
    }
}