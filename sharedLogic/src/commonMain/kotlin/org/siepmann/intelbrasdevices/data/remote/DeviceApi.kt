package org.siepmann.intelbrasdevices.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.patch
import io.ktor.client.request.post
import io.ktor.client.request.setBody

class DeviceApi(
    private val client: HttpClient,
) {
    suspend fun alarms(): List<AlarmCentralDto> =
        client.get("alarm-centrals").body<ListResponse<AlarmCentralDto>>().data

    suspend fun videos(): List<VideoDeviceDto> = client.get("video-devices").body<ListResponse<VideoDeviceDto>>().data

    suspend fun createAlarm(body: AlarmCentralBody): AlarmCentralDto =
        client.post("alarm-centrals") { setBody(body) }.body()

    suspend fun createVideo(body: VideoDeviceBody): VideoDeviceDto =
        client.post("video-devices") { setBody(body) }.body()

    suspend fun updateAlarm(
        id: String,
        body: AlarmCentralBody,
    ): AlarmCentralDto = client.patch("alarm-centrals/$id") { setBody(body) }.body()

    suspend fun updateVideo(
        id: String,
        body: VideoDeviceBody,
    ): VideoDeviceDto = client.patch("video-devices/$id") { setBody(body) }.body()

    suspend fun deleteAlarm(id: String) {
        client.delete("alarm-centrals/$id")
    }

    suspend fun deleteVideo(id: String) {
        client.delete("video-devices/$id")
    }
}
