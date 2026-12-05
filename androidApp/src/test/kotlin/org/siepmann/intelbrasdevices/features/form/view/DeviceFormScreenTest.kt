package org.siepmann.intelbrasdevices.features.form.view

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.siepmann.intelbrasdevices.R
import org.siepmann.intelbrasdevices.features.form.doubles.DeviceFormServiceFake
import org.siepmann.intelbrasdevices.features.form.viewmodel.DeviceFormError
import org.siepmann.intelbrasdevices.features.form.viewmodel.DeviceFormInput
import org.siepmann.intelbrasdevices.features.form.viewmodel.DeviceFormMode
import org.siepmann.intelbrasdevices.features.form.viewmodel.DeviceFormViewModel
import org.siepmann.intelbrasdevices.ui.components.DeviceKind
import org.siepmann.intelbrasdevices.ui.feedback.ContextTexts
import org.siepmann.intelbrasdevices.ui.theme.AppTheme

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w402dp-h874dp-xxhdpi")
class DeviceFormScreenTest {
    @get:Rule
    val compose = createComposeRule()

    private val fake = DeviceFormServiceFake()
    private val context: Context = ApplicationProvider.getApplicationContext()

    private fun render(mode: DeviceFormMode) {
        val viewModel = DeviceFormViewModel(service = fake, texts = ContextTexts(context), mode = mode)
        compose.setContent {
            AppTheme { DeviceFormScreen(viewModel) }
        }
        compose.waitForIdle()
    }

    private fun assertShown(text: String) = compose.onNodeWithText(text).assertIsDisplayed()

    private fun assertPasswordHidden(length: Int) {
        assertShown("•".repeat(length))
        compose.onNodeWithContentDescription(context.getString(R.string.form_show_password)).assertIsDisplayed()
    }

    @Test
    fun inEditModeWithAlarm_shouldShowLoadedValuesWithHiddenPassword() {
        fake.loadResult =
            Result.success(
                DeviceFormInput(DeviceKind.Alarm, "Central Sala", macAddress = "AABBCCDDEEFF", password = "1234"),
            )

        render(DeviceFormMode.Edit("1"))

        assertShown("Central Sala")
        assertShown("AABBCCDDEEFF")
        assertPasswordHidden(length = 4)
    }

    @Test
    fun inEditModeWithVideo_shouldShowLoadedVideoFields() {
        fake.loadResult =
            Result.success(
                DeviceFormInput(
                    DeviceKind.Video,
                    "Câmera Garagem",
                    serial = "ABCDE12345678",
                    username = "admin",
                    password = "segredo",
                ),
            )

        render(DeviceFormMode.Edit("2"))

        assertShown("Câmera Garagem")
        assertShown(context.getString(R.string.form_serial))
        assertShown("ABCDE12345678")
        assertShown(context.getString(R.string.form_username))
        assertShown("admin")
        assertPasswordHidden(length = 7)
        compose.onNodeWithText(context.getString(R.string.form_mac_address)).assertDoesNotExist()
    }

    @Test
    fun inEditModeWhenLoadFails_shouldShowError() {
        val notFound = context.getString(R.string.common_not_found)
        fake.loadResult = Result.failure(DeviceFormError.Failure(notFound))

        render(DeviceFormMode.Edit("1"))

        assertShown(notFound)
    }

    @Test
    fun inCreateMode_shouldOpenEmptyWithoutLoading() {
        fake.loadResult = Result.success(DeviceFormInput(name = "Central Sala"))

        render(DeviceFormMode.Create)

        assertShown(context.getString(R.string.form_new_device))
        compose.onNodeWithText("Central Sala").assertDoesNotExist()
        assertEquals(0, fake.loadCalls)
    }
}
