package com.ryb.keyboard.ai

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class AiProviderConfig(
    val endpoint: String,
    val apiKey: String,
    val model: String,
    val temperature: Double = 0.4,
    val maxTokens: Int = 1024,
    val timeoutSec: Long = 30
)

class OpenAiCompatibleClient {
    suspend fun chatCompletion(config: AiProviderConfig, messages: List<Pair<String, String>>): Result<String> =
        withContext(Dispatchers.IO) {
            try {
                val client = OkHttpClient.Builder()
                    .connectTimeout(config.timeoutSec, TimeUnit.SECONDS)
                    .readTimeout(config.timeoutSec, TimeUnit.SECONDS)
                    .build()
                val msgArray = JSONArray()
                messages.forEach { (role, content) ->
                    msgArray.put(JSONObject().put("role", role).put("content", content))
                }
                val bodyJson = JSONObject()
                    .put("model", config.model)
                    .put("messages", msgArray)
                    .put("temperature", config.temperature)
                    .put("max_tokens", config.maxTokens)
                    .put("stream", false)

                val req = Request.Builder()
                    .url(config.endpoint)
                    .addHeader("Content-Type", "application/json")
                    .apply { if (config.apiKey.isNotBlank()) addHeader("Authorization", "Bearer ${config.apiKey}") }
                    .post(bodyJson.toString().toRequestBody("application/json".toMediaType()))
                    .build()

                client.newCall(req).execute().use { resp ->
                    val raw = resp.body?.string().orEmpty()
                    if (!resp.isSuccessful) return@withContext Result.failure(IllegalStateException("HTTP ${resp.code}"))
                    val content = JSONObject(raw).getJSONArray("choices").getJSONObject(0).getJSONObject("message").getString("content")
                    Result.success(content)
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
}
