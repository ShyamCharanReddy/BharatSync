package com.example.myapplication.domain.service

import com.example.myapplication.BuildConfig
import com.example.myapplication.data.remote.GroqApi
import com.example.myapplication.data.remote.GroqMessage
import com.example.myapplication.data.remote.GroqRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * Service to interact with Groq AI for generating customized travel itineraries.
 */
class AiTravelService @Inject constructor(
    private val groqApi: GroqApi
) {
    suspend fun generateItinerary(
        location: String,
        interests: List<String>,
        days: Int
    ): String = withContext(Dispatchers.IO) {
        if (location.isBlank()) return@withContext "Please enter a location to generate a travel plan."

        val prompt = """
            You are an expert local Indian travel guide for the BharatSync app.
            Create a detailed $days-day travel itinerary for $location, India.
            Focus on the Atmanirbhar Bharat theme.
            Include:
            - Morning, Afternoon, Evening activities for each day
            - Local hidden gems and off-beat spots
            - GI-tagged products and Swadeshi artisans to visit
            - Recommended local food and where to find it
            - Local festivals or seasonal events if any
            User interests: ${interests.joinToString()}
            Format with Day headers, emojis and bullet points for easy reading.
        """.trimIndent()

        return@withContext try {
            val request = GroqRequest(
                model = "llama-3.3-70b-versatile",
                messages = listOf(GroqMessage(role = "user", content = prompt))
            )
            val authHeader = "Bearer ${BuildConfig.GROQ_API_KEY}"
            val response = groqApi.getChatCompletion(authHeader, request)
            response.choices.firstOrNull()?.message?.content?.takeIf { it.isNotBlank() }
                ?: "The AI returned an empty response. Please try again."
        } catch (e: Exception) {
            android.util.Log.e("AiTravelService", "Groq error: ${e.javaClass.simpleName}: ${e.message}", e)
            val msg = e.message ?: e.javaClass.simpleName
            when {
                "401" in msg -> "Invalid API Key. Please check your Groq API key."
                "429" in msg -> "Rate limit exceeded. Please wait a moment and try again."
                "503" in msg -> "Groq service is temporarily unavailable. Please try again later."
                "UnknownHostException" in e.javaClass.name -> "No internet connection. Please check your network."
                else -> "Error: ${e.javaClass.simpleName}: $msg"
            }
        }
    }
}
