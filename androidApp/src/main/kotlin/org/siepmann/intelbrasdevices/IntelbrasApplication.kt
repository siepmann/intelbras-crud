package org.siepmann.intelbrasdevices

import android.app.Application
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.GlobalContext
import org.siepmann.intelbrasdevices.data.remote.ApiConfig
import org.siepmann.intelbrasdevices.di.initKoin
import org.siepmann.intelbrasdevices.domain.OfflineSync

class IntelbrasApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        initKoin(
            ApiConfig(
                baseUrl = BuildConfig.API_BASE_URL,
                token = BuildConfig.API_TOKEN,
                logRequests = BuildConfig.DEBUG,
            ),
        ) { androidContext(this@IntelbrasApplication) }
        GlobalContext.get().get<OfflineSync>().start()
    }
}
