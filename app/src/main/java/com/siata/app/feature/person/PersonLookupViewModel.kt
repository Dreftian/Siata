package com.siata.app.feature.person

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.siata.app.core.data.SiataRepository
import com.siata.app.core.model.AreaAtencionRol
import com.siata.app.core.model.ControlPersonalBe
import com.siata.app.core.model.ControlPersonalResult
import com.siata.app.core.model.EmpleadoConsulta
import com.siata.app.core.model.EstadoTurnoBe
import com.siata.app.core.model.PersonSearchMode
import com.siata.app.core.model.PersonalBe
import com.siata.app.core.model.parseSiataCssColor
import com.siata.app.core.network.ApiResult
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class PersonTabMode(val label: String) {
    BUSCADOR("Buscador"),
    AREA_TURNO("Área / Turno"),
}

enum class RosterSourceMode(val label: String) {
    ROLES_ATA("Roles ATA"),
    CONTROL_V2("Control V2"),
}

@Immutable
data class TurnoOption(
    val code: String,
    val label: String,
)

@Immutable
data class SituacionOption(
    val code: Int,
    val label: String,
    val shortLabel: String,
)

@Immutable
data class RosterKpis(
    val col1Label: String,
    val col1Value: Int,
    val col2Label: String,
    val col2Value: Int,
    val col3Label: String,
    val col3Value: Int,
    val col4Label: String,
    val col4Value: Int,
)

@Immutable
data class SearchPersonItem(
    val uid: String,
    val raw: PersonalBe,
) {
    val dni: String
        get() = raw.idEmpl?.trim().orEmpty()

    val fullName: String
        get() = raw.vNombreCompleto?.trim()?.takeIf { it.isNotEmpty() }
            ?: listOfNotNull(
                raw.deApelPate?.trim(),
                raw.deApelMate?.trim(),
                raw.deNomb?.trim(),
            ).filter { it.isNotEmpty() }.joinToString(" ").ifBlank { "Sin nombre" }
}

@Immutable
data class AtaPersonItem(
    val uid: String,
    val raw: EmpleadoConsulta,
) {
    val dni: String
        get() = raw.idEmpl?.trim().orEmpty()

    val fullName: String
        get() = raw.nombre?.trim().orEmpty().ifBlank { "Sin nombre" }
}

@Immutable
data class ControlPersonItem(
    val uid: String,
    val raw: ControlPersonalBe,
) {
    val dni: String
        get() = raw.idEmpl?.trim().orEmpty()

    val fullName: String
        get() = raw.nombreCompleto?.trim().orEmpty().ifBlank { "Sin nombre" }
}

sealed interface PersonAction {
    data class SelectTabMode(val mode: PersonTabMode) : PersonAction
    data class SelectRosterSource(val source: RosterSourceMode) : PersonAction
    data class SelectAtaArea(val area: AreaAtencionRol) : PersonAction
    data class SelectTurno(val turnoCode: String) : PersonAction
    data class SelectSituacion(val situacionCode: Int) : PersonAction
    data class SelectControlArea(val area: AreaAtencionRol) : PersonAction
    data class SelectEstadoTurno(val estadoId: Int) : PersonAction
    data class RosterFilterQueryChange(val query: String) : PersonAction
    data object RefreshRoster : PersonAction
    data object RetrySearch : PersonAction
    data object ClearRecentQueries : PersonAction
    data class RecordRecentQuery(val query: String) : PersonAction
}

@Immutable
data class PersonLookupUiState(
    val tabMode: PersonTabMode = PersonTabMode.BUSCADOR,
    val isLiveMode: Boolean = true,

    // --- Buscador (DNI / Nombres) ---
    val query: String = "",
    val searchMode: PersonSearchMode = PersonSearchMode.ALL,
    val rawSearchResults: List<SearchPersonItem> = emptyList(),
    val searchResults: List<SearchPersonItem> = emptyList(),
    val recentQueries: List<String> = emptyList(),
    val hasSearched: Boolean = false,
    val isSearchLoading: Boolean = false,
    val searchErrorMessage: String? = null,

    // --- Consulta por Área / Turno ---
    val rosterSource: RosterSourceMode = RosterSourceMode.ROLES_ATA,
    val ataAreas: List<AreaAtencionRol> = emptyList(),
    val selectedAtaArea: AreaAtencionRol? = null,
    val selectedTurnoCode: String = "0",
    val selectedSituacionCode: Int = 0,
    val ataRosterAll: List<AtaPersonItem> = emptyList(),
    val ataRosterFiltered: List<AtaPersonItem> = emptyList(),

    val controlAreas: List<AreaAtencionRol> = emptyList(),
    val selectedControlArea: AreaAtencionRol? = null,
    val estadosTurno: List<EstadoTurnoBe> = emptyList(),
    val selectedEstadoTurnoId: Int = 0,
    val controlResult: ControlPersonalResult = ControlPersonalResult(),
    val controlRosterAll: List<ControlPersonItem> = emptyList(),
    val controlRosterFiltered: List<ControlPersonItem> = emptyList(),

    val rosterFilterQuery: String = "",
    val isMetaLoading: Boolean = false,
    val isRosterLoading: Boolean = false,
    val rosterErrorMessage: String? = null,
    val hasLoadedRosterOnce: Boolean = false,

    val expandedPersonId: String? = null,
    val dispatch: (PersonAction) -> Unit = {},
) {
    val turnoOptions: List<TurnoOption>
        get() = DEFAULT_TURNOS

    val situacionOptions: List<SituacionOption>
        get() = DEFAULT_SITUACIONES

    val selectedTurnoLabel: String
        get() = turnoOptions.firstOrNull { it.code == selectedTurnoCode }?.label ?: "Todos"

    val selectedSituacionLabel: String
        get() = situacionOptions.firstOrNull { it.code == selectedSituacionCode }?.shortLabel ?: "Todos"

    val selectedEstadoTurnoLabel: String
        get() = estadosTurno.firstOrNull { it.idEst == selectedEstadoTurnoId }?.deEst?.trim()
            ?.takeIf { it.isNotEmpty() } ?: "Todos"

    val rosterKpis: RosterKpis
        get() = when (rosterSource) {
            RosterSourceMode.ROLES_ATA -> computeAtaKpis(ataRosterAll)
            RosterSourceMode.CONTROL_V2 -> RosterKpis(
                col1Label = "Disp.",
                col1Value = controlResult.disponible,
                col2Label = "Refrig.",
                col2Value = controlResult.refrigerio,
                col3Label = "Falta",
                col3Value = controlResult.falto,
                col4Label = "Apoyo",
                col4Value = controlResult.apoyo,
            )
        }

    companion object {
        val DEFAULT_TURNOS = listOf(
            TurnoOption("0", "Todos"),
            TurnoOption("1", "Día"),
            TurnoOption("2", "Tarde"),
            TurnoOption("3", "Noche"),
            TurnoOption("4", "Volante 1"),
            TurnoOption("6", "Volante 2"),
            TurnoOption("5", "Descanso"),
        )

        val DEFAULT_SITUACIONES = listOf(
            SituacionOption(0, "Todos", "Todos"),
            SituacionOption(4, "Asistencia con Descanso", "Asist. Desc."),
            SituacionOption(5, "Falta", "Falta"),
            SituacionOption(9, "Inconsistencia", "Inconsist."),
            SituacionOption(3, "Tarde", "Tarde"),
        )

        private fun computeAtaKpis(items: List<AtaPersonItem>): RosterKpis {
            var disponibles = 0
            var tarde = 0
            var falta = 0
            items.forEach { item ->
                val raw = item.raw
                val sit = (raw.situacionText ?: raw.situacion).orEmpty().uppercase()
                val dispColor = raw.disponible.parseSiataCssColor(preferBackground = true)
                val isGreen = dispColor != null && dispColor.green > dispColor.red && dispColor.green > dispColor.blue
                when {
                    sit.contains("FALTA") -> falta++
                    sit.contains("TARDE") -> {
                        tarde++
                        if (isGreen) disponibles++
                    }
                    isGreen -> disponibles++
                    !sit.contains("INCONS") && !raw.asistencia.isNullOrBlank() -> disponibles++
                }
            }
            return RosterKpis(
                col1Label = "Total",
                col1Value = items.size,
                col2Label = "Disp.",
                col2Value = disponibles,
                col3Label = "Tarde",
                col3Value = tarde,
                col4Label = "Falta",
                col4Value = falta,
            )
        }
    }
}

class PersonLookupViewModel(
    private val repository: SiataRepository,
) : ViewModel() {

    private val actionDispatcher: (PersonAction) -> Unit = ::handleAction

    private val _uiState = MutableStateFlow(
        PersonLookupUiState(
            isLiveMode = repository.isLiveMode,
            dispatch = actionDispatcher,
        ),
    )
    val uiState: StateFlow<PersonLookupUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null
    private var rosterJob: Job? = null
    private var lastFetchedSearchQuery: String? = null

    init {
        preloadRosterMetadata()
    }

    fun onQueryChange(newQuery: String) {
        _uiState.update { it.copy(query = newQuery) }
        val trimmed = newQuery.trim()
        if (trimmed.isEmpty()) {
            searchJob?.cancel()
            lastFetchedSearchQuery = null
            _uiState.update {
                it.copy(
                    rawSearchResults = emptyList(),
                    searchResults = emptyList(),
                    isSearchLoading = false,
                    searchErrorMessage = null,
                    hasSearched = false,
                )
            }
            return
        }
        if (trimmed.length >= 2 || trimmed.all(Char::isDigit)) {
            executeSearch(query = trimmed, immediate = false)
        }
    }

    fun onModeSelected(mode: PersonSearchMode) {
        _uiState.update { state ->
            val filtered = filterSearchItems(state.rawSearchResults, state.query, mode)
            state.copy(
                searchMode = mode,
                searchResults = filtered,
            )
        }
        val trimmed = _uiState.value.query.trim()
        if (trimmed.isNotEmpty() && lastFetchedSearchQuery != trimmed) {
            executeSearch(query = trimmed, immediate = true)
        }
    }

    fun onSubmitSearch() {
        val trimmed = _uiState.value.query.trim()
        if (trimmed.isEmpty()) return
        recordRecentQuery(trimmed)
        executeSearch(query = trimmed, immediate = true)
    }

    fun onRecentQueryClick(value: String) {
        val trimmed = value.trim()
        if (trimmed.isEmpty()) return
        _uiState.update {
            it.copy(
                tabMode = PersonTabMode.BUSCADOR,
                query = trimmed,
            )
        }
        recordRecentQuery(trimmed)
        executeSearch(query = trimmed, immediate = true)
    }

    fun onToggleExpand(personId: String) {
        _uiState.update { state ->
            state.copy(
                expandedPersonId = if (state.expandedPersonId == personId) null else personId,
            )
        }
    }

    private fun handleAction(action: PersonAction) {
        when (action) {
            is PersonAction.SelectTabMode -> {
                _uiState.update { it.copy(tabMode = action.mode, expandedPersonId = null) }
                if (action.mode == PersonTabMode.AREA_TURNO && !_uiState.value.hasLoadedRosterOnce) {
                    ensureMetadataAndLoadRoster()
                }
            }
            is PersonAction.SelectRosterSource -> {
                if (_uiState.value.rosterSource == action.source) return
                _uiState.update {
                    it.copy(
                        rosterSource = action.source,
                        expandedPersonId = null,
                        rosterErrorMessage = null,
                    )
                }
                ensureMetadataAndLoadRoster()
            }
            is PersonAction.SelectAtaArea -> {
                _uiState.update { it.copy(selectedAtaArea = action.area, expandedPersonId = null) }
                loadRoster()
            }
            is PersonAction.SelectTurno -> {
                _uiState.update { it.copy(selectedTurnoCode = action.turnoCode, expandedPersonId = null) }
                loadRoster()
            }
            is PersonAction.SelectSituacion -> {
                _uiState.update { it.copy(selectedSituacionCode = action.situacionCode, expandedPersonId = null) }
                loadRoster()
            }
            is PersonAction.SelectControlArea -> {
                _uiState.update { it.copy(selectedControlArea = action.area, expandedPersonId = null) }
                loadRoster()
            }
            is PersonAction.SelectEstadoTurno -> {
                _uiState.update { it.copy(selectedEstadoTurnoId = action.estadoId, expandedPersonId = null) }
                loadRoster()
            }
            is PersonAction.RosterFilterQueryChange -> {
                _uiState.update { state ->
                    state.copy(
                        rosterFilterQuery = action.query,
                        ataRosterFiltered = filterAtaItems(state.ataRosterAll, action.query),
                        controlRosterFiltered = filterControlItems(state.controlRosterAll, action.query),
                    )
                }
            }
            PersonAction.RefreshRoster -> ensureMetadataAndLoadRoster()
            PersonAction.RetrySearch -> {
                val trimmed = _uiState.value.query.trim()
                if (trimmed.isNotEmpty()) executeSearch(query = trimmed, immediate = true)
            }
            PersonAction.ClearRecentQueries -> {
                _uiState.update { it.copy(recentQueries = emptyList()) }
            }
            is PersonAction.RecordRecentQuery -> recordRecentQuery(action.query)
        }
    }

    private fun recordRecentQuery(query: String) {
        val trimmed = query.trim()
        if (trimmed.length < 2) return
        _uiState.update { state ->
            val updated = (listOf(trimmed) + state.recentQueries.filterNot {
                it.equals(trimmed, ignoreCase = true)
            }).take(6)
            state.copy(recentQueries = updated)
        }
    }

    private fun executeSearch(
        query: String,
        immediate: Boolean,
    ) {
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            if (!immediate) delay(250L)
            _uiState.update {
                it.copy(
                    isSearchLoading = true,
                    searchErrorMessage = null,
                    hasSearched = true,
                )
            }
            when (val res = repository.buscarPersonal(query)) {
                is ApiResult.Success -> {
                    lastFetchedSearchQuery = query
                    val mapped = res.data.mapIndexed { idx, p ->
                        SearchPersonItem(
                            uid = "search_${p.idEmpl.orEmpty()}_$idx",
                            raw = p,
                        )
                    }
                    _uiState.update { state ->
                        state.copy(
                            rawSearchResults = mapped,
                            searchResults = filterSearchItems(mapped, state.query, state.searchMode),
                            isSearchLoading = false,
                            searchErrorMessage = null,
                        )
                    }
                }
                is ApiResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isSearchLoading = false,
                            searchErrorMessage = res.message,
                        )
                    }
                }
            }
        }
    }

    private fun preloadRosterMetadata() {
        viewModelScope.launch {
            fetchMetadataInternal()
        }
    }

    private fun ensureMetadataAndLoadRoster() {
        rosterJob?.cancel()
        rosterJob = viewModelScope.launch {
            val state = _uiState.value
            val needsMetadata = when (state.rosterSource) {
                RosterSourceMode.ROLES_ATA -> state.ataAreas.isEmpty()
                RosterSourceMode.CONTROL_V2 -> state.controlAreas.isEmpty() || state.estadosTurno.isEmpty()
            }
            if (needsMetadata) {
                _uiState.update { it.copy(isMetaLoading = true, isRosterLoading = true, rosterErrorMessage = null) }
                fetchMetadataInternal()
            }
            loadRosterSuspend()
        }
    }

    private suspend fun fetchMetadataInternal() = coroutineScope {
        val ataDeferred = async { repository.getAreasAta() }
        val controlAreasDeferred = async { repository.getControlAreas() }
        val estadosDeferred = async { repository.getEstadosTurno() }

        val ataRes = ataDeferred.await()
        val controlAreasRes = controlAreasDeferred.await()
        val estadosRes = estadosDeferred.await()

        _uiState.update { state ->
            val newAtaAreas = (ataRes as? ApiResult.Success)?.data ?: state.ataAreas
            val defaultAtaArea = state.selectedAtaArea ?: pickDefaultAtaArea(newAtaAreas)

            val newControlAreas = (controlAreasRes as? ApiResult.Success)?.data ?: state.controlAreas
            val defaultControlArea = state.selectedControlArea ?: pickDefaultControlArea(newControlAreas)

            val newEstados = (estadosRes as? ApiResult.Success)?.data ?: state.estadosTurno
            val defaultEstadoId = if (state.estadosTurno.isEmpty() && newEstados.isNotEmpty()) {
                newEstados.firstOrNull { it.idEst == 0 }?.idEst ?: newEstados.first().idEst
            } else {
                state.selectedEstadoTurnoId
            }

            state.copy(
                ataAreas = newAtaAreas,
                selectedAtaArea = defaultAtaArea,
                controlAreas = newControlAreas,
                selectedControlArea = defaultControlArea,
                estadosTurno = newEstados,
                selectedEstadoTurnoId = defaultEstadoId,
                isMetaLoading = false,
            )
        }
    }

    private fun loadRoster() {
        rosterJob?.cancel()
        rosterJob = viewModelScope.launch {
            loadRosterSuspend()
        }
    }

    private suspend fun loadRosterSuspend() {
        val state = _uiState.value
        _uiState.update { it.copy(isRosterLoading = true, rosterErrorMessage = null) }

        when (state.rosterSource) {
            RosterSourceMode.ROLES_ATA -> {
                val area = state.selectedAtaArea
                if (area == null) {
                    _uiState.update {
                        it.copy(
                            isRosterLoading = false,
                            rosterErrorMessage = "No se pudieron cargar las áreas ATA",
                        )
                    }
                    return
                }
                when (
                    val res = repository.getPersonalTablet(
                        turnoCode = state.selectedTurnoCode,
                        idRolTurn = area.idRolTurn,
                        situacion = state.selectedSituacionCode,
                    )
                ) {
                    is ApiResult.Success -> {
                        val mapped = res.data.mapIndexed { idx, emp ->
                            AtaPersonItem(
                                uid = "ata_${area.idRolTurn}_${emp.idEmpl.orEmpty()}_$idx",
                                raw = emp,
                            )
                        }
                        _uiState.update { cur ->
                            cur.copy(
                                ataRosterAll = mapped,
                                ataRosterFiltered = filterAtaItems(mapped, cur.rosterFilterQuery),
                                isRosterLoading = false,
                                rosterErrorMessage = null,
                                hasLoadedRosterOnce = true,
                            )
                        }
                    }
                    is ApiResult.Error -> {
                        _uiState.update {
                            it.copy(
                                isRosterLoading = false,
                                rosterErrorMessage = res.message,
                                hasLoadedRosterOnce = true,
                            )
                        }
                    }
                }
            }
            RosterSourceMode.CONTROL_V2 -> {
                val area = state.selectedControlArea
                if (area == null) {
                    _uiState.update {
                        it.copy(
                            isRosterLoading = false,
                            rosterErrorMessage = "No se pudieron cargar las áreas de Control Personal",
                        )
                    }
                    return
                }
                when (
                    val res = repository.getControlPersonalV2(
                        idEmaeArat = area.idEmaeArat,
                        estado = state.selectedEstadoTurnoId,
                        busqueda = "",
                    )
                ) {
                    is ApiResult.Success -> {
                        val mapped = res.data.personal.mapIndexed { idx, p ->
                            ControlPersonItem(
                                uid = "ctrl_${area.idEmaeArat}_${p.idEmpl.orEmpty()}_$idx",
                                raw = p,
                            )
                        }
                        _uiState.update { cur ->
                            cur.copy(
                                controlResult = res.data,
                                controlRosterAll = mapped,
                                controlRosterFiltered = filterControlItems(mapped, cur.rosterFilterQuery),
                                isRosterLoading = false,
                                rosterErrorMessage = null,
                                hasLoadedRosterOnce = true,
                            )
                        }
                    }
                    is ApiResult.Error -> {
                        _uiState.update {
                            it.copy(
                                isRosterLoading = false,
                                rosterErrorMessage = res.message,
                                hasLoadedRosterOnce = true,
                            )
                        }
                    }
                }
            }
        }
    }

    private fun filterSearchItems(
        items: List<SearchPersonItem>,
        query: String,
        mode: PersonSearchMode,
    ): List<SearchPersonItem> {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return items
        return when (mode) {
            PersonSearchMode.ALL -> items
            PersonSearchMode.DNI -> items.filter { it.dni.contains(trimmed, ignoreCase = true) }
            PersonSearchMode.NAME -> items.filter { it.fullName.contains(trimmed, ignoreCase = true) }
        }
    }

    private fun filterAtaItems(
        items: List<AtaPersonItem>,
        query: String,
    ): List<AtaPersonItem> {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return items
        return items.filter { item ->
            item.dni.contains(trimmed, ignoreCase = true) ||
                item.fullName.contains(trimmed, ignoreCase = true) ||
                item.raw.deCate.orEmpty().contains(trimmed, ignoreCase = true) ||
                item.raw.turno.orEmpty().contains(trimmed, ignoreCase = true) ||
                item.raw.idGrpo.orEmpty().contains(trimmed, ignoreCase = true) ||
                item.raw.nombreLider.orEmpty().contains(trimmed, ignoreCase = true) ||
                (item.raw.situacionText ?: item.raw.situacion).orEmpty().contains(trimmed, ignoreCase = true)
        }
    }

    private fun filterControlItems(
        items: List<ControlPersonItem>,
        query: String,
    ): List<ControlPersonItem> {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return items
        return items.filter { item ->
            item.dni.contains(trimmed, ignoreCase = true) ||
                item.fullName.contains(trimmed, ignoreCase = true) ||
                item.raw.deCateFunc.orEmpty().contains(trimmed, ignoreCase = true) ||
                item.raw.abreviatura.orEmpty().contains(trimmed, ignoreCase = true) ||
                item.raw.deTurn.orEmpty().contains(trimmed, ignoreCase = true) ||
                item.raw.estadoText.orEmpty().contains(trimmed, ignoreCase = true)
        }
    }

    private fun pickDefaultAtaArea(areas: List<AreaAtencionRol>): AreaAtencionRol? {
        if (areas.isEmpty()) return null
        return areas.firstOrNull { it.idRolTurn == 37 }
            ?: areas.firstOrNull { it.deArea?.trim().equals("RDIA", ignoreCase = true) }
            ?: areas.firstOrNull { it.idRolTurn > 0 && it.idRolTurn != 23 }
            ?: areas.firstOrNull()
    }

    private fun pickDefaultControlArea(areas: List<AreaAtencionRol>): AreaAtencionRol? {
        if (areas.isEmpty()) return null
        return areas.firstOrNull { it.idEmaeArat == 76 }
            ?: areas.firstOrNull { it.idEmaeArat > 0 }
            ?: areas.firstOrNull()
    }

    companion object {
        fun factory(repository: SiataRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return PersonLookupViewModel(repository) as T
                }
            }
    }
}
