package com.example.aicoach.ui

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.aicoach.viewmodel.DevelopmentViewModel
import com.example.aicoach.viewmodel.ThemeViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class ChatMessage(val role: String, val content: String)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AIScreen(
    viewModel: DevelopmentViewModel,
    themeViewModel: ThemeViewModel,
    onBack: () -> Unit
) {
    val isDarkTheme by themeViewModel.isDarkTheme
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()
    val keyboardController = LocalSoftwareKeyboardController.current

    var messages by remember { mutableStateOf<List<ChatMessage>>(emptyList()) }
    var inputText by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    val handleSend = {
        if (inputText.isNotBlank() && !isLoading) {
            keyboardController?.hide()

            val userMsg = ChatMessage("user", inputText)
            messages = messages + userMsg
            val query = inputText
            inputText = ""
            isLoading = true

            scope.launch {
                try {

                    val aiText = withContext(Dispatchers.IO) {
                        val apiKey = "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"
                        val url = URL("https://openrouter.ai/api/v1/chat/completions")
                        val connection = url.openConnection() as HttpURLConnection

                        connection.requestMethod = "POST"
                        connection.setRequestProperty("Content-Type", "application/json")
                        connection.setRequestProperty("Authorization", "Bearer $apiKey")
                        connection.connectTimeout = 15000
                        connection.readTimeout = 15000
                        connection.doOutput = true

                        val messagesArray = JSONArray()
                        messages.forEach { msg ->
                            val msgObj = JSONObject()
                            msgObj.put("role", msg.role)
                            msgObj.put("content", msg.content)
                            messagesArray.put(msgObj)
                        }

                        val requestBody = JSONObject()
                        requestBody.put("model", "nvidia/nemotron-3-super-120b-a12b:free")
                        requestBody.put("messages", messagesArray)

                        connection.outputStream.use {
                            it.write(requestBody.toString().toByteArray())
                        }

                        if (connection.responseCode == 200) {
                            val response = connection.inputStream.bufferedReader().use { it.readText() }
                            JSONObject(response).getJSONArray("choices")
                                .getJSONObject(0).getJSONObject("message").getString("content")
                        } else {
                            val errorBody = connection.errorStream?.bufferedReader()?.readText() ?: "HTTP ${connection.responseCode}"
                            Log.e("OPENROUTER", "Error $errorBody")
                            throw Exception(errorBody)
                        }
                    }
                    messages = messages + ChatMessage("model", aiText)
                } catch (e: Exception) {
                    Log.e("AI_ERROR", "Request failed", e)
                    messages = messages + ChatMessage("model", "❌ Ошибка: ${e.message ?: "Неизвестная"}")
                } finally {
                    isLoading = false
                }
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Назад", tint = Color.White) }
                    Text("AI Тренер", style = MaterialTheme.typography.headlineMedium, color = Color.White)
                }
                IconButton(onClick = { themeViewModel.toggleTheme() }) {
                    Icon(if (isDarkTheme) Icons.Filled.LightMode else Icons.Filled.DarkMode, "Тема", tint = Color.White)
                }
            }
            Spacer(Modifier.height(16.dp))

            if (messages.isEmpty()) {
                Column(modifier = Modifier.fillMaxSize().weight(1f), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                    Text("", fontSize = 48.sp)
                    Spacer(Modifier.height(8.dp))
                    Text("Привет! Я готов помочь с твоей целью.", color = Color.White.copy(alpha = 0.8f))
                }
            } else {
                LazyColumn(state = listState, verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
                    items(messages) { msg ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = if (msg.role == "user") Arrangement.End else Arrangement.Start) {
                            Bubble(msg.content, msg.role == "user", isDarkTheme)
                        }
                    }
                    if (isLoading) {
                        item {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
                                Bubble("Печатает...", false, isDarkTheme, true)
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.1f)), shape = RoundedCornerShape(24.dp)) {
                Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    TextField(
                        value = inputText, onValueChange = { inputText = it }, modifier = Modifier.weight(1f),
                        placeholder = { Text("Введите сообщение...", color = Color.White.copy(alpha = 0.5f)) },
                        colors = TextFieldDefaults.colors(focusedContainerColor = Color.Transparent, unfocusedContainerColor = Color.Transparent, cursorColor = Color.White, focusedIndicatorColor = Color.Transparent, unfocusedIndicatorColor = Color.Transparent),
                        textStyle = TextStyle(color = Color.White, fontSize = 16.sp),
                        keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Send),
                        keyboardActions = KeyboardActions(onSend = { handleSend() }), maxLines = 4
                    )
                    IconButton(onClick = { handleSend() }, enabled = inputText.isNotBlank() && !isLoading) {
                        Icon(Icons.Default.Send, "Отправить", tint = if (inputText.isNotBlank()) Color(0xFF667eea) else Color.White.copy(alpha = 0.3f))
                    }
                }
            }
        }
    }
}

@Composable
fun Bubble(message: String, isUser: Boolean, isDarkTheme: Boolean, isLoading: Boolean = false) {
    Box(modifier = Modifier.widthIn(max = 260.dp).background(color = if (isUser) Color(0xFF667eea) else Color.White.copy(alpha = if (isDarkTheme) 0.15f else 0.9f), shape = RoundedCornerShape(16.dp)).padding(12.dp)) {
        Text(text = message, color = if (isUser) Color.White else if (isDarkTheme) Color.White else Color(0xFF1C1B1F), fontSize = 14.sp)
    }
}