package org.siepmann.intelbrasdevices.repository

import kotlinx.coroutines.flow.Flow

/** Resultado de uma rodada de envio: operações concluídas e operações que passaram a falha visível. */
data class SyncReport(
    val synced: Int,
    val failed: Int,
)

/** Operações offline ainda na fila ([pending]) e as que desistiram de ser enviadas sozinhas ([failed]). */
data class SyncSummary(
    val pending: Int,
    val failed: Int,
)

/** Envia ao servidor as escritas feitas offline. */
interface OfflineSync {
    /** Passa a enviar a fila sempre que a conexão volta (e logo ao iniciar, se já houver rede). Idempotente. */
    fun start()

    fun observeSummary(): Flow<SyncSummary>

    /** Emite a cada retorno da conexão, depois de a fila ter sido enviada. A rede presente ao iniciar não conta. */
    fun observeReconnections(): Flow<Unit>

    suspend fun syncNow(): SyncReport

    /** Devolve uma operação com falha à fila e tenta enviá-la. */
    suspend fun retry(deviceId: String)

    /** Abandona as alterações locais não enviadas; o dispositivo volta ao que o servidor tem. */
    suspend fun discard(deviceId: String)
}
