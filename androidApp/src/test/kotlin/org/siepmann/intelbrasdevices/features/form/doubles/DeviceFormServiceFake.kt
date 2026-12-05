package org.siepmann.intelbrasdevices.features.form.doubles

import org.siepmann.intelbrasdevices.features.form.repository.DeviceFormService
import org.siepmann.intelbrasdevices.features.form.viewmodel.DeviceFormField
import org.siepmann.intelbrasdevices.features.form.viewmodel.DeviceFormInput
import org.siepmann.intelbrasdevices.features.form.viewmodel.DeviceFormIssue
import org.siepmann.intelbrasdevices.repository.WriteOutcome

class DeviceFormServiceFake : DeviceFormService {
    var validationResult: Map<DeviceFormField, DeviceFormIssue> = emptyMap()
    var createError: Throwable? = null
    var loadResult: Result<DeviceFormInput> = Result.success(DeviceFormInput())
    var updateError: Throwable? = null
    var loadCalls = 0
        private set
    var result = WriteOutcome.SYNCED
    val createdInputs = mutableListOf<DeviceFormInput>()
    val updates = mutableListOf<Pair<String, DeviceFormInput>>()

    override fun validate(input: DeviceFormInput) = validationResult

    override suspend fun create(input: DeviceFormInput): WriteOutcome {
        createdInputs += input
        createError?.let { throw it }
        return result
    }

    override suspend fun load(id: String): DeviceFormInput {
        loadCalls += 1
        return loadResult.getOrThrow()
    }

    override suspend fun update(
        id: String,
        input: DeviceFormInput,
    ): WriteOutcome {
        updates += id to input
        updateError?.let { throw it }
        return result
    }
}
