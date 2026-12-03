package org.siepmann.intelbrasdevices.ui.components

enum class DeviceAction {
    Info,
    Edit,
    RetrySync,
    DiscardChanges,
    ToggleFavorite,
    Delete,
    ;

    companion object {
        /** Reenviar e descartar só fazem sentido para quem falhou ao sincronizar. */
        fun availableFor(device: DeviceRowModel): List<DeviceAction> {
            val sync =
                if (device.syncState ==
                    DeviceSyncState.Failed
                ) {
                    listOf(RetrySync, DiscardChanges)
                } else {
                    emptyList()
                }
            return listOf(Info, Edit) + sync + listOf(ToggleFavorite, Delete)
        }
    }
}
