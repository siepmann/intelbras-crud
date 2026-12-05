package org.siepmann.intelbrasdevices.di

import org.koin.core.module.Module
import org.koin.dsl.module
import org.siepmann.intelbrasdevices.repository.ConnectivityMonitor
import org.siepmann.intelbrasdevices.repository.NetworkConnectivityMonitor
import org.siepmann.intelbrasdevices.repository.local.AppDatabase
import org.siepmann.intelbrasdevices.repository.local.buildAppDatabase
import org.siepmann.intelbrasdevices.repository.local.iosDatabaseBuilder

actual fun platformModule(): Module =
    module {
        single<ConnectivityMonitor> { NetworkConnectivityMonitor() }
        single<AppDatabase> { iosDatabaseBuilder().buildAppDatabase() }
    }
