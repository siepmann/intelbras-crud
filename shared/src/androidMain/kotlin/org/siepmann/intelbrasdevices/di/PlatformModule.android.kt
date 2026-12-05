package org.siepmann.intelbrasdevices.di

import android.content.Context
import org.koin.core.module.Module
import org.koin.dsl.module
import org.siepmann.intelbrasdevices.repository.ConnectivityMonitor
import org.siepmann.intelbrasdevices.repository.NetworkConnectivityMonitor
import org.siepmann.intelbrasdevices.repository.local.AppDatabase
import org.siepmann.intelbrasdevices.repository.local.androidDatabaseBuilder
import org.siepmann.intelbrasdevices.repository.local.buildAppDatabase

actual fun platformModule(): Module =
    module {
        single<ConnectivityMonitor> { NetworkConnectivityMonitor(get<Context>()) }
        single<AppDatabase> { androidDatabaseBuilder(get<Context>()).buildAppDatabase() }
    }
