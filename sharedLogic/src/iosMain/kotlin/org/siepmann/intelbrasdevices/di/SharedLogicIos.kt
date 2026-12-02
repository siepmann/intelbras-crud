package org.siepmann.intelbrasdevices.di

import org.koin.mp.KoinPlatform
import org.siepmann.intelbrasdevices.data.remote.ApiConfig
import org.siepmann.intelbrasdevices.domain.DeviceRepository

/** Ponto de entrada para o Swift: inicia o Koin com a configuração lida do Info.plist. */
fun startSharedLogic(
    baseUrl: String,
    token: String,
    logRequests: Boolean,
) {
    initKoin(ApiConfig(baseUrl = baseUrl, token = token, logRequests = logRequests))
}

fun sharedDeviceRepository(): DeviceRepository = KoinPlatform.getKoin().get()
