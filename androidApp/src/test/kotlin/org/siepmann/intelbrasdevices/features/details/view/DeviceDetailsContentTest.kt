package org.siepmann.intelbrasdevices.features.details.view

import org.junit.Test
import org.siepmann.intelbrasdevices.features.details.viewmodel.DeviceDetailRow
import org.siepmann.intelbrasdevices.features.details.viewmodel.DeviceDetailsModel
import org.siepmann.intelbrasdevices.features.details.viewmodel.DeviceDetailsState
import org.siepmann.intelbrasdevices.testing.SnapshotTest
import org.siepmann.intelbrasdevices.ui.components.DeviceKind

class DeviceDetailsContentTest : SnapshotTest() {
    private fun render(
        name: String,
        state: DeviceDetailsState,
    ) = snapshot(name, fullScreen = true) {
        DeviceDetailsContent(state = state, onBack = {}, onCopy = {})
    }

    @Test
    fun withAlarm_shouldShowTypeAndMac() =
        render(
            "alarm",
            DeviceDetailsState.Content(
                DeviceDetailsModel(
                    "Central de alarme",
                    DeviceKind.Alarm,
                    listOf(
                        DeviceDetailRow("Tipo", "Alarme"),
                        DeviceDetailRow("MAC Address", "A0:B1:C2:D3:E4:F5", isCopyable = true),
                    ),
                ),
            ),
        )

    @Test
    fun withVideo_shouldShowSerialAndUser() =
        render(
            "video",
            DeviceDetailsState.Content(
                DeviceDetailsModel(
                    "Câmera 1",
                    DeviceKind.Video,
                    listOf(
                        DeviceDetailRow("Tipo", "Vídeo"),
                        DeviceDetailRow("Número de série", "ABCDE123456789", isCopyable = true),
                        DeviceDetailRow("Usuário", "admin"),
                    ),
                ),
            ),
        )

    @Test
    fun whileLoading_shouldShowProgress() = render("loading", DeviceDetailsState.Loading)

    @Test
    fun whenDeviceIsMissing_shouldShowNotFound() = render("notFound", DeviceDetailsState.NotFound)
}
