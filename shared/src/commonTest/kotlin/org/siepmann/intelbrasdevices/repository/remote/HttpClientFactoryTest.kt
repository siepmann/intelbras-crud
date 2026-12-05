package org.siepmann.intelbrasdevices.repository.remote

import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.request.get
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import org.siepmann.intelbrasdevices.di.ApiConfig
import kotlin.test.Test
import kotlin.test.assertEquals

class HttpClientFactoryTest {
    private val config = ApiConfig(baseUrl = "http://localhost", token = "abc123")

    @Test
    fun request_sendsBearerToken() =
        runTest {
            var authorization: String? = null
            val engine =
                MockEngine { request ->
                    authorization = request.headers[HttpHeaders.Authorization]
                    respond("{}", HttpStatusCode.OK, headersOf(HttpHeaders.ContentType, "application/json"))
                }

            createHttpClient(config, engine).get("alarm-centrals")

            assertEquals("Bearer abc123", authorization)
        }

    @Test
    fun request_resolvesPathsAgainstBaseUrl() =
        runTest {
            var requested: String? = null
            val engine =
                MockEngine { request ->
                    requested = request.url.toString()
                    respond("{}", HttpStatusCode.OK, headersOf(HttpHeaders.ContentType, "application/json"))
                }

            createHttpClient(config, engine).get("video-devices")

            assertEquals("http://localhost/video-devices", requested)
        }

    @Test
    fun decoding_ignoresUnknownFields() {
        val json = """{"id":"1","name":"Sala","macAddress":"AA:BB","password":"x","extra":42}"""

        val dto = ApiJson.decodeFromString<AlarmCentralDto>(json)

        assertEquals(AlarmCentralDto("1", "Sala", "AA:BB", "x"), dto)
    }
}
