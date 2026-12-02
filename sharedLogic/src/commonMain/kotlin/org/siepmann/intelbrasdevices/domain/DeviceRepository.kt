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

    /** API primeiro, banco depois: se a API falhar nada é gravado. `409` vira [DeviceError.Conflict] com o campo. */
    @Throws(DeviceError::class, kotlin.coroutines.cancellation.CancellationException::class)
    suspend fun create(draft: DeviceDraft)

    /** Mantém o favorito local do dispositivo. */
    @Throws(DeviceError::class, kotlin.coroutines.cancellation.CancellationException::class)
    suspend fun update(
        id: String,
        draft: DeviceDraft,
    )

    @Throws(DeviceError::class, kotlin.coroutines.cancellation.CancellationException::class)
    suspend fun delete(
        id: String,
        type: DeviceType,
    )

    /** Favoritos existem só no aparelho: nunca chama a rede. */
    @Throws(kotlin.coroutines.cancellation.CancellationException::class)
    suspend fun setFavorite(
        id: String,
        favorite: Boolean,
    )
}
