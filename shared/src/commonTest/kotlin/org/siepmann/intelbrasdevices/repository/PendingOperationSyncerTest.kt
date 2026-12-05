package org.siepmann.intelbrasdevices.repository

import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandleScope
import io.ktor.client.engine.mock.respond
import io.ktor.client.request.HttpRequestData
import io.ktor.client.request.HttpResponseData
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlinx.io.IOException
import org.siepmann.intelbrasdevices.di.ApiConfig
import org.siepmann.intelbrasdevices.models.Device
import org.siepmann.intelbrasdevices.models.DeviceDraft
import org.siepmann.intelbrasdevices.models.DeviceFilter
import org.siepmann.intelbrasdevices.models.DeviceType
import org.siepmann.intelbrasdevices.models.SyncState
import org.siepmann.intelbrasdevices.repository.local.*
import org.siepmann.intelbrasdevices.repository.remote.DeviceApi
import org.siepmann.intelbrasdevices.repository.remote.createHttpClient
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class PendingOperationSyncerTest {
    private val dao = FakeDeviceDao()
    private val operations = FakePendingOperationDao()
    private val online = MutableStateFlow(false)
    private val requests = mutableListOf<String>()
    private val repository = RefreshCounter()
    private val queue = PendingOperationQueue(operations) { 1L }
    private val alarmJson = """{"id":"srv1","name":"Casa","macAddress":"AABBCCDDEEFF","password":"1234"}"""

    private class RefreshCounter : DeviceRepository {
        var refreshes = 0

        override suspend fun refresh() {
            refreshes++
        }

        override fun observeDevices(
            query: String,
            filter: DeviceFilter,
        ): Flow<List<Device>> = emptyFlow()

        override fun observeDevice(id: String): Flow<Device?> = emptyFlow()

        override suspend fun create(draft: DeviceDraft): WriteOutcome = error("unused")

        override suspend fun update(
            id: String,
            draft: DeviceDraft,
        ): WriteOutcome = error("unused")

        override suspend fun delete(
            id: String,
            type: DeviceType,
        ): WriteOutcome = error("unused")

        override suspend fun setFavorite(
            id: String,
            favorite: Boolean,
        ) = Unit
    }

    private fun makeSUT(
        scope: kotlinx.coroutines.CoroutineScope = kotlinx.coroutines.CoroutineScope(UnconfinedTestDispatcher()),
        respond: suspend MockRequestHandleScope.(HttpRequestData) -> HttpResponseData = { respondJson(alarmJson) },
    ): PendingOperationSyncer {
        val engine =
            MockEngine { request ->
                requests += "${request.method.value} ${request.url.encodedPath}"
                respond(request)
            }
        val api = DeviceApi(createHttpClient(ApiConfig("http://localhost", "t"), engine))
        val monitor =
            object : ConnectivityMonitor {
                override val isOnline: Flow<Boolean> = online
            }
        return PendingOperationSyncer(
            api,
            dao,
            operations,
            queue,
            monitor,
            repository,
            scope,
        )
    }

    private fun MockRequestHandleScope.respondJson(
        body: String,
        status: HttpStatusCode = HttpStatusCode.OK,
    ) = respond(body, status, headersOf(HttpHeaders.ContentType, "application/json"))

    private val local =
        DeviceEntity(
            "local-1",
            DeviceType.ALARM,
            "Casa",
            macAddress = "AABBCCDDEEFF",
            password = "1234",
            isFavorite = true,
            syncState = SyncState.PENDING,
        )

    private suspend fun enqueue(
        kind: OperationKind,
        deviceId: String,
        type: DeviceType = DeviceType.ALARM,
    ) = operations.insert(PendingOperationEntity(deviceId = deviceId, deviceType = type, kind = kind, createdAt = 1L))

    @Test
    fun createReplacesLocalIdWithServerIdKeepingFavorite() =
        runTest {
            dao.insert(local)
            enqueue(OperationKind.CREATE, "local-1")

            val report = makeSUT().syncNow()

            assertEquals(SyncReport(synced = 1, failed = 0), report)
            val device = dao.devices.single()
            assertEquals("srv1", device.id)
            assertEquals(SyncState.SYNCED, device.syncState)
            assertTrue(device.isFavorite)
            assertTrue(operations.operations.isEmpty())
            assertEquals(1, repository.refreshes)
        }

    @Test
    fun drainsInOrderOfEnqueueing() =
        runTest {
            dao.insert(local)
            dao.insert(local.copy(id = "a2", syncState = SyncState.PENDING))
            enqueue(OperationKind.CREATE, "local-1")
            enqueue(OperationKind.UPDATE, "a2")
            enqueue(OperationKind.DELETE, "a3")

            makeSUT().syncNow()

            assertEquals(
                listOf("POST /alarm-centrals", "PATCH /alarm-centrals/a2", "DELETE /alarm-centrals/a3"),
                requests,
            )
        }

    @Test
    fun stopsWithoutLosingAnythingWhenOffline() =
        runTest {
            dao.insert(local)
            enqueue(OperationKind.CREATE, "local-1")
            enqueue(OperationKind.DELETE, "a3")

            val report = makeSUT { throw IOException("offline") }.syncNow()

            assertEquals(SyncReport(0, 0), report)
            assertEquals(2, operations.operations.size)
            assertEquals(1, requests.size)
            assertEquals(0, repository.refreshes)
        }

    @Test
    fun conflictBecomesVisibleFailureAndDoesNotBlockTheNext() =
        runTest {
            dao.insert(local)
            enqueue(OperationKind.CREATE, "local-1")
            enqueue(OperationKind.DELETE, "a3")
            val sut =
                makeSUT { request ->
                    if (request.method ==
                        HttpMethod.Post
                    ) {
                        respondJson("{}", HttpStatusCode.Conflict)
                    } else {
                        respondJson("{}")
                    }
                }

            val report = sut.syncNow()

            assertEquals(SyncReport(synced = 1, failed = 1), report)
            assertEquals(SyncState.FAILED, dao.devices.single().syncState)
            assertEquals(OperationFailure.CONFLICT, operations.operations.single().failure)
        }

    @Test
    fun failedOperationsAreNotSentAgainAutomatically() =
        runTest {
            dao.insert(local.copy(syncState = SyncState.FAILED))
            val id = enqueue(OperationKind.CREATE, "local-1")
            operations.setFailure(id, OperationFailure.CONFLICT)

            makeSUT().syncNow()

            assertTrue(requests.isEmpty())
        }

    @Test
    fun unexpectedErrorIsRetriedUntilAttemptLimit() =
        runTest {
            dao.insert(local)
            enqueue(OperationKind.CREATE, "local-1")
            val sut = makeSUT { respondJson("{}", HttpStatusCode.InternalServerError) }

            repeat(PendingOperationSyncer.MAX_ATTEMPTS - 1) {
                assertEquals(SyncReport(0, 0), sut.syncNow())
                assertEquals(SyncState.PENDING, dao.devices.single().syncState)
            }
            val last = sut.syncNow()

            assertEquals(SyncReport(0, 1), last)
            assertEquals(SyncState.FAILED, dao.devices.single().syncState)
            assertEquals(OperationFailure.REJECTED, operations.operations.single().failure)
        }

    @Test
    fun failedDeleteIsDroppedSoRefreshBringsTheDeviceBack() =
        runTest {
            enqueue(OperationKind.DELETE, "a3")

            val report = makeSUT { respondJson("{}", HttpStatusCode.Conflict) }.syncNow()

            assertEquals(SyncReport(0, 1), report)
            assertTrue(operations.operations.isEmpty())
            assertEquals(1, repository.refreshes)
        }

    @Test
    fun deleteOfAlreadyRemovedDeviceCountsAsDone() =
        runTest {
            enqueue(OperationKind.DELETE, "a3")

            val report = makeSUT { respondJson("{}", HttpStatusCode.NotFound) }.syncNow()

            assertEquals(SyncReport(1, 0), report)
            assertTrue(operations.operations.isEmpty())
        }

    @Test
    fun operationWithoutItsRowIsDiscardedWithoutRequest() =
        runTest {
            enqueue(OperationKind.CREATE, "local-gone")

            val report = makeSUT().syncNow()

            assertEquals(SyncReport(0, 0), report)
            assertTrue(operations.operations.isEmpty())
            assertTrue(requests.isEmpty())
        }

    @Test
    fun editMadeWhileCreateWasInFlightIsKeptAndQueued() =
        runTest {
            dao.insert(local)
            enqueue(OperationKind.CREATE, "local-1")
            val sut =
                makeSUT {
                    dao.insert(local.copy(name = "Editada"))
                    respondJson(alarmJson)
                }

            sut.syncNow()

            val device = dao.devices.single()
            assertEquals("srv1", device.id)
            assertEquals("Editada", device.name)
            assertEquals(listOf(OperationKind.UPDATE), operations.operations.map { it.kind })
            assertEquals("srv1", operations.operations.single().deviceId)
        }

    @Test
    fun retryPutsFailureBackAndSendsIt() =
        runTest {
            dao.insert(local.copy(syncState = SyncState.FAILED))
            val id = enqueue(OperationKind.CREATE, "local-1")
            operations.setFailure(id, OperationFailure.CONFLICT)

            makeSUT().retry("local-1")

            assertEquals("srv1", dao.devices.single().id)
            assertTrue(operations.operations.isEmpty())
        }

    @Test
    fun discardingFailedCreateRemovesTheLocalDevice() =
        runTest {
            dao.insert(local.copy(syncState = SyncState.FAILED))
            enqueue(OperationKind.CREATE, "local-1")

            makeSUT().discard("local-1")

            assertTrue(dao.devices.isEmpty())
            assertTrue(operations.operations.isEmpty())
        }

    @Test
    fun discardingFailedUpdateLetsRefreshRestoreServerData() =
        runTest {
            dao.insert(local.copy(id = "a1", syncState = SyncState.FAILED))
            enqueue(OperationKind.UPDATE, "a1")

            makeSUT().discard("a1")

            assertEquals(SyncState.SYNCED, dao.devices.single().syncState)
            assertTrue(operations.operations.isEmpty())
            assertEquals(1, repository.refreshes)
        }

    @Test
    fun summaryCountsPendingAndFailedOperations() =
        runTest {
            enqueue(OperationKind.CREATE, "local-1")
            enqueue(OperationKind.DELETE, "a3")
            val failedId = enqueue(OperationKind.UPDATE, "a2")
            operations.setFailure(failedId, OperationFailure.CONFLICT)

            assertEquals(SyncSummary(pending = 2, failed = 1), makeSUT().observeSummary().first())
        }

    @Test
    fun startSyncsWhenConnectionReturns() =
        runTest {
            dao.insert(local)
            enqueue(OperationKind.CREATE, "local-1")
            val sut = makeSUT(kotlinx.coroutines.CoroutineScope(UnconfinedTestDispatcher(testScheduler)))
            sut.start()
            assertTrue(requests.isEmpty())

            online.value = true
            // O MockEngine roda fora do dispatcher de teste.
            withContext(Dispatchers.Default) {
                withTimeout(5_000) { while (operations.operations.isNotEmpty()) delay(10) }
            }

            assertEquals(listOf("POST /alarm-centrals"), requests)
            assertEquals("srv1", dao.devices.single().id)
        }

    @Test
    fun reconnectionIsSignalledAfterTheQueueIsSent() =
        runTest {
            dao.insert(local)
            enqueue(OperationKind.CREATE, "local-1")
            val sut = makeSUT(kotlinx.coroutines.CoroutineScope(UnconfinedTestDispatcher(testScheduler)))
            var pendingWhenSignalled: Int? = null
            val collector =
                launch(UnconfinedTestDispatcher(testScheduler)) {
                    sut.observeReconnections().collect { pendingWhenSignalled = operations.operations.size }
                }
            sut.start()

            online.value = true
            withContext(Dispatchers.Default) {
                withTimeout(5_000) { while (pendingWhenSignalled == null) delay(10) }
            }

            assertEquals(0, pendingWhenSignalled)
            collector.cancel()
        }

    @Test
    fun connectionPresentAtStartIsNotAReconnection() =
        runTest {
            online.value = true
            val sut = makeSUT(kotlinx.coroutines.CoroutineScope(UnconfinedTestDispatcher(testScheduler)))
            var signals = 0
            val collector =
                launch(UnconfinedTestDispatcher(testScheduler)) { sut.observeReconnections().collect { signals++ } }

            sut.start()
            withContext(Dispatchers.Default) { delay(100) }

            assertEquals(0, signals)
            collector.cancel()
        }

    @Test
    fun editMadeWhileUpdateWasInFlightStaysQueued() =
        runTest {
            val row = local.copy(id = "srv1")
            dao.insert(row)
            enqueue(OperationKind.UPDATE, "srv1")
            val sut =
                makeSUT {
                    dao.insert(row.copy(name = "Editada"))
                    respondJson(alarmJson)
                }

            val report = sut.syncNow()

            assertEquals(SyncReport(synced = 0, failed = 0), report)
            assertEquals("Editada", dao.devices.single().name)
            assertEquals(SyncState.PENDING, dao.devices.single().syncState)
            assertEquals(listOf("srv1"), operations.operations.map { it.deviceId })
        }

    @Test
    fun writeQueuedWhileOnlineIsSentRightAway() =
        runTest {
            online.value = true
            val sut = makeSUT(kotlinx.coroutines.CoroutineScope(UnconfinedTestDispatcher(testScheduler)))
            sut.start()
            dao.insert(local)
            enqueue(OperationKind.CREATE, "local-1")

            queue.requestSend()
            // O MockEngine roda fora do dispatcher de teste.
            withContext(Dispatchers.Default) {
                withTimeout(5_000) { while (operations.operations.isNotEmpty()) delay(10) }
            }

            assertEquals(listOf("POST /alarm-centrals"), requests)
        }

    @Test
    fun writeQueuedWhileOfflineWaitsForTheConnection() =
        runTest {
            val sut = makeSUT(kotlinx.coroutines.CoroutineScope(UnconfinedTestDispatcher(testScheduler)))
            sut.start()
            dao.insert(local)
            enqueue(OperationKind.CREATE, "local-1")

            queue.requestSend()

            assertTrue(requests.isEmpty())
            assertEquals(1, operations.operations.size)
        }
}
