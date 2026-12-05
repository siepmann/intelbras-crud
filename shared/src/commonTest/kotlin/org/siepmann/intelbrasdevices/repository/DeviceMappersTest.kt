package org.siepmann.intelbrasdevices.repository

import org.siepmann.intelbrasdevices.models.Device
import org.siepmann.intelbrasdevices.models.DeviceDraft
import org.siepmann.intelbrasdevices.repository.remote.AlarmCentralBody
import org.siepmann.intelbrasdevices.repository.remote.AlarmCentralDto
import org.siepmann.intelbrasdevices.repository.remote.VideoDeviceBody
import org.siepmann.intelbrasdevices.repository.remote.VideoDeviceDto
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

class DeviceMappersTest {
    @Test
    fun alarmDtoBecomesAlarmDomainThroughEntity() {
        val entity = AlarmCentralDto("1", "Central", "AABBCCDDEEFF", "1234").toEntity()

        assertFalse(entity.isFavorite)
        assertEquals(Device.Alarm("1", "Central", false, "AABBCCDDEEFF", "1234"), entity.toDomain())
    }

    @Test
    fun videoDtoBecomesVideoDomainThroughEntity() {
        val entity = VideoDeviceDto("2", "Camera", "SN1", "admin", "pw").toEntity()

        assertEquals(Device.Video("2", "Camera", false, "SN1", "admin", "pw"), entity.toDomain())
    }

    @Test
    fun domainRoundTripKeepsFavorite() {
        val alarm = Device.Alarm("1", "Central", true, "AABBCCDDEEFF", "1234")
        val video = Device.Video("2", "Camera", true, "SN1", "admin", "pw")

        assertEquals(alarm, alarm.toEntity().toDomain())
        assertEquals(video, video.toEntity().toDomain())
    }

    @Test
    fun draftsBecomeRequestBodies() {
        assertEquals(
            AlarmCentralBody("Central", "AABBCCDDEEFF", "1234"),
            DeviceDraft.Alarm("Central", "AABBCCDDEEFF", "1234").toBody(),
        )
        assertEquals(
            VideoDeviceBody("Camera", "SN1", "admin", "pw"),
            DeviceDraft.Video("Camera", "SN1", "admin", "pw").toBody(),
        )
    }
}
