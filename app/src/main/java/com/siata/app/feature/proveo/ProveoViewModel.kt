package com.siata.app.feature.proveo

import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.siata.app.core.data.ProveoLiveMapBundle
import com.siata.app.core.data.ProveoRepository
import com.siata.app.core.data.ProveoStandardMapPoll
import com.siata.app.core.datastore.ProveoMapMode
import com.siata.app.core.datastore.ProveoTileLayer
import com.siata.app.core.datastore.SettingsRepository
import com.siata.app.core.model.ProveoAdminUnit
import com.siata.app.core.model.ProveoArea
import com.siata.app.core.model.ProveoCoordHelper
import com.siata.app.core.model.ProveoGeoInfo
import com.siata.app.core.model.ProveoMeasurementDef
import com.siata.app.core.model.ProveoNotificationDef
import com.siata.app.core.model.ProveoStateModel
import com.siata.app.core.model.ProveoUnitMeasurement
import com.siata.app.core.model.ProveoUnitState
import com.siata.app.core.model.ProveoUnitTreeNode
import com.siata.app.core.model.ProveoUseInfo
import com.siata.app.core.model.ProveoWsEvent
import com.siata.app.core.model.parseSiataCssColor
import com.siata.app.core.network.ApiResult
import com.siata.app.core.network.SiataNetwork
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.longOrNull
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

const val LIM_LAT = -12.0219
const val LIM_LON = -77.1143
const val LIM_DEFAULT_ZOOM = 15.2f

private val LIMA_ZONE: ZoneId = ZoneId.of("America/Lima")
private val TIME_FORMATTER: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss")
private val DATE_TIME_FORMATTER: DateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM HH:mm:ss")

enum class ProveoExtrasTab(val label: String) {
    TYPES_GROUPS("Tipos / Grupos"),
    STATES("Estados"),
    AREAS("Áreas LIM"),
    NOTIFICATIONS("Notificaciones"),
    ACCOUNT("Cuenta Proveo"),
}

data class ProveoCameraTarget(
    val lat: Double = LIM_LAT,
    val lon: Double = LIM_LON,
    val zoom: Float = LIM_DEFAULT_ZOOM,
    val requestId: Long = 0L,
)

data class ProveoUnitMeasurementUi(
    val defId: Int,
    val label: String,
    val value: Double,
    val unit: String,
    val timestamp: Long,
)

data class ProveoUnitStateUi(
    val modelId: Int,
    val modelName: String,
    val stateId: Int,
    val stateName: String,
    val colorHex: String?,
    val beginTime: Long,
)

data class ProveoUnitUi(
    val unitId: Int,
    val unitName: String,
    val unitTypeId: Int = 0,
    val unitTypeName: String = "",
    val remark: String = "",
    val extraRemark: String = "",
    val energyType: String = "",
    val iconType: String = "",
    val latDeg: Double = 0.0,
    val lonDeg: Double = 0.0,
    val hasValidGps: Boolean = false,
    val speed: Double? = null,
    val positionText: String = "",
    val areaId: Int? = null,
    val areaName: String = "",
    val trustedGps: Boolean = false,
    val userName: String = "",
    val personalNumber: String = "",
    val keepAliveTime: Long = 0L,
    val geoBeginTime: Long = 0L,
    val states: List<ProveoUnitStateUi> = emptyList(),
    val measurements: List<ProveoUnitMeasurementUi> = emptyList(),
    val adminDetails: ProveoAdminUnit? = null,
    val mapVisible: Boolean = true,
) {
    val primaryState: ProveoUnitStateUi?
        get() = states.firstOrNull { it.stateName.isNotBlank() } ?: states.firstOrNull()
}

data class ProveoNotificationItemUi(
    val id: Long,
    val unitId: Int?,
    val unitName: String,
    val title: String,
    val detail: String,
    val colorHex: String?,
    val timestampMillis: Long,
)

data class ProveoUiState(
    val mapMode: ProveoMapMode = ProveoMapMode.LIVE_MAP,
    val tileLayer: ProveoTileLayer = ProveoTileLayer.STREET,
    val searchQuery: String = "",
    val units: List<ProveoUnitUi> = emptyList(),
    val filteredUnits: List<ProveoUnitUi> = emptyList(),
    val selectedUnitId: Int? = null,
    val isLoadingUnitDetails: Boolean = false,
    val unitTypesTree: List<ProveoUnitTreeNode> = emptyList(),
    val standardUnitGroups: List<ProveoAdminUnit> = emptyList(),
    val selectedTypeIds: Set<Int> = emptySet(),
    val selectedStandardGroupIds: Set<Int> = emptySet(),
    val selectedStateFilter: Pair<Int, Int>? = null,
    val areas: List<ProveoArea> = emptyList(),
    val stateModels: List<ProveoStateModel> = emptyList(),
    val measurementDefs: List<ProveoMeasurementDef> = emptyList(),
    val notificationDefs: List<ProveoNotificationDef> = emptyList(),
    val notifications: List<ProveoNotificationItemUi> = emptyList(),
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val errorMessage: String? = null,
    val wsConnected: Boolean = false,
    val wsStatusDetail: String = "Sin sesión",
    val lastUpdatedLabel: String = "--:--:--",
    val cameraTarget: ProveoCameraTarget = ProveoCameraTarget(),
    val isExtrasSheetOpen: Boolean = false,
    val activeExtrasTab: ProveoExtrasTab = ProveoExtrasTab.TYPES_GROUPS,
    val proveoUsername: String = "",
    val proveoPassword: String = "",
    val isAuthenticating: Boolean = false,
    val authStatusMessage: String? = null,
    val statusBannerMessage: String? = null,
) {
    val requiresCredentials: Boolean
        get() = proveoUsername.isBlank() || proveoPassword.isBlank()

    val selectedUnit: ProveoUnitUi?
        get() = selectedUnitId?.let { id -> units.firstOrNull { it.unitId == id } }

    val activeFilterCount: Int
        get() = selectedTypeIds.size +
            selectedStandardGroupIds.size +
            if (selectedStateFilter != null) 1 else 0

    val plottedGpsCount: Int
        get() = filteredUnits.count { it.hasValidGps }
}

class ProveoViewModel(
    private val proveoRepository: ProveoRepository,
    private val settingsRepository: SettingsRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProveoUiState())
    val uiState: StateFlow<ProveoUiState> = _uiState.asStateFlow()

    private val unitsById = LinkedHashMap<Int, ProveoUnitUi>()
    private var stateModelMap: Map<Int, ProveoStateModel> = emptyMap()
    private var measurementDefMap: Map<Int, ProveoMeasurementDef> = emptyMap()
    private var notificationDefMap: Map<Int, ProveoNotificationDef> = emptyMap()
    private var treeTypeByUnitId: Map<Int, Int> = emptyMap()
    private var treeTypeNameById: Map<Int, String> = emptyMap()

    private var activeModeJob: Job? = null
    private var flushWsJob: Job? = null
    private var wsDirty = false
    private var nextNotificationId = 1L
    private var nextCameraRequestId = 1L
    private var currentLoadedMode: ProveoMapMode? = null

    init {
        observePreferences()
    }

    private fun observePreferences() {
        viewModelScope.launch {
            settingsRepository.preferencesFlow
                .map { prefs ->
                    Triple(
                        prefs.proveoMapMode,
                        prefs.proveoTileLayer,
                        prefs.proveoUsername to prefs.proveoPassword,
                    )
                }
                .distinctUntilChanged()
                .collect { (mode, layer, creds) ->
                    val hasCreds = creds.first.isNotBlank() && creds.second.isNotBlank()
                    _uiState.update {
                        it.copy(
                            mapMode = mode,
                            tileLayer = layer,
                            proveoUsername = creds.first,
                            proveoPassword = creds.second,
                        )
                    }
                    if (!hasCreds) {
                        activeModeJob?.cancel()
                        flushWsJob?.cancel()
                        wsDirty = false
                        currentLoadedMode = null
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                isRefreshing = false,
                                wsConnected = false,
                                wsStatusDetail = "Sin sesión",
                                errorMessage = null,
                            )
                        }
                    } else if (currentLoadedMode != mode) {
                        currentLoadedMode = mode
                        startMode(mode)
                    }
                }
        }
    }

    fun setMapMode(mode: ProveoMapMode) {
        if (_uiState.value.mapMode == mode) return
        viewModelScope.launch {
            settingsRepository.setProveoMapMode(mode)
        }
    }

    fun setTileLayer(layer: ProveoTileLayer) {
        if (_uiState.value.tileLayer == layer) return
        viewModelScope.launch {
            settingsRepository.setProveoTileLayer(layer)
        }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { state ->
            val filtered = applyFilters(
                allUnits = state.units,
                query = query,
                selectedTypeIds = state.selectedTypeIds,
                selectedStandardGroupIds = state.selectedStandardGroupIds,
                selectedStateFilter = state.selectedStateFilter,
                standardGroups = state.standardUnitGroups,
            )
            state.copy(searchQuery = query, filteredUnits = filtered)
        }
    }

    fun selectUnit(unitId: Int?, centerCamera: Boolean = true) {
        if (unitId == null) {
            _uiState.update { it.copy(selectedUnitId = null, statusBannerMessage = null) }
            return
        }
        val unit = unitsById[unitId] ?: _uiState.value.units.firstOrNull { it.unitId == unitId }
        _uiState.update { state ->
            val nextCamera = if (centerCamera && unit != null && unit.hasValidGps) {
                ProveoCameraTarget(
                    lat = unit.latDeg,
                    lon = unit.lonDeg,
                    zoom = maxOf(state.cameraTarget.zoom, 17.0f),
                    requestId = nextCameraRequestId++,
                )
            } else {
                state.cameraTarget
            }
            val banner = if (centerCamera && unit != null && !unit.hasValidGps) {
                "${unit.unitName} sin coordenadas GPS reportadas"
            } else {
                null
            }
            state.copy(
                selectedUnitId = unitId,
                cameraTarget = nextCamera,
                statusBannerMessage = banner,
            )
        }

        if (_uiState.value.mapMode == ProveoMapMode.STANDARD_MAP) {
            fetchStandardUnitDetailAndRefreshPosition(unitId)
        }
    }

    fun centerOnLim() {
        _uiState.update { state ->
            state.copy(
                cameraTarget = ProveoCameraTarget(
                    lat = LIM_LAT,
                    lon = LIM_LON,
                    zoom = LIM_DEFAULT_ZOOM,
                    requestId = nextCameraRequestId++,
                ),
            )
        }
    }

    fun jumpToArea(area: ProveoArea) {
        val (lat, lon) = areaCenter(area)
        _uiState.update { state ->
            state.copy(
                isExtrasSheetOpen = false,
                cameraTarget = ProveoCameraTarget(
                    lat = lat,
                    lon = lon,
                    zoom = 16.8f,
                    requestId = nextCameraRequestId++,
                ),
            )
        }
    }

    fun openExtrasSheet(tab: ProveoExtrasTab = _uiState.value.activeExtrasTab) {
        _uiState.update { it.copy(isExtrasSheetOpen = true, activeExtrasTab = tab) }
    }

    fun dismissExtrasSheet() {
        _uiState.update { it.copy(isExtrasSheetOpen = false) }
    }

    fun selectExtrasTab(tab: ProveoExtrasTab) {
        _uiState.update { it.copy(activeExtrasTab = tab) }
    }

    fun toggleTypeFilter(typeId: Int) {
        _uiState.update { state ->
            val next = if (typeId in state.selectedTypeIds) {
                state.selectedTypeIds - typeId
            } else {
                state.selectedTypeIds + typeId
            }
            state.copy(
                selectedTypeIds = next,
                filteredUnits = applyFilters(
                    allUnits = state.units,
                    query = state.searchQuery,
                    selectedTypeIds = next,
                    selectedStandardGroupIds = state.selectedStandardGroupIds,
                    selectedStateFilter = state.selectedStateFilter,
                    standardGroups = state.standardUnitGroups,
                ),
            )
        }
    }

    fun toggleStandardGroupFilter(groupId: Int) {
        _uiState.update { state ->
            val next = if (groupId in state.selectedStandardGroupIds) {
                state.selectedStandardGroupIds - groupId
            } else {
                state.selectedStandardGroupIds + groupId
            }
            state.copy(
                selectedStandardGroupIds = next,
                filteredUnits = applyFilters(
                    allUnits = state.units,
                    query = state.searchQuery,
                    selectedTypeIds = state.selectedTypeIds,
                    selectedStandardGroupIds = next,
                    selectedStateFilter = state.selectedStateFilter,
                    standardGroups = state.standardUnitGroups,
                ),
            )
        }
        if (_uiState.value.mapMode == ProveoMapMode.STANDARD_MAP) {
            refreshNow()
        }
    }

    fun setStateFilter(modelId: Int, stateId: Int) {
        val target = modelId to stateId
        _uiState.update { state ->
            val next = if (state.selectedStateFilter == target) null else target
            state.copy(
                selectedStateFilter = next,
                filteredUnits = applyFilters(
                    allUnits = state.units,
                    query = state.searchQuery,
                    selectedTypeIds = state.selectedTypeIds,
                    selectedStandardGroupIds = state.selectedStandardGroupIds,
                    selectedStateFilter = next,
                    standardGroups = state.standardUnitGroups,
                ),
            )
        }
    }

    fun clearAllFilters() {
        _uiState.update { state ->
            state.copy(
                selectedTypeIds = emptySet(),
                selectedStandardGroupIds = emptySet(),
                selectedStateFilter = null,
                filteredUnits = applyFilters(
                    allUnits = state.units,
                    query = state.searchQuery,
                    selectedTypeIds = emptySet(),
                    selectedStandardGroupIds = emptySet(),
                    selectedStateFilter = null,
                    standardGroups = state.standardUnitGroups,
                ),
            )
        }
    }

    fun dismissBanner() {
        _uiState.update { it.copy(statusBannerMessage = null) }
    }

    fun refreshNow() {
        startMode(_uiState.value.mapMode, isManualRefresh = true)
    }

    fun saveCredentialsAndReconnect(username: String, password: String) {
        val cleanUser = username.trim()
        if (cleanUser.isBlank() || password.isBlank()) {
            _uiState.update { it.copy(authStatusMessage = "Ingresá usuario y clave válidos") }
            return
        }
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isAuthenticating = true,
                    authStatusMessage = "Autenticando en Proveo…",
                )
            }
            when (val res = proveoRepository.login(cleanUser, password)) {
                is ApiResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isAuthenticating = false,
                            authStatusMessage = "Error: ${res.message}",
                        )
                    }
                }
                is ApiResult.Success -> {
                    settingsRepository.setProveoCredentials(cleanUser, password)
                    currentLoadedMode = _uiState.value.mapMode
                    _uiState.update {
                        it.copy(
                            proveoUsername = cleanUser,
                            proveoPassword = password,
                            isAuthenticating = false,
                            authStatusMessage = "Conectado como ${res.data.username}",
                            errorMessage = null,
                        )
                    }
                    startMode(_uiState.value.mapMode, isManualRefresh = true)
                }
            }
        }
    }

    fun reconnectSession() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isAuthenticating = true,
                    authStatusMessage = "Renovando sesión SSO + JWT…",
                )
            }
            when (val res = proveoRepository.ensureAuthenticated(forceRefresh = true)) {
                is ApiResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isAuthenticating = false,
                            authStatusMessage = "Error: ${res.message}",
                        )
                    }
                }
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isAuthenticating = false,
                            authStatusMessage = "Sesión renovada (${res.data.username})",
                            errorMessage = null,
                        )
                    }
                    startMode(_uiState.value.mapMode, isManualRefresh = true)
                }
            }
        }
    }

    private fun startMode(mode: ProveoMapMode, isManualRefresh: Boolean = false) {
        activeModeJob?.cancel()
        flushWsJob?.cancel()
        wsDirty = false

        if (_uiState.value.requiresCredentials) {
            _uiState.update {
                it.copy(
                    isLoading = false,
                    isRefreshing = false,
                    wsConnected = false,
                    wsStatusDetail = "Sin sesión",
                    errorMessage = null,
                )
            }
            return
        }

        activeModeJob = viewModelScope.launch {
            when (mode) {
                ProveoMapMode.LIVE_MAP -> runLiveMap(isManualRefresh)
                ProveoMapMode.STANDARD_MAP -> runStandardMap(isManualRefresh)
            }
        }
    }

    private suspend fun runLiveMap(isManualRefresh: Boolean) {
        _uiState.update {
            it.copy(
                isLoading = !isManualRefresh && unitsById.isEmpty(),
                isRefreshing = isManualRefresh || unitsById.isNotEmpty(),
                errorMessage = null,
                wsStatusDetail = "Cargando mapa en vivo…",
            )
        }

        when (val bundleRes = proveoRepository.loadLiveMapBundle()) {
            is ApiResult.Error -> {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isRefreshing = false,
                        wsConnected = false,
                        wsStatusDetail = "Error",
                        errorMessage = bundleRes.message,
                    )
                }
                return
            }
            is ApiResult.Success -> {
                applyLiveBundle(bundleRes.data)
            }
        }

        // Start coalescing ticker so high-frequency WebSocket frames never overwhelm Compose.
        flushWsJob = viewModelScope.launch {
            while (isActive) {
                delay(180L)
                if (wsDirty) {
                    wsDirty = false
                    publishUnitsFromMap(updateTimestamp = true)
                }
            }
        }

        // Observe WebSocket feed with automatic reconnect on unexpected drop.
        while (viewModelScope.isActive) {
            proveoRepository.observeLiveFeed().collect { event ->
                handleWsEvent(event)
            }
            if (!viewModelScope.isActive) break
            _uiState.update {
                it.copy(wsConnected = false, wsStatusDetail = "Reconectando…")
            }
            delay(4_000L)
        }
    }

    private fun applyLiveBundle(bundle: ProveoLiveMapBundle) {
        stateModelMap = bundle.stateModels.associateBy { it.id }
        measurementDefMap = bundle.measurements.associateBy { it.id }
        notificationDefMap = bundle.notifications.associateBy { it.id }

        val typeByUnit = HashMap<Int, Int>()
        val typeNames = HashMap<Int, String>()
        bundle.unitTypesTree.forEach { node ->
            typeNames[node.id] = node.name
            node.units.forEach { leaf ->
                typeByUnit[leaf.unitId] = node.id
            }
        }
        treeTypeByUnitId = typeByUnit
        treeTypeNameById = typeNames

        val snapshotById = bundle.initialItems.associateBy { it.unitId }
        unitsById.clear()

        bundle.units
            .filter { !it.deleted && it.mapVisible }
            .forEach { unit ->
                val snap = snapshotById[unit.unitId]
                val geo = snap?.geoInfo
                val typeId = typeByUnit[unit.unitId] ?: unit.unitTypeId
                val typeName = unit.unitTypeName?.takeIf { it.isNotBlank() }
                    ?: typeNames[typeId].orEmpty()

                unitsById[unit.unitId] = ProveoUnitUi(
                    unitId = unit.unitId,
                    unitName = snap?.unitName?.takeIf { it.isNotBlank() } ?: unit.unitName,
                    unitTypeId = typeId,
                    unitTypeName = typeName,
                    remark = snap?.remark ?: unit.remark.orEmpty(),
                    extraRemark = unit.extraRemark.orEmpty(),
                    energyType = snap?.energyType.orEmpty(),
                    iconType = snap?.iconType.orEmpty(),
                    latDeg = geo?.latDeg ?: 0.0,
                    lonDeg = geo?.lonDeg ?: 0.0,
                    hasValidGps = geo?.hasValidGps == true,
                    areaId = geo?.areaId,
                    areaName = geo?.area?.takeIf { it.isNotBlank() } ?: snap?.area.orEmpty(),
                    trustedGps = geo?.trusted == true,
                    userName = snap?.useInfo?.userName.orEmpty(),
                    personalNumber = snap?.useInfo?.personalNumber.orEmpty(),
                    keepAliveTime = snap?.keepAliveTime ?: 0L,
                    geoBeginTime = geo?.beginTime ?: 0L,
                    states = snap?.states?.map { it.toUi() }.orEmpty(),
                    measurements = snap?.measurements?.map { it.toUi() }.orEmpty(),
                    mapVisible = unit.mapVisible,
                )
            }

        // Also include snapshot items that may not have appeared in units list
        bundle.initialItems.forEach { snap ->
            if (!unitsById.containsKey(snap.unitId)) {
                val geo = snap.geoInfo
                val typeId = typeByUnit[snap.unitId] ?: 0
                unitsById[snap.unitId] = ProveoUnitUi(
                    unitId = snap.unitId,
                    unitName = snap.unitName,
                    unitTypeId = typeId,
                    unitTypeName = typeNames[typeId].orEmpty(),
                    remark = snap.remark.orEmpty(),
                    energyType = snap.energyType.orEmpty(),
                    iconType = snap.iconType.orEmpty(),
                    latDeg = geo?.latDeg ?: 0.0,
                    lonDeg = geo?.lonDeg ?: 0.0,
                    hasValidGps = geo?.hasValidGps == true,
                    areaId = geo?.areaId,
                    areaName = geo?.area?.takeIf { it.isNotBlank() } ?: snap.area.orEmpty(),
                    trustedGps = geo?.trusted == true,
                    userName = snap.useInfo?.userName.orEmpty(),
                    personalNumber = snap.useInfo?.personalNumber.orEmpty(),
                    keepAliveTime = snap.keepAliveTime,
                    geoBeginTime = geo?.beginTime ?: 0L,
                    states = snap.states.map { it.toUi() },
                    measurements = snap.measurements.map { it.toUi() },
                )
            }
        }

        val sortedList = unitsById.values.sortedBy { it.unitName.lowercase() }
        val activeAreas = bundle.areas
            .filter { !it.deleted && it.areaPoints.isNotEmpty() }
            .sortedWith(compareBy<ProveoArea> { it.priority }.thenBy { it.areaName.lowercase() })

        _uiState.update { state ->
            state.copy(
                isLoading = false,
                isRefreshing = false,
                errorMessage = null,
                units = sortedList,
                filteredUnits = applyFilters(
                    allUnits = sortedList,
                    query = state.searchQuery,
                    selectedTypeIds = state.selectedTypeIds,
                    selectedStandardGroupIds = state.selectedStandardGroupIds,
                    selectedStateFilter = state.selectedStateFilter,
                    standardGroups = state.standardUnitGroups,
                ),
                unitTypesTree = bundle.unitTypesTree,
                areas = activeAreas,
                stateModels = bundle.stateModels.filter { it.active || it.states.isNotEmpty() },
                measurementDefs = bundle.measurements,
                notificationDefs = bundle.notifications,
                lastUpdatedLabel = currentTimeLabel(),
            )
        }
    }

    private fun handleWsEvent(event: ProveoWsEvent) {
        when (event) {
            is ProveoWsEvent.ConnectionState -> {
                _uiState.update {
                    it.copy(
                        wsConnected = event.connected,
                        wsStatusDetail = if (event.connected) "LIVE" else event.detail.ifBlank { "Desconectado" },
                    )
                }
            }
            ProveoWsEvent.Expired -> {
                _uiState.update {
                    it.copy(wsConnected = false, wsStatusDetail = "Renovando token…")
                }
            }
            is ProveoWsEvent.Geo -> updateUnitGeo(event.data)
            is ProveoWsEvent.State -> updateUnitState(event.data)
            is ProveoWsEvent.UseUser -> updateUnitUser(event.data)
            is ProveoWsEvent.KeepAlive -> updateUnitKeepAlive(event.unitId, event.createTime)
            is ProveoWsEvent.Measurement -> updateUnitMeasurement(event.data)
            is ProveoWsEvent.Notification -> appendNotification(event.rawJson, event.unitId)
            is ProveoWsEvent.FisStand -> Unit
        }
    }

    private fun updateUnitGeo(geo: ProveoGeoInfo) {
        val current = unitsById[geo.unitId] ?: return
        unitsById[geo.unitId] = current.copy(
            latDeg = if (geo.hasValidGps) geo.latDeg else current.latDeg,
            lonDeg = if (geo.hasValidGps) geo.lonDeg else current.lonDeg,
            hasValidGps = current.hasValidGps || geo.hasValidGps,
            areaId = geo.areaId ?: current.areaId,
            areaName = geo.area?.takeIf { it.isNotBlank() } ?: current.areaName,
            trustedGps = geo.trusted,
            geoBeginTime = if (geo.beginTime > 0L) geo.beginTime else current.geoBeginTime,
        )
        wsDirty = true
    }

    private fun updateUnitState(st: ProveoUnitState) {
        val current = unitsById[st.unitId] ?: return
        val mapped = st.toUi()
        val updatedStates = current.states
            .filterNot { it.modelId == st.stateModelId }
            .plus(mapped)
        unitsById[st.unitId] = current.copy(states = updatedStates)
        wsDirty = true
    }

    private fun updateUnitUser(useInfo: ProveoUseInfo) {
        val current = unitsById[useInfo.unitId] ?: return
        unitsById[useInfo.unitId] = current.copy(
            userName = useInfo.userName.orEmpty(),
            personalNumber = useInfo.personalNumber.orEmpty(),
        )
        wsDirty = true
    }

    private fun updateUnitKeepAlive(unitId: Int, createTime: Long) {
        val current = unitsById[unitId] ?: return
        unitsById[unitId] = current.copy(keepAliveTime = createTime)
        wsDirty = true
    }

    private fun updateUnitMeasurement(m: ProveoUnitMeasurement) {
        val current = unitsById[m.unitId] ?: return
        val mapped = m.toUi()
        val updated = current.measurements
            .filterNot { it.defId == m.measurementDefnId }
            .plus(mapped)
        unitsById[m.unitId] = current.copy(measurements = updated)
        wsDirty = true
    }

    private fun appendNotification(rawJson: String, unitId: Int?) {
        val parsed = runCatching { SiataNetwork.json.decodeFromString<JsonObject>(rawJson) }.getOrNull()
        val dataObj = parsed?.get("data") as? JsonObject
        val notifDefId = dataObj?.get("notificationId")?.jsonPrimitive?.intOrNull
            ?: dataObj?.get("notificationDefnId")?.jsonPrimitive?.intOrNull
        val createTime = dataObj?.get("createTime")?.jsonPrimitive?.longOrNull
            ?: System.currentTimeMillis()
        val messageText = dataObj?.get("message")?.jsonPrimitive?.content
            ?: dataObj?.get("remark")?.jsonPrimitive?.content
            ?: dataObj?.get("description")?.jsonPrimitive?.content
            ?: ""

        val def = notifDefId?.let { notificationDefMap[it] }
        val unitName = unitId?.let { unitsById[it]?.unitName } ?: unitId?.let { "Equipo #$it" } ?: "Sistema"
        val title = def?.name?.takeIf { it.isNotBlank() }
            ?: def?.defaultName?.takeIf { it.isNotBlank() }
            ?: "Alerta Proveo"
        val detail = messageText.ifBlank {
            dataObj?.entries
                ?.filter { it.key !in setOf("unitId", "notificationId", "notificationDefnId", "createTime") }
                ?.take(3)
                ?.joinToString(" · ") { "${it.key}: ${it.value.jsonPrimitive.content}" }
                .orEmpty()
        }

        val item = ProveoNotificationItemUi(
            id = nextNotificationId++,
            unitId = unitId,
            unitName = unitName,
            title = title,
            detail = detail.ifBlank { "Evento en tiempo real" },
            colorHex = def?.rgbColor,
            timestampMillis = normalizeEpochMillis(createTime),
        )

        _uiState.update { state ->
            state.copy(notifications = (listOf(item) + state.notifications).take(80))
        }
    }

    private suspend fun runStandardMap(isManualRefresh: Boolean) {
        _uiState.update {
            it.copy(
                isLoading = !isManualRefresh && unitsById.isEmpty(),
                isRefreshing = true,
                wsConnected = false,
                wsStatusDetail = "Polling 60s",
                errorMessage = null,
            )
        }

        val (unitsRes, groupsRes) = coroutineScope {
            val u = async { proveoRepository.getStandardUnits() }
            val g = async { proveoRepository.getStandardUnitGroups() }
            u.await() to g.await()
        }

        if (unitsRes is ApiResult.Error) {
            _uiState.update {
                it.copy(
                    isLoading = false,
                    isRefreshing = false,
                    errorMessage = unitsRes.message,
                )
            }
            return
        }

        val adminUnits = (unitsRes as ApiResult.Success).data
            .filter { !it.deleted && it.mapVisible }
        val groups = (groupsRes as? ApiResult.Success)?.data
            ?.filter { !it.deleted }
            .orEmpty()

        unitsById.clear()
        adminUnits.forEach { admin ->
            unitsById[admin.unitId] = ProveoUnitUi(
                unitId = admin.unitId,
                unitName = admin.unitName,
                unitTypeId = admin.unitTypeId,
                unitTypeName = admin.unitTypeName.orEmpty(),
                remark = admin.remark.orEmpty(),
                extraRemark = admin.extraRemark.orEmpty(),
                energyType = admin.energyType.orEmpty(),
                adminDetails = admin,
                mapVisible = admin.mapVisible,
            )
        }

        _uiState.update { state ->
            val sorted = unitsById.values.sortedBy { it.unitName.lowercase() }
            state.copy(
                isLoading = false,
                standardUnitGroups = groups,
                units = sorted,
                filteredUnits = applyFilters(
                    allUnits = sorted,
                    query = state.searchQuery,
                    selectedTypeIds = state.selectedTypeIds,
                    selectedStandardGroupIds = state.selectedStandardGroupIds,
                    selectedStateFilter = state.selectedStateFilter,
                    standardGroups = groups,
                ),
            )
        }

        while (viewModelScope.isActive) {
            val pollIds = computeStandardPollIds()
            if (pollIds.isNotEmpty()) {
                _uiState.update { it.copy(isRefreshing = true) }
                when (val pollRes = proveoRepository.pollStandardMapUnits(pollIds)) {
                    is ApiResult.Error -> {
                        _uiState.update {
                            it.copy(
                                isRefreshing = false,
                                errorMessage = pollRes.message,
                            )
                        }
                    }
                    is ApiResult.Success -> {
                        applyStandardPoll(pollRes.data)
                    }
                }
            } else {
                _uiState.update { it.copy(isRefreshing = false) }
            }
            delay(60_000L)
        }
    }

    private fun computeStandardPollIds(): List<Int> {
        val state = _uiState.value
        val candidateUnits = if (state.selectedTypeIds.isEmpty() && state.selectedStandardGroupIds.isEmpty()) {
            unitsById.values
        } else {
            val groupUnitTypeIds = state.standardUnitGroups
                .filter { it.unitId in state.selectedStandardGroupIds }
                .map { it.unitTypeId }
                .filter { it != 0 }
                .toSet()

            unitsById.values.filter { unit ->
                val matchesType = state.selectedTypeIds.isEmpty() || unit.unitTypeId in state.selectedTypeIds
                val matchesGroup = state.selectedStandardGroupIds.isEmpty() ||
                    unit.unitId in state.selectedStandardGroupIds ||
                    unit.unitTypeId in groupUnitTypeIds
                matchesType && matchesGroup
            }
        }
        val ids = LinkedHashSet<Int>()
        candidateUnits.forEach { ids.add(it.unitId) }
        state.selectedUnitId?.let { ids.add(it) }
        return ids.toList()
    }

    private fun applyStandardPoll(poll: ProveoStandardMapPoll) {
        poll.positions.forEach { pos ->
            val current = unitsById[pos.unitId] ?: return@forEach
            unitsById[pos.unitId] = current.copy(
                latDeg = if (pos.hasValidGps) pos.latDeg else current.latDeg,
                lonDeg = if (pos.hasValidGps) pos.lonDeg else current.lonDeg,
                hasValidGps = current.hasValidGps || pos.hasValidGps,
                speed = pos.speed,
                positionText = pos.position.orEmpty(),
                areaName = pos.areaName?.takeIf { it.isNotBlank() } ?: current.areaName,
                trustedGps = pos.trusted,
                geoBeginTime = if (pos.beginTime > 0L) pos.beginTime else current.geoBeginTime,
                keepAliveTime = if (pos.endTime > 0L) pos.endTime else current.keepAliveTime,
            )
        }

        poll.overviews.forEach { ov ->
            val current = unitsById[ov.unitId] ?: return@forEach
            val mappedStates = ov.statusMap.map { entry ->
                val model = stateModelMap[entry.statusModelId]
                val def = model?.states?.firstOrNull { it.stateId == entry.statusStateId }
                ProveoUnitStateUi(
                    modelId = entry.statusModelId,
                    modelName = model?.remark?.takeIf { it.isNotBlank() } ?: "Modelo ${entry.statusModelId}",
                    stateId = entry.statusStateId,
                    stateName = def?.remark?.takeIf { it.isNotBlank() } ?: "Estado ${entry.statusStateId}",
                    colorHex = def?.color,
                    beginTime = 0L,
                )
            }
            unitsById[ov.unitId] = current.copy(
                areaId = if (ov.areaId > 0) ov.areaId else current.areaId,
                areaName = ov.areaName?.takeIf { it.isNotBlank() } ?: current.areaName,
                states = if (mappedStates.isNotEmpty()) mappedStates else current.states,
            )
        }

        val measByUnit = poll.measurements.groupBy { it.unitId }
        measByUnit.forEach { (unitId, items) ->
            val current = unitsById[unitId] ?: return@forEach
            val mapped = items.map { item ->
                ProveoUnitMeasurementUi(
                    defId = item.measurementId,
                    label = item.measurement?.takeIf { it.isNotBlank() }
                        ?: measurementDefMap[item.measurementId]?.name
                        ?: "Medición ${item.measurementId}",
                    value = item.value,
                    unit = item.measurementUnit?.takeIf { it.isNotBlank() }
                        ?: measurementDefMap[item.measurementId]?.measurementUnit.orEmpty(),
                    timestamp = item.timeStamp,
                )
            }
            unitsById[unitId] = current.copy(measurements = mapped)
        }

        publishUnitsFromMap(updateTimestamp = true, clearRefresh = true)
    }

    private fun fetchStandardUnitDetailAndRefreshPosition(unitId: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingUnitDetails = true) }
            val detailsRes = proveoRepository.getStandardUnitDetails(unitId)
            if (detailsRes is ApiResult.Success) {
                val detail = detailsRes.data
                val current = unitsById[unitId]
                if (current != null) {
                    unitsById[unitId] = current.copy(
                        unitName = detail.unitName.ifBlank { current.unitName },
                        unitTypeId = if (detail.unitTypeId != 0) detail.unitTypeId else current.unitTypeId,
                        unitTypeName = detail.unitTypeName?.takeIf { it.isNotBlank() } ?: current.unitTypeName,
                        remark = detail.remark?.takeIf { it.isNotBlank() } ?: current.remark,
                        extraRemark = detail.extraRemark?.takeIf { it.isNotBlank() } ?: current.extraRemark,
                        energyType = detail.energyType?.takeIf { it.isNotBlank() } ?: current.energyType,
                        adminDetails = detail,
                    )
                    publishUnitsFromMap(updateTimestamp = false)
                }
            }

            // Ensure position/overview/measurements are freshly polled if unit lacked GPS
            val currentAfter = unitsById[unitId]
            if (currentAfter != null && !currentAfter.hasValidGps) {
                val pollRes = proveoRepository.pollStandardMapUnits(listOf(unitId))
                if (pollRes is ApiResult.Success) {
                    applyStandardPoll(pollRes.data)
                    val refreshed = unitsById[unitId]
                    if (refreshed != null && refreshed.hasValidGps) {
                        _uiState.update { state ->
                            if (state.selectedUnitId == unitId) {
                                state.copy(
                                    cameraTarget = ProveoCameraTarget(
                                        lat = refreshed.latDeg,
                                        lon = refreshed.lonDeg,
                                        zoom = maxOf(state.cameraTarget.zoom, 17.0f),
                                        requestId = nextCameraRequestId++,
                                    ),
                                    statusBannerMessage = null,
                                )
                            } else {
                                state
                            }
                        }
                    }
                }
            }
            _uiState.update { it.copy(isLoadingUnitDetails = false) }
        }
    }

    private fun publishUnitsFromMap(updateTimestamp: Boolean, clearRefresh: Boolean = false) {
        val sorted = unitsById.values.sortedBy { it.unitName.lowercase() }
        _uiState.update { state ->
            state.copy(
                isRefreshing = if (clearRefresh) false else state.isRefreshing,
                errorMessage = if (clearRefresh) null else state.errorMessage,
                units = sorted,
                filteredUnits = applyFilters(
                    allUnits = sorted,
                    query = state.searchQuery,
                    selectedTypeIds = state.selectedTypeIds,
                    selectedStandardGroupIds = state.selectedStandardGroupIds,
                    selectedStateFilter = state.selectedStateFilter,
                    standardGroups = state.standardUnitGroups,
                ),
                lastUpdatedLabel = if (updateTimestamp) currentTimeLabel() else state.lastUpdatedLabel,
            )
        }
    }

    private fun applyFilters(
        allUnits: List<ProveoUnitUi>,
        query: String,
        selectedTypeIds: Set<Int>,
        selectedStandardGroupIds: Set<Int>,
        selectedStateFilter: Pair<Int, Int>?,
        standardGroups: List<ProveoAdminUnit>,
    ): List<ProveoUnitUi> {
        val cleanQuery = query.trim().lowercase()
        val groupTypeIds = if (selectedStandardGroupIds.isEmpty()) {
            emptySet()
        } else {
            standardGroups
                .filter { it.unitId in selectedStandardGroupIds }
                .map { it.unitTypeId }
                .filter { it != 0 }
                .toSet()
        }

        return allUnits.filter { unit ->
            val matchesQuery = if (cleanQuery.isEmpty()) {
                true
            } else {
                unit.unitName.contains(cleanQuery, ignoreCase = true) ||
                    unit.areaName.contains(cleanQuery, ignoreCase = true) ||
                    unit.userName.contains(cleanQuery, ignoreCase = true) ||
                    unit.personalNumber.contains(cleanQuery, ignoreCase = true) ||
                    unit.unitTypeName.contains(cleanQuery, ignoreCase = true) ||
                    (unit.adminDetails?.registration?.contains(cleanQuery, ignoreCase = true) == true)
            }
            if (!matchesQuery) return@filter false

            if (selectedTypeIds.isNotEmpty() && unit.unitTypeId !in selectedTypeIds) {
                return@filter false
            }

            if (selectedStandardGroupIds.isNotEmpty()) {
                val matchesGroup = unit.unitId in selectedStandardGroupIds ||
                    unit.unitTypeId in groupTypeIds
                if (!matchesGroup) return@filter false
            }

            if (selectedStateFilter != null) {
                val (mId, sId) = selectedStateFilter
                val hasState = unit.states.any { it.modelId == mId && it.stateId == sId }
                if (!hasState) return@filter false
            }

            true
        }
    }

    private fun ProveoUnitState.toUi(): ProveoUnitStateUi {
        val model = stateModelMap[stateModelId]
        val def = model?.states?.firstOrNull { it.stateId == stateId }
        return ProveoUnitStateUi(
            modelId = stateModelId,
            modelName = model?.remark?.takeIf { it.isNotBlank() } ?: "Estado",
            stateId = stateId,
            stateName = def?.remark?.takeIf { it.isNotBlank() }
                ?: remark?.takeIf { it.isNotBlank() }
                ?: "ID $stateId",
            colorHex = def?.color,
            beginTime = beginTime,
        )
    }

    private fun ProveoUnitMeasurement.toUi(): ProveoUnitMeasurementUi {
        val def = measurementDefMap[measurementDefnId]
        return ProveoUnitMeasurementUi(
            defId = measurementDefnId,
            label = def?.name?.takeIf { it.isNotBlank() } ?: "Medición #$measurementDefnId",
            value = measurementValue,
            unit = def?.measurementUnit.orEmpty(),
            timestamp = createTime,
        )
    }

    private fun areaCenter(area: ProveoArea): Pair<Double, Double> {
        if (area.minLatMsec != 0L && area.maxLatMsec != 0L &&
            area.minLongMsec != 0L && area.maxLongMsec != 0L
        ) {
            val lat = (ProveoCoordHelper.msecToDegrees(area.minLatMsec) +
                ProveoCoordHelper.msecToDegrees(area.maxLatMsec)) / 2.0
            val lon = (ProveoCoordHelper.msecToDegrees(area.minLongMsec) +
                ProveoCoordHelper.msecToDegrees(area.maxLongMsec)) / 2.0
            return lat to lon
        }
        val pts = area.areaPoints
        if (pts.isEmpty()) return LIM_LAT to LIM_LON
        val avgLat = pts.map { it.latDeg }.average()
        val avgLon = pts.map { it.lonDeg }.average()
        return avgLat to avgLon
    }

    private fun currentTimeLabel(): String =
        Instant.now().atZone(LIMA_ZONE).format(TIME_FORMATTER)

    override fun onCleared() {
        super.onCleared()
        activeModeJob?.cancel()
        flushWsJob?.cancel()
    }

    companion object {
        fun factory(
            proveoRepository: ProveoRepository,
            settingsRepository: SettingsRepository,
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return ProveoViewModel(
                    proveoRepository = proveoRepository,
                    settingsRepository = settingsRepository,
                ) as T
            }
        }
    }
}

internal fun parseProveoColor(raw: String?): Color? {
    val clean = raw?.trim()?.takeIf { it.isNotEmpty() } ?: return null
    clean.parseSiataCssColor()?.let { return it }
    if (clean.length == 6 && clean.all { it in '0'..'9' || it in 'a'..'f' || it in 'A'..'F' }) {
        return clean.toLongOrNull(16)?.let { Color(0xFF000000L or it) }
    }
    if (clean.startsWith("rgb(", ignoreCase = true) && clean.endsWith(")")) {
        val parts = clean.substring(4, clean.length - 1).split(',').mapNotNull { it.trim().toIntOrNull() }
        if (parts.size >= 3) {
            return Color(
                red = parts[0].coerceIn(0, 255),
                green = parts[1].coerceIn(0, 255),
                blue = parts[2].coerceIn(0, 255),
            )
        }
    }
    return null
}

internal fun normalizeEpochMillis(epoch: Long): Long {
    if (epoch <= 0L) return 0L
    return if (epoch < 10_000_000_000L) epoch * 1000L else epoch
}

internal fun formatProveoTime(epoch: Long, includeDate: Boolean = false): String {
    val millis = normalizeEpochMillis(epoch)
    if (millis <= 0L) return "--:--"
    return runCatching {
        Instant.ofEpochMilli(millis)
            .atZone(LIMA_ZONE)
            .format(if (includeDate) DATE_TIME_FORMATTER else TIME_FORMATTER)
    }.getOrDefault("--:--")
}
