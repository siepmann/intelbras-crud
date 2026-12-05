package org.siepmann.intelbrasdevices.repository.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow
import org.siepmann.intelbrasdevices.models.DeviceType
import org.siepmann.intelbrasdevices.models.SyncState

@Dao
interface DeviceDao {
    @Query("SELECT * FROM devices ORDER BY name COLLATE NOCASE")
    fun observeAll(): Flow<List<DeviceEntity>>

    /**
     * Busca por nome, MAC (com ou sem separadores) ou serial, sem diferenciar maiúsculas, com filtro opcional
     * de tipo (`null` = todos) e de favoritos.
     */
    @Query(
        """
        SELECT * FROM devices
        WHERE (name LIKE '%' || :query || '%'
            OR mac_address LIKE '%' || :query || '%'
            OR serial LIKE '%' || :query || '%'
            OR (REPLACE(REPLACE(:query, ':', ''), '-', '') != ''
                AND REPLACE(REPLACE(mac_address, ':', ''), '-', '')
                    LIKE '%' || REPLACE(REPLACE(:query, ':', ''), '-', '') || '%'))
          AND (:type IS NULL OR type = :type)
          AND (:onlyFavorites = 0 OR is_favorite = 1)
        ORDER BY name COLLATE NOCASE
        """,
    )
    fun observeFiltered(
        query: String,
        type: DeviceType?,
        onlyFavorites: Boolean,
    ): Flow<List<DeviceEntity>>

    @Query("SELECT * FROM devices WHERE id = :id")
    fun observeById(id: String): Flow<DeviceEntity?>

    @Query("SELECT * FROM devices WHERE id = :id")
    suspend fun findById(id: String): DeviceEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: DeviceEntity)

    /** Grava uma edição feita offline e marca o dispositivo como pendente. */
    @Query(
        """
        UPDATE devices SET name = :name, mac_address = :macAddress, serial = :serial,
            username = :username, password = :password, sync_state = 'PENDING'
        WHERE id = :id
        """,
    )
    suspend fun updateLocal(
        id: String,
        name: String,
        macAddress: String?,
        serial: String?,
        username: String?,
        password: String,
    )

    @Query("UPDATE devices SET sync_state = :state WHERE id = :id")
    suspend fun setSyncState(
        id: String,
        state: SyncState,
    )

    /** Insere ou atualiza os dados do servidor preservando `is_favorite`; linhas pendentes não são tocadas. */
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
        WHERE devices.sync_state = 'SYNCED'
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

    @Query("DELETE FROM devices WHERE id NOT IN (:keepIds) AND sync_state = 'SYNCED'")
    suspend fun deleteAllExcept(keepIds: List<String>)

    @Query("DELETE FROM devices WHERE sync_state = 'SYNCED'")
    suspend fun deleteAll()

    @Query("DELETE FROM devices WHERE id = :id")
    suspend fun delete(id: String)

    @Query("UPDATE devices SET is_favorite = :favorite WHERE id = :id")
    suspend fun setFavorite(
        id: String,
        favorite: Boolean,
    )

    /** Troca a linha [oldId] pela [entity] (id do servidor, por exemplo) mantendo o favorito local. */
    @Transaction
    suspend fun replaceKeepingFavorite(
        oldId: String,
        entity: DeviceEntity,
    ) {
        val favorite = findById(oldId)?.isFavorite ?: false
        delete(oldId)
        insert(entity.copy(isFavorite = favorite))
    }

    @Transaction
    suspend fun replaceServerSnapshot(devices: List<DeviceEntity>) {
        if (devices.isEmpty()) deleteAll() else deleteAllExcept(devices.map { it.id })
        devices.forEach {
            upsertFromServer(it.id, it.type, it.name, it.macAddress, it.serial, it.username, it.password)
        }
    }
}
