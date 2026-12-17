package com.siata.app.core.network

import com.siata.app.BuildConfig
import com.siata.app.core.model.ProveoAdminUnit
import com.siata.app.core.model.ProveoArea
import com.siata.app.core.model.ProveoConfigEntry
import com.siata.app.core.model.ProveoGeoInfo
import com.siata.app.core.model.ProveoInitialSnapshotItem
import com.siata.app.core.model.ProveoLiveUnit
import com.siata.app.core.model.ProveoLoginRequest
import com.siata.app.core.model.ProveoLoginResponse
import com.siata.app.core.model.ProveoMeasurementDef
import com.siata.app.core.model.ProveoMeasurementItem
import com.siata.app.core.model.ProveoNotificationDef
import com.siata.app.core.model.ProveoOverviewItem
import com.siata.app.core.model.ProveoPositionItem
import com.siata.app.core.model.ProveoStateModel
import com.siata.app.core.model.ProveoUnitMeasurement
import com.siata.app.core.model.ProveoUnitState
import com.siata.app.core.model.ProveoUnitTreeNode
import com.siata.app.core.model.ProveoUnitsBody
import com.siata.app.core.model.ProveoUseInfo
import com.siata.app.core.model.ProveoWsEvent
import com.siata.app.core.model.ProveoWsKeepAliveData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.decodeFromJsonElement
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import java.io.IOException
import java.net.URLEncoder
import java.security.MessageDigest
import java.util.Base64

class ProveoApiClient(
    private val client: OkHttpClient,
    private val analyticsBaseUrl: String = ANALYTICS_BASE_URL,
    private val liveMapBaseUrl: String = LIVE_MAP_BASE_URL,
    private val liveWsBaseUrl: String = LIVE_WS_URL,
) {
    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()
    private val json = SiataNetwork.json

    // --- SSO & Token Exchange ---

    suspend fun loginAnalytics(
        username: String,
        password: String,
    ): ApiResult<ProveoLoginResponse> {
        val encodedUser = Base64.getEncoder().encodeToString(username.trim().toByteArray(Charsets.UTF_8))
        val sha512 = hashHex("SHA-512", password)
        val firstTry = executePost<ProveoLoginRequest, ProveoLoginResponse>(
            url = "$analyticsBaseUrl/api/v1.2/login/do?module=web",
            body = ProveoLoginRequest(username = encodedUser, password = sha512),
            accessToken = null,
        )
        if (firstTry is ApiResult.Success && firstTry.data.loginStatus && !firstTry.data.accessToken.isNullOrBlank()) {
            return firstTry
        }
        // Fallback to SHA-1 (used by Talma Proveo accounts)
        val sha1 = hashHex("SHA-1", password)
        val secondTry = executePost<ProveoLoginRequest, ProveoLoginResponse>(
            url = "$analyticsBaseUrl/api/v1.2/login/do?module=web",
            body = ProveoLoginRequest(username = encodedUser, password = sha1),
            accessToken = null,
        )
        return when (secondTry) {
            is ApiResult.Error -> secondTry
            is ApiResult.Success -> {
                if (!secondTry.data.loginStatus || secondTry.data.accessToken.isNullOrBlank()) {
                    ApiResult.Error("Credenciales Proveo inválidas")
                } else {
                    secondTry
                }
            }
        }
    }

    suspend fun generateExchangeToken(analyticsToken: String): ApiResult<String> =
        withContext(Dispatchers.IO) {
            val request = Request.Builder()
                .url("$analyticsBaseUrl/api/v1.2/token/generate-exchange-token")
                .header("Accept", "text/plain, application/json")
                .header("accessToken", analyticsToken)
                .get()
                .build()
            try {
                client.newCall(request).execute().use { response ->
                    val raw = response.body?.string().orEmpty().trim().trim('"')
                    if (!response.isSuccessful) {
                        return@withContext ApiResult.Error(
                            message = "Error exchange token HTTP ${response.code}",
                            code = response.code,
                        )
                    }
                    if (raw.isBlank()) {
                        return@withContext ApiResult.Error("Exchange token vacío")
                    }
                    ApiResult.Success(raw)
                }
            } catch (e: IOException) {
                ApiResult.Error(e.message ?: "Error de red Proveo")
            }
        }

    suspend fun fetchLiveMapJwt(exchangeToken: String): ApiResult<String> =
        withContext(Dispatchers.IO) {
            val encoded = URLEncoder.encode(exchangeToken, "UTF-8")
            val request = Request.Builder()
                .url("$liveMapBaseUrl/session/fetch-token?exgtoken=$encoded")
                .header("Accept", "application/json")
                .get()
                .build()
            try {
                client.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) {
                        return@withContext ApiResult.Error(
                            message = "Error fetch-token HTTP ${response.code}",
                            code = response.code,
                        )
                    }
                    val jwt = response.header("accessToken")?.trim().orEmpty()
                    if (jwt.isBlank()) {
                        return@withContext ApiResult.Error("JWT accessToken ausente en respuesta Proveo")
                    }
                    ApiResult.Success(jwt)
                }
            } catch (e: IOException) {
                ApiResult.Error(e.message ?: "Error de red Proveo Live")
            }
        }

    // --- Standard Map (talma.analytics.proveo.com/api/v1.2/) ---

    suspend fun getAdminUnits(analyticsToken: String): ApiResult<List<ProveoAdminUnit>> =
        executeGet("$analyticsBaseUrl/api/v1.2/admin/units", analyticsToken)

    suspend fun getAdminUnitGroups(analyticsToken: String): ApiResult<List<ProveoAdminUnit>> =
        executeGet(
            "$analyticsBaseUrl/api/v1.2/admin/unit/allgroups?permissionChecked=false",
            analyticsToken,
        )

    suspend fun getAdminUnitDetails(
        analyticsToken: String,
        unitId: Int,
    ): ApiResult<ProveoAdminUnit> =
        executeGet("$analyticsBaseUrl/api/v1.2/admin/unit/unit?unitId=$unitId", analyticsToken)

    suspend fun postOperationPosition(
        analyticsToken: String,
        unitIds: List<Int>,
    ): ApiResult<List<ProveoPositionItem>> =
        executePost(
            url = "$analyticsBaseUrl/api/v1.2/operation/position",
            body = ProveoUnitsBody(unitIds),
            accessToken = analyticsToken,
        )

    suspend fun postOperationOverview(
        analyticsToken: String,
        unitIds: List<Int>,
    ): ApiResult<List<ProveoOverviewItem>> =
        executePost(
            url = "$analyticsBaseUrl/api/v1.2/operation/overview/",
            body = ProveoUnitsBody(unitIds),
            accessToken = analyticsToken,
        )

    suspend fun postOperationMeasurement(
        analyticsToken: String,
        unitIds: List<Int>,
    ): ApiResult<List<ProveoMeasurementItem>> =
        executePost(
            url = "$analyticsBaseUrl/api/v1.2/operation/measurement",
            body = ProveoUnitsBody(unitIds),
            accessToken = analyticsToken,
        )

    // --- Live Map (map.talma.proveo.com) ---

    suspend fun getLiveUnits(liveJwt: String): ApiResult<List<ProveoLiveUnit>> =
        executeGet("$liveMapBaseUrl/api/units?permissionChecked=true", liveJwt)

    suspend fun getUnitTypesTree(liveJwt: String): ApiResult<List<ProveoUnitTreeNode>> =
        executeGet("$liveMapBaseUrl/api/units/types/tree?permissionChecked=true", liveJwt)

    suspend fun postInitial2(
        liveJwt: String,
        unitIds: List<Int>,
    ): ApiResult<List<ProveoInitialSnapshotItem>> =
        executePost(
            url = "$liveMapBaseUrl/api/initial2",
            body = unitIds,
            accessToken = liveJwt,
        )

    suspend fun getAreas(liveJwt: String): ApiResult<List<ProveoArea>> =
        executeGet("$liveMapBaseUrl/api/areas", liveJwt)

    suspend fun getStateModels(liveJwt: String): ApiResult<List<ProveoStateModel>> =
        executeGet("$liveMapBaseUrl/api/statemodels", liveJwt)

    suspend fun getMeasurements(liveJwt: String): ApiResult<List<ProveoMeasurementDef>> =
        executeGet("$liveMapBaseUrl/api/measurements", liveJwt)

    suspend fun getNotifications(liveJwt: String): ApiResult<List<ProveoNotificationDef>> =
        executeGet("$liveMapBaseUrl/api/notifications", liveJwt)

    suspend fun getSatelliteViewConfig(liveJwt: String): ApiResult<List<ProveoConfigEntry>> =
        executeGet("$liveMapBaseUrl/admin/config/airportmap.satelliteview", liveJwt)

    // --- Real-time WebSocket ---

    fun openLiveFeed(liveJwt: String): Flow<ProveoWsEvent> = callbackFlow {
        val encodedJwt = URLEncoder.encode(liveJwt, "UTF-8")
        val request = Request.Builder()
            .url("$liveWsBaseUrl?accessToken=$encodedJwt")
            .build()

        var webSocket: WebSocket? = null
        val heartbeatJob = launch {
            while (isActive) {
                delay(20_000L)
                webSocket?.send("pong")
            }
        }

        val listener = object : WebSocketListener() {
            override fun onOpen(webSocket: WebSocket, response: Response) {
                trySend(ProveoWsEvent.ConnectionState(connected = true, detail = "En línea"))
            }

            override fun onMessage(webSocket: WebSocket, text: String) {
                val trimmed = text.trim()
                when {
                    trimmed == "ping" || trimmed == "\"ping\"" -> {
                        webSocket.send("pong")
                    }
                    trimmed == "expired" || trimmed == "\"expired\"" -> {
                        trySend(ProveoWsEvent.Expired)
                    }
                    trimmed.startsWith("{") -> {
                        parseWsFrame(trimmed)?.let { trySend(it) }
                    }
                }
            }

            override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                trySend(ProveoWsEvent.ConnectionState(connected = false, detail = reason))
                close()
            }

            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                if (response?.code == 401) {
                    trySend(ProveoWsEvent.Expired)
                } else {
                    trySend(
                        ProveoWsEvent.ConnectionState(
                            connected = false,
                            detail = t.message ?: "Desconectado",
                        ),
                    )
                }
                close()
            }
        }

        webSocket = client.newWebSocket(request, listener)
        awaitClose {
            heartbeatJob.cancel()
            webSocket.close(1000, "closed")
        }
    }

    internal fun parseWsFrame(raw: String): ProveoWsEvent? {
        return runCatching {
            val obj = json.decodeFromString<JsonObject>(raw)
            val messageType = obj["messageType"]?.jsonPrimitive?.content ?: return null
            val dataEl = obj["data"]
            when (messageType) {
                "GEO" -> dataEl?.let {
                    ProveoWsEvent.Geo(json.decodeFromJsonElement<ProveoGeoInfo>(it))
                }
                "STATE" -> dataEl?.let {
                    ProveoWsEvent.State(json.decodeFromJsonElement<ProveoUnitState>(it))
                }
                "USE_USER" -> dataEl?.let {
                    ProveoWsEvent.UseUser(json.decodeFromJsonElement<ProveoUseInfo>(it))
                }
                "KEEP_ALIVE" -> dataEl?.let {
                    val ka = json.decodeFromJsonElement<ProveoWsKeepAliveData>(it)
                    ProveoWsEvent.KeepAlive(unitId = ka.unitId, createTime = ka.createTime)
                }
                "MEASUREMENT" -> dataEl?.let {
                    ProveoWsEvent.Measurement(json.decodeFromJsonElement<ProveoUnitMeasurement>(it))
                }
                "NOTIFICATION" -> {
                    val unitId = (dataEl as? JsonObject)?.get("unitId")?.jsonPrimitive?.intOrNull
                    ProveoWsEvent.Notification(rawJson = raw, unitId = unitId)
                }
                "FIS_STAND" -> ProveoWsEvent.FisStand(rawJson = raw)
                else -> null
            }
        }.getOrNull()
    }

    private suspend inline fun <reified TRes> executeGet(
        url: String,
        accessToken: String?,
    ): ApiResult<TRes> = withContext(Dispatchers.IO) {
        val builder = Request.Builder()
            .url(url)
            .header("Accept", "application/json")
            .get()
        if (!accessToken.isNullOrBlank()) {
            builder.header("accessToken", accessToken)
        }
        executeCall(builder.build())
    }

    private suspend inline fun <reified TReq, reified TRes> executePost(
        url: String,
        body: TReq,
        accessToken: String?,
    ): ApiResult<TRes> = withContext(Dispatchers.IO) {
        val payloadJson = json.encodeToString(body)
        val builder = Request.Builder()
            .url(url)
            .header("Accept", "application/json")
            .header("Content-Type", "application/json; charset=utf-8")
            .post(payloadJson.toRequestBody(jsonMediaType))
        if (!accessToken.isNullOrBlank()) {
            builder.header("accessToken", accessToken)
        }
        executeCall(builder.build())
    }

    private inline fun <reified TRes> executeCall(request: Request): ApiResult<TRes> {
        return try {
            client.newCall(request).execute().use { response ->
                val rawBody = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    return ApiResult.Error(
                        message = "Error Proveo HTTP ${response.code}: ${response.message}",
                        code = response.code,
                    )
                }
                if (rawBody.isBlank()) {
                    return ApiResult.Error("Respuesta vacía de Proveo")
                }
                ApiResult.Success(json.decodeFromString<TRes>(rawBody))
            }
        } catch (e: IOException) {
            ApiResult.Error(e.message ?: "Sin conexión con Proveo")
        } catch (e: Exception) {
            val detail = if (BuildConfig.DEBUG) " (${e.javaClass.simpleName}: ${e.message})" else ""
            ApiResult.Error("Error al procesar respuesta Proveo$detail")
        }
    }

    private fun hashHex(algorithm: String, input: String): String {
        val digest = MessageDigest.getInstance(algorithm).digest(input.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }

    companion object {
        const val ANALYTICS_BASE_URL = "https://talma.analytics.proveo.com"
        const val LIVE_MAP_BASE_URL = "https://map.talma.proveo.com"
        const val LIVE_WS_URL = "wss://map.talma.proveo.com/liveFeed"
    }
}
