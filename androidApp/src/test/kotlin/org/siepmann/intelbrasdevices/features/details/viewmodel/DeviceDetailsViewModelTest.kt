package org.siepmann.intelbrasdevices.features.details.viewmodel

import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.siepmann.intelbrasdevices.features.details.doubles.DeviceDetailsServiceFake
import org.siepmann.intelbrasdevices.ui.components.DeviceKind
import org.siepmann.intelbrasdevices.ui.feedback.ContextTexts
import org.siepmann.intelbrasdevices.ui.feedback.FeedbackMessage

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
class DeviceDetailsViewModelTest {
    private val fake = DeviceDetailsServiceFake()
    private val scope = TestScope(StandardTestDispatcher())
    private val macRow = DeviceDetailRow("MAC Address", "AA:BB:CC:DD:EE:FF", isCopyable = true)
    private val model = DeviceDetailsModel("Central Sala", DeviceKind.Alarm, listOf(macRow))

    @Before
    fun setUp() {
        Dispatchers.setMain(StandardTestDispatcher(scope.testScheduler))
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun makeSut(
        id: String = "1",
        copy: (String) -> Unit = {},
        onFeedback: (FeedbackMessage) -> Unit = {},
        onBack: () -> Unit = {},
    ) = DeviceDetailsViewModel(
        id,
        fake,
        ContextTexts(ApplicationProvider.getApplicationContext()),
        copy,
        onFeedback,
        onBack,
    )

    @Test
    fun state_beforeObserving_shouldBeLoading() {
        assertEquals(DeviceDetailsState.Loading, makeSut().state.value)
    }

    @Test
    fun observe_withDevice_shouldShowContentForId() {
        fake.emissions = listOf(model)
        val sut = makeSut("42")

        scope.advanceUntilIdle()

        assertEquals(DeviceDetailsState.Content(model), sut.state.value)
        assertEquals(listOf("42"), fake.observedIds)
    }

    @Test
    fun observe_whenDeviceDisappears_shouldShowNotFound() {
        fake.emissions = listOf(model, null)
        val sut = makeSut()

        scope.advanceUntilIdle()

        assertEquals(DeviceDetailsState.NotFound, sut.state.value)
    }

    @Test
    fun observe_whenDeviceIsEdited_shouldShowLatestValues() {
        val edited = model.copy(name = "Central Garagem")
        fake.emissions = listOf(model, edited)
        val sut = makeSut()

        scope.advanceUntilIdle()

        assertEquals(DeviceDetailsState.Content(edited), sut.state.value)
    }

    @Test
    fun copyValue_shouldCopyValueAndGiveFeedback() {
        val copied = mutableListOf<String>()
        val feedback = mutableListOf<FeedbackMessage>()
        val sut = makeSut(copy = { copied += it }, onFeedback = { feedback += it })

        sut.copyValue(macRow)

        assertEquals(listOf("AA:BB:CC:DD:EE:FF"), copied)
        assertEquals(listOf("MAC Address copiado."), feedback.map { it.text })
        assertEquals(listOf(FeedbackMessage.Style.Success), feedback.map { it.style })
    }

    @Test
    fun back_shouldNotifyCoordinator() {
        var backs = 0
        val sut = makeSut(onBack = { backs += 1 })

        sut.back()

        assertEquals(1, backs)
    }
}
