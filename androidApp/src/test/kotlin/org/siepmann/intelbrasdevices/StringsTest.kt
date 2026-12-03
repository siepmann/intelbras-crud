package org.siepmann.intelbrasdevices

import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.siepmann.intelbrasdevices.ui.components.DeviceFilterOption
import org.siepmann.intelbrasdevices.ui.components.DeviceKind
import org.siepmann.intelbrasdevices.ui.feedback.ContextTexts

@RunWith(RobolectricTestRunner::class)
class StringsTest {
    private val texts = ContextTexts(ApplicationProvider.getApplicationContext())

    @Test
    fun devices_shouldUseSingularForOneAndPluralOtherwise() {
        assertEquals("1 dispositivo", texts.plural(R.plurals.dashboard_devices, 1))
        assertEquals("0 dispositivos", texts.plural(R.plurals.dashboard_devices, 0))
        assertEquals("3 dispositivos", texts.plural(R.plurals.dashboard_devices, 3))
    }

    @Test
    fun pending_shouldUseSingularForOneAndPluralOtherwise() {
        assertEquals("1 pendente", texts.plural(R.plurals.dashboard_pending, 1))
        assertEquals("2 pendentes", texts.plural(R.plurals.dashboard_pending, 2))
    }

    @Test
    fun failed_shouldUseSingularForOneAndPluralOtherwise() {
        assertEquals("1 com falha", texts.plural(R.plurals.dashboard_failed, 1))
        assertEquals("4 com falha", texts.plural(R.plurals.dashboard_failed, 4))
    }

    @Test
    fun interpolatedTexts_shouldIncludeArguments() {
        assertEquals(
            "Sem conexão. Mostrando os últimos dados salvos.",
            texts.get(R.string.dashboard_stale_data, "Sem conexão."),
        )
        assertEquals("Mais ações de Central", texts.get(R.string.dashboard_more_actions, "Central"))
        assertEquals("Copiar MAC Address", texts.get(R.string.details_copy, "MAC Address"))
        assertEquals("MAC Address copiado.", texts.get(R.string.details_copied, "MAC Address"))
    }

    @Test
    fun filterTitles_shouldMatchEachOption() {
        assertEquals(
            listOf("Todos", "Favoritos", "Câmeras", "Alarmes"),
            DeviceFilterOption.entries.map { texts.get(it.titleRes) },
        )
    }

    @Test
    fun kindTitles_shouldMatchEachKind() {
        assertEquals(listOf("Alarme", "Câmera"), DeviceKind.entries.map { texts.get(it.titleRes) })
    }
}
