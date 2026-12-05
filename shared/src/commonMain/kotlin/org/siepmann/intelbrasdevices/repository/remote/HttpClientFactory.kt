package org.siepmann.intelbrasdevices.repository.remote

import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.plugins.logging.SIMPLE
import io.ktor.client.request.header
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import org.siepmann.intelbrasdevices.di.ApiConfig

internal val ApiJson = Json { ignoreUnknownKeys = true }

/**
 * Sem [engine], o Ktor usa o do classpath de cada plataforma (Android/Darwin).
 * Os logs só são ativados com `config.logRequests` e nunca expõem o `Authorization`.
 */
fun createHttpClient(
    config: ApiConfig,
    engine: HttpClientEngine? = null,
): HttpClient {
    val setup: HttpClientConfig<*>.() -> Unit = {
        expectSuccess = true
        install(ContentNegotiation) { json(ApiJson) }
        install(HttpTimeout) {
            connectTimeoutMillis = 10_000
            requestTimeoutMillis = 20_000
        }
        if (config.logRequests) {
            install(Logging) {
                logger = Logger.SIMPLE
                level = LogLevel.HEADERS
                sanitizeHeader { it == HttpHeaders.Authorization }
            }
        }
        defaultRequest {
            url(config.baseUrl)
            contentType(ContentType.Application.Json)
            header(HttpHeaders.Authorization, "Bearer ${config.token}")
        }
    }
    return if (engine != null) HttpClient(engine, setup) else HttpClient(setup)
}
