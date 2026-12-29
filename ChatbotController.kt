package com.ryb.keyboard.chatbot

import com.ryb.keyboard.ai.AiProviderConfig
import com.ryb.keyboard.ai.OpenAiCompatibleClient

class ChatbotController(private val client: OpenAiCompatibleClient) {
    suspend fun send(config: AiProviderConfig, history: List<Pair<String, String>>): Result<String> {
        return client.chatCompletion(config, history)
    }
}
