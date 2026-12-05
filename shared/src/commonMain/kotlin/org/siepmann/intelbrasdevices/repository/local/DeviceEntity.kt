package org.siepmann.intelbrasdevices.repository.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import org.siepmann.intelbrasdevices.models.DeviceType
import org.siepmann.intelbrasdevices.models.SyncState

/**
 * Tabela única. `is_favorite` é uma coluna só local: o upsert vindo do servidor
 * (ver [DeviceDao.upsertFromServer]) nunca a inclui na cláusula de update. Linhas que não estão
 * [SyncState.SYNCED] têm alterações locais ainda não enviadas e o servidor não as sobrescreve.
 */
@Entity(tableName = "devices")
data class DeviceEntity(
    @PrimaryKey val id: String,
    val type: DeviceType,
    val name: String,
    @ColumnInfo(name = "mac_address") val macAddress: String? = null,
    val serial: String? = null,
    val username: String? = null,
    val password: String,
    @ColumnInfo(name = "is_favorite") val isFavorite: Boolean = false,
    @ColumnInfo(name = "sync_state", defaultValue = "SYNCED") val syncState: SyncState = SyncState.SYNCED,
)
