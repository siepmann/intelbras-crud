package org.siepmann.intelbrasdevices.features.form.repository

import kotlinx.coroutines.flow.first
import org.siepmann.intelbrasdevices.R
import org.siepmann.intelbrasdevices.features.form.viewmodel.DeviceFormError
import org.siepmann.intelbrasdevices.features.form.viewmodel.DeviceFormField
import org.siepmann.intelbrasdevices.features.form.viewmodel.DeviceFormInput
import org.siepmann.intelbrasdevices.features.form.viewmodel.DeviceFormIssue
import org.siepmann.intelbrasdevices.models.Device
import org.siepmann.intelbrasdevices.models.DeviceDraft
import org.siepmann.intelbrasdevices.models.DeviceError
import org.siepmann.intelbrasdevices.models.DeviceField
import org.siepmann.intelbrasdevices.models.DeviceValidator
import org.siepmann.intelbrasdevices.models.FieldIssue
import org.siepmann.intelbrasdevices.models.ValidationResult
import org.siepmann.intelbrasdevices.repository.DeviceRepository
import org.siepmann.intelbrasdevices.repository.WriteOutcome
import org.siepmann.intelbrasdevices.ui.components.DeviceKind
import org.siepmann.intelbrasdevices.ui.feedback.Texts
import org.siepmann.intelbrasdevices.ui.feedback.UserMessage

/** Contrato entre o formulário e o módulo compartilhado; permite trocar o repositório por um fake nos testes. */
interface DeviceFormService {
    fun validate(input: DeviceFormInput): Map<DeviceFormField, DeviceFormIssue>

    suspend fun create(input: DeviceFormInput): WriteOutcome

    suspend fun load(id: String): DeviceFormInput

    suspend fun update(
        id: String,
        input: DeviceFormInput,
    ): WriteOutcome
}

class SharedDeviceFormService(
    private val repository: DeviceRepository,
    private val texts: Texts,
) : DeviceFormService {
    override fun validate(input: DeviceFormInput): Map<DeviceFormField, DeviceFormIssue> = validateInput(input)

    override suspend fun create(input: DeviceFormInput): WriteOutcome =
        translating { repository.create(makeDraft(input)) }

    override suspend fun load(id: String): DeviceFormInput {
        val device =
            repository.observeDevice(id).first() ?: throw DeviceFormError.Failure(texts.get(R.string.common_not_found))
        return makeInput(device)
    }

    override suspend fun update(
        id: String,
        input: DeviceFormInput,
    ): WriteOutcome = translating { repository.update(id, makeDraft(input)) }

    private suspend fun translating(block: suspend () -> WriteOutcome): WriteOutcome =
        try {
            block()
        } catch (e: DeviceError.Conflict) {
            val field = e.field
            throw if (field != null) {
                DeviceFormError.Conflict(field.form)
            } else {
                DeviceFormError.Failure(UserMessage.text(e, texts))
            }
        } catch (e: DeviceError) {
            throw DeviceFormError.Failure(UserMessage.text(e, texts))
        }

    companion object {
        fun validateInput(input: DeviceFormInput): Map<DeviceFormField, DeviceFormIssue> =
            when (val result = DeviceValidator.validate(makeDraft(input))) {
                is ValidationResult.Valid -> emptyMap()
                is ValidationResult.Invalid ->
                    result.errors.reversed().associate { it.field.form to it.issue.form }
            }

        private fun makeDraft(input: DeviceFormInput): DeviceDraft =
            when (input.kind) {
                DeviceKind.Alarm -> DeviceDraft.Alarm(input.name, input.macAddress, input.password)
                DeviceKind.Video -> DeviceDraft.Video(input.name, input.serial, input.username, input.password)
            }

        private fun makeInput(device: Device): DeviceFormInput =
            when (device) {
                is Device.Alarm ->
                    DeviceFormInput(
                        DeviceKind.Alarm,
                        device.name,
                        macAddress = device.macAddress,
                        password = device.password,
                    )
                is Device.Video ->
                    DeviceFormInput(
                        DeviceKind.Video,
                        device.name,
                        serial = device.serial,
                        username = device.username,
                        password = device.password,
                    )
            }

        private val DeviceField.form: DeviceFormField
            get() =
                when (this) {
                    DeviceField.NAME -> DeviceFormField.Name
                    DeviceField.MAC_ADDRESS -> DeviceFormField.MacAddress
                    DeviceField.SERIAL -> DeviceFormField.Serial
                    DeviceField.USERNAME -> DeviceFormField.Username
                    DeviceField.PASSWORD -> DeviceFormField.Password
                }

        private val FieldIssue.form: DeviceFormIssue
            get() =
                when (this) {
                    FieldIssue.REQUIRED -> DeviceFormIssue.Required
                    FieldIssue.INVALID_MAC -> DeviceFormIssue.InvalidMac
                    FieldIssue.INVALID_PASSWORD -> DeviceFormIssue.InvalidPassword
                    FieldIssue.INVALID_SERIAL -> DeviceFormIssue.InvalidSerial
                }
    }
}
