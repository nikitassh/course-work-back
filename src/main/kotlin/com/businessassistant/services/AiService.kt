package com.businessassistant.services

import io.github.cdimascio.dotenv.Dotenv
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.engine.cio.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.plugins.logging.*
import io.ktor.client.request.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.time.LocalDate

@Serializable
data class ParsedTaskResponse(
    val title: String,
    val deadline: String? = null,
    val priority: String = "MEDIUM",
    val description: String? = null
)

@Serializable
data class SummarizeResponse(val summary: String)

@Serializable
data class GenerateLetterResponse(val letter: String)

@Serializable
private data class OpenRouterMessage(
    val role: String,
    val content: String
)

@Serializable
private data class OpenRouterRequest(
    val model: String,
    val messages: List<OpenRouterMessage>
)

@Serializable
private data class OpenRouterChoice(
    val message: OpenRouterMessage
)

@Serializable
private data class OpenRouterResponse(
    val choices: List<OpenRouterChoice>
)

class AiService(private val dotenv: Dotenv) {

    private val apiKey = dotenv["OPENROUTER_API_KEY"]
    private val model = dotenv["OPENROUTER_MODEL"]
    private val apiUrl = "https://openrouter.ai/api/v1/chat/completions"

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    private val httpClient = HttpClient(CIO) {
        install(ContentNegotiation) {
            json(json)
        }
        install(Logging) {
            level = LogLevel.INFO
        }
    }

    private suspend fun callOpenRouter(systemPrompt: String, userMessage: String): String {
        try {
            val response = httpClient.post(apiUrl) {
                headers {
                    append(HttpHeaders.Authorization, "Bearer $apiKey")
                    append("HTTP-Referer", "http://localhost")
                    append("X-Title", "BusinessAssistant")
                    contentType(ContentType.Application.Json)
                }
                setBody(
                    OpenRouterRequest(
                        model = model,
                        messages = listOf(
                            OpenRouterMessage("system", systemPrompt),
                            OpenRouterMessage("user", userMessage)
                        )
                    )
                )
            }
            val openRouterResponse = response.body<OpenRouterResponse>()
            return openRouterResponse.choices.firstOrNull()?.message?.content
                ?: throw AiServiceException("Empty response from AI service")
        } catch (e: AiServiceException) {
            throw e
        } catch (e: Exception) {
            throw AiServiceException("Failed to call AI service: ${e.message}")
        }
    }

    suspend fun parseTask(text: String): ParsedTaskResponse {
        val currentDate = LocalDate.now().toString()
        val systemPrompt = """Ты — ассистент для бизнеса. Пользователь вводит задачу в свободной форме.
Извлеки из текста: title (название задачи), deadline (ISO 8601, null если не указана),
priority (LOW/MEDIUM/HIGH, по умолчанию MEDIUM), description (дополнительные детали, null если нет).
Сегодняшняя дата: $currentDate.
Отвечай ТОЛЬКО JSON без markdown, без пояснений.
Формат: {"title":"...","deadline":"...","priority":"...","description":"..."}"""

        val responseText = callOpenRouter(systemPrompt, text)
        return try {
            json.decodeFromString<ParsedTaskResponse>(responseText.trim())
        } catch (e: Exception) {
            throw AiServiceException("Failed to parse AI response: ${e.message}")
        }
    }

    suspend fun summarize(text: String): SummarizeResponse {
        val systemPrompt = "Ты — бизнес-ассистент. Сожми текст в 2-4 предложения, выдели ключевые факты, договорённости и следующие шаги. Отвечай на том же языке, что и текст."
        val summary = callOpenRouter(systemPrompt, text)
        return SummarizeResponse(summary = summary.trim())
    }

    suspend fun generateLetter(clientName: String, context: String, tone: String): GenerateLetterResponse {
        val systemPrompt = """Ты — помощник по деловой переписке. Напиши деловое письмо на русском языке.
Тон: $tone (formal=официальный, friendly=дружелюбный).
Клиент: $clientName.
Контекст: $context.
Верни только текст письма, без темы и пояснений."""

        val letter = callOpenRouter(systemPrompt, "Напиши письмо для $clientName.")
        return GenerateLetterResponse(letter = letter.trim())
    }
}
