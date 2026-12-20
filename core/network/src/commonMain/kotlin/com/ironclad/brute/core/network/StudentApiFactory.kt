package com.ironclad.brute.core.network

import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

class StudentApiFactory {

    fun create(
        baseUrl: String = Config.STUDENT_SERVICE_BASE_URL,
        engine: HttpClientEngine? = null
    ): StudentApi {
        val configure: HttpClientConfig<*>.() -> Unit = {
            expectSuccess = true

            defaultRequest {
                url(baseUrl)
            }

            install(ContentNegotiation) {
                json(Json {
                    ignoreUnknownKeys = true
                    coerceInputValues = true
                })
            }
        }

        val client = if (engine != null) HttpClient(engine, configure) else HttpClient(configure)
        return KtorStudentApi(client)
    }
}