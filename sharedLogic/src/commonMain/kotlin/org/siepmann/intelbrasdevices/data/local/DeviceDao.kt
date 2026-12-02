package org.siepmann.intelbrasdevices.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow
import org.siepmann.intelbrasdevices.domain.DeviceType

@Dao
interface DeviceDao {
    @Query("SELECT * FROM devices ORDER BY name COLLATE NOCASE")
    fun observeAll(): Flow<List<DeviceEntity>>

    @Query("SELECT * FROM devices WHERE id = :id")
    fun observeById(id: String): Flow<DeviceEntity?>

    /** Insere ou atualiza os dados do servidor preservando `is_favorite`. */
    @Query(
        """
        INSERT INTO devices (id, type, name, mac_address, serial, username, password, is_favorite)
        VALUES (:id, :type, :name, :macAddress, :serial, :username, :password, 0)
        ON CONFLICT(id) DO UPDATE SET
            type = excluded.type,
            name = excluded.name,
            mac_address = excluded.mac_address,
            serial = excluded.serial,
            username = excluded.username,
            password = excluded.password
        """,
    )
    suspend fun upsertFromServer(
        id: String,
        type: DeviceType,
        name: String,
        macAddress: String?,
        serial: String?,
        username: String?,
        password: String,
    )

    @Query("DELETE FROM devices WHERE id NOT IN (:keepIds)")
    suspend fun deleteAllExcept(keepIds: List<String>)

    @Query("DELETE FROM devices")
    suspend fun deleteAll()

    @Query("DELETE FROM devices WHERE id = :id")
    suspend fun delete(id: String)

    @Query("UPDATE devices SET is_favorite = :favorite WHERE id = :id")
    suspend fun setFavorite(
        id: String,
        favorite: Boolean,
    )

    @Transaction
    suspend fun replaceServerSnapshot(devices: List<DeviceEntity>) {
        if (devices.isEmpty()) deleteAll() else deleteAllExcept(devices.map { it.id })
        devices.forEach {
            upsertFromServer(it.id, it.type, it.name, it.macAddress, it.serial, it.username, it.password)
        }
    }
}
