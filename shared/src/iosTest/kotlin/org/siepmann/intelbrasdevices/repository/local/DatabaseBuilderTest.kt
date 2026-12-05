package org.siepmann.intelbrasdevices.repository.local

import platform.Foundation.NSFileManager
import kotlin.test.Test
import kotlin.test.assertTrue

class DatabaseBuilderTest {
    // Em aparelho físico a raiz do container é somente leitura; o simulador não impõe isso.
    @Test
    fun databaseLivesInAnExistingApplicationSupportDirectory() {
        val path = iosDatabasePath()

        assertTrue(path.endsWith("/Library/Application Support/$DATABASE_FILE_NAME"), path)
        assertTrue(NSFileManager.defaultManager.fileExistsAtPath(path.substringBeforeLast('/')), path)
    }
}
