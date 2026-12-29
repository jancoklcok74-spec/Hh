package com.ryb.keyboard.translation

import com.ryb.keyboard.ai.AiProviderConfig
import com.ryb.keyboard.ai.OpenAiCompatibleClient

class TranslationController(private val client: OpenAiCompatibleClient) {
    suspend fun translate(config: AiProviderConfig, sourceLang: String, targetLang: String, text: String): Result<String> {
        val sys = "Translate from $sourceLang to $targetLang. Return only the translated text."
        return client.chatCompletion(config, listOf("system" to sys, "user" to text))
    }
}
