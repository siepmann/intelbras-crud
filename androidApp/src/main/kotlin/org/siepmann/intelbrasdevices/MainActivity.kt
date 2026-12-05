package org.siepmann.intelbrasdevices

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import org.koin.core.context.GlobalContext
import org.siepmann.intelbrasdevices.coordinator.AppCoordinator
import org.siepmann.intelbrasdevices.coordinator.RootView
import org.siepmann.intelbrasdevices.features.dashboard.repository.SharedDeviceListing
import org.siepmann.intelbrasdevices.features.details.repository.SharedDeviceDetailsService
import org.siepmann.intelbrasdevices.features.form.repository.SharedDeviceFormService
import org.siepmann.intelbrasdevices.repository.DeviceRepository
import org.siepmann.intelbrasdevices.repository.OfflineSync
import org.siepmann.intelbrasdevices.ui.feedback.ContextTexts

class MainActivity : ComponentActivity() {
    private val coordinator by viewModels<AppCoordinator> {
        viewModelFactory { initializer { makeCoordinator() } }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent { RootView(coordinator) }
    }

    private fun makeCoordinator(): AppCoordinator {
        val koin = GlobalContext.get()
        val repository = koin.get<DeviceRepository>()
        val texts = ContextTexts(applicationContext)
        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        return AppCoordinator(
            listing = SharedDeviceListing(repository, koin.get<OfflineSync>()),
            texts = texts,
            formService = { SharedDeviceFormService(repository, texts) },
            detailsService = { SharedDeviceDetailsService(repository, texts) },
            copy = { clipboard.setPrimaryClip(ClipData.newPlainText(null, it)) },
        )
    }
}
