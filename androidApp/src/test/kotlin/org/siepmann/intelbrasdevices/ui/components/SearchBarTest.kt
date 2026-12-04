package org.siepmann.intelbrasdevices.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import org.junit.Test
import org.siepmann.intelbrasdevices.testing.SnapshotTest
import org.siepmann.intelbrasdevices.ui.theme.AppSpacing

class SearchBarTest : SnapshotTest() {
    @Test
    fun withEmptyText_shouldMatchSnapshot() = snapshot("empty") { SearchBar("", {}, Modifier.padding(AppSpacing.lg)) }

    @Test
    fun withText_shouldShowClearButtonAndMatchSnapshot() =
        snapshot("withText") { SearchBar("sala", {}, Modifier.padding(AppSpacing.lg)) }
}
