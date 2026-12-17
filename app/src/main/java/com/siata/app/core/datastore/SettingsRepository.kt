package com.siata.app.core.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.siata.app.core.designsystem.SiataThemeMode
import com.siata.app.core.model.AuthSession
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.siataDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "siata_preferences",
)

enum class FlightViewMode(
    val storageKey: String,
    val label: String,
) {
    HORIZONTAL_TABLE("horizontal_table", "Horizontal SIATA"),
    RESPONSIVE_TABLE("responsive_table", "Responsiva (sin scroll)"),
    CARDS("cards", "Tarjetas"),
    ;

    companion object {
        fun fromKey(key: String?): FlightViewMode =
            entries.firstOrNull { it.storageKey == key } ?: HORIZONTAL_TABLE
    }
}

enum class FlightColumn(
    val storageKey: String,
    val label: String,
) {
    VL("vl", "VL"),
    VS("vs", "VS"),
    TI("ti", "TI"),
    MODELO("modelo", "MODELO"),
    ORIGEN("origen", "ORIGEN"),
    DESTINO("destino", "DESTINO"),
    ETA("eta", "ETA"),
    ETD("etd", "ETD"),
    MATRICULA("matricula", "MATRÍCULA"),
    PL("pl", "PL"),
    PS("ps", "PS"),
    LIDER("lider", "LÍDER"),
    GPU("gpu", "GPU"),
    ACU("acu", "ACU"),
    APU("apu", "APU"),
    OBS("obs", "OBS"),
    ;

    companion object {
        val ALL: Set<FlightColumn> get() = entries.toSet()

        val ESSENTIAL_PRESET: Set<FlightColumn> = setOf(
            VL, VS, ORIGEN, DESTINO, ETA, ETD, PL, PS, LIDER,
        )

        val EQUIPMENT_PRESET: Set<FlightColumn> = setOf(
            VL, VS, MODELO, MATRICULA, PL, PS, LIDER, GPU, ACU, APU, OBS,
        )

        fun encodeSet(columns: Set<FlightColumn>): String {
            val safe = columns.ifEmpty { ALL }
            return entries.filter { it in safe }.joinToString("|") { it.storageKey }
        }

        fun decodeSet(raw: String?): Set<FlightColumn> {
            if (raw.isNullOrBlank()) return ALL
            val parsed = raw.split('|')
                .mapNotNull { key -> entries.firstOrNull { it.storageKey == key.trim() } }
                .toSet()
            return parsed.ifEmpty { ALL }
        }

        fun toggleColumn(
            current: Set<FlightColumn>,
            column: FlightColumn,
            visible: Boolean,
        ): Set<FlightColumn> {
            if (visible) return current + column
            val reduced = current - column
            return reduced.ifEmpty { current }
        }
    }
}

enum class ProveoMapMode(
    val storageKey: String,
    val label: String,
) {
    LIVE_MAP("live_map", "Live Map"),
    STANDARD_MAP("standard_map", "Standard Map"),
    ;

    companion object {
        fun fromKey(key: String?): ProveoMapMode =
            entries.firstOrNull { it.storageKey == key } ?: LIVE_MAP
    }
}

enum class ProveoTileLayer(
    val storageKey: String,
    val label: String,
) {
    STREET("street", "Calle OSM"),
    SATELLITE("satellite", "Satélite"),
    ;

    companion object {
        fun fromKey(key: String?): ProveoTileLayer =
            entries.firstOrNull { it.storageKey == key } ?: STREET
    }
}

data class UserPreferences(
    val themeMode: SiataThemeMode = SiataThemeMode.DARK_METAL,
    val compactMode: Boolean = true,
    val animationsEnabled: Boolean = true,
    val autoRefreshEnabled: Boolean = true,
    val refreshIntervalSeconds: Int = 30,
    val flightViewMode: FlightViewMode = FlightViewMode.HORIZONTAL_TABLE,
    val useSiataWebColors: Boolean = true,
    val compactFilterBox: Boolean = true,
    val showKpiStrip: Boolean = false,
    val hideLandedFlights: Boolean = false,
    val hideIncomingSoonFlights: Boolean = false,
    val hidePendingArrivalFlights: Boolean = false,
    val visibleFlightColumns: Set<FlightColumn> = FlightColumn.entries.toSet(),
    val proveoUsername: String = "",
    val proveoPassword: String = "",
    val proveoMapMode: ProveoMapMode = ProveoMapMode.LIVE_MAP,
    val proveoTileLayer: ProveoTileLayer = ProveoTileLayer.STREET,
    val authSession: AuthSession = AuthSession(),
)

typealias AppPreferences = UserPreferences

class SettingsRepository(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val COMPACT_MODE = booleanPreferencesKey("compact_mode")
        val ANIMATIONS_ENABLED = booleanPreferencesKey("animations_enabled")
        val AUTO_REFRESH_ENABLED = booleanPreferencesKey("auto_refresh_enabled")
        val REFRESH_INTERVAL_SEC = intPreferencesKey("refresh_interval_sec")
        val FLIGHT_VIEW_MODE = stringPreferencesKey("flight_view_mode")
        val USE_SIATA_WEB_COLORS = booleanPreferencesKey("use_siata_web_colors")
        val COMPACT_FILTER_BOX = booleanPreferencesKey("compact_filter_box")
        val SHOW_KPI_STRIP = booleanPreferencesKey("show_kpi_strip")
        val HIDE_LANDED_FLIGHTS = booleanPreferencesKey("hide_landed_flights")
        val HIDE_INCOMING_SOON_FLIGHTS = booleanPreferencesKey("hide_incoming_soon_flights")
        val HIDE_PENDING_ARRIVAL_FLIGHTS = booleanPreferencesKey("hide_pending_arrival_flights")
        val VISIBLE_FLIGHT_COLUMNS = stringPreferencesKey("visible_flight_columns")
        val PROVEO_USERNAME = stringPreferencesKey("proveo_username")
        val PROVEO_PASSWORD = stringPreferencesKey("proveo_password")
        val PROVEO_MAP_MODE = stringPreferencesKey("proveo_map_mode")
        val PROVEO_TILE_LAYER = stringPreferencesKey("proveo_tile_layer")

        val SESSION_USER_ID = stringPreferencesKey("session_user_id")
        val SESSION_FULL_NAME = stringPreferencesKey("session_full_name")
        val SESSION_EMPRESA_ID = stringPreferencesKey("session_empresa_id")
        val SESSION_AERO_ID = intPreferencesKey("session_aero_id")
        val SESSION_ROLE_ID = intPreferencesKey("session_role_id")
        val SESSION_SERVICIO = stringPreferencesKey("session_servicio")
        val SESSION_HASH = stringPreferencesKey("session_hash")
        val SESSION_MENU_ROUTES = stringPreferencesKey("session_menu_routes")
    }

    val preferencesFlow: Flow<UserPreferences> = context.siataDataStore.data.map { prefs ->
        val rawMenus = prefs[Keys.SESSION_MENU_ROUTES].orEmpty()
        val menuRoutes = if (rawMenus.isBlank()) {
            emptyList()
        } else {
            rawMenus.split('|').filter { it.isNotBlank() }
        }
        UserPreferences(
            themeMode = SiataThemeMode.fromKey(prefs[Keys.THEME_MODE]),
            compactMode = prefs[Keys.COMPACT_MODE] ?: true,
            animationsEnabled = prefs[Keys.ANIMATIONS_ENABLED] ?: true,
            autoRefreshEnabled = prefs[Keys.AUTO_REFRESH_ENABLED] ?: true,
            refreshIntervalSeconds = prefs[Keys.REFRESH_INTERVAL_SEC] ?: 30,
            flightViewMode = FlightViewMode.fromKey(prefs[Keys.FLIGHT_VIEW_MODE]),
            useSiataWebColors = prefs[Keys.USE_SIATA_WEB_COLORS] ?: true,
            compactFilterBox = prefs[Keys.COMPACT_FILTER_BOX] ?: true,
            showKpiStrip = prefs[Keys.SHOW_KPI_STRIP] ?: false,
            hideLandedFlights = prefs[Keys.HIDE_LANDED_FLIGHTS] ?: false,
            hideIncomingSoonFlights = prefs[Keys.HIDE_INCOMING_SOON_FLIGHTS] ?: false,
            hidePendingArrivalFlights = prefs[Keys.HIDE_PENDING_ARRIVAL_FLIGHTS] ?: false,
            visibleFlightColumns = FlightColumn.decodeSet(prefs[Keys.VISIBLE_FLIGHT_COLUMNS]),
            proveoUsername = prefs[Keys.PROVEO_USERNAME].orEmpty(),
            proveoPassword = prefs[Keys.PROVEO_PASSWORD].orEmpty(),
            proveoMapMode = ProveoMapMode.fromKey(prefs[Keys.PROVEO_MAP_MODE]),
            proveoTileLayer = ProveoTileLayer.fromKey(prefs[Keys.PROVEO_TILE_LAYER]),
            authSession = AuthSession(
                userId = prefs[Keys.SESSION_USER_ID].orEmpty(),
                fullName = prefs[Keys.SESSION_FULL_NAME].orEmpty(),
                empresaId = prefs[Keys.SESSION_EMPRESA_ID] ?: "02",
                aeroId = prefs[Keys.SESSION_AERO_ID] ?: 1,
                roleId = prefs[Keys.SESSION_ROLE_ID] ?: 0,
                servicio = prefs[Keys.SESSION_SERVICIO].orEmpty(),
                hash = prefs[Keys.SESSION_HASH].orEmpty(),
                menuRoutes = menuRoutes,
            ),
        )
    }

    val authSessionFlow: Flow<AuthSession> = preferencesFlow.map { it.authSession }

    suspend fun setThemeMode(mode: SiataThemeMode) {
        context.siataDataStore.edit { it[Keys.THEME_MODE] = mode.storageKey }
    }

    suspend fun setCompactMode(enabled: Boolean) {
        context.siataDataStore.edit { it[Keys.COMPACT_MODE] = enabled }
    }

    suspend fun setAnimationsEnabled(enabled: Boolean) {
        context.siataDataStore.edit { it[Keys.ANIMATIONS_ENABLED] = enabled }
    }

    suspend fun setAutoRefreshEnabled(enabled: Boolean) {
        context.siataDataStore.edit { it[Keys.AUTO_REFRESH_ENABLED] = enabled }
    }

    suspend fun setRefreshIntervalSeconds(seconds: Int) {
        context.siataDataStore.edit { it[Keys.REFRESH_INTERVAL_SEC] = seconds.coerceIn(10, 300) }
    }

    suspend fun setFlightViewMode(mode: FlightViewMode) {
        context.siataDataStore.edit { it[Keys.FLIGHT_VIEW_MODE] = mode.storageKey }
    }

    suspend fun setUseSiataWebColors(enabled: Boolean) {
        context.siataDataStore.edit { it[Keys.USE_SIATA_WEB_COLORS] = enabled }
    }

    suspend fun setCompactFilterBox(enabled: Boolean) {
        context.siataDataStore.edit { it[Keys.COMPACT_FILTER_BOX] = enabled }
    }

    suspend fun setShowKpiStrip(enabled: Boolean) {
        context.siataDataStore.edit { it[Keys.SHOW_KPI_STRIP] = enabled }
    }

    suspend fun setHideLandedFlights(enabled: Boolean) {
        context.siataDataStore.edit { it[Keys.HIDE_LANDED_FLIGHTS] = enabled }
    }

    suspend fun setHideIncomingSoonFlights(enabled: Boolean) {
        context.siataDataStore.edit { it[Keys.HIDE_INCOMING_SOON_FLIGHTS] = enabled }
    }

    suspend fun setHidePendingArrivalFlights(enabled: Boolean) {
        context.siataDataStore.edit { it[Keys.HIDE_PENDING_ARRIVAL_FLIGHTS] = enabled }
    }

    suspend fun setFlightColumnVisible(column: FlightColumn, visible: Boolean) {
        context.siataDataStore.edit { prefs ->
            val current = FlightColumn.decodeSet(prefs[Keys.VISIBLE_FLIGHT_COLUMNS])
            val updated = FlightColumn.toggleColumn(current, column, visible)
            prefs[Keys.VISIBLE_FLIGHT_COLUMNS] = FlightColumn.encodeSet(updated)
        }
    }

    suspend fun setVisibleFlightColumns(columns: Set<FlightColumn>) {
        val safe = columns.ifEmpty { FlightColumn.ALL }
        context.siataDataStore.edit { prefs ->
            prefs[Keys.VISIBLE_FLIGHT_COLUMNS] = FlightColumn.encodeSet(safe)
        }
    }

    suspend fun setProveoCredentials(username: String, password: String) {
        context.siataDataStore.edit { prefs ->
            prefs[Keys.PROVEO_USERNAME] = username.trim()
            prefs[Keys.PROVEO_PASSWORD] = password
        }
    }

    suspend fun setProveoMapMode(mode: ProveoMapMode) {
        context.siataDataStore.edit { it[Keys.PROVEO_MAP_MODE] = mode.storageKey }
    }

    suspend fun setProveoTileLayer(layer: ProveoTileLayer) {
        context.siataDataStore.edit { it[Keys.PROVEO_TILE_LAYER] = layer.storageKey }
    }

    suspend fun saveAuthSession(session: AuthSession) {
        context.siataDataStore.edit { prefs ->
            prefs[Keys.SESSION_USER_ID] = session.userId
            prefs[Keys.SESSION_FULL_NAME] = session.fullName
            prefs[Keys.SESSION_EMPRESA_ID] = session.empresaId
            prefs[Keys.SESSION_AERO_ID] = session.aeroId
            prefs[Keys.SESSION_ROLE_ID] = session.roleId
            prefs[Keys.SESSION_SERVICIO] = session.servicio
            prefs[Keys.SESSION_HASH] = session.hash
            prefs[Keys.SESSION_MENU_ROUTES] = session.menuRoutes.joinToString("|")
        }
    }

    suspend fun updateEmpresaAero(empresaId: String, aeroId: Int) {
        context.siataDataStore.edit { prefs ->
            prefs[Keys.SESSION_EMPRESA_ID] = empresaId.ifBlank { "02" }
            prefs[Keys.SESSION_AERO_ID] = aeroId
        }
    }

    suspend fun clearAuthSession() {
        context.siataDataStore.edit { prefs ->
            prefs.remove(Keys.SESSION_USER_ID)
            prefs.remove(Keys.SESSION_FULL_NAME)
            prefs.remove(Keys.SESSION_ROLE_ID)
            prefs.remove(Keys.SESSION_SERVICIO)
            prefs.remove(Keys.SESSION_HASH)
            prefs.remove(Keys.SESSION_MENU_ROUTES)
        }
    }
}
