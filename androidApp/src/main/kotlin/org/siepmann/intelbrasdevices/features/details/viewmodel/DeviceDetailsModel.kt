package org.siepmann.intelbrasdevices.features.details.viewmodel

import org.siepmann.intelbrasdevices.ui.components.DeviceKind

data class DeviceDetailRow(
    val label: String,
    val value: String,
    val isCopyable: Boolean = false,
)

data class DeviceDetailsModel(
    val name: String,
    val kind: DeviceKind,
    val rows: List<DeviceDetailRow>,
)
