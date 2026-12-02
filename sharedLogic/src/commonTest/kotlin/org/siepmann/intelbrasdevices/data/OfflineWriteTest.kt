package org.siepmann.intelbrasdevices.data

import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import kotlinx.io.IOException
import org.siepmann.intelbrasdevices.data.local.DeviceEntity
import org.siepmann.intelbrasdevices.data.local.FakeDeviceDao
import org.siepmann.intelbrasdevices.data.local.FakePendingOperationDao
import org.siepmann.intelbrasdevices.data.local.OperationKind
import org.siepmann.intelbrasdevices.data.local.PendingOperationEntity
import org.siepmann.intelbrasdevices.data.remote.ApiConfig
import org.siepmann.intelbrasdevices.data.remote.DeviceApi
import org.siepmann.intelbrasdevices.data.remote.createHttpClient
import org.siepmann.intelbrasdevices.domain.DeviceDraft
import org.siepmann.intelbrasdevices.domain.DeviceType
import org.siepmann.intelbrasdevices.domain.SyncState
import org.siepmann.intelbrasdevices.domain.WriteOutcome
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class OfflineWriteTest {
    private var dao = FakeDeviceDao()
    private val pending = FakePendingOperationDao()
    private val draft = DeviceDraft.Alarm("Casa", "AABBCCDDEEFF", "1234")
    private val synced = DeviceEntity("a1", DeviceType.ALARM, "Casa", macAddress = "AABBCCDDEEFF", password = "1234")

    private fun makeSUT(initial: List<DeviceEntity> = emptyList()): LocalFirstDeviceRepository {
        dao = FakeDeviceDao(initial)
        val engine = MockEngine { throw IOException("offline") }
        val api = DeviceApi(createHttpClient(ApiConfig("http://localhost", "t"), engine))
        var next = 0
        return LocalFirstDeviceRepository(api, dao, PendingOperationQueue(pending) { 1_000L }, { "id${++next}" })
    }

    private fun kinds() = pending.operations.map { it.kind }

    @Test
    fun createOfflineStoresPendingDeviceWithLocalIdAndEnqueues() =
        runTest {
            val outcome = makeSUT().create(draft)

            assertEquals(WriteOutcome.QUEUED, outcome)
            val device = dao.devices.single()
            assertEquals("local-id1", device.id)
            assertEquals(SyncState.PENDING, device.syncState)
            val operation = pending.operations.single()
            assertEquals(OperationKind.CREATE, operation.kind)
            assertEquals("local-id1", operation.deviceId)
            assertEquals(1_000L, operation.createdAt)
            assertEquals(0, operation.attempts)
        }

    @Test
    fun updateOfflineKeepsFavoriteAndMarksPending() =
        runTest {
            val sut = makeSUT(listOf(synced.copy(isFavorite = true)))

            val outcome = sut.update("a1", DeviceDraft.Alarm("Casa nova", "AABBCCDDEEFF", "1234"))

            assertEquals(WriteOutcome.QUEUED, outcome)
            val device = dao.devices.single()
            assertEquals("Casa nova", device.name)
            assertTrue(device.isFavorite)
            assertEquals(SyncState.PENDING, device.syncState)
            assertEquals(listOf(OperationKind.UPDATE), kinds())
        }

    @Test
    fun updatingTwiceOfflineKeepsASingleOperation() =
        runTest {
            val sut = makeSUT(listOf(synced))

            sut.update("a1", DeviceDraft.Alarm("Um", "AABBCCDDEEFF", "1234"))
            sut.update("a1", DeviceDraft.Alarm("Dois", "AABBCCDDEEFF", "1234"))

            assertEquals(listOf(OperationKind.UPDATE), kinds())
            assertEquals("Dois", dao.devices.single().name)
        }

    @Test
    fun editingAPendingCreateKeepsItAsCreate() =
        runTest {
            val sut = makeSUT()
            sut.create(draft)

            sut.update("local-id1", DeviceDraft.Alarm("Editada", "AABBCCDDEEFF", "1234"))

            assertEquals(listOf(OperationKind.CREATE), kinds())
            assertEquals("Editada", dao.devices.single().name)
        }

    @Test
    fun deleteOfflineRemovesLocallyAndEnqueuesDelete() =
        runTest {
            val sut = makeSUT(listOf(synced))

            val outcome = sut.delete("a1", DeviceType.ALARM)

            assertEquals(WriteOutcome.QUEUED, outcome)
            assertTrue(dao.devices.isEmpty())
            assertEquals(listOf(OperationKind.DELETE), kinds())
            assertEquals(DeviceType.ALARM, pending.operations.single().deviceType)
        }

    @Test
    fun deletingAfterOfflineUpdateReplacesTheUpdate() =
        runTest {
            val sut = makeSUT(listOf(synced))
            sut.update("a1", DeviceDraft.Alarm("Nova", "AABBCCDDEEFF", "1234"))

            sut.delete("a1", DeviceType.ALARM)

            assertEquals(listOf(OperationKind.DELETE), kinds())
        }

    @Test
    fun createThenDeleteOfflineCancelEachOther() =
        runTest {
            val sut = makeSUT()
            sut.create(draft)

            val outcome = sut.delete("local-id1", DeviceType.ALARM)

            assertEquals(WriteOutcome.SYNCED, outcome)
            assertTrue(dao.devices.isEmpty())
            assertTrue(pending.operations.isEmpty())
        }

    @Test
    fun refreshKeepsPendingDevicesAndDoesNotBringBackOfflineDeletes() =
        runTest {
            val alarms = """{"data":[{"id":"a1","name":"Casa","macAddress":"AABBCCDDEEFF","password":"1234"}]}"""
            val engine =
                MockEngine { request ->
                    val body = if (request.url.encodedPath.contains("alarm")) alarms else """{"data":[]}"""
                    respond(body, HttpStatusCode.OK, headersOf(HttpHeaders.ContentType, "application/json"))
                }
            val api = DeviceApi(createHttpClient(ApiConfig("http://localhost", "t"), engine))
            dao = FakeDeviceDao(listOf(synced.copy(id = "local-x", syncState = SyncState.PENDING)))
            val sut = LocalFirstDeviceRepository(api, dao, PendingOperationQueue(pending), { "x" })
            pending.insert(
                PendingOperationEntity(
                    deviceId = "a1",
                    deviceType = DeviceType.ALARM,
                    kind = OperationKind.DELETE,
                    createdAt = 1L,
                ),
            )

            sut.refresh()

            assertEquals(listOf("local-x"), dao.devices.map { it.id })
        }
}
