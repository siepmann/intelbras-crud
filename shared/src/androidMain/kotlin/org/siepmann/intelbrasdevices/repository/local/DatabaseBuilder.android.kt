package org.siepmann.intelbrasdevices.repository.local

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase

fun androidDatabaseBuilder(context: Context): RoomDatabase.Builder<AppDatabase> {
    val app = context.applicationContext
    return Room.databaseBuilder<AppDatabase>(app, app.getDatabasePath(DATABASE_FILE_NAME).absolutePath)
}
