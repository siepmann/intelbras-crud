package org.siepmann.intelbrasdevices.features.dashboard.viewmodel

/** Quantas escritas offline aguardam envio e quantas desistiram de ser enviadas sozinhas. */
data class SyncSummaryModel(
    val pending: Int = 0,
    val failed: Int = 0,
) {
    companion object {
        val None = SyncSummaryModel()
    }
}
