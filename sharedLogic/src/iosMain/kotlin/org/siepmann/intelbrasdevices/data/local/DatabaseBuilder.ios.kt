package org.siepmann.intelbrasdevices.data.local

import androidx.room.Room
import androidx.room.RoomDatabase
import platform.Foundation.NSHomeDirectory

fun iosDatabaseBuilder(): RoomDatabase.Builder<AppDatabase> =
    Room.databaseBuilder<AppDatabase>(name = NSHomeDirectory() + "/" + DATABASE_FILE_NAME)
