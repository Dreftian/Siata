package com.siata.app

import android.app.Application
import com.siata.app.core.data.LiveProveoRepository
import com.siata.app.core.data.LiveSiataRepository
import com.siata.app.core.data.ProveoRepository
import com.siata.app.core.data.SiataRepository
import com.siata.app.core.datastore.SettingsRepository
import com.siata.app.core.network.ProveoApiClient
import com.siata.app.core.network.SiataApiClient
import com.siata.app.core.network.SiataNetwork
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import okhttp3.OkHttpClient

class AppContainer(application: Application) {
    val settingsRepository: SettingsRepository by lazy {
        SettingsRepository(application.applicationContext)
    }

    val okHttpClient: OkHttpClient by lazy {
        SiataNetwork.createOkHttpClient()
    }

    val siataApiClient: SiataApiClient by lazy {
        SiataApiClient(client = okHttpClient)
    }

    val siataRepository: SiataRepository by lazy {
        LiveSiataRepository(
            api = siataApiClient,
            settingsRepository = settingsRepository,
        )
    }

    val proveoApiClient: ProveoApiClient by lazy {
        ProveoApiClient(client = okHttpClient)
    }

    val proveoRepository: ProveoRepository by lazy {
        LiveProveoRepository(
            api = proveoApiClient,
            settingsRepository = settingsRepository,
        )
    }

    private val _requestedScheduleDni = MutableStateFlow<String?>(null)
    val requestedScheduleDni: StateFlow<String?> = _requestedScheduleDni.asStateFlow()

    fun requestOpenSchedule(dni: String) {
        val clean = dni.trim()
        if (clean.isNotEmpty()) {
            _requestedScheduleDni.value = clean
        }
    }

    fun consumeRequestedScheduleDni() {
        _requestedScheduleDni.value = null
    }
}

class SiataApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
