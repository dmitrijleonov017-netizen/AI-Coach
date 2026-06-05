package com.example.aicoach

import kotlinx.coroutines.suspendCancellableCoroutine
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.IOException
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

class YandexGPTClient(private val apiKey: String, private val folderId: String) {
    private val client = OkHttpClient()

    suspend fun askQuestion(question: String): String = suspendCancellableCoroutine { continuation ->
        val jsonBody = """
            {
                "modelUri": "gpt://$folderId/yandexgpt/latest",
                "completionOptions": {
                    "stream": false,
                    "temperature": 0.3,
                    "maxTokens": 500
                },
                "messages": [
                    {
                        "role": "system",
                        "text": "Ты профессиональный тренер по саморазвитию. Отвечай кратко, мотивирующе и по делу. Давай конкретные шаги."
                    },
                    {
                        "role": "user",
                        "text": "$question"
                    }
                ]
            }
        """.trimIndent()

        val request = Request.Builder()
            .url("https://llm.api.cloud.yandex.net/foundationModels/v1/completion")
            .post(jsonBody.toRequestBody("application/json".toMediaType()))
            .addHeader("Authorization", "Api-Key $apiKey")
            .addHeader("Content-Type", "application/json")
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                continuation.resumeWithException(e)
            }

            override fun onResponse(call: Call, response: Response) {
                response.use {
                    val body = it.body?.string() ?: throw IOException("Пустой ответ")
                    if (!it.isSuccessful) {
                        continuation.resumeWithException(IOException("YandexGPT Error ${it.code}: $body"))
                        return
                    }
                    try {
                        val json = JSONObject(body)
                        val content = json.getJSONArray("alternatives")
                            .getJSONObject(0)
                            .getJSONObject("message")
                            .getString("text")
                        continuation.resume(content.trim())
                    } catch (e: Exception) {
                        continuation.resumeWithException(e)
                    }
                }
            }
        })
    }
}