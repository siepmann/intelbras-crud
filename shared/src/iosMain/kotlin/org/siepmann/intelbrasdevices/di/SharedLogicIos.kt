package org.siepmann.intelbrasdevices.di

import org.koin.mp.KoinPlatform
import org.siepmann.intelbrasdevices.di.ApiConfig
import org.siepmann.intelbrasdevices.repository.DeviceRepository
import org.siepmann.intelbrasdevices.repository.OfflineSync

/** Ponto de entrada para o Swift: inicia o Koin com a configuração lida do Info.plist. */
fun startSharedLogic(
    baseUrl: String,
    token: String,
    logRequests: Boolean,
) {
    initKoin(ApiConfig(baseUrl = baseUrl, token = token, logRequests = logRequests))
    sharedOfflineSync().start()
}

fun sharedOfflineSync(): OfflineSync = KoinPlatform.getKoin().get()

fun sharedDeviceRepository(): DeviceRepository = KoinPlatform.getKoin().get()
