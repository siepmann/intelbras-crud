package org.siepmann.intelbrasdevices.repository.local

import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSApplicationSupportDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSURLIsExcludedFromBackupKey
import platform.Foundation.NSUserDomainMask

fun iosDatabaseBuilder(): RoomDatabase.Builder<AppDatabase> =
    Room.databaseBuilder<AppDatabase>(name = iosDatabasePath())

/**
 * Em aparelho físico a raiz do container é somente leitura; o banco fica em Application Support.
 * A pasta fica fora do backup porque o banco guarda as senhas dos dispositivos.
 */
@OptIn(ExperimentalForeignApi::class)
internal fun iosDatabasePath(): String {
    val directory =
        NSFileManager.defaultManager.URLForDirectory(
            directory = NSApplicationSupportDirectory,
            inDomain = NSUserDomainMask,
            appropriateForURL = null,
            create = true,
            error = null,
        )
    directory?.setResourceValue(true, forKey = NSURLIsExcludedFromBackupKey, error = null)
    return requireNotNull(directory?.path) { "Application Support indisponível" } + "/" + DATABASE_FILE_NAME
}
