package org.siepmann.intelbrasdevices.di

import io.ktor.client.HttpClient
import org.koin.core.KoinApplication
import org.koin.core.context.startKoin
import org.koin.core.module.Module
import org.koin.dsl.KoinAppDeclaration
import org.koin.dsl.module
import org.siepmann.intelbrasdevices.di.ApiConfig
import org.siepmann.intelbrasdevices.repository.DeviceRepository
import org.siepmann.intelbrasdevices.repository.LocalFirstDeviceRepository
import org.siepmann.intelbrasdevices.repository.OfflineSync
import org.siepmann.intelbrasdevices.repository.PendingOperationQueue
import org.siepmann.intelbrasdevices.repository.PendingOperationSyncer
import org.siepmann.intelbrasdevices.repository.local.AppDatabase
import org.siepmann.intelbrasdevices.repository.remote.DeviceApi
import org.siepmann.intelbrasdevices.repository.remote.createHttpClient

/** Banco de dados e demais dependências que dependem da plataforma. */
expect fun platformModule(): Module

fun commonModule(config: ApiConfig): Module =
    module {
        single { config }
        single<HttpClient> { createHttpClient(get()) }
        single { DeviceApi(get()) }
        single { get<AppDatabase>().deviceDao() }
        single { get<AppDatabase>().pendingOperationDao() }
        single { PendingOperationQueue(get()) }
        single<DeviceRepository> { LocalFirstDeviceRepository(get(), get(), get()) }
        single<OfflineSync> { PendingOperationSyncer(get(), get(), get(), get(), get(), get()) }
    }

fun appModules(config: ApiConfig): List<Module> = listOf(platformModule(), commonModule(config))

/** Chamado uma única vez pelo app (Application no Android, `App.init` no iOS). */
fun initKoin(
    config: ApiConfig,
    appDeclaration: KoinAppDeclaration = {},
): KoinApplication =
    startKoin {
        appDeclaration()
        modules(appModules(config))
    }
