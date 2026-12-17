package com.siata.app.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.siata.app.core.data.SiataRepository
import com.siata.app.core.datastore.FlightColumn
import com.siata.app.core.datastore.FlightViewMode
import com.siata.app.core.datastore.ProveoMapMode
import com.siata.app.core.datastore.ProveoTileLayer
import com.siata.app.core.datastore.SettingsRepository
import com.siata.app.core.datastore.UserPreferences
import com.siata.app.core.designsystem.SiataThemeMode
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val settingsRepository: SettingsRepository,
    private val siataRepository: SiataRepository,
) : ViewModel() {

    val preferences: StateFlow<UserPreferences> = settingsRepository.preferencesFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = UserPreferences(),
        )

    val isLiveMode: Boolean get() = siataRepository.isLiveMode
    val endpointSummary: String get() = siataRepository.endpointSummary

    fun setThemeMode(mode: SiataThemeMode) {
        viewModelScope.launch { settingsRepository.setThemeMode(mode) }
    }

    fun setCompactMode(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setCompactMode(enabled) }
    }

    fun setAnimationsEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setAnimationsEnabled(enabled) }
    }

    fun setAutoRefreshEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setAutoRefreshEnabled(enabled) }
    }

    fun setRefreshIntervalSeconds(seconds: Int) {
        viewModelScope.launch { settingsRepository.setRefreshIntervalSeconds(seconds) }
    }

    fun setFlightViewMode(mode: FlightViewMode) {
        viewModelScope.launch { settingsRepository.setFlightViewMode(mode) }
    }

    fun setUseSiataWebColors(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setUseSiataWebColors(enabled) }
    }

    fun setCompactFilterBox(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setCompactFilterBox(enabled) }
    }

    fun setShowKpiStrip(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setShowKpiStrip(enabled) }
    }

    fun setHideLandedFlights(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setHideLandedFlights(enabled) }
    }

    fun setHideIncomingSoonFlights(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setHideIncomingSoonFlights(enabled) }
    }

    fun setHidePendingArrivalFlights(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setHidePendingArrivalFlights(enabled) }
    }

    fun setFlightColumnVisible(column: FlightColumn, visible: Boolean) {
        viewModelScope.launch { settingsRepository.setFlightColumnVisible(column, visible) }
    }

    fun setVisibleFlightColumns(columns: Set<FlightColumn>) {
        viewModelScope.launch { settingsRepository.setVisibleFlightColumns(columns) }
    }

    fun setProveoCredentials(username: String, password: String) {
        viewModelScope.launch { settingsRepository.setProveoCredentials(username, password) }
    }

    fun setProveoMapMode(mode: ProveoMapMode) {
        viewModelScope.launch { settingsRepository.setProveoMapMode(mode) }
    }

    fun setProveoTileLayer(layer: ProveoTileLayer) {
        viewModelScope.launch { settingsRepository.setProveoTileLayer(layer) }
    }

    fun logout() {
        viewModelScope.launch { siataRepository.logout() }
    }

    companion object {
        fun factory(
            settingsRepository: SettingsRepository,
            siataRepository: SiataRepository,
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return SettingsViewModel(settingsRepository, siataRepository) as T
            }
        }
    }
}
