package org.siepmann.intelbrasdevices.repository

import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.request.HttpRequestData
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.content.TextContent
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import org.siepmann.intelbrasdevices.di.ApiConfig
import org.siepmann.intelbrasdevices.models.DeviceDraft
import org.siepmann.intelbrasdevices.models.DeviceError
import org.siepmann.intelbrasdevices.models.DeviceField
import org.siepmann.intelbrasdevices.models.DeviceType
import org.siepmann.intelbrasdevices.repository.local.DeviceEntity
import org.siepmann.intelbrasdevices.repository.local.FakeDeviceDao
import org.siepmann.intelbrasdevices.repository.local.FakePendingOperationDao
import org.siepmann.intelbrasdevices.repository.remote.DeviceApi
import org.siepmann.intelbrasdevices.repository.remote.createHttpClient
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class DeviceRepositoryWriteTest {
    private val requests = mutableListOf<HttpRequestData>()
    private val alarmDraft = DeviceDraft.Alarm("Casa novo", "AABBCCDDEEFF", "1234")
    private val alarmEntity =
        DeviceEntity("a1", DeviceType.ALARM, "Casa", macAddress = "AABBCCDDEEFF", password = "1234")
    private val alarmJson = """{"id":"a1","name":"Casa novo","macAddress":"AABBCCDDEEFF","password":"1234"}"""

    private val normalizedBody = """{"name":"Casa novo","macAddress":"AABBCCDDEEFF","password":"1234"}"""

    private fun makeSUT(
        dao: FakeDeviceDao,
        status: HttpStatusCode = HttpStatusCode.OK,
        body: String = alarmJson,
    ): LocalFirstDeviceRepository {
        val engine =
            MockEngine { request ->
                requests += request
                respond(body, status, headersOf(HttpHeaders.ContentType, "application/json"))
            }
        return LocalFirstDeviceRepository(
            DeviceApi(createHttpClient(ApiConfig("http://localhost", "t"), engine)),
            dao,
            PendingOperationQueue(FakePendingOperationDao()),
        )
    }

    @Test
    fun createPostsToApiThenStoresResult() =
        runTest {
            val dao = FakeDeviceDao()

            makeSUT(dao).create(alarmDraft)

            assertEquals(HttpMethod.Post, requests.single().method)
            assertEquals(listOf("a1"), dao.devices.map { it.id })
            assertEquals("Casa novo", dao.devices.single().name)
        }

    @Test
    fun createFailureStoresNothing() =
        runTest {
            val dao = FakeDeviceDao()
            val sut = makeSUT(dao, HttpStatusCode.InternalServerError)

            assertFailsWith<DeviceError.Unknown> { sut.create(alarmDraft) }

            assertTrue(dao.devices.isEmpty())
        }

    @Test
    fun conflictOnAlarmReportsMacAddressField() =
        runTest {
            val sut = makeSUT(FakeDeviceDao(), HttpStatusCode.Conflict)

            val error =
                assertFailsWith<DeviceError.Conflict> { sut.create(alarmDraft) }

            assertEquals(DeviceField.MAC_ADDRESS, error.field)
        }

    @Test
    fun conflictOnVideoReportsSerialField() =
        runTest {
            val sut = makeSUT(FakeDeviceDao(), HttpStatusCode.Conflict)

            val error = assertFailsWith<DeviceError.Conflict> { sut.create(DeviceDraft.Video("x", "S1", "u", "p")) }

            assertEquals(DeviceField.SERIAL, error.field)
        }

    @Test
    fun updatePatchesApiAndKeepsLocalFavorite() =
        runTest {
            val dao = FakeDeviceDao(listOf(alarmEntity.copy(isFavorite = true)))

            makeSUT(dao).update("a1", alarmDraft)

            assertEquals(HttpMethod.Patch, requests.single().method)
            assertEquals("/alarm-centrals/a1", requests.single().url.encodedPath)
            assertEquals("Casa novo", dao.devices.single().name)
            assertTrue(dao.devices.single().isFavorite)
        }

    @Test
    fun updateFailureKeepsOldData() =
        runTest {
            val dao = FakeDeviceDao(listOf(alarmEntity))
            val sut = makeSUT(dao, HttpStatusCode.NotFound)

            assertFailsWith<DeviceError.NotFound> {
                sut.update(
                    "a1",
                    DeviceDraft.Alarm("Outro", "AABBCCDDEEFF", "1234"),
                )
            }

            assertEquals(listOf(alarmEntity), dao.devices)
        }

    @Test
    fun deleteCallsApiThenRemovesLocally() =
        runTest {
            val dao = FakeDeviceDao(listOf(alarmEntity))

            makeSUT(dao, HttpStatusCode.NoContent, "").delete("a1", DeviceType.ALARM)

            assertEquals(HttpMethod.Delete, requests.single().method)
            assertTrue(dao.devices.isEmpty())
        }

    @Test
    fun deleteWhenServerReturns404KeepsLocalDevice() =
        runTest {
            val dao = FakeDeviceDao(listOf(alarmEntity))
            val sut = makeSUT(dao, HttpStatusCode.NotFound)

            assertFailsWith<DeviceError.NotFound> { sut.delete("a1", DeviceType.ALARM) }

            assertEquals(listOf(alarmEntity), dao.devices)
        }

    @Test
    fun deleteFailureKeepsLocalDevice() =
        runTest {
            val dao = FakeDeviceDao(listOf(alarmEntity))
            val sut = makeSUT(dao, HttpStatusCode.InternalServerError)

            assertFailsWith<DeviceError.Unknown> { sut.delete("a1", DeviceType.ALARM) }

            assertEquals(listOf(alarmEntity), dao.devices)
        }

    @Test
    fun setFavoriteOnlyTouchesDatabase() =
        runTest {
            val dao = FakeDeviceDao(listOf(alarmEntity))

            makeSUT(dao).setFavorite("a1", true)

            assertTrue(requests.isEmpty())
            assertTrue(dao.devices.single().isFavorite)
        }

    @Test
    fun createSendsNormalizedData() =
        runTest {
            makeSUT(FakeDeviceDao()).create(DeviceDraft.Alarm("  Casa novo ", "aa:bb:cc:dd:ee:ff", "1234"))

            assertEquals(normalizedBody, (requests.single().body as TextContent).text)
        }

    @Test
    fun updateSendsNormalizedData() =
        runTest {
            val sut = makeSUT(FakeDeviceDao(listOf(alarmEntity)))

            sut.update("a1", DeviceDraft.Alarm(" Casa novo", "aa-bb-cc-dd-ee-ff", "1234"))

            assertEquals(normalizedBody, (requests.single().body as TextContent).text)
        }
}
