package com.siata.app.feature.flights

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.siata.app.core.data.SiataRepository
import com.siata.app.core.datastore.FlightColumn
import com.siata.app.core.datastore.FlightViewMode
import com.siata.app.core.datastore.SettingsRepository
import com.siata.app.core.model.ClienteBe
import com.siata.app.core.model.ListaBe
import com.siata.app.core.model.PizarraQueryParams
import com.siata.app.core.model.stripSiataHtml
import com.siata.app.core.network.ApiResult
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.time.LocalTime
import java.time.format.DateTimeFormatter

data class FlightsUiState(
    val allFlights: List<FlightItemUi> = emptyList(),
    val filteredFlights: List<FlightItemUi> = emptyList(),
    val searchQuery: String = "",
    val selectedFilter: FlightBoardFilter = FlightBoardFilter.ALL,
    val queryParams: PizarraQueryParams = PizarraQueryParams(),
    val zonas: List<ListaBe> = emptyList(),
    val gruposCliente: List<ClienteBe> = emptyList(),
    val clientes: List<ClienteBe> = emptyList(),
    val isLoadingCatalogs: Boolean = false,
    val isLoadingClientes: Boolean = false,
    val isFiltersSheetOpen: Boolean = false,
    val expandedFlightId: String? = null,
    val detailFlightKey: String? = null,
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val errorMessage: String? = null,
    val lastUpdated: String = "--:--:--",
    val isLiveMode: Boolean = true,
    val autoRefreshEnabled: Boolean = true,
    val refreshIntervalSeconds: Int = 30,
    val hideLandedFlights: Boolean = false,
    val hideIncomingSoonFlights: Boolean = false,
    val hidePendingArrivalFlights: Boolean = false,
    val visibleColumns: Set<FlightColumn> = FlightColumn.ALL,
    val isColumnsSheetOpen: Boolean = false,
    val isRemolquesSheetOpen: Boolean = false,
    val remolques: List<RemolqueItemUi> = emptyList(),
    val filteredRemolques: List<RemolqueItemUi> = emptyList(),
    val remolquesSearchQuery: String = "",
    val isLoadingRemolques: Boolean = false,
    val remolquesError: String? = null,
    val onAction: (FlightsAction) -> Unit = {},
) {
    val totalCount: Int get() = allFlights.size
    val activeCount: Int get() = allFlights.count { it.isActive }
    val alertOrObsCount: Int get() = allFlights.count { it.hasAlert }
    val remolquesCount: Int get() = remolques.size
    val landedCount: Int get() = allFlights.count { it.arrivalPhase == FlightArrivalPhase.LANDED }
    val incomingSoonCount: Int get() = allFlights.count { it.arrivalPhase == FlightArrivalPhase.INCOMING_SOON }
    val pendingArrivalCount: Int get() = allFlights.count { it.arrivalPhase == FlightArrivalPhase.PENDING_ARRIVAL }
    val hiddenActiveCount: Int
        get() = listOf(
            hideLandedFlights,
            hideIncomingSoonFlights,
            hidePendingArrivalFlights,
        ).count { it }
    val detailFlight: FlightItemUi?
        get() = detailFlightKey?.let { key -> allFlights.firstOrNull { it.uniqueKey == key } }

    val activeServerFilterCount: Int
        get() = listOf(
            queryParams.idClieGrpo != 0,
            queryParams.idClie != 0,
            queryParams.idFuse != 0,
            queryParams.intervalo != "1",
            queryParams.tipo != -1,
            queryParams.idZona != -1,
        ).count { it }

    val selectedZonaLabel: String
        get() {
            if (queryParams.idZona == -1) return "Todas"
            return zonas.firstOrNull { it.idLista == queryParams.idZona }
                ?.deLista.stripSiataHtml()
                .ifEmpty { "Zona ${queryParams.idZona}" }
        }

    val selectedGrupoLabel: String
        get() {
            if (queryParams.idClieGrpo == 0) return "Todos"
            return gruposCliente.firstOrNull { it.idClie == queryParams.idClieGrpo }
                ?.deClie.stripSiataHtml()
                .ifEmpty { "Grupo ${queryParams.idClieGrpo}" }
        }

    val selectedClienteLabel: String
        get() {
            if (queryParams.idClie == 0) return "Todas"
            return clientes.firstOrNull { it.idClie == queryParams.idClie }
                ?.let { cliente ->
                    val name = cliente.deClie.stripSiataHtml()
                    val iata = cliente.coIata.stripSiataHtml()
                    if (iata.isNotEmpty() && !name.startsWith(iata, ignoreCase = true)) {
                        "$iata · $name"
                    } else {
                        name
                    }
                }
                ?.ifEmpty { "Cliente ${queryParams.idClie}" }
                ?: "Cliente ${queryParams.idClie}"
        }

    fun countFor(filter: FlightBoardFilter): Int = when (filter) {
        FlightBoardFilter.ALL -> allFlights.size
        FlightBoardFilter.ACTIVE -> allFlights.count { it.isActive }
        FlightBoardFilter.WITH_LEADER -> allFlights.count { it.lider.isNotEmpty() }
        FlightBoardFilter.GPU_ACU -> allFlights.count { it.hasGpu || it.hasAcu }
        FlightBoardFilter.WITH_OBS -> allFlights.count { it.hasObs }
    }
}

class FlightsViewModel(
    private val repository: SiataRepository,
    private val settingsRepository: SettingsRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        FlightsUiState(
            isLiveMode = repository.isLiveMode,
            onAction = ::onAction,
        ),
    )
    val uiState: StateFlow<FlightsUiState> = _uiState.asStateFlow()

    private var autoRefreshJob: Job? = null
    private var loadFlightsJob: Job? = null
    private var loadClientesJob: Job? = null
    private var loadRemolquesJob: Job? = null
    private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss")

    init {
        loadCatalogs()
        loadFlights(initial = true)
        loadRemolques(silent = true)
        observeAutoRefresh()
        observeVisibilityPreferences()
        observeVisibleColumns()
    }

    private fun observeVisibleColumns() {
        viewModelScope.launch {
            settingsRepository.preferencesFlow
                .map { it.visibleFlightColumns }
                .distinctUntilChanged()
                .collect { cols ->
                    _uiState.update { it.copy(visibleColumns = cols) }
                }
        }
    }

    private fun observeVisibilityPreferences() {
        viewModelScope.launch {
            settingsRepository.preferencesFlow
                .map {
                    Triple(
                        it.hideLandedFlights,
                        it.hideIncomingSoonFlights,
                        it.hidePendingArrivalFlights,
                    )
                }
                .distinctUntilChanged()
                .collect { (hideLanded, hideIncoming, hidePending) ->
                    _uiState.update { state ->
                        state.copy(
                            hideLandedFlights = hideLanded,
                            hideIncomingSoonFlights = hideIncoming,
                            hidePendingArrivalFlights = hidePending,
                            filteredFlights = applyLocalFilters(
                                flights = state.allFlights,
                                query = state.searchQuery,
                                filter = state.selectedFilter,
                                hideLanded = hideLanded,
                                hideIncomingSoon = hideIncoming,
                                hidePendingArrival = hidePending,
                            ),
                        )
                    }
                }
        }
    }

    private fun observeAutoRefresh() {
        viewModelScope.launch {
            settingsRepository.preferencesFlow
                .map { it.autoRefreshEnabled to it.refreshIntervalSeconds }
                .distinctUntilChanged()
                .collect { (enabled, intervalSec) ->
                    _uiState.update {
                        it.copy(
                            autoRefreshEnabled = enabled,
                            refreshIntervalSeconds = intervalSec,
                        )
                    }
                    autoRefreshJob?.cancel()
                    if (enabled) {
                        autoRefreshJob = viewModelScope.launch {
                            while (isActive) {
                                delay(intervalSec * 1000L)
                                loadFlights(initial = false)
                            }
                        }
                    }
                }
        }
    }

    fun refresh() {
        loadFlights(initial = false)
        if (_uiState.value.zonas.isEmpty() || _uiState.value.gruposCliente.isEmpty()) {
            loadCatalogs()
        }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { state ->
            state.copy(
                searchQuery = query,
                filteredFlights = applyLocalFilters(
                    flights = state.allFlights,
                    query = query,
                    filter = state.selectedFilter,
                    hideLanded = state.hideLandedFlights,
                    hideIncomingSoon = state.hideIncomingSoonFlights,
                    hidePendingArrival = state.hidePendingArrivalFlights,
                ),
            )
        }
    }

    fun onFilterSelected(filter: FlightBoardFilter) {
        _uiState.update { state ->
            val target = if (filter != FlightBoardFilter.ALL && state.selectedFilter == filter) {
                FlightBoardFilter.ALL
            } else {
                filter
            }
            state.copy(
                selectedFilter = target,
                filteredFlights = applyLocalFilters(
                    flights = state.allFlights,
                    query = state.searchQuery,
                    filter = target,
                    hideLanded = state.hideLandedFlights,
                    hideIncomingSoon = state.hideIncomingSoonFlights,
                    hidePendingArrival = state.hidePendingArrivalFlights,
                ),
            )
        }
    }

    fun onFlightToggleExpand(flightId: String) {
        _uiState.update { state ->
            state.copy(
                expandedFlightId = if (state.expandedFlightId == flightId) null else flightId,
            )
        }
    }

    private fun onAction(action: FlightsAction) {
        when (action) {
            is FlightsAction.SelectIntervalo -> updateServerParams {
                it.copy(intervalo = action.intervalo)
            }
            is FlightsAction.SelectZona -> updateServerParams {
                it.copy(idZona = action.idZona)
            }
            is FlightsAction.SelectFuselaje -> updateServerParams {
                it.copy(idFuse = action.idFuse)
            }
            is FlightsAction.SelectTipo -> updateServerParams {
                it.copy(tipo = action.tipo)
            }
            is FlightsAction.SelectGrupo -> {
                if (_uiState.value.queryParams.idClieGrpo != action.idClieGrpo) {
                    updateServerParams {
                        it.copy(idClieGrpo = action.idClieGrpo, idClie = 0)
                    }
                    loadClientesForGrupo(action.idClieGrpo)
                }
            }
            is FlightsAction.SelectCliente -> updateServerParams {
                it.copy(idClie = action.idClie)
            }
            FlightsAction.ResetServerFilters -> {
                val hadDifferentGrupo = _uiState.value.queryParams.idClieGrpo != 0
                _uiState.update { state ->
                    state.copy(
                        queryParams = PizarraQueryParams(),
                        selectedFilter = FlightBoardFilter.ALL,
                        searchQuery = "",
                        filteredFlights = applyLocalFilters(
                            flights = state.allFlights,
                            query = "",
                            filter = FlightBoardFilter.ALL,
                            hideLanded = state.hideLandedFlights,
                            hideIncomingSoon = state.hideIncomingSoonFlights,
                            hidePendingArrival = state.hidePendingArrivalFlights,
                        ),
                    )
                }
                if (hadDifferentGrupo) {
                    loadClientesForGrupo(0)
                }
                loadFlights(initial = false)
            }
            FlightsAction.OpenFiltersSheet -> {
                _uiState.update { it.copy(isFiltersSheetOpen = true) }
                if (_uiState.value.gruposCliente.isEmpty() || _uiState.value.zonas.isEmpty()) {
                    loadCatalogs()
                }
            }
            FlightsAction.DismissFiltersSheet -> {
                _uiState.update { it.copy(isFiltersSheetOpen = false) }
            }
            FlightsAction.OpenRemolquesSheet -> {
                _uiState.update { it.copy(isRemolquesSheetOpen = true) }
                loadRemolques(silent = false)
            }
            FlightsAction.DismissRemolquesSheet -> {
                _uiState.update { it.copy(isRemolquesSheetOpen = false) }
            }
            FlightsAction.RefreshRemolques -> {
                loadRemolques(silent = false)
            }
            is FlightsAction.UpdateRemolquesSearch -> {
                _uiState.update { state ->
                    state.copy(
                        remolquesSearchQuery = action.query,
                        filteredRemolques = filterRemolques(state.remolques, action.query),
                    )
                }
            }
            is FlightsAction.SetFlightViewMode -> {
                viewModelScope.launch {
                    settingsRepository.setFlightViewMode(action.mode)
                }
            }
            FlightsAction.ToggleHideLanded -> {
                viewModelScope.launch {
                    settingsRepository.setHideLandedFlights(!_uiState.value.hideLandedFlights)
                }
            }
            FlightsAction.ToggleHideIncomingSoon -> {
                viewModelScope.launch {
                    settingsRepository.setHideIncomingSoonFlights(!_uiState.value.hideIncomingSoonFlights)
                }
            }
            FlightsAction.ToggleHidePendingArrival -> {
                viewModelScope.launch {
                    settingsRepository.setHidePendingArrivalFlights(!_uiState.value.hidePendingArrivalFlights)
                }
            }
            is FlightsAction.ToggleFlightColumn -> {
                viewModelScope.launch {
                    val isCurrentlyVisible = action.column in _uiState.value.visibleColumns
                    settingsRepository.setFlightColumnVisible(action.column, !isCurrentlyVisible)
                }
            }
            is FlightsAction.SetVisibleFlightColumns -> {
                viewModelScope.launch {
                    settingsRepository.setVisibleFlightColumns(action.columns)
                }
            }
            FlightsAction.OpenColumnsSheet -> {
                _uiState.update { it.copy(isColumnsSheetOpen = true) }
            }
            FlightsAction.DismissColumnsSheet -> {
                _uiState.update { it.copy(isColumnsSheetOpen = false) }
            }
            is FlightsAction.OpenFlightDetail -> {
                _uiState.update { it.copy(detailFlightKey = action.flightKey) }
            }
            FlightsAction.DismissFlightDetail -> {
                _uiState.update { it.copy(detailFlightKey = null) }
            }
        }
    }

    private fun updateServerParams(transform: (PizarraQueryParams) -> PizarraQueryParams) {
        val current = _uiState.value.queryParams
        val updated = transform(current)
        if (updated == current) return
        _uiState.update { it.copy(queryParams = updated) }
        loadFlights(initial = false)
    }

    private fun loadCatalogs() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingCatalogs = true) }
            val zonasDeferred = async { repository.getZonas() }
            val gruposDeferred = async { repository.getGrupoClientes() }
            val clientesDeferred = async { repository.getClientes(_uiState.value.queryParams.idClieGrpo) }

            val zonasResult = zonasDeferred.await()
            val gruposResult = gruposDeferred.await()
            val clientesResult = clientesDeferred.await()

            _uiState.update { state ->
                state.copy(
                    zonas = (zonasResult as? ApiResult.Success)?.data ?: state.zonas,
                    gruposCliente = (gruposResult as? ApiResult.Success)?.data ?: state.gruposCliente,
                    clientes = (clientesResult as? ApiResult.Success)?.data ?: state.clientes,
                    isLoadingCatalogs = false,
                )
            }
        }
    }

    private fun loadClientesForGrupo(grupoId: Int) {
        loadClientesJob?.cancel()
        loadClientesJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoadingClientes = true) }
            when (val res = repository.getClientes(grupoId)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(clientes = res.data, isLoadingClientes = false)
                    }
                }
                is ApiResult.Error -> {
                    _uiState.update { it.copy(isLoadingClientes = false) }
                }
            }
        }
    }

    private fun loadFlights(initial: Boolean) {
        loadFlightsJob?.cancel()
        loadFlightsJob = viewModelScope.launch {
            val params = _uiState.value.queryParams
            _uiState.update { state ->
                if (initial && state.allFlights.isEmpty()) {
                    state.copy(isLoading = true, errorMessage = null)
                } else {
                    state.copy(isRefreshing = true, errorMessage = null)
                }
            }
            when (val result = repository.getPizarraAta(params)) {
                is ApiResult.Success -> {
                    val mapped = result.data.mapIndexed { index, item ->
                        item.toFlightItemUi(index)
                    }
                    val now = LocalTime.now().format(timeFormatter)
                    _uiState.update { state ->
                        state.copy(
                            allFlights = mapped,
                            filteredFlights = applyLocalFilters(
                                flights = mapped,
                                query = state.searchQuery,
                                filter = state.selectedFilter,
                                hideLanded = state.hideLandedFlights,
                                hideIncomingSoon = state.hideIncomingSoonFlights,
                                hidePendingArrival = state.hidePendingArrivalFlights,
                            ),
                            isLoading = false,
                            isRefreshing = false,
                            errorMessage = null,
                            lastUpdated = now,
                        )
                    }
                }
                is ApiResult.Error -> {
                    _uiState.update { state ->
                        state.copy(
                            isLoading = false,
                            isRefreshing = false,
                            errorMessage = result.message,
                        )
                    }
                }
            }
        }
    }

    private fun loadRemolques(silent: Boolean) {
        loadRemolquesJob?.cancel()
        loadRemolquesJob = viewModelScope.launch {
            if (!silent || _uiState.value.remolques.isEmpty()) {
                _uiState.update {
                    it.copy(isLoadingRemolques = true, remolquesError = null)
                }
            }
            when (val result = repository.getServiciosIndividuales()) {
                is ApiResult.Success -> {
                    val mapped = result.data.mapIndexed { idx, item ->
                        item.toRemolqueItemUi(idx)
                    }
                    _uiState.update { state ->
                        state.copy(
                            remolques = mapped,
                            filteredRemolques = filterRemolques(mapped, state.remolquesSearchQuery),
                            isLoadingRemolques = false,
                            remolquesError = null,
                        )
                    }
                }
                is ApiResult.Error -> {
                    _uiState.update { state ->
                        state.copy(
                            isLoadingRemolques = false,
                            remolquesError = if (silent && state.remolques.isNotEmpty()) null else result.message,
                        )
                    }
                }
            }
        }
    }

    private fun applyLocalFilters(
        flights: List<FlightItemUi>,
        query: String,
        filter: FlightBoardFilter,
        hideLanded: Boolean,
        hideIncomingSoon: Boolean,
        hidePendingArrival: Boolean,
    ): List<FlightItemUi> {
        val byVisibility = if (!hideLanded && !hideIncomingSoon && !hidePendingArrival) {
            flights
        } else {
            flights.filter { flight ->
                when (flight.arrivalPhase) {
                    FlightArrivalPhase.LANDED -> !hideLanded
                    FlightArrivalPhase.INCOMING_SOON -> !hideIncomingSoon
                    FlightArrivalPhase.PENDING_ARRIVAL -> !hidePendingArrival
                    FlightArrivalPhase.DEPARTURE_ONLY -> true
                }
            }
        }
        val byFilter = when (filter) {
            FlightBoardFilter.ALL -> byVisibility
            FlightBoardFilter.ACTIVE -> byVisibility.filter { it.isActive }
            FlightBoardFilter.WITH_LEADER -> byVisibility.filter { it.lider.isNotEmpty() }
            FlightBoardFilter.GPU_ACU -> byVisibility.filter { it.hasGpu || it.hasAcu }
            FlightBoardFilter.WITH_OBS -> byVisibility.filter { it.hasObs }
        }
        val q = query.trim().lowercase()
        if (q.isEmpty()) return byFilter
        return byFilter.filter { it.searchBlob.contains(q) }
    }

    private fun filterRemolques(
        items: List<RemolqueItemUi>,
        query: String,
    ): List<RemolqueItemUi> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return items
        return items.filter { it.searchBlob.contains(q) }
    }

    companion object {
        fun factory(
            repository: SiataRepository,
            settingsRepository: SettingsRepository,
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return FlightsViewModel(repository, settingsRepository) as T
            }
        }
    }
}
