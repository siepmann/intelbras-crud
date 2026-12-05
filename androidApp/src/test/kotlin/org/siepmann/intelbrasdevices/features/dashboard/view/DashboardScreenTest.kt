package org.siepmann.intelbrasdevices.features.dashboard.view

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.siepmann.intelbrasdevices.R
import org.siepmann.intelbrasdevices.features.dashboard.doubles.DeviceListingFake
import org.siepmann.intelbrasdevices.features.dashboard.viewmodel.DashboardViewModel
import org.siepmann.intelbrasdevices.models.DeviceError
import org.siepmann.intelbrasdevices.ui.components.DeviceKind
import org.siepmann.intelbrasdevices.ui.components.DeviceRowModel
import org.siepmann.intelbrasdevices.ui.feedback.ContextTexts
import org.siepmann.intelbrasdevices.ui.theme.AppTheme

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w402dp-h874dp-xxhdpi")
class DashboardScreenTest {
    @get:Rule
    val compose = createComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val device = DeviceRowModel("1", "Central Sala", "AABBCCDDEEFF", DeviceKind.Alarm, isFavorite = false)
    private val listing = DeviceListingFake().apply { emissions = listOf(listOf(device)) }
    private var isOnDashboard by mutableStateOf(true)

    private val staleMessage =
        context.getString(R.string.dashboard_stale_data, context.getString(R.string.error_network))

    private fun render() {
        val viewModel = DashboardViewModel(listing = listing, texts = ContextTexts(context))
        compose.setContent {
            AppTheme { if (isOnDashboard) DashboardScreen(viewModel) }
        }
        compose.waitForIdle()
    }

    private fun leaveAndReturn() {
        isOnDashboard = false
        compose.waitForIdle()
        isOnDashboard = true
        compose.waitForIdle()
    }

    @Test
    fun onFirstAppearance_shouldRefreshOnlyOnce() {
        render()

        assertEquals(1, listing.refreshCallCount)
    }

    @Test
    fun onReturnWhileOffline_shouldShowStaleDataMessage() {
        render()
        listing.refreshError = DeviceError.Network()

        leaveAndReturn()

        compose.onNodeWithText(staleMessage).assertIsDisplayed()
        assertEquals(2, listing.refreshCallCount)
    }

    @Test
    fun onReconnection_shouldRemoveStaleDataMessageWithoutUserAction() {
        listing.refreshError = DeviceError.Network()
        render()
        compose.onNodeWithText(staleMessage).assertIsDisplayed()
        listing.refreshError = null

        listing.reconnections.tryEmit(Unit)
        compose.waitForIdle()

        compose.onNodeWithText(staleMessage).assertDoesNotExist()
    }

    @Test
    fun onReturnWhenBackOnline_shouldRemoveStaleDataMessage() {
        listing.refreshError = DeviceError.Network()
        render()
        listing.refreshError = null

        leaveAndReturn()

        compose.onNodeWithText(staleMessage).assertDoesNotExist()
    }
}
