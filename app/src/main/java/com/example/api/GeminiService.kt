package com.example.api

import android.graphics.Bitmap
import android.util.Base64
import com.example.BuildConfig
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import java.io.ByteArrayOutputStream
import java.util.concurrent.TimeUnit

interface GeminiApiService {
    @POST("v1beta/models/gemini-3.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GenerateContentRequest
    ): GenerateContentResponse
}

object GeminiRetrofitClient {
    private const val BASE_URL = "https://generativelanguage.googleapis.com/"

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .addInterceptor(loggingInterceptor)
        .build()

    val apiService: GeminiApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(GeminiApiService::class.java)
    }

    val moshiParser: Moshi = moshi
}

class GeminiRepository {
    private val apiService = GeminiRetrofitClient.apiService

    suspend fun analyzeProductImage(
        productBitmap: Bitmap,
        userPrompt: String? = null,
        theme: String? = null,
        productNameOrHeadline: String? = null
    ): MarketingAnalysis {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            throw IllegalStateException("Gemini API Key is not configured. Please set it in the AI Studio Secrets panel.")
        }

        // Compress and encode Bitmap to Base64
        val base64Image = productBitmap.toBase64()

        // Define target JSON structure for Structured Outputs
        val schema = Schema(
            type = "OBJECT",
            properties = mapOf(
                "productType" to Schema(
                    type = "STRING",
                    description = "Short descriptive name or classification of the product (e.g., 'Wireless Noise-Canceling Headphones', 'Organic Lavender Soap')."
                ),
                "hooks" to Schema(
                    type = "ARRAY",
                    items = Schema(type = "STRING"),
                    description = "Exactly three punchy marketing headlines or hook lines. Ensure they are short, bold, and perfect for printing on a visual poster advertisement."
                ),
                "callToAction" to Schema(
                    type = "STRING",
                    description = "A short, active CTA phrase for a button, such as 'SHOP NOW', 'ORDER TODAY', or 'GET 50% OFF'."
                )
            ),
            required = listOf("productType", "hooks", "callToAction")
        )

        val systemInstruction = Content(
            parts = listOf(
                Part(
                    text = "You are an award-winning creative director and copywriter. Your goal is to analyze the product in the provided image and generate highly persuasive, modern, elegant advertisement copywriting. Output must strictly be JSON matching the requested schema."
                )
            )
        )

        val promptText = buildString {
            append("Analyze this product image and generate three creative marketing hooks and a call to action text.")
            if (!productNameOrHeadline.isNullOrBlank()) {
                append("\n\nCRITICAL PRODUCT DETAILS: The product name or custom headline is '$productNameOrHeadline'. You MUST incorporate this product name or custom headline into the generated copywriting (e.g., as the productType or prominently in one of the hooks/headlines).")
            }
            if (!theme.isNullOrBlank()) {
                append("\n\nCRITICAL ADVERTISEMENT THEME STYLE TO APPLY: Use the '$theme' theme style. This means: ")
                when (theme.lowercase()) {
                    "minimalist" -> append("Use clean, direct, minimal language, very short sentences, and elegant high-end phrasing. Focus on negative space in copywriting.")
                    "bold" -> append("Use powerful action verbs, extremely punchy words, high energy, and very attention-grabbing language that stands out.")
                    "seasonal" -> append("Infuse festive/seasonal elements, seasonal celebration moods, or holiday warmth/vibe into the copywriting (e.g., summer refresh, winter cozy, autumn harvest, spring renewal).")
                    "elegant" -> append("Craft a sophisticated, premium, and luxurious message. Use graceful, exclusive, high-fashion vocabulary emphasizing premium quality and timeless appeal.")
                    "retro" -> append("Create a nostalgic, classic vintage retro copywriting, timeless storytelling, and warm classic aesthetic phrasing.")
                    else -> append("Style the copywriting to match the feeling of '$theme'.")
                }
            }
            if (!userPrompt.isNullOrBlank()) {
                append("\n\nCRITICAL USER GUIDELINES to follow: $userPrompt")
            }
        }

        val request = GenerateContentRequest(
            contents = listOf(
                Content(
                    parts = listOf(
                        Part(text = promptText),
                        Part(inlineData = InlineData(mimeType = "image/jpeg", data = base64Image))
                    )
                )
            ),
            systemInstruction = systemInstruction,
            generationConfig = GenerationConfig(
                responseMimeType = "application/json",
                responseSchema = schema,
                temperature = 0.7f
            )
        )

        val response = apiService.generateContent(apiKey, request)
        val responseText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
            ?: throw IllegalStateException("Empty response from Gemini API.")

        // Parse structured output using Moshi
        val adapter = GeminiRetrofitClient.moshiParser.adapter(MarketingAnalysis::class.java)
        return adapter.fromJson(responseText)
            ?: throw IllegalStateException("Failed to parse marketing response from Gemini output.")
    }

    private fun Bitmap.toBase64(): String {
        val outputStream = ByteArrayOutputStream()
        // Resize if too large to save bandwidth and keep latency extremely low
        val maxDimension = 800
        val scaledBitmap = if (width > maxDimension || height > maxDimension) {
            val ratio = width.toFloat() / height.toFloat()
            val newWidth = if (ratio > 1f) maxDimension else (maxDimension * ratio).toInt()
            val newHeight = if (ratio > 1f) (maxDimension / ratio).toInt() else maxDimension
            Bitmap.createScaledBitmap(this, newWidth, newHeight, true)
        } else {
            this
        }
        scaledBitmap.compress(Bitmap.CompressFormat.JPEG, 80, outputStream)
        return Base64.encodeToString(outputStream.toByteArray(), Base64.NO_WRAP)
    }
}
