package com.siata.app.core.data

import com.siata.app.core.datastore.SettingsRepository
import com.siata.app.core.model.ProveoAdminUnit
import com.siata.app.core.model.ProveoArea
import com.siata.app.core.model.ProveoAuthSession
import com.siata.app.core.model.ProveoInitialSnapshotItem
import com.siata.app.core.model.ProveoLiveUnit
import com.siata.app.core.model.ProveoMeasurementDef
import com.siata.app.core.model.ProveoMeasurementItem
import com.siata.app.core.model.ProveoNotificationDef
import com.siata.app.core.model.ProveoOverviewItem
import com.siata.app.core.model.ProveoPositionItem
import com.siata.app.core.model.ProveoStateModel
import com.siata.app.core.model.ProveoUnitTreeNode
import com.siata.app.core.model.ProveoWsEvent
import com.siata.app.core.network.ApiResult
import com.siata.app.core.network.ProveoApiClient
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

data class ProveoLiveMapBundle(
    val units: List<ProveoLiveUnit>,
    val unitTypesTree: List<ProveoUnitTreeNode>,
    val initialItems: List<ProveoInitialSnapshotItem>,
    val areas: List<ProveoArea>,
    val stateModels: List<ProveoStateModel>,
    val measurements: List<ProveoMeasurementDef>,
    val notifications: List<ProveoNotificationDef>,
    val satelliteEnabled: Boolean,
)

data class ProveoStandardMapPoll(
    val positions: List<ProveoPositionItem>,
    val overviews: List<ProveoOverviewItem>,
    val measurements: List<ProveoMeasurementItem>,
)

interface ProveoRepository {
    suspend fun ensureAuthenticated(forceRefresh: Boolean = false): ApiResult<ProveoAuthSession>
    suspend fun login(username: String, password: String): ApiResult<ProveoAuthSession>

    suspend fun loadLiveMapBundle(): ApiResult<ProveoLiveMapBundle>
    fun observeLiveFeed(): Flow<ProveoWsEvent>

    suspend fun getStandardUnits(): ApiResult<List<ProveoAdminUnit>>
    suspend fun getStandardUnitGroups(): ApiResult<List<ProveoAdminUnit>>
    suspend fun getStandardUnitDetails(unitId: Int): ApiResult<ProveoAdminUnit>
    suspend fun pollStandardMapUnits(unitIds: List<Int>): ApiResult<ProveoStandardMapPoll>
}

class LiveProveoRepository(
    private val api: ProveoApiClient,
    private val settingsRepository: SettingsRepository,
) : ProveoRepository {

    private val authMutex = Mutex()
    private val sessionState = MutableStateFlow(ProveoAuthSession())

    override suspend fun ensureAuthenticated(forceRefresh: Boolean): ApiResult<ProveoAuthSession> =
        authMutex.withLock {
            val current = sessionState.value
            if (!forceRefresh && current.hasAnalyticsAuth && current.hasLiveAuth) {
                return@withLock ApiResult.Success(current)
            }
            val prefs = settingsRepository.preferencesFlow.first()
            loginLocked(prefs.proveoUsername, prefs.proveoPassword)
        }

    override suspend fun login(username: String, password: String): ApiResult<ProveoAuthSession> =
        authMutex.withLock {
            loginLocked(username, password)
        }

    private suspend fun loginLocked(username: String, password: String): ApiResult<ProveoAuthSession> {
        val cleanUser = username.trim()
        if (cleanUser.isBlank() || password.isBlank()) {
            return ApiResult.Error("Ingresá usuario y clave de Proveo")
        }
        val ssoResult = api.loginAnalytics(cleanUser, password)
        val loginRes = when (ssoResult) {
            is ApiResult.Error -> return ssoResult
            is ApiResult.Success -> ssoResult.data
        }
        val analyticsToken = loginRes.accessToken?.trim().orEmpty()
        if (analyticsToken.isEmpty()) {
            return ApiResult.Error("Token SSO de Proveo vacío")
        }

        val exgToken = when (val exgRes = api.generateExchangeToken(analyticsToken)) {
            is ApiResult.Error -> return exgRes
            is ApiResult.Success -> exgRes.data
        }

        val liveJwt = when (val jwtRes = api.fetchLiveMapJwt(exgToken)) {
            is ApiResult.Error -> return jwtRes
            is ApiResult.Success -> jwtRes.data
        }

        val session = ProveoAuthSession(
            username = loginRes.username ?: cleanUser,
            analyticsToken = analyticsToken,
            liveJwt = liveJwt,
            userId = loginRes.userId,
            timeZone = loginRes.timeZone ?: "America/Lima",
            defaultUnitIds = loginRes.unitPreference?.unitIds.orEmpty(),
        )
        sessionState.value = session
        return ApiResult.Success(session)
    }

    override suspend fun loadLiveMapBundle(): ApiResult<ProveoLiveMapBundle> {
        return withLiveJwtRetry { jwt ->
            coroutineScope {
                val unitsDef = async { api.getLiveUnits(jwt) }
                val treeDef = async { api.getUnitTypesTree(jwt) }
                val areasDef = async { api.getAreas(jwt) }
                val stateModelsDef = async { api.getStateModels(jwt) }
                val measurementsDef = async { api.getMeasurements(jwt) }
                val notificationsDef = async { api.getNotifications(jwt) }
                val satDef = async { api.getSatelliteViewConfig(jwt) }

                val unitsRes = unitsDef.await()
                if (unitsRes is ApiResult.Error) return@coroutineScope unitsRes
                val units = (unitsRes as ApiResult.Success).data

                val unitIds = units.map { it.unitId }
                val initialRes = if (unitIds.isEmpty()) {
                    ApiResult.Success(emptyList())
                } else {
                    api.postInitial2(jwt, unitIds)
                }
                if (initialRes is ApiResult.Error) return@coroutineScope initialRes

                val tree = (treeDef.await() as? ApiResult.Success)?.data.orEmpty()
                val areas = (areasDef.await() as? ApiResult.Success)?.data.orEmpty()
                val stateModels = (stateModelsDef.await() as? ApiResult.Success)?.data.orEmpty()
                val measurements = (measurementsDef.await() as? ApiResult.Success)?.data.orEmpty()
                val notifications = (notificationsDef.await() as? ApiResult.Success)?.data.orEmpty()
                val satEntries = (satDef.await() as? ApiResult.Success)?.data.orEmpty()
                val satEnabled = satEntries.any {
                    it.key == "airportmap.satelliteview" && it.value.equals("true", ignoreCase = true)
                }

                ApiResult.Success(
                    ProveoLiveMapBundle(
                        units = units,
                        unitTypesTree = tree,
                        initialItems = (initialRes as ApiResult.Success).data,
                        areas = areas,
                        stateModels = stateModels,
                        measurements = measurements,
                        notifications = notifications,
                        satelliteEnabled = satEnabled,
                    ),
                )
            }
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun observeLiveFeed(): Flow<ProveoWsEvent> {
        val reauthTrigger = MutableStateFlow(0)
        return reauthTrigger.flatMapLatest { attempt ->
            flow {
                val authRes = ensureAuthenticated(forceRefresh = attempt > 0)
                when (authRes) {
                    is ApiResult.Error -> {
                        emit(ProveoWsEvent.ConnectionState(connected = false, detail = authRes.message))
                    }
                    is ApiResult.Success -> {
                        api.openLiveFeed(authRes.data.liveJwt)
                            .onEach { event ->
                                if (event is ProveoWsEvent.Expired) {
                                    reauthTrigger.value = attempt + 1
                                }
                            }
                            .collect { emit(it) }
                    }
                }
            }
        }
    }

    override suspend fun getStandardUnits(): ApiResult<List<ProveoAdminUnit>> =
        withAnalyticsTokenRetry { token -> api.getAdminUnits(token) }

    override suspend fun getStandardUnitGroups(): ApiResult<List<ProveoAdminUnit>> =
        withAnalyticsTokenRetry { token -> api.getAdminUnitGroups(token) }

    override suspend fun getStandardUnitDetails(unitId: Int): ApiResult<ProveoAdminUnit> =
        withAnalyticsTokenRetry { token -> api.getAdminUnitDetails(token, unitId) }

    override suspend fun pollStandardMapUnits(unitIds: List<Int>): ApiResult<ProveoStandardMapPoll> {
        if (unitIds.isEmpty()) {
            return ApiResult.Success(
                ProveoStandardMapPoll(emptyList(), emptyList(), emptyList()),
            )
        }
        return withAnalyticsTokenRetry { token ->
            coroutineScope {
                val posDef = async { api.postOperationPosition(token, unitIds) }
                val ovDef = async { api.postOperationOverview(token, unitIds) }
                val measDef = async { api.postOperationMeasurement(token, unitIds) }

                val posRes = posDef.await()
                if (posRes is ApiResult.Error) return@coroutineScope posRes
                val ovRes = ovDef.await()
                if (ovRes is ApiResult.Error) return@coroutineScope ovRes
                val measRes = measDef.await()

                ApiResult.Success(
                    ProveoStandardMapPoll(
                        positions = (posRes as ApiResult.Success).data,
                        overviews = (ovRes as ApiResult.Success).data,
                        measurements = (measRes as? ApiResult.Success)?.data.orEmpty(),
                    ),
                )
            }
        }
    }

    private suspend inline fun <T> withLiveJwtRetry(
        crossinline block: suspend (String) -> ApiResult<T>,
    ): ApiResult<T> {
        val auth = ensureAuthenticated(forceRefresh = false)
        if (auth is ApiResult.Error) return auth
        val first = block((auth as ApiResult.Success).data.liveJwt)
        if (first is ApiResult.Error && first.code == 401) {
            val refreshed = ensureAuthenticated(forceRefresh = true)
            if (refreshed is ApiResult.Error) return refreshed
            return block((refreshed as ApiResult.Success).data.liveJwt)
        }
        return first
    }

    private suspend inline fun <T> withAnalyticsTokenRetry(
        crossinline block: suspend (String) -> ApiResult<T>,
    ): ApiResult<T> {
        val auth = ensureAuthenticated(forceRefresh = false)
        if (auth is ApiResult.Error) return auth
        val first = block((auth as ApiResult.Success).data.analyticsToken)
        if (first is ApiResult.Error && first.code == 401) {
            val refreshed = ensureAuthenticated(forceRefresh = true)
            if (refreshed is ApiResult.Error) return refreshed
            return block((refreshed as ApiResult.Success).data.analyticsToken)
        }
        return first
    }
}
