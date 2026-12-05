package org.siepmann.intelbrasdevices.repository.remote

import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.request.HttpRequestData
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.content.TextContent
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import org.siepmann.intelbrasdevices.di.ApiConfig
import kotlin.test.Test
import kotlin.test.assertEquals

class DeviceApiTest {
    private val config = ApiConfig(baseUrl = "http://localhost", token = "token")
    private val requests = mutableListOf<HttpRequestData>()

    private fun makeSUT(responseBody: String = "{}"): DeviceApi {
        val engine =
            MockEngine { request ->
                requests += request
                respond(
                    content = responseBody,
                    status = HttpStatusCode.OK,
                    headers = headersOf(HttpHeaders.ContentType, "application/json"),
                )
            }
        return DeviceApi(createHttpClient(config, engine))
    }

    @Test
    fun alarms_requestsAlarmCentralsAndParsesData() =
        runTest {
            val sut =
                makeSUT(
                    """{"count":1,"data":[{"id":"a1","name":"Casa","macAddress":"AA:BB","password":"123"}]}""",
                )

            val result = sut.alarms()

            assertEquals(HttpMethod.Get, requests.single().method)
            assertEquals("/alarm-centrals", requests.single().url.encodedPath)
            assertEquals(listOf(AlarmCentralDto("a1", "Casa", "AA:BB", "123")), result)
        }

    @Test
    fun videos_requestsVideoDevicesAndParsesData() =
        runTest {
            val sut =
                makeSUT(
                    """{"count":1,"data":[{"id":"v1","name":"Cam","serial":"S1","username":"admin","password":"pw"}]}""",
                )

            val result = sut.videos()

            assertEquals("/video-devices", requests.single().url.encodedPath)
            assertEquals(listOf(VideoDeviceDto("v1", "Cam", "S1", "admin", "pw")), result)
        }

    @Test
    fun createAlarm_postsJsonBody() =
        runTest {
            val sut = makeSUT("""{"id":"a1","name":"Casa","macAddress":"AA:BB","password":"123"}""")

            val result = sut.createAlarm(AlarmCentralBody("Casa", "AA:BB", "123"))

            val request = requests.single()
            assertEquals(HttpMethod.Post, request.method)
            assertEquals("/alarm-centrals", request.url.encodedPath)
            assertEquals(
                """{"name":"Casa","macAddress":"AA:BB","password":"123"}""",
                (request.body as TextContent).text,
            )
            assertEquals("a1", result.id)
        }

    @Test
    fun updateVideo_patchesResourceById() =
        runTest {
            val sut = makeSUT("""{"id":"v1","name":"Cam","serial":"S1","username":"admin","password":"pw"}""")

            sut.updateVideo("v1", VideoDeviceBody("Cam", "S1", "admin", "pw"))

            assertEquals(HttpMethod.Patch, requests.single().method)
            assertEquals("/video-devices/v1", requests.single().url.encodedPath)
        }

    @Test
    fun deleteAlarm_sendsDeleteToResource() =
        runTest {
            val sut = makeSUT()

            sut.deleteAlarm("a1")

            assertEquals(HttpMethod.Delete, requests.single().method)
            assertEquals("/alarm-centrals/a1", requests.single().url.encodedPath)
        }
}
