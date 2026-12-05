package org.siepmann.intelbrasdevices.features.dashboard.doubles

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.flow
import org.siepmann.intelbrasdevices.features.dashboard.repository.DeviceListing
import org.siepmann.intelbrasdevices.features.dashboard.viewmodel.Criteria
import org.siepmann.intelbrasdevices.features.dashboard.viewmodel.SyncSummaryModel
import org.siepmann.intelbrasdevices.repository.WriteOutcome
import org.siepmann.intelbrasdevices.ui.components.DeviceFilterOption
import org.siepmann.intelbrasdevices.ui.components.DeviceKind
import org.siepmann.intelbrasdevices.ui.components.DeviceRowModel

class DeviceListingFake : DeviceListing {
    var emissions: List<List<DeviceRowModel>> = emptyList()
    var emissionsForCriteria: ((String, DeviceFilterOption) -> List<List<DeviceRowModel>>)? = null
    var refreshError: Throwable? = null
    var deleteError: Throwable? = null
    var favoriteError: Throwable? = null
    var deleteResult = WriteOutcome.SYNCED
    var summaries: List<SyncSummaryModel> = emptyList()
    var totals: List<Int> = emptyList()

    val observedCriteria = mutableListOf<Criteria>()
    val retryCalls = mutableListOf<String>()
    val discardCalls = mutableListOf<String>()
    val deleteCalls = mutableListOf<Pair<String, DeviceKind>>()
    val favoriteCalls = mutableListOf<Pair<String, Boolean>>()
    var refreshCallCount = 0
    var refreshGate: CompletableDeferred<Unit>? = null
    val reconnections = MutableSharedFlow<Unit>(extraBufferCapacity = 1)

    override fun observeDevices(
        query: String,
        filter: DeviceFilterOption,
    ): Flow<List<DeviceRowModel>> {
        observedCriteria += Criteria(query, filter)
        val values = emissionsForCriteria?.invoke(query, filter) ?: emissions
        return flow { values.forEach { emit(it) } }
    }

    override suspend fun refresh() {
        refreshCallCount++
        refreshGate?.await()
        refreshError?.let { throw it }
    }

    override suspend fun setFavorite(
        id: String,
        isFavorite: Boolean,
    ) {
        favoriteCalls += id to isFavorite
        favoriteError?.let { throw it }
    }

    override suspend fun delete(
        id: String,
        kind: DeviceKind,
    ): WriteOutcome {
        deleteCalls += id to kind
        deleteError?.let { throw it }
        return deleteResult
    }

    override fun observeTotalCount(): Flow<Int> = flow { totals.forEach { emit(it) } }

    override fun observeSyncSummary(): Flow<SyncSummaryModel> = flow { summaries.forEach { emit(it) } }

    override fun observeReconnections(): Flow<Unit> = reconnections

    override suspend fun retrySync(id: String) {
        retryCalls += id
    }

    override suspend fun discardChanges(id: String) {
        discardCalls += id
    }
}
