package org.siepmann.intelbrasdevices.repository.local

import androidx.room.Room
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.siepmann.intelbrasdevices.models.DeviceType
import kotlin.test.*

class DeviceDaoTest {
    private lateinit var db: AppDatabase
    private lateinit var dao: DeviceDao

    @BeforeTest
    fun setUp() {
        db = Room.inMemoryDatabaseBuilder<AppDatabase>().buildAppDatabase()
        dao = db.deviceDao()
    }

    @AfterTest
    fun tearDown() = db.close()

    private fun alarm(
        id: String,
        name: String,
    ) = DeviceEntity(id = id, type = DeviceType.ALARM, name = name, macAddress = "AA:BB", password = "1234")

    @Test
    fun insertedDevicesAreObservedSortedByName() =
        runTest {
            dao.upsertFromServer("2", DeviceType.ALARM, "beta", "AA:BB", null, null, "1234")
            dao.upsertFromServer("1", DeviceType.VIDEO, "Alfa", null, "SN1", "admin", "pw")

            val devices = dao.observeAll().first()

            assertEquals(listOf("1", "2"), devices.map { it.id })
            assertEquals(DeviceType.VIDEO, devices.first().type)
        }

    @Test
    fun observeByIdEmitsNullForUnknownId() =
        runTest {
            assertNull(dao.observeById("nope").first())
        }

    @Test
    fun deleteRemovesOnlyTheTargetDevice() =
        runTest {
            dao.replaceServerSnapshot(listOf(alarm("1", "A"), alarm("2", "B")))

            dao.delete("1")

            assertEquals(listOf("2"), dao.observeAll().first().map { it.id })
        }

    @Test
    fun favoriteSurvivesNewServerSync() =
        runTest {
            dao.replaceServerSnapshot(listOf(alarm("1", "A")))
            dao.setFavorite("1", true)

            dao.replaceServerSnapshot(listOf(alarm("1", "A renomeado")))

            val device = dao.observeById("1").first()
            assertEquals(true, device?.isFavorite)
            assertEquals("A renomeado", device?.name)
        }

    @Test
    fun deviceRemovedOnServerDisappearsAfterSync() =
        runTest {
            dao.replaceServerSnapshot(listOf(alarm("1", "A"), alarm("2", "B")))

            dao.replaceServerSnapshot(listOf(alarm("2", "B")))

            assertEquals(listOf("2"), dao.observeAll().first().map { it.id })
        }

    @Test
    fun emptyServerSnapshotClearsTable() =
        runTest {
            dao.replaceServerSnapshot(listOf(alarm("1", "A")))

            dao.replaceServerSnapshot(emptyList())

            assertEquals(emptyList(), dao.observeAll().first())
        }

    private suspend fun seedForFilters() {
        dao.replaceServerSnapshot(
            listOf(
                alarm("1", "Central Sala"),
                DeviceEntity("2", DeviceType.VIDEO, "Camera Garagem", serial = "SN-998", password = "pw"),
                DeviceEntity("3", DeviceType.VIDEO, "Camera Sala", serial = "SN-111", password = "pw"),
            ),
        )
        dao.setFavorite("3", true)
    }

    private suspend fun filtered(
        query: String = "",
        type: DeviceType? = null,
        onlyFavorites: Boolean = false,
    ) = dao.observeFiltered(query, type, onlyFavorites).first().map { it.id }

    @Test
    fun emptyQueryWithoutFiltersReturnsEverything() =
        runTest {
            seedForFilters()

            assertEquals(listOf("2", "3", "1"), filtered())
        }

    @Test
    fun queryMatchesNameMacAndSerialIgnoringCase() =
        runTest {
            seedForFilters()

            assertEquals(listOf("3", "1"), filtered(query = "sala"))
            assertEquals(listOf("1"), filtered(query = "aa:bb"))
            assertEquals(listOf("2"), filtered(query = "sn-998"))
        }

    @Test
    fun typeFilterRestrictsResults() =
        runTest {
            seedForFilters()

            assertEquals(listOf("1"), filtered(type = DeviceType.ALARM))
            assertEquals(listOf("2", "3"), filtered(type = DeviceType.VIDEO))
        }

    @Test
    fun favoritesFilterRestrictsResults() =
        runTest {
            seedForFilters()

            assertEquals(listOf("3"), filtered(onlyFavorites = true))
        }

    @Test
    fun queryTypeAndFavoritesCombine() =
        runTest {
            seedForFilters()

            assertEquals(listOf("3"), filtered("sala", DeviceType.VIDEO, onlyFavorites = true))
            assertEquals(emptyList(), filtered("garagem", DeviceType.VIDEO, onlyFavorites = true))
            assertEquals(emptyList(), filtered("sala", DeviceType.ALARM, onlyFavorites = true))
        }

    @Test
    fun macIsFoundWithOrWithoutSeparators() =
        runTest {
            dao.replaceServerSnapshot(
                listOf(
                    DeviceEntity("1", DeviceType.ALARM, "Casa", macAddress = "AABBCCDDEEFF", password = "1234"),
                    DeviceEntity("2", DeviceType.VIDEO, "Camera", serial = "SN-998", password = "pw"),
                ),
            )

            assertEquals(listOf("1"), filtered(query = "aa:bb:cc"))
            assertEquals(listOf("1"), filtered(query = "CC-DD"))
            assertEquals(listOf("1"), filtered(query = "bbccdd"))
            assertEquals(listOf("2"), filtered(query = "-"))
        }
}
