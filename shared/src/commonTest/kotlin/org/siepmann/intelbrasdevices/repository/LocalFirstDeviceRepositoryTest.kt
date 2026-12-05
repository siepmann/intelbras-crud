package org.siepmann.intelbrasdevices.repository

import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.siepmann.intelbrasdevices.di.ApiConfig
import org.siepmann.intelbrasdevices.models.Device
import org.siepmann.intelbrasdevices.models.DeviceError
import org.siepmann.intelbrasdevices.models.DeviceFilter
import org.siepmann.intelbrasdevices.models.DeviceType
import org.siepmann.intelbrasdevices.repository.local.DeviceEntity
import org.siepmann.intelbrasdevices.repository.local.FakeDeviceDao
import org.siepmann.intelbrasdevices.repository.local.FakePendingOperationDao
import org.siepmann.intelbrasdevices.repository.remote.DeviceApi
import org.siepmann.intelbrasdevices.repository.remote.createHttpClient
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class LocalFirstDeviceRepositoryTest {
    private val alarmsJson =
        """{"count":1,"data":[{"id":"a1","name":"Casa","macAddress":"AABBCCDDEEFF","password":"1234"}]}"""
    private val videosJson =
        """{"count":1,"data":[{"id":"v1","name":"Cam","serial":"S1","username":"admin","password":"pw"}]}"""

    private fun makeSUT(
        dao: FakeDeviceDao,
        videosStatus: HttpStatusCode = HttpStatusCode.OK,
    ): LocalFirstDeviceRepository {
        val engine =
            MockEngine { request ->
                val isAlarm = request.url.encodedPath.endsWith("alarm-centrals")
                respond(
                    content = if (isAlarm) alarmsJson else videosJson,
                    status = if (isAlarm) HttpStatusCode.OK else videosStatus,
                    headers = headersOf(HttpHeaders.ContentType, "application/json"),
                )
            }
        val api = DeviceApi(createHttpClient(ApiConfig("http://localhost", "token"), engine))
        return LocalFirstDeviceRepository(api, dao, PendingOperationQueue(FakePendingOperationDao()))
    }

    private val cached =
        DeviceEntity("old", DeviceType.ALARM, "Antigo", macAddress = "112233445566", password = "1234")

    @Test
    fun refreshStoresBothListsAndUiObservesTheDatabase() =
        runTest {
            val dao = FakeDeviceDao()
            val sut = makeSUT(dao)

            sut.refresh()

            val devices = sut.observeDevices().first()
            assertEquals(setOf("a1", "v1"), devices.map { it.id }.toSet())
            assertEquals(Device.Video("v1", "Cam", false, "S1", "admin", "pw"), sut.observeDevice("v1").first())
        }

    @Test
    fun refreshRemovesDevicesThatDisappearedFromServer() =
        runTest {
            val dao = FakeDeviceDao(listOf(cached))

            makeSUT(dao).refresh()

            assertEquals(setOf("a1", "v1"), dao.devices.map { it.id }.toSet())
        }

    @Test
    fun failedRefreshKeepsLocalDataUntouched() =
        runTest {
            val dao = FakeDeviceDao(listOf(cached))
            val sut = makeSUT(dao, videosStatus = HttpStatusCode.InternalServerError)

            assertFailsWith<DeviceError.Unknown> { sut.refresh() }

            assertEquals(listOf(cached), dao.devices)
            assertEquals(listOf("old"), sut.observeDevices().first().map { it.id })
        }

    @Test
    fun unauthorizedRefreshSurfacesDomainError() =
        runTest {
            val sut = makeSUT(FakeDeviceDao(), videosStatus = HttpStatusCode.Unauthorized)

            assertFailsWith<DeviceError.Unauthorized> { sut.refresh() }
        }

    @Test
    fun filtersAreTranslatedToDaoQuery() =
        runTest {
            val dao = FakeDeviceDao()
            val sut = makeSUT(dao)
            sut.refresh()
            dao.setFavorite("v1", true)

            assertEquals(listOf("v1"), sut.observeDevices(filter = DeviceFilter.VIDEO).first().map { it.id })
            assertEquals(listOf("a1"), sut.observeDevices(filter = DeviceFilter.ALARM).first().map { it.id })
            assertEquals(listOf("v1"), sut.observeDevices(filter = DeviceFilter.FAVORITES).first().map { it.id })
            assertEquals(listOf("a1"), sut.observeDevices(query = " casa ").first().map { it.id })
        }
}
