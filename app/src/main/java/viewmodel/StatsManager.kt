package com.example.aicoach.viewmodel

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import java.time.temporal.ChronoUnit

// DataStore для статистики
val Context.statsDataStore: DataStore<Preferences> by preferencesDataStore(name = "stats")

class StatsManager(private val context: Context) {

    private object Keys {
        val COMPLETED_TASKS_TOTAL = intPreferencesKey("completed_tasks_total")
        val CURRENT_STREAK = intPreferencesKey("current_streak")
        val LONGEST_STREAK = intPreferencesKey("longest_streak")
        val LAST_COMPLETION_DATE = stringPreferencesKey("last_completion_date")
        val BADGES_EARNED = stringSetPreferencesKey("badges_earned")
    }

    // Поток с общей статистикой
    val statsFlow: Flow<Stats> = context.statsDataStore.data.map { prefs ->
        Stats(
            completedTasksTotal = prefs[Keys.COMPLETED_TASKS_TOTAL] ?: 0,
            currentStreak = prefs[Keys.CURRENT_STREAK] ?: 0,
            longestStreak = prefs[Keys.LONGEST_STREAK] ?: 0,
            badgesEarned = prefs[Keys.BADGES_EARNED] ?: emptySet()
        )
    }

    // Обновить статистику при выполнении задачи
    suspend fun onTaskCompleted() {
        val today = LocalDate.now().toString()
        val prefs = context.statsDataStore.data.first()

        val lastDate = prefs[Keys.LAST_COMPLETION_DATE]
        val currentStreak = prefs[Keys.CURRENT_STREAK] ?: 0
        val total = prefs[Keys.COMPLETED_TASKS_TOTAL] ?: 0

        val newStreak = if (lastDate == today) {
            currentStreak // Уже считали сегодня
        } else {
            val yesterday = LocalDate.now().minusDays(1).toString()
            if (lastDate == yesterday) {
                currentStreak + 1 // Продолжаем серию
            } else {
                1 // Новая серия
            }
        }

        val longestStreak = maxOf(prefs[Keys.LONGEST_STREAK] ?: 0, newStreak)

        context.statsDataStore.edit { preferences ->
            preferences[Keys.COMPLETED_TASKS_TOTAL] = total + 1
            preferences[Keys.CURRENT_STREAK] = newStreak
            preferences[Keys.LONGEST_STREAK] = longestStreak
            preferences[Keys.LAST_COMPLETION_DATE] = today
        }
    }

    // Разблокировать достижение
    suspend fun unlockBadge(badgeId: String) {
        context.statsDataStore.edit { prefs ->
            val current = prefs[Keys.BADGES_EARNED] ?: emptySet()
            prefs[Keys.BADGES_EARNED] = current + badgeId
        }
    }

    // Проверить и выдать достижения
    suspend fun checkAndAwardBadges(stats: Stats) {
        if (stats.completedTasksTotal >= 1 && "first_step" !in stats.badgesEarned) {
            unlockBadge("first_step")
        }
        if (stats.completedTasksTotal >= 10 && "dedicated" !in stats.badgesEarned) {
            unlockBadge("dedicated")
        }
        if (stats.currentStreak >= 7 && "week_warrior" !in stats.badgesEarned) {
            unlockBadge("week_warrior")
        }
        if (stats.currentStreak >= 30 && "master" !in stats.badgesEarned) {
            unlockBadge("master")
        }
    }
}

data class Stats(
    val completedTasksTotal: Int,
    val currentStreak: Int,
    val longestStreak: Int,
    val badgesEarned: Set<String>
)

// Список всех достижений
data class Badge(
    val id: String,
    val name: String,
    val description: String,
    val icon: String
)

val allBadges = listOf(
    Badge("first_step", "Первый шаг", "Выполни первую задачу", "🎯"),
    Badge("dedicated", "Усердный", "Выполни 10 задач", "💪"),
    Badge("week_warrior", "Недельный воин", "7 дней подряд", "🔥"),
    Badge("master", "Мастер", "30 дней подряд", "👑")
)