package org.siepmann.intelbrasdevices.repository

import kotlinx.coroutines.flow.Flow
import org.siepmann.intelbrasdevices.models.Device
import org.siepmann.intelbrasdevices.models.DeviceDraft
import org.siepmann.intelbrasdevices.models.DeviceError
import org.siepmann.intelbrasdevices.models.DeviceFilter
import org.siepmann.intelbrasdevices.models.DeviceType

/** Onde a escrita parou: no servidor ou só na fila local, à espera de conexão. */
enum class WriteOutcome { SYNCED, QUEUED }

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

    /**
     * API primeiro, banco depois: se a API recusar nada é gravado e `409` vira [DeviceError.Conflict] com o campo.
     * Sem conexão, grava no aparelho, enfileira e devolve [WriteOutcome.QUEUED].
     */
    @Throws(DeviceError::class, kotlin.coroutines.cancellation.CancellationException::class)
    suspend fun create(draft: DeviceDraft): WriteOutcome

    /** Mantém o favorito local do dispositivo. Mesmas regras de [create] para erros e para falta de conexão. */
    @Throws(DeviceError::class, kotlin.coroutines.cancellation.CancellationException::class)
    suspend fun update(
        id: String,
        draft: DeviceDraft,
    ): WriteOutcome

    /** Sem conexão, some da lista na hora e a remoção fica na fila (ou se cancela, se o dispositivo nunca foi enviado). */
    @Throws(DeviceError::class, kotlin.coroutines.cancellation.CancellationException::class)
    suspend fun delete(
        id: String,
        type: DeviceType,
    ): WriteOutcome

    /** Favoritos existem só no aparelho: nunca chama a rede. */
    @Throws(kotlin.coroutines.cancellation.CancellationException::class)
    suspend fun setFavorite(
        id: String,
        favorite: Boolean,
    )
}
