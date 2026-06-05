package com.example.aicoach.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.widget.Toast
import com.example.aicoach.ui.components.AnimatedButton
import com.example.aicoach.viewmodel.DevelopmentViewModel
import com.example.aicoach.viewmodel.ThemeViewModel

@Composable
fun OnboardingScreen(
    viewModel: DevelopmentViewModel,
    themeViewModel: ThemeViewModel,
    onFinish: () -> Unit,
    onOpenAI: () -> Unit
) {
    val context = LocalContext.current
    val isDarkTheme by themeViewModel.isDarkTheme
    var selectedGoal by remember { mutableStateOf<String?>(null) }
    var selectedLevel by remember { mutableStateOf<String?>(null) }
    var activeInfoLevel by remember { mutableStateOf<String?>(null) }

    val goals = listOf(
        "📚 Чтение книг", "🌍 Изучение языков", "🧘 Медитация",
        "💻 Программирование", "💰 Фин. грамотность", "🎨 Творчество",
        "🏃 ЗОЖ", "💬 Коммуникация", "⏰ Тайм-менеджмент", "🎯 Цели",
        "🔍 Другое"
    )
    val levels = listOf("Новичок", "Любитель", "Продвинутый", "Профи")

    val levelDescriptions = mapOf(
        "Новичок" to "🌱 Лёгкие задачи на 5-10 минут. Идеально для старта.",
        "Любитель" to "🌿 Регулярные занятия по 15-30 минут. Стабильный прогресс.",
        "Продвинутый" to " Интенсивная практика 30-60 минут. Глубокое погружение.",
        "Профи" to "👑 Экспертный уровень, 60+ минут. Максимальная нагрузка."
    )

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Настройка", style = MaterialTheme.typography.headlineMedium, color = Color.White)
            IconButton(onClick = { themeViewModel.toggleTheme() }) {
                Icon(if (isDarkTheme) Icons.Filled.LightMode else Icons.Filled.DarkMode, "Тема", tint = Color.White)
            }
        }
        Spacer(Modifier.height(24.dp))

        Text("Выбери главную цель:", style = MaterialTheme.typography.titleLarge, color = Color.White)
        Spacer(Modifier.height(8.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f, fill = false)) {
            items(goals.size / 2) { index ->
                val goal1 = goals[index * 2]
                val goal2 = goals[index * 2 + 1]
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GoalCard(goal = goal1, isSelected = selectedGoal == goal1, modifier = Modifier.weight(1f), onClick = { selectedGoal = goal1 })
                    GoalCard(goal = goal2, isSelected = selectedGoal == goal2, modifier = Modifier.weight(1f), onClick = { selectedGoal = goal2 })
                }
            }
            if (goals.size % 2 != 0) {
                item {
                    GoalCard(goal = goals.last(), isSelected = selectedGoal == goals.last(), modifier = Modifier.fillMaxWidth(), onClick = { selectedGoal = goals.last() })
                }
            }
        }

        Spacer(Modifier.height(20.dp))
        Text("Твой уровень:", style = MaterialTheme.typography.titleLarge, color = Color.White)
        Spacer(Modifier.height(8.dp))

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                LevelCell(level = levels[0], isSelected = selectedLevel == levels[0], activeInfo = activeInfoLevel,
                    onSelect = { selectedLevel = it }, onInfoClick = { activeInfoLevel = if (activeInfoLevel == it) null else it }, modifier = Modifier.weight(1f))
                LevelCell(level = levels[1], isSelected = selectedLevel == levels[1], activeInfo = activeInfoLevel,
                    onSelect = { selectedLevel = it }, onInfoClick = { activeInfoLevel = if (activeInfoLevel == it) null else it }, modifier = Modifier.weight(1f))
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                LevelCell(level = levels[2], isSelected = selectedLevel == levels[2], activeInfo = activeInfoLevel,
                    onSelect = { selectedLevel = it }, onInfoClick = { activeInfoLevel = if (activeInfoLevel == it) null else it }, modifier = Modifier.weight(1f))
                LevelCell(level = levels[3], isSelected = selectedLevel == levels[3], activeInfo = activeInfoLevel,
                    onSelect = { selectedLevel = it }, onInfoClick = { activeInfoLevel = if (activeInfoLevel == it) null else it }, modifier = Modifier.weight(1f))
            }
        }

        if (activeInfoLevel != null) {
            Spacer(Modifier.height(10.dp))
            Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.9f)), shape = MaterialTheme.shapes.medium) {
                Text(text = levelDescriptions[activeInfoLevel] ?: "", modifier = Modifier.padding(12.dp), style = MaterialTheme.typography.bodyMedium, color = Color(0xFF1C1B1F))
            }
        }

        Spacer(Modifier.height(24.dp))

        // 🚀 КНОПКА (Нормальный размер, без параметра isDarkTheme)
        AnimatedButton(
            onClick = {
                val goal = selectedGoal
                val level = selectedLevel
                if (goal != null && level != null) {
                    viewModel.saveOnboardingData(goal, level)
                    Toast.makeText(context, "Выбрано: $goal ($level)", Toast.LENGTH_SHORT).show()
                    if (goal == "🔍 Другое") onOpenAI() else onFinish()
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = selectedGoal != null && selectedLevel != null
        ) {
            Text("Начать путь", color = Color.White, fontSize = 16.sp)
        }
    }
}

@Composable
private fun LevelCell(level: String, isSelected: Boolean, activeInfo: String?, onSelect: (String) -> Unit, onInfoClick: (String) -> Unit, modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxWidth().height(70.dp)) {
        Card(onClick = { onSelect(level) }, modifier = Modifier.fillMaxSize(), colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.9f)), border = BorderStroke(width = 1.dp, color = if (isSelected) Color.Black else Color.Gray.copy(alpha = 0.25f))) {
            Box(modifier = Modifier.fillMaxSize().padding(end = 26.dp), contentAlignment = Alignment.Center) {
                Text(text = level, textAlign = TextAlign.Center, color = Color(0xFF1C1B1F), maxLines = 1)
            }
        }
        IconButton(onClick = { onInfoClick(level) }, modifier = Modifier.align(Alignment.TopEnd).padding(2.dp)) {
            Icon(imageVector = if (activeInfo == level) Icons.Filled.Close else Icons.Filled.Info, contentDescription = "Инфо", tint = Color(0xFF1C1B1F).copy(alpha = 0.6f), modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
private fun GoalCard(goal: String, isSelected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = modifier.height(80.dp), colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.9f)), border = BorderStroke(width = 1.dp, color = if (isSelected) Color.Black else Color.Gray.copy(alpha = 0.25f))) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(goal, textAlign = TextAlign.Center, color = Color(0xFF1C1B1F))
        }
    }
}