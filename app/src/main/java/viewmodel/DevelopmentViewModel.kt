package com.example.aicoach.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID

data class Task(
    val id: String,
    val title: String,
    val description: String,
    var completed: Boolean = false,
    var reminderHour: Int? = null,
    var reminderMinute: Int? = null
)

data class OnboardingData(
    val selectedGoal: String,
    val level: String
)

class DevelopmentViewModel : ViewModel() {
    private val _tasks = MutableStateFlow<List<Task>>(emptyList())
    val tasks: StateFlow<List<Task>> = _tasks.asStateFlow()

    private val _onboardingData = MutableStateFlow<OnboardingData?>(null)
    val onboardingData: StateFlow<OnboardingData?> = _onboardingData.asStateFlow()

    private val _goals = MutableStateFlow<OnboardingData?>(null)
    val goals: StateFlow<OnboardingData?> = _goals.asStateFlow()

    private val _stats = MutableStateFlow(
        Stats(
            completedTasksTotal = 0,
            currentStreak = 0,
            longestStreak = 0,
            badgesEarned = emptySet()
        )
    )
    val stats: StateFlow<Stats> = _stats.asStateFlow()

    private val _aiResponse = MutableStateFlow<String?>(null)
    val aiResponse: StateFlow<String?> = _aiResponse.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _aiError = MutableStateFlow<String?>(null)
    val aiError: StateFlow<String?> = _aiError.asStateFlow()

    private val goalTasksMap = mapOf(
        "📚 Чтение книг" to listOf("Читать 20 минут", "Записать 3 цитаты", "Обсудить книгу с другом", "Прочитать 1 главу"),
        "🌍 Изучение языков" to listOf("Выучить 10 новых слов", "Послушать подкаст 15 мин", "Написать 5 предложений", "Посмотреть серию на языке"),
        "🧘 Медитация" to listOf("Медитировать 10 минут", "Дыхательная практика 5 мин", "Вести дневник эмоций", "Прогулка без телефона"),
        "💻 Программирование" to listOf("Решить 1 задачу на LeetCode", "Изучить новый синтаксис", "Написать 50 строк кода", "Прочитать документацию API"),
        "💰 Фин. грамотность" to listOf("Записать расходы за день", "Отложить 10% дохода", "Изучить 1 инвестиционный инструмент", "Составить бюджет на неделю"),
        "🎨 Творчество" to listOf("Рисовать/писать 30 минут", "Найти 3 вдохновляющих работы", "Создать эскиз идеи", "Посетить выставку онлайн"),
        "🏃 ЗОЖ" to listOf("Сделать зарядку 15 минут", "Выпить 2 литра воды", "Пройти 8000 шагов", "Лечь спать до 23:00"),
        "💬 Коммуникация" to listOf("Позвонить близкому другу", "Написать благодарственное сообщение", "Выступить с мини-речью", "Активно слушать в диалоге"),
        "⏰ Тайм-менеджмент" to listOf("Составить план на день", "Использовать технику Pomodoro", "Убрать отвлекающие уведомления", "Подвести итоги дня"),
        "🎯 Цели" to listOf("Сформулировать 1 цель на неделю", "Разбить большую цель на шаги", "Визуализировать результат", "Проверить прогресс")
    )

    init {
        loadDefaultTasks()
    }

    fun saveOnboardingData(selectedGoal: String, level: String) {
        val data = OnboardingData(selectedGoal, level)
        _onboardingData.value = data
        _goals.value = data
        loadTasksForGoal(selectedGoal)
    }

    private fun loadTasksForGoal(goal: String) {
        val rawTasks = goalTasksMap[goal] ?: listOf("Сделать зарядку", "Выпить воды", "Прочитать страницу")
        _tasks.value = rawTasks.mapIndexed { index, title ->
            Task(
                id = UUID.randomUUID().toString(),
                title = title,
                description = "Задание для: $goal",
                completed = false
            )
        }
    }

    private fun loadDefaultTasks() {
        _tasks.value = listOf(
            Task("1", "Утренняя зарядка", "10 минут упражнений", completed = false),
            Task("2", "Выпить 2 литра воды", "Поддержание водного баланса", completed = false),
            Task("3", "Пробежка", "30 минут бега", completed = false)
        )
    }

    fun toggleTask(taskId: String) {
        val currentTasks = _tasks.value.toMutableList()
        val index = currentTasks.indexOfFirst { it.id == taskId }
        if (index != -1) {
            currentTasks[index] = currentTasks[index].copy(completed = !currentTasks[index].completed)
            _tasks.value = currentTasks
            updateStats()
        }
    }

    fun setTaskReminder(taskId: String, hour: Int, minute: Int) {
        val currentTasks = _tasks.value.toMutableList()
        val index = currentTasks.indexOfFirst { it.id == taskId }
        if (index != -1) {
            currentTasks[index] = currentTasks[index].copy(
                reminderHour = hour,
                reminderMinute = minute
            )
            _tasks.value = currentTasks
        }
    }

    fun cancelTaskReminder(taskId: String) {
        val currentTasks = _tasks.value.toMutableList()
        val index = currentTasks.indexOfFirst { it.id == taskId }
        if (index != -1) {
            currentTasks[index] = currentTasks[index].copy(
                reminderHour = null,
                reminderMinute = null
            )
            _tasks.value = currentTasks
        }
    }

    private fun updateStats() {
        val completedCount = _tasks.value.count { it.completed }
        _stats.value = _stats.value.copy(completedTasksTotal = completedCount)
    }

    fun askAI(question: String, apiKey: String, folderId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _aiError.value = null
            try {
                _aiResponse.value = "Это тестовый ответ AI на вопрос: $question"
            } catch (e: Exception) {
                _aiError.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun clearAIResponse() {
        _aiResponse.value = null
        _aiError.value = null
    }
}