package org.siepmann.intelbrasdevices.di

import io.ktor.client.HttpClient
import org.koin.dsl.koinApplication
import org.siepmann.intelbrasdevices.di.ApiConfig
import org.siepmann.intelbrasdevices.repository.DeviceRepository
import org.siepmann.intelbrasdevices.repository.local.AppDatabase
import kotlin.test.Test
import kotlin.test.assertNotNull

class KoinGraphTest {
    @Test
    fun everyDefinitionCanBeResolved() {
        val app = koinApplication { modules(appModules(ApiConfig("http://localhost", "token"))) }
        val koin = app.koin

        assertNotNull(koin.get<ApiConfig>())
        assertNotNull(koin.get<HttpClient>())
        assertNotNull(koin.get<AppDatabase>())
        assertNotNull(koin.get<DeviceRepository>())

        koin.get<AppDatabase>().close()
        app.close()
    }
}
