package com.huynhleducphu.vnsentiment

import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST
import kotlin.math.roundToInt

data class InferenceRequest(
    val inputs: String,
)

data class HuggingFaceLabelScore(
    val label: String,
    val score: Double,
)

data class SentimentResult(
    val label: String,
    val confidencePercent: Int,
    val reason: String,
    val provider: String,
)

private interface HuggingFaceInferenceApi {
    @POST("models/wonrax/phobert-base-vietnamese-sentiment")
    suspend fun analyze(
        @Header("Authorization") authorization: String,
        @Body request: InferenceRequest,
    ): List<List<HuggingFaceLabelScore>>
}

class SentimentRepository private constructor(
    private val huggingFaceApi: HuggingFaceInferenceApi,
) {
    suspend fun analyze(
        sentence: String,
        token: String,
    ): SentimentResult {
        if (token.isNotBlank()) {
            runCatching {
                huggingFaceApi.analyze(
                    authorization = "Bearer $token",
                    request = InferenceRequest(sentence),
                )
            }.getOrNull()
                ?.firstOrNull()
                ?.maxByOrNull { it.score }
                ?.let { best ->
                    return SentimentResult(
                        label = normalizeLabel(best.label),
                        confidencePercent = (best.score * 100).roundToInt(),
                        reason = "Returned by PhoBERT through the Hugging Face inference API.",
                        provider = "PhoBERT API",
                    )
                }
        }

        return localHeuristic(sentence)
    }

    private fun normalizeLabel(rawLabel: String): String {
        val label = rawLabel.lowercase()
        return when {
            "pos" in label || "positive" in label -> "Positive"
            "neg" in label || "negative" in label -> "Negative"
            else -> "Neutral"
        }
    }

    private fun localHeuristic(sentence: String): SentimentResult {
        val normalized = sentence.lowercase()
        val positiveWords = listOf("thích", "vui", "tốt", "hay", "đẹp", "yêu", "ổn", "tuyệt", "happy")
        val negativeWords = listOf("ghét", "tệ", "xấu", "buồn", "dở", "khó chịu", "chán", "bad")
        val positiveHits = positiveWords.count { it in normalized }
        val negativeHits = negativeWords.count { it in normalized }

        return when {
            positiveHits > negativeHits -> SentimentResult(
                label = "Positive",
                confidencePercent = 76,
                reason = "Local fallback detected more positive Vietnamese cues than negative ones.",
                provider = "Local heuristic fallback",
            )

            negativeHits > positiveHits -> SentimentResult(
                label = "Negative",
                confidencePercent = 74,
                reason = "Local fallback detected more negative Vietnamese cues than positive ones.",
                provider = "Local heuristic fallback",
            )

            else -> SentimentResult(
                label = "Neutral",
                confidencePercent = 61,
                reason = "Local fallback could not detect a strong positive or negative signal.",
                provider = "Local heuristic fallback",
            )
        }
    }

    companion object {
        fun create(): SentimentRepository {
            val moshi = Moshi.Builder()
                .addLast(KotlinJsonAdapterFactory())
                .build()

            val retrofit = Retrofit.Builder()
                .baseUrl("https://api-inference.huggingface.co/")
                .addConverterFactory(MoshiConverterFactory.create(moshi))
                .build()

            return SentimentRepository(
                huggingFaceApi = retrofit.create(HuggingFaceInferenceApi::class.java),
            )
        }
    }
}
