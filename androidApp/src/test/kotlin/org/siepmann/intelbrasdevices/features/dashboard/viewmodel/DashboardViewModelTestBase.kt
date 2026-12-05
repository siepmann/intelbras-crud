package org.siepmann.intelbrasdevices.features.dashboard.viewmodel

import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.siepmann.intelbrasdevices.features.dashboard.doubles.DeviceListingFake
import org.siepmann.intelbrasdevices.models.DeviceError
import org.siepmann.intelbrasdevices.ui.components.DeviceAction
import org.siepmann.intelbrasdevices.ui.components.DeviceKind
import org.siepmann.intelbrasdevices.ui.components.DeviceRowModel
import org.siepmann.intelbrasdevices.ui.feedback.ContextTexts
import org.siepmann.intelbrasdevices.ui.feedback.FeedbackMessage

/** Base dos testes do ViewModel: o dispatcher principal é de teste, então nada roda até `advanceUntilIdle`. */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
abstract class DashboardViewModelTestBase {
    protected val listing = DeviceListingFake()
    protected val feedback = mutableListOf<FeedbackMessage>()
    protected val actions = mutableListOf<Pair<DeviceAction, DeviceRowModel>>()
    protected val scope = TestScope(StandardTestDispatcher())
    protected val device = DeviceRowModel("1", "Central Sala", "AABBCCDDEEFF", DeviceKind.Alarm, isFavorite = false)
    protected val networkError = DeviceError.Network()

    @Before
    fun setUp() {
        Dispatchers.setMain(StandardTestDispatcher(scope.testScheduler))
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    protected fun makeSut(
        debounceMillis: Long = 300,
        onAdd: () -> Unit = {},
    ) = DashboardViewModel(
        listing = listing,
        texts = ContextTexts(ApplicationProvider.getApplicationContext()),
        debounceMillis = debounceMillis,
        onFeedback = { feedback += it },
        onAction = { action, row -> actions += action to row },
        onAdd = onAdd,
    )

    protected fun idle() = scope.testScheduler.advanceUntilIdle()
}
