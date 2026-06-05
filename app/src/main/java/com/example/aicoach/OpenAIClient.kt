package com.example.aicoach

import kotlinx.coroutines.suspendCancellableCoroutine
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.IOException
import java.util.UUID
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

class GigaChatClient(private val authKey: String) {
    private val client = OkHttpClient()

    private val OAUTH_URL = "https://ngw.devices.sberbank.ru:9443/api/v2/oauth"
    private val CHAT_URL = "https://gigachat.devices.sberbank.ru/api/v1/chat/completions"

    suspend fun askQuestion(question: String): String = suspendCancellableCoroutine { continuation ->
        try {
            // Получаем токен доступа
            val authBody = "scope=GIGACHAT_API_PERS".toRequestBody("application/x-www-form-urlencoded".toMediaType())

            val authRequest = Request.Builder()
                .url(OAUTH_URL)
                .post(authBody)
                .addHeader("Authorization", "Basic $authKey")
                .addHeader("Content-Type", "application/x-www-form-urlencoded")
                .build()

            client.newCall(authRequest).enqueue(object : okhttp3.Callback {
                override fun onFailure(call: okhttp3.Call, e: IOException) {
                    if (!continuation.isCompleted) {
                        continuation.resumeWithException(e)
                    }
                }

                override fun onResponse(call: okhttp3.Call, response: okhttp3.Response) {
                    val authResponse = response.body?.string()
                    val token = JSONObject(authResponse).getString("access_token")

                    // Отправляем запрос к чату
                    val chatBody = JSONObject()
                        .put("model", "GigaChat")
                        .put("messages", listOf(
                            mapOf("role" to "user", "content" to question)
                        ))
                        .toString()

                    val chatRequest = Request.Builder()
                        .url(CHAT_URL)
                        .post(chatBody.toRequestBody("application/json".toMediaType()))
                        .addHeader("Authorization", "Bearer $token")
                        .addHeader("Content-Type", "application/json")
                        .build()

                    client.newCall(chatRequest).enqueue(object : okhttp3.Callback {
                        override fun onFailure(call: okhttp3.Call, e: IOException) {
                            if (!continuation.isCompleted) {
                                continuation.resumeWithException(e)
                            }
                        }

                        override fun onResponse(call: okhttp3.Call, response: okhttp3.Response) {
                            val chatResponse = response.body?.string()
                            val result = JSONObject(chatResponse)
                                .getJSONArray("choices")
                                .getJSONObject(0)
                                .getJSONObject("message")
                                .getString("content")

                            if (!continuation.isCompleted) {
                                continuation.resume(result)
                            }
                        }
                    })
                }
            })
        } catch (e: Exception) {
            if (!continuation.isCompleted) {
                continuation.resumeWithException(e)
            }
        }
    }
}