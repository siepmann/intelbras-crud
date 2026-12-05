package org.siepmann.intelbrasdevices.coordinator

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
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.siepmann.intelbrasdevices.features.dashboard.doubles.DeviceListingFake
import org.siepmann.intelbrasdevices.features.details.doubles.DeviceDetailsServiceFake
import org.siepmann.intelbrasdevices.features.details.viewmodel.DeviceDetailRow
import org.siepmann.intelbrasdevices.features.form.doubles.DeviceFormServiceFake
import org.siepmann.intelbrasdevices.features.form.viewmodel.DeviceFormMode
import org.siepmann.intelbrasdevices.ui.components.DeviceAction
import org.siepmann.intelbrasdevices.ui.components.DeviceKind
import org.siepmann.intelbrasdevices.ui.components.DeviceRowModel
import org.siepmann.intelbrasdevices.ui.feedback.ContextTexts

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
class AppCoordinatorTest {
    private val scope = TestScope(StandardTestDispatcher())
    private val formFake = DeviceFormServiceFake()
    private val copied = mutableListOf<String>()
    private val device = DeviceRowModel("1", "Central Sala", "AABBCCDDEEFF", DeviceKind.Alarm, isFavorite = false)

    @Before
    fun setUp() {
        Dispatchers.setMain(StandardTestDispatcher(scope.testScheduler))
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun makeSut() =
        AppCoordinator(
            listing = DeviceListingFake(),
            texts = ContextTexts(ApplicationProvider.getApplicationContext()),
            formService = { formFake },
            detailsService = { DeviceDetailsServiceFake() },
            copy = { copied += it },
        )

    @Test
    fun dashboardAdd_shouldPushAddDeviceRoute() {
        val sut = makeSut()

        sut.dashboardViewModel.add()

        assertEquals(listOf<AppRoute>(AppRoute.AddDevice), sut.path.toList())
    }

    @Test
    fun dashboardEditAction_shouldPushEditRouteWithDeviceId() {
        val sut = makeSut()
        sut.dashboardViewModel.showActions(device)

        sut.dashboardViewModel.perform(DeviceAction.Edit)

        assertEquals(listOf<AppRoute>(AppRoute.EditDevice("1")), sut.path.toList())
    }

    @Test
    fun dashboardInfoAction_shouldPushDetailsRouteWithDeviceId() {
        val sut = makeSut()
        sut.dashboardViewModel.showActions(device)

        sut.dashboardViewModel.perform(DeviceAction.Info)

        assertEquals(listOf<AppRoute>(AppRoute.Details("1")), sut.path.toList())
    }

    @Test
    fun dashboardActionsHandledByDashboard_shouldNotNavigate() {
        val sut = makeSut()

        listOf(DeviceAction.Delete, DeviceAction.RetrySync, DeviceAction.DiscardChanges).forEach {
            sut.dashboardViewModel.showActions(device)
            sut.dashboardViewModel.perform(it)
        }

        assertTrue(sut.path.isEmpty())
    }

    @Test
    fun formCancel_shouldPopRoute() {
        val sut = makeSut()
        sut.path.add(AppRoute.AddDevice)

        sut.makeDeviceFormViewModel().cancel()

        assertTrue(sut.path.isEmpty())
    }

    @Test
    fun formSubmit_shouldPopRouteAndShowFeedback() {
        val sut = makeSut()
        sut.path.add(AppRoute.AddDevice)
        val form = sut.makeDeviceFormViewModel()
        form.updateInput { it.copy(name = "Central Sala") }

        form.submit()
        scope.advanceUntilIdle()

        assertTrue(sut.path.isEmpty())
        assertEquals(
            "Dispositivo adicionado.",
            sut.feedback.current.value
                ?.text,
        )
    }

    @Test
    fun formInEditMode_shouldTitleAsEdit() {
        val form = makeSut().makeDeviceFormViewModel(DeviceFormMode.Edit("1"))

        assertEquals("Editar dispositivo", form.title)
    }

    @Test
    fun detailsBack_shouldPopRoute() {
        val sut = makeSut()
        sut.path.add(AppRoute.Details("1"))

        sut.makeDeviceDetailsViewModel("1").back()

        assertTrue(sut.path.isEmpty())
    }

    @Test
    fun detailsCopy_shouldCopyValueAndShowFeedback() {
        val sut = makeSut()
        val row = DeviceDetailRow("MAC Address", "AA:BB", isCopyable = true)

        sut.makeDeviceDetailsViewModel("1").copyValue(row)

        assertEquals(listOf("AA:BB"), copied)
        assertEquals(
            "MAC Address copiado.",
            sut.feedback.current.value
                ?.text,
        )
    }

    @Test
    fun screenModel_shouldReuseViewModelWhileRouteIsOnStack() {
        val sut = makeSut()
        val route = AppRoute.Details("1")

        val first = sut.screenModel(route) { sut.makeDeviceDetailsViewModel("1") }
        val second = sut.screenModel(route) { sut.makeDeviceDetailsViewModel("1") }

        assertSame(first, second)
    }
}
