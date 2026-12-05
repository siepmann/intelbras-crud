package org.siepmann.intelbrasdevices.repository.remote

import io.ktor.client.network.sockets.ConnectTimeoutException
import io.ktor.client.network.sockets.SocketTimeoutException
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.plugins.ResponseException
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.CancellationException
import kotlinx.io.IOException
import org.siepmann.intelbrasdevices.models.DeviceError

/** Executa [block] e só deixa escapar [DeviceError]; cancelamento de coroutine passa intacto. */
suspend fun <T> safeApiCall(block: suspend () -> T): T =
    try {
        block()
    } catch (e: CancellationException) {
        throw e
    } catch (e: DeviceError) {
        throw e
    } catch (e: Throwable) {
        throw e.toDeviceError()
    }

internal fun Throwable.toDeviceError(): DeviceError =
    when {
        this is ResponseException -> response.status.toDeviceError(this)
        this is HttpRequestTimeoutException ||
            this is ConnectTimeoutException ||
            this is SocketTimeoutException -> DeviceError.Timeout(this)
        this is IOException || isDarwinRequestFailure() -> DeviceError.Network(this)
        else -> DeviceError.Unknown(this)
    }

// No iOS o engine Darwin não herda de IOException.
private fun Throwable.isDarwinRequestFailure() = this::class.simpleName == "DarwinHttpRequestException"

private fun HttpStatusCode.toDeviceError(cause: Throwable): DeviceError =
    when (value) {
        HttpStatusCode.Unauthorized.value, HttpStatusCode.Forbidden.value -> DeviceError.Unauthorized()
        HttpStatusCode.NotFound.value -> DeviceError.NotFound()
        HttpStatusCode.Conflict.value -> DeviceError.Conflict()
        else -> DeviceError.Unknown(cause)
    }
