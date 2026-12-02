package org.siepmann.intelbrasdevices.domain

import kotlinx.coroutines.flow.Flow

/**
 * O banco local é a fonte única de verdade: a UI só observa os fluxos e
 * pede [refresh] para sincronizar com a API. Falhas chegam como [DeviceError].
 */
interface DeviceRepository {
    fun observeDevices(
        query: String = "",
        filter: DeviceFilter = DeviceFilter.ALL,
    ): Flow<List<Device>>

    fun observeDevice(id: String): Flow<Device?>

    /** Busca alarmes e vídeos em paralelo e só grava no banco se as duas chamadas funcionarem. */
    @Throws(DeviceError::class, kotlin.coroutines.cancellation.CancellationException::class)
    suspend fun refresh()
}
