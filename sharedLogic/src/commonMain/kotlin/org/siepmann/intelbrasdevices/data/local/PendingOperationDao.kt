package org.siepmann.intelbrasdevices.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PendingOperationDao {
    @Insert
    suspend fun insert(operation: PendingOperationEntity): Long

    @Query("SELECT * FROM pending_operations ORDER BY id")
    suspend fun getAll(): List<PendingOperationEntity>

    @Query("SELECT * FROM pending_operations ORDER BY id")
    fun observeAll(): Flow<List<PendingOperationEntity>>

    @Query("SELECT * FROM pending_operations WHERE device_id = :deviceId ORDER BY id")
    suspend fun findByDevice(deviceId: String): List<PendingOperationEntity>

    @Query("DELETE FROM pending_operations WHERE device_id = :deviceId")
    suspend fun deleteByDevice(deviceId: String)
}
