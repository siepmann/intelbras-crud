package org.siepmann.intelbrasdevices.domain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class DeviceValidatorTest {
    private fun alarm(
        name: String = "Central",
        mac: String = "AABBCCDDEEFF",
        password: String = "1234",
    ) = DeviceDraft.Alarm(name, mac, password)

    private fun video(
        name: String = "Camera",
        serial: String = "1234567890123",
        username: String = "admin",
        password: String = "pw",
    ) = DeviceDraft.Video(name, serial, username, password)

    private fun errorsOf(draft: DeviceDraft) =
        assertIs<ValidationResult.Invalid>(DeviceValidator.validate(draft)).errors

    @Test
    fun validAlarmsAreAcceptedWithNormalizedMac() {
        listOf("AABBCCDDEEFF", "aa:bb:cc:dd:ee:ff", "AA-BB-CC-DD-EE-FF", " aabbccddeeff ").forEach { mac ->
            val result = assertIs<ValidationResult.Valid>(DeviceValidator.validate(alarm(mac = mac)))
            assertEquals("AABBCCDDEEFF", (result.draft as DeviceDraft.Alarm).macAddress, mac)
        }
    }

    @Test
    fun alarmPasswordMustHaveFourOrSixDigits() {
        listOf("1234", "123456").forEach {
            assertIs<ValidationResult.Valid>(DeviceValidator.validate(alarm(password = it)), it)
        }
        listOf("123", "12345", "1234567", "12a4", "abcd").forEach {
            assertEquals(
                listOf(FieldError(DeviceField.PASSWORD, FieldIssue.INVALID_PASSWORD)),
                errorsOf(alarm(password = it)),
                it,
            )
        }
    }

    @Test
    fun invalidMacIsRejected() {
        listOf("AABBCCDDEEF", "AABBCCDDEEFFF", "GGBBCCDDEEFF", "AA:BB:CC").forEach {
            assertEquals(
                listOf(FieldError(DeviceField.MAC_ADDRESS, FieldIssue.INVALID_MAC)),
                errorsOf(alarm(mac = it)),
                it,
            )
        }
    }

    @Test
    fun blankFieldsAreRequired() {
        assertEquals(
            listOf(
                FieldError(DeviceField.NAME, FieldIssue.REQUIRED),
                FieldError(DeviceField.MAC_ADDRESS, FieldIssue.REQUIRED),
                FieldError(DeviceField.PASSWORD, FieldIssue.REQUIRED),
            ),
            errorsOf(alarm(name = "  ", mac = "", password = "")),
        )
        assertEquals(
            listOf(
                FieldError(DeviceField.NAME, FieldIssue.REQUIRED),
                FieldError(DeviceField.SERIAL, FieldIssue.REQUIRED),
                FieldError(DeviceField.USERNAME, FieldIssue.REQUIRED),
                FieldError(DeviceField.PASSWORD, FieldIssue.REQUIRED),
            ),
            errorsOf(video(name = "", serial = " ", username = "", password = "")),
        )
    }

    @Test
    fun invalidSerialIsRejected() {
        listOf("123456789012", "12345678901234", "SN1").forEach {
            assertEquals(
                listOf(FieldError(DeviceField.SERIAL, FieldIssue.INVALID_SERIAL)),
                errorsOf(video(serial = it)),
                it,
            )
        }
    }

    @Test
    fun validVideoIsTrimmed() {
        val draft = video(name = " Cam ", serial = " 1234567890123 ")
        val result = assertIs<ValidationResult.Valid>(DeviceValidator.validate(draft))

        assertEquals(video(name = "Cam", serial = "1234567890123"), result.draft)
    }

    @Test
    fun formatMacAddsColonsOnlyForValidMacs() {
        assertEquals("AA:BB:CC:DD:EE:FF", DeviceValidator.formatMac("aabbccddeeff"))
        assertEquals("AA:BB:CC:DD:EE:FF", DeviceValidator.formatMac("AA-BB-CC-DD-EE-FF"))
        assertEquals("xyz", DeviceValidator.formatMac("xyz"))
    }
}
