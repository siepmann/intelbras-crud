package org.siepmann.intelbrasdevices.data

import org.siepmann.intelbrasdevices.data.local.DeviceEntity
import org.siepmann.intelbrasdevices.data.remote.AlarmCentralBody
import org.siepmann.intelbrasdevices.data.remote.AlarmCentralDto
import org.siepmann.intelbrasdevices.data.remote.VideoDeviceBody
import org.siepmann.intelbrasdevices.data.remote.VideoDeviceDto
import org.siepmann.intelbrasdevices.domain.Device
import org.siepmann.intelbrasdevices.domain.DeviceDraft
import org.siepmann.intelbrasdevices.domain.DeviceType

// O servidor não conhece favoritos: entidades vindas da API sempre começam com `isFavorite = false`
// (o upsert do DAO preserva o valor local).
fun AlarmCentralDto.toEntity() =
    DeviceEntity(id = id, type = DeviceType.ALARM, name = name, macAddress = macAddress, password = password)

fun VideoDeviceDto.toEntity() =
    DeviceEntity(
        id = id,
        type = DeviceType.VIDEO,
        name = name,
        serial = serial,
        username = username,
        password = password,
    )

fun DeviceEntity.toDomain(): Device =
    when (type) {
        DeviceType.ALARM ->
            Device.Alarm(
                id = id,
                name = name,
                isFavorite = isFavorite,
                macAddress = macAddress.orEmpty(),
                password = password,
            )
        DeviceType.VIDEO ->
            Device.Video(
                id = id,
                name = name,
                isFavorite = isFavorite,
                serial = serial.orEmpty(),
                username = username.orEmpty(),
                password = password,
            )
    }

fun Device.toEntity(): DeviceEntity =
    when (this) {
        is Device.Alarm ->
            DeviceEntity(
                id,
                DeviceType.ALARM,
                name,
                macAddress = macAddress,
                password = password,
                isFavorite = isFavorite,
            )
        is Device.Video ->
            DeviceEntity(
                id = id,
                type = DeviceType.VIDEO,
                name = name,
                serial = serial,
                username = username,
                password = password,
                isFavorite = isFavorite,
            )
    }

fun DeviceDraft.Alarm.toBody() = AlarmCentralBody(name = name, macAddress = macAddress, password = password)

fun DeviceDraft.Video.toBody() = VideoDeviceBody(name = name, serial = serial, username = username, password = password)
