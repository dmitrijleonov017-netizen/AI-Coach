package com.example.aicoach.utils

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.aicoach.viewmodel.Task // ✅ Импорт Task из ViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "ai_coach_prefs")

// ⚠️ ChatMessage остаётся здесь для совместимости
@Serializable
data class ChatMessage(val role: String, val content: String)

object AppDataStore {
    private val GOAL_KEY = stringPreferencesKey("user_goal")
    private val LEVEL_KEY = stringPreferencesKey("user_level")
    private val CHAT_KEY = stringPreferencesKey("ai_chat_history")
    private val LAST_ROUTE_KEY = stringPreferencesKey("last_route")
    private val TASKS_KEY = stringPreferencesKey("tasks_list") // ✅ Новое: ключ для задач

    private var context: Context? = null
    fun init(context: Context) { this.context = context.applicationContext }
    private fun getDataStore(): DataStore<Preferences> = context!!.dataStore

    // 💾 Онбординг
    suspend fun saveOnboarding(goal: String, level: String) {
        getDataStore().edit { prefs -> prefs[GOAL_KEY] = goal; prefs[LEVEL_KEY] = level }
    }
    val goalFlow: Flow<String?> get() = getDataStore().data.map { it[GOAL_KEY] }
    val levelFlow: Flow<String?> get() = getDataStore().data.map { it[LEVEL_KEY] }

    // 💾 Чат
    suspend fun saveChat(messages: List<ChatMessage>) {
        getDataStore().edit { prefs -> prefs[CHAT_KEY] = Json.encodeToString(messages) }
    }
    val chatFlow: Flow<List<ChatMessage>> get() = getDataStore().data.map { prefs ->
        val json = prefs[CHAT_KEY]
        if (json != null) Json.decodeFromString<List<ChatMessage>>(json) else emptyList()
    }

    //  Последний экран
    suspend fun saveLastRoute(route: String) {
        getDataStore().edit { prefs -> prefs[LAST_ROUTE_KEY] = route }
    }
    val lastRouteFlow: Flow<String?> get() = getDataStore().data.map { it[LAST_ROUTE_KEY] }

    // ✅ НОВОЕ: Задачи
    suspend fun saveTasks(tasks: List<Task>) {
        getDataStore().edit { prefs -> prefs[TASKS_KEY] = Json.encodeToString(tasks) }
    }
    val tasksFlow: Flow<List<Task>> get() = getDataStore().data.map { prefs ->
        val json = prefs[TASKS_KEY]
        if (json != null) Json.decodeFromString<List<Task>>(json) else emptyList()
    }

    suspend fun clearData() { getDataStore().edit { it.clear() } }
}