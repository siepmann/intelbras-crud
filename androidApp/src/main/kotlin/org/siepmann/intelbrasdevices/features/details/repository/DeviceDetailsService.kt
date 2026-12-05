package org.siepmann.intelbrasdevices.features.details.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.siepmann.intelbrasdevices.R
import org.siepmann.intelbrasdevices.features.details.viewmodel.DeviceDetailRow
import org.siepmann.intelbrasdevices.features.details.viewmodel.DeviceDetailsModel
import org.siepmann.intelbrasdevices.models.Device
import org.siepmann.intelbrasdevices.models.DeviceValidator
import org.siepmann.intelbrasdevices.repository.DeviceRepository
import org.siepmann.intelbrasdevices.ui.components.DeviceKind
import org.siepmann.intelbrasdevices.ui.feedback.Texts

/** Contrato entre a tela de informações e o módulo compartilhado; `null` significa dispositivo inexistente. */
interface DeviceDetailsService {
    fun observeDevice(id: String): Flow<DeviceDetailsModel?>
}

class SharedDeviceDetailsService(
    private val repository: DeviceRepository,
    private val texts: Texts,
) : DeviceDetailsService {
    override fun observeDevice(id: String): Flow<DeviceDetailsModel?> =
        repository.observeDevice(id).map { device -> device?.let(::makeModel) }

    private fun makeModel(device: Device): DeviceDetailsModel =
        when (device) {
            is Device.Alarm ->
                DeviceDetailsModel(
                    name = device.name,
                    kind = DeviceKind.Alarm,
                    rows =
                        listOf(
                            DeviceDetailRow(texts.get(R.string.details_type), texts.get(R.string.kind_alarm)),
                            DeviceDetailRow(
                                texts.get(R.string.details_mac_address),
                                DeviceValidator.formatMac(device.macAddress),
                                isCopyable = true,
                            ),
                        ),
                )

            is Device.Video ->
                DeviceDetailsModel(
                    name = device.name,
                    kind = DeviceKind.Video,
                    rows =
                        listOf(
                            DeviceDetailRow(texts.get(R.string.details_type), texts.get(R.string.kind_video_type)),
                            DeviceDetailRow(texts.get(R.string.form_serial), device.serial, isCopyable = true),
                            DeviceDetailRow(texts.get(R.string.form_username), device.username),
                        ),
                )
        }
}
