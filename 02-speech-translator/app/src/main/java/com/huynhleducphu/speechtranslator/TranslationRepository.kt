package com.huynhleducphu.speechtranslator

import com.squareup.moshi.Json
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

data class LibreTranslateRequest(
    val q: String,
    val source: String,
    val target: String,
    val format: String = "text",
)

data class LibreTranslateResponse(
    @Json(name = "translatedText") val translatedText: String?,
)

data class MyMemoryPayload(
    @Json(name = "translatedText") val translatedText: String?,
)

data class MyMemoryResponse(
    @Json(name = "responseData") val responseData: MyMemoryPayload?,
)

data class TranslationResult(
    val translatedText: String,
    val provider: String,
)

private interface LibreTranslateApi {
    @POST("translate")
    suspend fun translate(
        @Body request: LibreTranslateRequest,
    ): LibreTranslateResponse
}

private interface MyMemoryApi {
    @GET("get")
    suspend fun translate(
        @Query("q") text: String,
        @Query("langpair") langPair: String,
    ): MyMemoryResponse
}

class TranslationRepository private constructor(
    private val libreTranslateApi: LibreTranslateApi,
    private val myMemoryApi: MyMemoryApi,
) {
    suspend fun translate(
        text: String,
        source: String,
        target: String,
    ): TranslationResult {
        if (source == target) {
            return TranslationResult(
                translatedText = text,
                provider = "Direct copy",
            )
        }

        runCatching {
            libreTranslateApi.translate(
                LibreTranslateRequest(
                    q = text,
                    source = source,
                    target = target,
                ),
            ).translatedText?.trim().orEmpty()
        }.getOrNull()?.takeIf { it.isNotBlank() }?.let { translated ->
            return TranslationResult(
                translatedText = translated,
                provider = "LibreTranslate",
            )
        }

        val fallback = myMemoryApi.translate(
            text = text,
            langPair = "$source|$target",
        ).responseData?.translatedText?.trim().orEmpty()

        if (fallback.isBlank()) {
            throw IllegalStateException("No translated text was returned by the fallback service.")
        }

        return TranslationResult(
            translatedText = fallback,
            provider = "MyMemory",
        )
    }

    companion object {
        fun create(): TranslationRepository {
            val moshi = Moshi.Builder()
                .addLast(KotlinJsonAdapterFactory())
                .build()

            val converterFactory = MoshiConverterFactory.create(moshi)

            val libreRetrofit = Retrofit.Builder()
                .baseUrl("https://translate.argosopentech.com/")
                .addConverterFactory(converterFactory)
                .build()

            val fallbackRetrofit = Retrofit.Builder()
                .baseUrl("https://api.mymemory.translated.net/")
                .addConverterFactory(converterFactory)
                .build()

            return TranslationRepository(
                libreTranslateApi = libreRetrofit.create(LibreTranslateApi::class.java),
                myMemoryApi = fallbackRetrofit.create(MyMemoryApi::class.java),
            )
        }
    }
}
