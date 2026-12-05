package org.siepmann.intelbrasdevices.repository.remote

import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.request.get
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import kotlinx.io.IOException
import org.siepmann.intelbrasdevices.di.ApiConfig
import org.siepmann.intelbrasdevices.models.DeviceError
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs

class SafeApiCallTest {
    private val config = ApiConfig(baseUrl = "http://localhost", token = "token")

    private suspend fun requestFailing(status: HttpStatusCode) {
        val client = createHttpClient(config, MockEngine { respond("", status) })
        safeApiCall { client.get("alarm-centrals") }
    }

    @Test
    fun safeApiCall_whenSuccess_returnsBlockResult() =
        runTest {
            assertEquals(42, safeApiCall { 42 })
        }

    @Test
    fun safeApiCall_when401_throwsUnauthorized() =
        runTest {
            assertFailsWith<DeviceError.Unauthorized> { requestFailing(HttpStatusCode.Unauthorized) }
        }

    @Test
    fun safeApiCall_when403_throwsUnauthorized() =
        runTest {
            assertFailsWith<DeviceError.Unauthorized> { requestFailing(HttpStatusCode.Forbidden) }
        }

    @Test
    fun safeApiCall_when404_throwsNotFound() =
        runTest {
            assertFailsWith<DeviceError.NotFound> { requestFailing(HttpStatusCode.NotFound) }
        }

    @Test
    fun safeApiCall_when409_throwsConflict() =
        runTest {
            assertFailsWith<DeviceError.Conflict> { requestFailing(HttpStatusCode.Conflict) }
        }

    @Test
    fun safeApiCall_when500_throwsUnknown() =
        runTest {
            assertFailsWith<DeviceError.Unknown> { requestFailing(HttpStatusCode.InternalServerError) }
        }

    @Test
    fun safeApiCall_whenRequestTimesOut_throwsTimeout() =
        runTest {
            assertFailsWith<DeviceError.Timeout> {
                safeApiCall { throw HttpRequestTimeoutException("http://localhost", 1_000) }
            }
        }

    @Test
    fun safeApiCall_whenIoFails_throwsNetwork() =
        runTest {
            assertFailsWith<DeviceError.Network> { safeApiCall { throw IOException("offline") } }
        }

    @Test
    fun safeApiCall_whenUnexpectedException_throwsUnknownKeepingCause() =
        runTest {
            val cause = IllegalStateException("boom")

            val error = assertFailsWith<DeviceError.Unknown> { safeApiCall { throw cause } }

            assertIs<IllegalStateException>(error.cause)
        }

    @Test
    fun safeApiCall_whenCancelled_rethrowsCancellation() =
        runTest {
            assertFailsWith<CancellationException> { safeApiCall { throw CancellationException("cancelled") } }
        }
}
