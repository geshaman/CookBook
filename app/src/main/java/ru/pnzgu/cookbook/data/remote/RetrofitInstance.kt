package ru.pnzgu.cookbook.data.remote

import kotlinx.serialization.json.Json
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import okhttp3.MediaType.Companion.toMediaType

object RetrofitInstance {

    private const val BASE_URL =
        "https://cookbook-production-bf89e214.up.railway.app/"

    private val json = Json {
        ignoreUnknownKeys = true
    }

    val api: RecipeApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(
                json.asConverterFactory(
                    "application/json".toMediaType()
                )
            )
            .build()
            .create(RecipeApi::class.java)
    }
}