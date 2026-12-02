package org.siepmann.intelbrasdevices.domain

enum class DeviceType { ALARM, VIDEO }

/** Se a última alteração do dispositivo já chegou ao servidor. */
enum class SyncState {
    SYNCED,

    /** Salvo só no aparelho; está na fila para ser enviado quando houver conexão. */
    PENDING,

    /** O servidor recusou a alteração enfileirada; precisa de ação do usuário. */
    FAILED,
}

/** Modelo único para as duas famílias da API (centrais de alarme e dispositivos de vídeo). */
sealed interface Device {
    val id: String
    val name: String
    val type: DeviceType
    val isFavorite: Boolean
    val syncState: SyncState

    data class Alarm(
        override val id: String,
        override val name: String,
        override val isFavorite: Boolean = false,
        val macAddress: String,
        val password: String,
        override val syncState: SyncState = SyncState.SYNCED,
    ) : Device {
        override val type: DeviceType get() = DeviceType.ALARM
    }

    data class Video(
        override val id: String,
        override val name: String,
        override val isFavorite: Boolean = false,
        val serial: String,
        val username: String,
        val password: String,
        override val syncState: SyncState = SyncState.SYNCED,
    ) : Device {
        override val type: DeviceType get() = DeviceType.VIDEO
    }
}

enum class DeviceFilter { ALL, FAVORITES, VIDEO, ALARM }
