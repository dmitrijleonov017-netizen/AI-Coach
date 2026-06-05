package com.example.aicoach.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.aicoach.ui.components.AnimatedButton
import com.example.aicoach.ui.components.AnimatedOutlinedButton
import com.example.aicoach.ui.components.Confetti
import com.example.aicoach.ui.components.GlassCard
import com.example.aicoach.utils.DataExporter
import com.example.aicoach.utils.rememberHapticManager
import com.example.aicoach.viewmodel.DevelopmentViewModel
import com.example.aicoach.viewmodel.Stats
import com.example.aicoach.viewmodel.Task
import com.example.aicoach.viewmodel.ThemeViewModel
import com.google.accompanist.swiperefresh.SwipeRefresh
import com.google.accompanist.swiperefresh.rememberSwipeRefreshState
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: DevelopmentViewModel,
    themeViewModel: ThemeViewModel,
    onOpenAI: () -> Unit,
    onOpenStats: () -> Unit,
    onBack: () -> Unit
) {
    val tasks by viewModel.tasks.collectAsState()
    val goals by viewModel.goals.collectAsState()
    val isDarkTheme by themeViewModel.isDarkTheme
    val haptic = rememberHapticManager()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var showTimePickerTask by remember { mutableStateOf<Task?>(null) }
    val timePickerState = rememberTimePickerState(
        initialHour = showTimePickerTask?.reminderHour ?: 12,
        initialMinute = showTimePickerTask?.reminderMinute ?: 0,
        is24Hour = true
    )

    var showConfetti by remember { mutableStateOf(false) }
    LaunchedEffect(tasks) {
        if (tasks.isNotEmpty() && tasks.all { it.completed }) {
            showConfetti = true
            haptic.success()
        }
    }

    var isRefreshing by remember { mutableStateOf(false) }
    val swipeRefreshState = rememberSwipeRefreshState(isRefreshing = isRefreshing)

    val completed = tasks.count { it.completed }
    val progress = if (tasks.isEmpty()) 0f else completed.toFloat() / tasks.size

    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing),
        label = "progress"
    )

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json"),
        onResult = { uri ->
            uri?.let {
                scope.launch {
                    DataExporter.exportToJson(
                        context = context,
                        uri = it,
                        tasks = tasks,
                        stats = Stats(completed, 0, 0, emptySet())
                    )
                }
            }
        }
    )

    val trackColor = if (isDarkTheme) Color.White.copy(alpha = 0.2f) else Color.Black.copy(alpha = 0.15f)
    val progressColor = if (isDarkTheme) Color(0xFF667eea) else Color(0xFF4A55B8)
    val centerTextColor = if (isDarkTheme) Color.White else Color(0xFF1C1B1F)
    val subTextColor = if (isDarkTheme) Color.White.copy(alpha = 0.8f) else Color(0xFF1C1B1F).copy(alpha = 0.7f)

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            // 🔝 Шапка с кнопкой НАЗАД
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { onBack() }) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Назад",
                            tint = Color.White
                        )
                    }
                    Text("Твой план:", style = MaterialTheme.typography.headlineMedium, color = Color.White)
                }

                IconButton(onClick = { themeViewModel.toggleTheme() }) {
                    Icon(
                        imageVector = if (isDarkTheme) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                        contentDescription = "Переключить тему",
                        tint = Color.White
                    )
                }
            }

            goals?.let { g ->
                Text("Цель: ${g.selectedGoal} | Уровень: ${g.level}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.9f)
                )
            }

            Spacer(Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.size(88.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        progress = 1f,
                        modifier = Modifier.size(88.dp),
                        color = trackColor,
                        strokeWidth = 7.dp
                    )
                    CircularProgressIndicator(
                        progress = animatedProgress,
                        modifier = Modifier.size(88.dp),
                        color = progressColor,
                        strokeWidth = 7.dp
                    )
                    Text(
                        text = "${(animatedProgress * 100).toInt()}%",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = centerTextColor
                    )
                }
            }
            Text(
                text = "Выполнено: $completed из ${tasks.size} задач",
                modifier = Modifier.padding(top = 8.dp),
                color = subTextColor,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(16.dp))

            SwipeRefresh(
                state = swipeRefreshState,
                onRefresh = {
                    isRefreshing = true
                    scope.launch {
                        delay(800)
                        isRefreshing = false
                    }
                },
                modifier = Modifier.weight(1f)
            ) {
                if (tasks.isEmpty()) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text("📭", fontSize = 64.sp)
                        Spacer(Modifier.height(16.dp))
                        Text("Нет задач", style = MaterialTheme.typography.titleLarge, color = Color.White)
                        Text("Добавьте первую цель, чтобы начать", style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.7f))
                    }
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        itemsIndexed(tasks) { index, task ->
                            var isVisible by remember { mutableStateOf(false) }
                            var isCelebrating by remember { mutableStateOf(false) }

                            LaunchedEffect(task.completed) {
                                if (task.completed) {
                                    isCelebrating = true
                                    haptic.success()
                                    delay(600)
                                    isCelebrating = false
                                }
                            }

                            LaunchedEffect(index) {
                                delay(index * 120L)
                                isVisible = true
                            }

                            val scale by animateFloatAsState(
                                targetValue = if (isCelebrating) 1.03f else 1f,
                                label = "scale"
                            )

                            AnimatedVisibility(
                                visible = isVisible,
                                enter = slideInVertically(initialOffsetY = { it / 2 }) + fadeIn(animationSpec = tween(400))
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .graphicsLayer { scaleX = scale; scaleY = scale }
                                        .then(
                                            if (isCelebrating) Modifier.border(2.dp, Color(0xFF4CAF50), MaterialTheme.shapes.medium)
                                            else Modifier
                                        )
                                ) {
                                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                                        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                            Checkbox(
                                                checked = task.completed,
                                                onCheckedChange = {
                                                    haptic.click()
                                                    viewModel.toggleTask(task.id)
                                                }
                                            )
                                            Spacer(Modifier.width(8.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    task.title,
                                                    style = MaterialTheme.typography.titleMedium,
                                                    textDecoration = if (task.completed) TextDecoration.LineThrough else null,
                                                    color = Color(0xFF1C1B1F)
                                                )
                                                Text(
                                                    task.description,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = Color(0xFF1C1B1F).copy(alpha = 0.7f)
                                                )
                                            }
                                            IconButton(onClick = { showTimePickerTask = task }) {
                                                Icon(
                                                    imageVector = if (task.reminderHour != null) Icons.Filled.Notifications else Icons.Filled.NotificationsNone,
                                                    contentDescription = "Напоминание",
                                                    tint = Color(0xFF1C1B1F)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = { exportLauncher.launch("ai_coach_backup.json") }) {
                    Icon(Icons.Filled.Share, null, modifier = Modifier.size(18.dp), tint = Color.White)
                    Spacer(Modifier.width(4.dp))
                    Text("Резервная копия", fontSize = 12.sp, color = Color.White)
                }
            }

            Spacer(Modifier.height(8.dp))

            AnimatedOutlinedButton(
                onClick = { haptic.click(); onOpenStats() },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Filled.BarChart, null, modifier = Modifier.size(20.dp), tint = Color.White)
                Spacer(Modifier.width(8.dp))
                Text("Статистика", color = Color.White)
            }

            Spacer(Modifier.height(8.dp))

            AnimatedButton(
                onClick = { haptic.click(); onOpenAI() },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Спросить AI-тренера", modifier = Modifier.padding(vertical = 8.dp))
            }
        }

        if (showTimePickerTask != null) {
            androidx.compose.ui.window.Dialog(onDismissRequest = { showTimePickerTask = null }) {
                GlassCard {
                    Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Время напоминания", style = MaterialTheme.typography.titleLarge)
                        Spacer(Modifier.height(8.dp))
                        TimePicker(state = timePickerState, modifier = Modifier.align(Alignment.CenterHorizontally))
                        Spacer(Modifier.height(16.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            TextButton(onClick = { showTimePickerTask = null }) { Text("Отмена") }
                            Spacer(Modifier.width(8.dp))
                            Button(onClick = {
                                showTimePickerTask?.let { viewModel.setTaskReminder(it.id, timePickerState.hour, timePickerState.minute) }
                                showTimePickerTask = null
                            }) { Text("Сохранить") }
                        }
                        if (showTimePickerTask?.reminderHour != null) {
                            Spacer(Modifier.height(8.dp))
                            OutlinedButton(
                                onClick = { showTimePickerTask?.let { viewModel.cancelTaskReminder(it.id) }; showTimePickerTask = null },
                                modifier = Modifier.fillMaxWidth()
                            ) { Text("Сбросить") }
                        }
                    }
                }
            }
        }

        Confetti(isActive = showConfetti)
    }
}