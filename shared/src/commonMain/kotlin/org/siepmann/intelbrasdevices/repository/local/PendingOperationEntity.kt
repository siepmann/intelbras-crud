package org.siepmann.intelbrasdevices.repository.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import org.siepmann.intelbrasdevices.models.DeviceType

enum class OperationKind { CREATE, UPDATE, DELETE }

/** Por que uma operação deixou de ser reenviada sozinha; `null` na operação significa que ainda está na fila. */
enum class OperationFailure { CONFLICT, REJECTED }

/**
 * Escrita feita sem conexão, à espera de envio. Não guarda o conteúdo: criar e editar leem os dados
 * atuais da linha em `devices`, então várias edições viram uma operação só. A ordem é a do [id].
 */
@Entity(tableName = "pending_operations")
data class PendingOperationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "device_id") val deviceId: String,
    @ColumnInfo(name = "device_type") val deviceType: DeviceType,
    val kind: OperationKind,
    val attempts: Int = 0,
    val failure: OperationFailure? = null,
    @ColumnInfo(name = "created_at") val createdAt: Long,
)
