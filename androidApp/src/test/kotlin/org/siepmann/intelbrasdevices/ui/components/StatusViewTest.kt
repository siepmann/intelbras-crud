package org.siepmann.intelbrasdevices.ui.components

import androidx.compose.foundation.layout.height
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.junit.Test
import org.siepmann.intelbrasdevices.testing.SnapshotTest

class StatusViewTest : SnapshotTest() {
    private val size = Modifier.height(300.dp)

    @Test
    fun withLoading_shouldMatchSnapshot() = snapshot("loading") { StatusView(StatusKind.Loading, size) }

    @Test
    fun withEmpty_shouldMatchSnapshot() =
        snapshot("empty") { StatusView(StatusKind.Empty("Nenhum dispositivo cadastrado."), size, onRetry = {}) }

    @Test
    fun withErrorAndRetry_shouldMatchSnapshot() =
        snapshot("error") { StatusView(StatusKind.Error("Sem conexão com a internet."), size, onRetry = {}) }
}
