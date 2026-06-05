package com.example.aicoach.utils

import android.content.Context
import android.net.Uri
import com.example.aicoach.viewmodel.Stats
import com.example.aicoach.viewmodel.Task
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.OutputStream

data class AppBackup(
    val tasks: List<Task>,
    val stats: Stats,
    val exportDate: String = java.time.LocalDate.now().toString()
)

object DataExporter {
    fun exportToJson(context: Context, uri: Uri, tasks: List<Task>, stats: Stats) {
        val backup = AppBackup(tasks = tasks, stats = stats)
        val jsonString = Json { prettyPrint = true }.encodeToString(backup)

        context.contentResolver.openOutputStream(uri)?.use { stream: OutputStream ->
            stream.write(jsonString.toByteArray())
        }
    }
}