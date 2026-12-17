package com.siata.app.core.model

import kotlinx.serialization.Serializable

object ProveoCoordHelper {
    const val MSEC_PER_DEGREE = 3_600_000.0

    fun msecToDegrees(msec: Long): Double = msec / MSEC_PER_DEGREE
    fun msecToDegrees(msec: Int): Double = msec / MSEC_PER_DEGREE
    fun degreesToMsec(deg: Double): Long = (deg * MSEC_PER_DEGREE).toLong()
}

data class ProveoAuthSession(
    val username: String = "",
    val analyticsToken: String = "",
    val liveJwt: String = "",
    val userId: Int = 0,
    val timeZone: String = "America/Lima",
    val defaultUnitIds: List<Int> = emptyList(),
) {
    val hasAnalyticsAuth: Boolean get() = analyticsToken.isNotBlank()
    val hasLiveAuth: Boolean get() = liveJwt.isNotBlank()
}

// --- SSO & Auth ---

@Serializable
data class ProveoLoginRequest(
    val username: String,
    val password: String,
)

@Serializable
data class ProveoUnitPreference(
    val unitIds: List<Int> = emptyList(),
    val localeId: Int = 0,
)

@Serializable
data class ProveoLoginResponse(
    val username: String? = null,
    val status: Boolean = false,
    val loginStatus: Boolean = false,
    val accessToken: String? = null,
    val timeZone: String? = null,
    val userEmail: String? = null,
    val userId: Int = 0,
    val tenantName: String? = null,
    val superadmin: Boolean = false,
    val serverVersion: String? = null,
    val unitPreference: ProveoUnitPreference? = null,
)

// --- Standard Map (talma.analytics.proveo.com/api/v1.2/) ---

@Serializable
data class ProveoUnitsBody(
    val units: List<Int>,
)

@Serializable
data class ProveoAdminUnit(
    val unitId: Int = 0,
    val unitName: String = "",
    val unitTypeId: Int = 0,
    val unitTypeName: String? = null,
    val imageId: Int = 0,
    val imageName: String? = null,
    val deviceType: String? = null,
    val serialNumber: String? = null,
    val imei: String? = null,
    val registration: String? = null,
    val brand: String? = null,
    val model: String? = null,
    val remark: String? = null,
    val extraRemark: String? = null,
    val energyType: String? = null,
    val bu: String? = null,
    val department: String? = null,
    val deleted: Boolean = false,
    val internal: Boolean = false,
    val mapVisible: Boolean = true,
    val basic: Boolean = false,
)

@Serializable
data class ProveoPositionItem(
    val unitId: Int = 0,
    val unitName: String = "",
    val areaName: String? = null,
    val areaDescription: String? = null,
    val trusted: Boolean = false,
    val position: String? = null,
    val speed: Double = 0.0,
    @Serializable(with = FlexibleLongSerializer::class) val beginTime: Long = 0L,
    @Serializable(with = FlexibleLongSerializer::class) val endTime: Long = 0L,
    @Serializable(with = FlexibleLongSerializer::class) val duration: Long = 0L,
    @Serializable(with = FlexibleLongSerializer::class) val latitude: Long = 0L,
    @Serializable(with = FlexibleLongSerializer::class) val longitude: Long = 0L,
    val ggaRec: String? = null,
    val rmcRec: String? = null,
) {
    val latDeg: Double get() = ProveoCoordHelper.msecToDegrees(latitude)
    val lonDeg: Double get() = ProveoCoordHelper.msecToDegrees(longitude)
    val hasValidGps: Boolean get() = latitude != 0L && longitude != 0L
}

@Serializable
data class ProveoStatusMapEntry(
    val statusModelId: Int = 0,
    val statusStateId: Int = 0,
    @Serializable(with = FlexibleLongSerializer::class) val duration: Long = 0L,
)

@Serializable
data class ProveoOverviewItem(
    val unitId: Int = 0,
    val unitName: String = "",
    val areaId: Int = 0,
    val areaName: String? = null,
    val statusMap: List<ProveoStatusMapEntry> = emptyList(),
)

@Serializable
data class ProveoMeasurementItem(
    val unitId: Int = 0,
    val unitName: String = "",
    val value: Double = 0.0,
    val measurementUnit: String? = null,
    val measurement: String? = null,
    val measurementId: Int = 0,
    @Serializable(with = FlexibleLongSerializer::class) val timeStamp: Long = 0L,
    val area: String? = null,
)

// --- Live Map (map.talma.proveo.com) ---

@Serializable
data class ProveoLiveUnit(
    val unitId: Int = 0,
    val unitName: String = "",
    val unitTypeId: Int = 0,
    val unitTypeName: String? = null,
    val remark: String? = null,
    val extraRemark: String? = null,
    val optionInstalled: List<String> = emptyList(),
    val deleted: Boolean = false,
    val internal: Boolean = false,
    val mapVisible: Boolean = true,
    val basic: Boolean = false,
)

@Serializable
data class ProveoUnitTreeLeaf(
    val unitId: Int = 0,
    val unitName: String = "",
    val unitTypeId: Int = 0,
    val remark: String? = null,
)

@Serializable
data class ProveoUnitTreeNode(
    val id: Int = 0,
    val name: String = "",
    val imgName: String? = null,
    val imgTypeId: Int = 0,
    val units: List<ProveoUnitTreeLeaf> = emptyList(),
)

@Serializable
data class ProveoGeoInfo(
    val unitId: Int = 0,
    @Serializable(with = FlexibleLongSerializer::class) val latMsec: Long = 0L,
    @Serializable(with = FlexibleLongSerializer::class) val longMsec: Long = 0L,
    val areaId: Int? = null,
    val area: String? = null,
    @Serializable(with = FlexibleLongSerializer::class) val beginTime: Long = 0L,
    val trusted: Boolean = false,
    val reason: String? = null,
    val ggaRec: String? = null,
    val rmcRec: String? = null,
) {
    val latDeg: Double get() = ProveoCoordHelper.msecToDegrees(latMsec)
    val lonDeg: Double get() = ProveoCoordHelper.msecToDegrees(longMsec)
    val hasValidGps: Boolean get() = latMsec != 0L && longMsec != 0L
}

@Serializable
data class ProveoUnitState(
    val unitId: Int = 0,
    val stateModelId: Int = 0,
    val stateId: Int = 0,
    @Serializable(with = FlexibleLongSerializer::class) val beginTime: Long = 0L,
    val remark: String? = null,
    val areaId: Int? = null,
)

@Serializable
data class ProveoUnitMeasurement(
    val unitId: Int = 0,
    @Serializable(with = FlexibleLongSerializer::class) val createTime: Long = 0L,
    val measurementDefnId: Int = 0,
    val measurementValue: Double = 0.0,
)

@Serializable
data class ProveoUseInfo(
    val unitId: Int = 0,
    val userKey: String? = null,
    val userName: String? = null,
    val personalNumber: String? = null,
    @Serializable(with = FlexibleLongSerializer::class) val beginTime: Long = 0L,
)

@Serializable
data class ProveoInitialSnapshotItem(
    val unitId: Int = 0,
    val area: String? = null,
    val geoInfo: ProveoGeoInfo? = null,
    val iconType: String? = null,
    @Serializable(with = FlexibleLongSerializer::class) val keepAliveTime: Long = 0L,
    val measurements: List<ProveoUnitMeasurement> = emptyList(),
    val remark: String? = null,
    val states: List<ProveoUnitState> = emptyList(),
    @Serializable(with = FlexibleLongSerializer::class) val timestamp: Long = 0L,
    val unitName: String = "",
    val useInfo: ProveoUseInfo? = null,
    val energyType: String? = null,
)

@Serializable
data class ProveoAreaPoint(
    val point: Int = 0,
    @Serializable(with = FlexibleLongSerializer::class) val longMsec: Long = 0L,
    @Serializable(with = FlexibleLongSerializer::class) val latMsec: Long = 0L,
) {
    val latDeg: Double get() = ProveoCoordHelper.msecToDegrees(latMsec)
    val lonDeg: Double get() = ProveoCoordHelper.msecToDegrees(longMsec)
}

@Serializable
data class ProveoArea(
    val areaId: Int = 0,
    val areaName: String = "",
    @Serializable(with = FlexibleLongSerializer::class) val maxLatMsec: Long = 0L,
    @Serializable(with = FlexibleLongSerializer::class) val maxLongMsec: Long = 0L,
    @Serializable(with = FlexibleLongSerializer::class) val minLatMsec: Long = 0L,
    @Serializable(with = FlexibleLongSerializer::class) val minLongMsec: Long = 0L,
    val description: String? = null,
    val priority: Int = 0,
    val deleted: Boolean = false,
    val category: String? = null,
    val zone: String? = null,
    val areaPoints: List<ProveoAreaPoint> = emptyList(),
    val geofencing: Boolean = false,
)

@Serializable
data class ProveoStateDef(
    val stateId: Int = 0,
    val order: Int = 0,
    val color: String? = null,
    val remark: String? = null,
    val userSettable: Boolean = false,
    val priority: String? = null,
)

@Serializable
data class ProveoStateModel(
    val id: Int = 0,
    val remark: String? = null,
    val order: Int = 0,
    val settable: Boolean = false,
    val peakVisible: Boolean = false,
    val states: List<ProveoStateDef> = emptyList(),
    val active: Boolean = false,
    val filterable: Boolean = true,
)

@Serializable
data class ProveoMeasurementDef(
    val id: Int = 0,
    val name: String = "",
    val maintenanceEnabled: Boolean = false,
    val measurementUnit: String? = null,
    val enable: Boolean = true,
)

@Serializable
data class ProveoNotificationDef(
    val id: Int = 0,
    val rgbColor: String? = null,
    val defaultName: String? = null,
    val active: Boolean = true,
    val priority: Int = 0,
    val name: String? = null,
)

@Serializable
data class ProveoConfigEntry(
    val key: String = "",
    val value: String = "",
)

// --- WebSocket frames ---

@Serializable
data class ProveoWsKeepAliveData(
    val unitId: Int = 0,
    @Serializable(with = FlexibleLongSerializer::class) val createTime: Long = 0L,
)

sealed interface ProveoWsEvent {
    data class Geo(val data: ProveoGeoInfo) : ProveoWsEvent
    data class State(val data: ProveoUnitState) : ProveoWsEvent
    data class UseUser(val data: ProveoUseInfo) : ProveoWsEvent
    data class KeepAlive(val unitId: Int, val createTime: Long) : ProveoWsEvent
    data class Measurement(val data: ProveoUnitMeasurement) : ProveoWsEvent
    data class Notification(val rawJson: String, val unitId: Int? = null) : ProveoWsEvent
    data class FisStand(val rawJson: String) : ProveoWsEvent
    data object Expired : ProveoWsEvent
    data class ConnectionState(val connected: Boolean, val detail: String = "") : ProveoWsEvent
}
