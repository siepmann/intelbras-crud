package org.siepmann.intelbrasdevices.repository.local

import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSFileManager
import platform.Foundation.NSURL
import platform.Foundation.NSURLIsExcludedFromBackupKey
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalForeignApi::class)
class DatabaseBuilderTest {
    // Em aparelho físico a raiz do container é somente leitura; o simulador não impõe isso.
    @Test
    fun databaseLivesInAnExistingApplicationSupportDirectory() {
        val path = iosDatabasePath()

        assertTrue(path.endsWith("/Library/Application Support/$DATABASE_FILE_NAME"), path)
        assertTrue(NSFileManager.defaultManager.fileExistsAtPath(path.substringBeforeLast('/')), path)
    }

    @Test
    fun databaseDirectoryIsExcludedFromBackup() {
        val directory = NSURL.fileURLWithPath(iosDatabasePath().substringBeforeLast('/'))

        val values = directory.resourceValuesForKeys(listOf(NSURLIsExcludedFromBackupKey), null)

        assertEquals(true, values?.get(NSURLIsExcludedFromBackupKey))
    }
}
