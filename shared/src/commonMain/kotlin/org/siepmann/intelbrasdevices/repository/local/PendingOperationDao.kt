package org.siepmann.intelbrasdevices.repository.local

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

    @Query("UPDATE pending_operations SET attempts = attempts + 1 WHERE id = :id")
    suspend fun incrementAttempts(id: Long)

    @Query("UPDATE pending_operations SET failure = :failure WHERE id = :id")
    suspend fun setFailure(
        id: Long,
        failure: OperationFailure,
    )

    @Query("UPDATE pending_operations SET failure = NULL, attempts = 0 WHERE device_id = :deviceId")
    suspend fun resetFailure(deviceId: String)

    @Query("DELETE FROM pending_operations WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM pending_operations WHERE device_id = :deviceId")
    suspend fun deleteByDevice(deviceId: String)
}
