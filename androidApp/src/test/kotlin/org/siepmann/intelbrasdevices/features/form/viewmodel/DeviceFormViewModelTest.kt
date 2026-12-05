package org.siepmann.intelbrasdevices.features.form.viewmodel

import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.siepmann.intelbrasdevices.features.form.doubles.DeviceFormServiceFake
import org.siepmann.intelbrasdevices.features.form.repository.SharedDeviceFormService
import org.siepmann.intelbrasdevices.ui.components.DeviceKind
import org.siepmann.intelbrasdevices.ui.feedback.ContextTexts
import org.siepmann.intelbrasdevices.ui.feedback.FeedbackMessage

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
class DeviceFormViewModelTest {
    private val fake = DeviceFormServiceFake()
    private val feedback = mutableListOf<FeedbackMessage>()
    private val scope = TestScope(StandardTestDispatcher())
    private var saved = 0
    private val existing =
        DeviceFormInput(DeviceKind.Alarm, "Central Sala", macAddress = "AABBCCDDEEFF", password = "1234")

    @Before
    fun setUp() {
        Dispatchers.setMain(StandardTestDispatcher(scope.testScheduler))
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun makeSut(mode: DeviceFormMode = DeviceFormMode.Create) =
        DeviceFormViewModel(
            service = fake,
            texts = ContextTexts(ApplicationProvider.getApplicationContext()),
            mode = mode,
            onFeedback = { feedback += it },
            onSaved = { saved += 1 },
        )

    private fun idle() = scope.testScheduler.advanceUntilIdle()

    private fun DeviceFormViewModel.edit(transform: (DeviceFormInput) -> DeviceFormInput) = updateInput(transform)

    private val DeviceFormViewModel.input get() = uiState.value.input

    private fun DeviceFormViewModel.submitAndWait() {
        submit()
        idle()
    }

    private fun DeviceFormViewModel.loadAndWait() {
        load()
        idle()
    }

    @Test
    fun submit_withInvalidFields_shouldShowErrorsAndNotCreate() {
        fake.validationResult =
            mapOf(
                DeviceFormField.Name to DeviceFormIssue.Required,
                DeviceFormField.MacAddress to DeviceFormIssue.InvalidMac,
            )
        val sut = makeSut()

        sut.submitAndWait()

        assertTrue(fake.createdInputs.isEmpty())
        assertEquals("Campo obrigatório", sut.errorMessage(DeviceFormField.Name))
        assertTrue(sut.errorMessage(DeviceFormField.MacAddress)!!.contains("MAC inválido"))
        assertNull(sut.errorMessage(DeviceFormField.Password))
    }

    @Test
    fun changeKind_shouldClearAllFields() {
        val sut = makeSut()

        sut.edit { it.copy(kind = DeviceKind.Video) }
        sut.edit { it.copy(password = "12314") }
        sut.edit { it.copy(name = "Sala") }
        sut.edit { it.copy(macAddress = "AABBCCDDEEFF") }
        sut.edit { it.copy(serial = "12h3vmn123") }
        sut.edit { it.copy(username = "admin") }

        sut.edit { it.copy(kind = DeviceKind.Alarm) }

        assertTrue(sut.input.password.isEmpty())
        assertTrue(sut.input.name.isEmpty())
        assertTrue(sut.input.macAddress.isEmpty())
        assertTrue(sut.input.serial.isEmpty())
        assertTrue(sut.input.username.isEmpty())
    }

    @Test
    fun submit_withValidInput_shouldCreateAndNotifySaved() {
        val sut = makeSut()
        sut.edit { it.copy(name = "Central Sala") }

        sut.submitAndWait()

        assertEquals(listOf("Central Sala"), fake.createdInputs.map { it.name })
        assertEquals(1, saved)
        assertEquals(listOf("Dispositivo adicionado."), feedback.map { it.text })
        assertEquals(false, sut.uiState.value.isSaving)
    }

    @Test
    fun submit_whenSavedOffline_shouldWarnItWillBeSentLater() {
        fake.result = org.siepmann.intelbrasdevices.repository.WriteOutcome.QUEUED
        val sut = makeSut()
        sut.edit { it.copy(name = "Central Sala") }

        sut.submitAndWait()

        assertEquals(listOf("Salvo offline. Será enviado quando houver conexão."), feedback.map { it.text })
    }

    @Test
    fun submit_whenServerReportsConflict_shouldShowDuplicateOnFieldAndStay() {
        fake.createError = DeviceFormError.Conflict(DeviceFormField.MacAddress)
        val sut = makeSut()

        sut.submitAndWait()

        assertEquals("Já existe uma central com esse MAC", sut.errorMessage(DeviceFormField.MacAddress))
        assertEquals(0, saved)
        assertEquals(false, sut.uiState.value.isSaving)
    }

    @Test
    fun submit_whenServerReportsSerialConflict_shouldShowSerialMessage() {
        fake.createError = DeviceFormError.Conflict(DeviceFormField.Serial)
        val sut = makeSut()
        sut.edit { it.copy(kind = DeviceKind.Video) }

        sut.submitAndWait()

        assertEquals("Já existe uma câmera com esse serial", sut.errorMessage(DeviceFormField.Serial))
    }

    @Test
    fun submit_whenNetworkFails_shouldShowGeneralErrorAndKeepInput() {
        fake.createError = DeviceFormError.Failure("Sem conexão com o servidor")
        val sut = makeSut()
        sut.edit { it.copy(name = "Central Sala") }

        sut.submitAndWait()

        assertEquals("Sem conexão com o servidor", sut.uiState.value.submitError)
        assertEquals("Central Sala", sut.input.name)
    }

    @Test
    fun editingField_shouldClearOnlyItsOwnError() {
        fake.validationResult =
            mapOf(
                DeviceFormField.Name to DeviceFormIssue.Required,
                DeviceFormField.Password to DeviceFormIssue.InvalidPassword,
            )
        val sut = makeSut()
        sut.submitAndWait()

        sut.edit { it.copy(name = "Central") }

        assertNull(sut.errorMessage(DeviceFormField.Name))
        assertEquals("A senha deve ter 4 ou 6 dígitos", sut.errorMessage(DeviceFormField.Password))
    }

    @Test
    fun changingKind_shouldClearErrors() {
        fake.validationResult = mapOf(DeviceFormField.Name to DeviceFormIssue.Required)
        val sut = makeSut()
        sut.submitAndWait()

        sut.edit { it.copy(kind = DeviceKind.Video) }

        assertNull(sut.errorMessage(DeviceFormField.Name))
    }

    @Test
    fun alarmPassword_shouldKeepOnlyDigitsUpToSix() {
        val sut = makeSut()

        sut.edit { it.copy(password = "12a3-4567890") }

        assertEquals("123456", sut.input.password)
    }

    @Test
    fun videoPassword_shouldAllowAnyCharactersUpToSixteen() {
        val sut = makeSut()
        sut.edit { it.copy(kind = DeviceKind.Video) }

        sut.edit { it.copy(password = "Ab1!@#cdEF234567xyz") }

        assertEquals("Ab1!@#cdEF234567", sut.input.password)
    }

    @Test
    fun alarmPassword_whenTypingBelowLimit_shouldNotShowError() {
        val sut = makeSut()

        sut.edit { it.copy(password = "12") }

        assertNull(sut.errorMessage(DeviceFormField.Password))
    }

    @Test
    fun sharedValidation_withEmptyAlarm_shouldRequireNameMacAndPassword() {
        val issues = SharedDeviceFormService.validateInput(DeviceFormInput(DeviceKind.Alarm))

        assertEquals(
            mapOf(
                DeviceFormField.Name to DeviceFormIssue.Required,
                DeviceFormField.MacAddress to DeviceFormIssue.Required,
                DeviceFormField.Password to DeviceFormIssue.Required,
            ),
            issues,
        )
    }

    @Test
    fun sharedValidation_withInvalidMacAndPassword_shouldReportBoth() {
        val input = DeviceFormInput(DeviceKind.Alarm, "Sala", macAddress = "ZZ:11", password = "12")

        assertEquals(
            mapOf(
                DeviceFormField.MacAddress to DeviceFormIssue.InvalidMac,
                DeviceFormField.Password to DeviceFormIssue.InvalidPassword,
            ),
            SharedDeviceFormService.validateInput(input),
        )
    }

    @Test
    fun sharedValidation_withMacWithSeparators_shouldBeValid() {
        val input = DeviceFormInput(DeviceKind.Alarm, "Sala", macAddress = "aa:bb:cc:dd:ee:ff", password = "1234")

        assertTrue(SharedDeviceFormService.validateInput(input).isEmpty())
    }

    @Test
    fun sharedValidation_withEmptyVideo_shouldRequireAllFields() {
        assertEquals(
            mapOf(
                DeviceFormField.Name to DeviceFormIssue.Required,
                DeviceFormField.Serial to DeviceFormIssue.Required,
                DeviceFormField.Username to DeviceFormIssue.Required,
                DeviceFormField.Password to DeviceFormIssue.Required,
            ),
            SharedDeviceFormService.validateInput(DeviceFormInput(DeviceKind.Video)),
        )
    }

    @Test
    fun load_inEditMode_shouldPrefillInputAndTitle() {
        fake.loadResult = Result.success(existing)
        val sut = makeSut(DeviceFormMode.Edit("1"))

        sut.loadAndWait()

        assertEquals(existing, sut.input)
        assertEquals("Editar dispositivo", sut.title)
        assertTrue(sut.isEditing)
    }

    @Test
    fun load_whenDeviceIsMissing_shouldShowErrorAndNotSave() {
        fake.loadResult = Result.failure(DeviceFormError.Failure("Dispositivo não encontrado"))
        val sut = makeSut(DeviceFormMode.Edit("1"))
        sut.loadAndWait()

        sut.submitAndWait()

        assertEquals("Dispositivo não encontrado", sut.uiState.value.submitError)
        assertTrue(fake.updates.isEmpty())
    }

    @Test
    fun submit_inEditModeWithoutChanges_shouldCloseWithoutUpdating() {
        fake.loadResult = Result.success(existing)
        val sut = makeSut(DeviceFormMode.Edit("1"))
        sut.loadAndWait()

        sut.submitAndWait()

        assertTrue(feedback.isEmpty())
        assertTrue(fake.updates.isEmpty())
        assertEquals(1, saved)
    }

    @Test
    fun submit_inEditModeWithChanges_shouldUpdateById() {
        fake.loadResult = Result.success(existing)
        val sut = makeSut(DeviceFormMode.Edit("42"))
        sut.loadAndWait()
        sut.edit { it.copy(name = "Central Garagem") }

        sut.submitAndWait()

        assertEquals(listOf("42"), fake.updates.map { it.first })
        assertEquals(listOf("Dispositivo atualizado."), feedback.map { it.text })
        assertEquals(
            "Central Garagem",
            fake.updates
                .first()
                .second.name,
        )
        assertTrue(fake.createdInputs.isEmpty())
        assertEquals(1, saved)
    }

    @Test
    fun submit_inEditModeWhenServerReportsConflict_shouldShowDuplicateAndStay() {
        fake.loadResult = Result.success(existing)
        fake.updateError = DeviceFormError.Conflict(DeviceFormField.MacAddress)
        val sut = makeSut(DeviceFormMode.Edit("1"))
        sut.loadAndWait()
        sut.edit { it.copy(macAddress = "112233445566") }

        sut.submitAndWait()

        assertEquals("Já existe uma central com esse MAC", sut.errorMessage(DeviceFormField.MacAddress))
        assertEquals(0, saved)
    }
}
