package org.siepmann.intelbrasdevices.features.details.doubles

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import org.siepmann.intelbrasdevices.features.details.repository.DeviceDetailsService
import org.siepmann.intelbrasdevices.features.details.viewmodel.DeviceDetailsModel

class DeviceDetailsServiceFake : DeviceDetailsService {
    var emissions: List<DeviceDetailsModel?> = emptyList()
    val observedIds = mutableListOf<String>()

    override fun observeDevice(id: String): Flow<DeviceDetailsModel?> {
        observedIds += id
        val items = emissions
        return flow { items.forEach { emit(it) } }
    }
}
