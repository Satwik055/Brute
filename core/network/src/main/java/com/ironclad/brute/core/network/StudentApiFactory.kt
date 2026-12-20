package com.ironclad.brute.core.network

import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

class StudentApiFactory {

    fun create(baseUrl: String = Config.STUDENT_SERVICE_BASE_URL): StudentApi {
        val json = Json {
            ignoreUnknownKeys = true
            coerceInputValues = true
        }

        val api = Retrofit.Builder()
            .baseUrl(baseUrl)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(StudentApi::class.java)

        return api
    }
}
