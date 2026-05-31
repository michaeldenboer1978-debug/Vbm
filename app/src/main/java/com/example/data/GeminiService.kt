package com.example.data

import android.util.Log
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

// --- Data Classes for Gemini REST API ---

@JsonClass(generateAdapter = true)
data class GenerateContentRequest(
    val contents: List<Content>,
    val systemInstruction: Content? = null
)

@JsonClass(generateAdapter = true)
data class Content(
    val parts: List<Part>
)

@JsonClass(generateAdapter = true)
data class Part(
    val text: String
)

@JsonClass(generateAdapter = true)
data class GenerateContentResponse(
    val candidates: List<Candidate>? = null
)

@JsonClass(generateAdapter = true)
data class Candidate(
    val content: Content? = null
)

// --- Retrofit API Service ---

interface GeminiApiService {
    @POST("v1beta/models/gemini-2.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GenerateContentRequest
    ): GenerateContentResponse
}

/**
 * StoryboardPanel represents a single frame details in the video timeline.
 */
data class StoryboardPanel(
    val timeLabel: String,
    val description: String,
    val colorAccent: String
)

/**
 * Result structure of the Gemini AI processing.
 */
data class AIModelResult(
    val enhancedPrompt: String,
    val storyboards: List<StoryboardPanel>,
    val backgroundMusicSuggestion: String,
    val isRealAI: Boolean
)

/**
 * Service to interact with Google's Gemini v1beta REST API for creative assistance.
 */
object GeminiService {
    private const val TAG = "GeminiService"
    private const val BASE_URL = "https://generativelanguage.googleapis.com/"

    // Configure resilient client with 30s timeout as requested by global conventions
    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    private val moshi = Moshi.Builder()
        .build()

    private val api: GeminiApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(GeminiApiService::class.java)
    }

    /**
     * Enhance prompt and generate storyboard transitions using Gemini, falling back gracefully if necessary.
     */
    suspend fun processCreativeFlow(userPrompt: String, chosenStyle: String): AIModelResult = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        val hasValidKey = apiKey.isNotEmpty() && apiKey != "MY_GEMINI_API_KEY"

        if (hasValidKey) {
            try {
                val systemPrompt = """
                    You are a professional video director and AI video generator. 
                    Given an input text or scene description, you must output a structured outline for a 6-second video.
                    Format your response EXACTLY as a raw JSON block like this (do not write any markdown tags like ```json):
                    {
                      "enhancedPrompt": "detailed visually-rich prompt incorporating lighting, camera motion, and artistic details",
                      "music": "ambient synthwave / cinematic orchestral / lofi beat / etc",
                      "panel1": "what happens at 0-1.5 seconds",
                      "panel2": "what happens at 1.5-3 seconds",
                      "panel3": "what happens at 3-4.5 seconds",
                      "panel4": "what happens at 4.5-6 seconds"
                    }
                """.trimIndent()

                val userText = "Style: $chosenStyle. Prompt: $userPrompt"

                val request = GenerateContentRequest(
                    contents = listOf(Content(parts = listOf(Part(text = userText)))),
                    systemInstruction = Content(parts = listOf(Part(text = systemPrompt)))
                )

                val response = api.generateContent(apiKey, request)
                val rawText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text

                if (!rawText.isNullOrBlank()) {
                    // Normalize markdown if Gemini outputted ```json ... ```
                    val cleaned = rawText.trim()
                        .removePrefix("```json")
                        .removePrefix("```")
                        .removeSuffix("```")
                        .trim()

                    val result = parseJsonResponse(cleaned)
                    if (result != null) {
                        return@withContext result
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Gemini API call failed, using intelligent on-device offline fallback", e)
            }
        }

        // Beautiful on-device fallback logic when Gemini is empty or offline
        return@withContext generateLocalFallback(userPrompt, chosenStyle)
    }

    private fun parseJsonResponse(rawJson: String): AIModelResult? {
        return try {
            // Standard light-weight deserialization or manual parsing to guarantee zero runtime crashes
            val enhancedPrompt = extractValue(rawJson, "enhancedPrompt") ?: "Een prachtig gerenderde video in de stijl van deze scѐne."
            val music = extractValue(rawJson, "music") ?: "Dromerige Soundscapes"
            val p1 = extractValue(rawJson, "panel1") ?: "Beginscène met zachte beweging."
            val p2 = extractValue(rawJson, "panel2") ?: "Verandering in compositie of focus."
            val p3 = extractValue(rawJson, "panel3") ?: "Grootste visuele onthulling."
            val p4 = extractValue(rawJson, "panel4") ?: "Eindscène met zachte fade-out."

            AIModelResult(
                enhancedPrompt = enhancedPrompt,
                storyboards = listOf(
                    StoryboardPanel("0.0s - Entry", p1, "#2E61ED"),
                    StoryboardPanel("1.5s - Flow", p2, "#9E00FF"),
                    StoryboardPanel("3.0s - Peak", p3, "#00F0FF"),
                    StoryboardPanel("4.5s - Fade", p4, "#FF3366")
                ),
                backgroundMusicSuggestion = music,
                isRealAI = true
            )
        } catch (e: Exception) {
            Log.e(TAG, "Failed parsing JSON output from Gemini, using fallback mapper", e)
            null
        }
    }

    private fun extractValue(json: String, key: String): String? {
        val pattern = "\"$key\"\\s*:\\s*\"([^\"]*)\"".toRegex()
        return pattern.find(json)?.groupValues?.getOrNull(1)
    }

    /**
     * Smart local generator that understands Dutch style vocabulary to simulate realistic AI storyboards.
     */
    private fun generateLocalFallback(userPrompt: String, chosenStyle: String): AIModelResult {
        val promptClean = userPrompt.ifBlank { "Ruimteschip zweeft langs planeten" }
        val enhanced = when (chosenStyle.lowercase()) {
            "cyberpunk" -> "Een neon-belichte, hyper-gedetailleerde cyberpunk compositie van '$promptClean'. Vol met holografische mist, weerspiegelende regenplassen en zacht glanzende paarse en cyaan kleurtonen."
            "anime" -> "Schitterende handgetekende Japanse anime stijl van '$promptClean' met levendige achtergrondverlichting, zachte pastelwolken en dromerige lens-flares."
            "3d render" -> "Een ultra-realistische 3D render van '$promptClean', gemodelleerd in Octane Render met perfecte cinematic belichting, volumetrische schaduwen en diepte-onscherpte."
            "vhs retro" -> "Nostalgische 1980s VHS tape-opname van '$promptClean'. Analoge trackingfouten, retro scanlijnen, chromatische aberratie en een vintage sfeer."
            else -> "Professioneel gemonteerde filmische opname van '$promptClean'. Perfecte camera-regie, 60fps vloeiendheid en intense dynamische sfeer."
        }

        val music = when (chosenStyle.lowercase()) {
            "cyberpunk" -> "Synthwave Retro Beats"
            "anime" -> "Lofi Piano Melodieën"
            "3d render" -> "Epic Orchestral / Hybrid Theme"
            "vhs retro" -> "Vintage Synth Pads"
            else -> "Ambient Cinematic Drone"
        }

        val p1 = "Camera opent met een sfeervolle en rustige shot van '$promptClean', gedomineerd door $chosenStyle accenten."
        val y2 = "Een vloeiende pan-beweging onthult diepte en brengt extra dynamiek in de compositie."
        val y3 = "De belichting intensiveert en creëert een prachtig hoogtepunt van de details."
        val y4 = "Langzame zoom-out die alle elementen samenbrengt en rustig vervaagt naar zwart."

        return AIModelResult(
            enhancedPrompt = enhanced,
            storyboards = listOf(
                StoryboardPanel("0.0s - Start", p1, "#2E61ED"),
                StoryboardPanel("1.5s - Beweging", y2, "#9E00FF"),
                StoryboardPanel("3.0s - Hoogtepunt", y3, "#00F0FF"),
                StoryboardPanel("4.5s - Uitloop", y4, "#FF3366")
            ),
            backgroundMusicSuggestion = music,
            isRealAI = false
        )
    }
}
