package org.siepmann.intelbrasdevices.repository.local

import androidx.room.Room
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.siepmann.intelbrasdevices.models.DeviceType
import org.siepmann.intelbrasdevices.models.SyncState
import platform.Foundation.NSFileManager
import platform.Foundation.NSTemporaryDirectory
import platform.Foundation.NSUUID
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalForeignApi::class)
class PendingOperationDaoTest {
    private fun operation(
        deviceId: String,
        kind: OperationKind,
    ) = PendingOperationEntity(deviceId = deviceId, deviceType = DeviceType.ALARM, kind = kind, createdAt = 1L)

    private fun alarm(
        id: String,
        name: String,
        state: SyncState = SyncState.SYNCED,
    ) = DeviceEntity(id, DeviceType.ALARM, name, macAddress = "AABBCCDDEEFF", password = "1234", syncState = state)

    @Test
    fun queueSurvivesReopeningTheDatabase() =
        runTest {
            val path = NSTemporaryDirectory() + NSUUID().UUIDString + ".db"

            fun open() = Room.databaseBuilder<AppDatabase>(name = path).buildAppDatabase()

            val first = open()
            first.deviceDao().insert(alarm("local-1", "Casa", SyncState.PENDING))
            first.pendingOperationDao().insert(operation("local-1", OperationKind.CREATE))
            first.pendingOperationDao().insert(operation("a2", OperationKind.DELETE))
            first.close()

            val second = open()
            val operations = second.pendingOperationDao().getAll()
            val device = second.deviceDao().findById("local-1")
            second.close()
            NSFileManager.defaultManager.removeItemAtPath(path, null)

            assertEquals(listOf(OperationKind.CREATE, OperationKind.DELETE), operations.map { it.kind })
            assertEquals(listOf("local-1", "a2"), operations.map { it.deviceId })
            assertEquals(SyncState.PENDING, device?.syncState)
        }

    @Test
    fun serverSnapshotDoesNotTouchPendingDevices() =
        runTest {
            val db = Room.inMemoryDatabaseBuilder<AppDatabase>().buildAppDatabase()
            val dao = db.deviceDao()
            dao.insert(alarm("local-1", "Só local", SyncState.PENDING))
            dao.insert(alarm("a1", "Editado offline", SyncState.PENDING))
            dao.insert(alarm("a2", "Velho"))

            dao.replaceServerSnapshot(listOf(alarm("a1", "Nome do servidor"), alarm("a2", "Novo")))

            val devices = dao.observeAll().first().associateBy { it.id }
            db.close()
            assertEquals(setOf("local-1", "a1", "a2"), devices.keys)
            assertEquals("Editado offline", devices.getValue("a1").name)
            assertEquals("Novo", devices.getValue("a2").name)
        }

    @Test
    fun emptySnapshotKeepsPendingDevices() =
        runTest {
            val db = Room.inMemoryDatabaseBuilder<AppDatabase>().buildAppDatabase()
            val dao = db.deviceDao()
            dao.insert(alarm("local-1", "Só local", SyncState.PENDING))
            dao.insert(alarm("a2", "Sincronizado"))

            dao.replaceServerSnapshot(emptyList())

            val ids = dao.observeAll().first().map { it.id }
            db.close()
            assertEquals(listOf("local-1"), ids)
        }

    @Test
    fun updateLocalMarksDevicePendingAndKeepsFavorite() =
        runTest {
            val db = Room.inMemoryDatabaseBuilder<AppDatabase>().buildAppDatabase()
            val dao = db.deviceDao()
            dao.insert(alarm("a1", "Casa"))
            dao.setFavorite("a1", true)

            dao.updateLocal("a1", "Casa nova", "AABBCCDDEEFF", null, null, "9999")

            val device = dao.findById("a1")
            db.close()
            assertEquals("Casa nova", device?.name)
            assertEquals(SyncState.PENDING, device?.syncState)
            assertEquals(true, device?.isFavorite)
        }
}
