package org.siepmann.intelbrasdevices.di

import android.content.Context
import org.koin.core.module.Module
import org.koin.dsl.module
import org.siepmann.intelbrasdevices.data.local.AppDatabase
import org.siepmann.intelbrasdevices.data.local.androidDatabaseBuilder
import org.siepmann.intelbrasdevices.data.local.buildAppDatabase

actual fun platformModule(): Module =
    module {
        single<AppDatabase> { androidDatabaseBuilder(get<Context>()).buildAppDatabase() }
    }
