package org.siepmann.intelbrasdevices.di

import org.koin.core.module.Module
import org.koin.dsl.module
import org.siepmann.intelbrasdevices.data.local.AppDatabase
import org.siepmann.intelbrasdevices.data.local.buildAppDatabase
import org.siepmann.intelbrasdevices.data.local.iosDatabaseBuilder

actual fun platformModule(): Module =
    module {
        single<AppDatabase> { iosDatabaseBuilder().buildAppDatabase() }
    }
