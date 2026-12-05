package org.siepmann.intelbrasdevices.features.dashboard.repository

import kotlinx.coroutines.flow.Flow
import org.siepmann.intelbrasdevices.features.dashboard.viewmodel.SyncSummaryModel
import org.siepmann.intelbrasdevices.repository.WriteOutcome
import org.siepmann.intelbrasdevices.ui.components.DeviceFilterOption
import org.siepmann.intelbrasdevices.ui.components.DeviceKind
import org.siepmann.intelbrasdevices.ui.components.DeviceRowModel

/** Contrato entre o ViewModel e o módulo compartilhado; permite trocar o repositório por um fake nos testes. */
interface DeviceListing {
    fun observeDevices(
        query: String,
        filter: DeviceFilterOption,
    ): Flow<List<DeviceRowModel>>

    suspend fun refresh()

    suspend fun setFavorite(
        id: String,
        isFavorite: Boolean,
    )

    suspend fun delete(
        id: String,
        kind: DeviceKind,
    ): WriteOutcome

    fun observeTotalCount(): Flow<Int>

    fun observeSyncSummary(): Flow<SyncSummaryModel>

    fun observeReconnections(): Flow<Unit>

    suspend fun retrySync(id: String)

    suspend fun discardChanges(id: String)
}
