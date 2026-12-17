package com.siata.app.core.model

import com.siata.app.core.network.ProveoApiClient
import com.siata.app.core.network.SiataNetwork
import okhttp3.OkHttpClient
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ProveoModelsSerializationTest {

    private val json = SiataNetwork.json

    @Test
    fun `milliarcseconds convert accurately to Lima Airport decimal coordinates`() {
        val lat = ProveoCoordHelper.msecToDegrees(-43296642L)
        val lon = ProveoCoordHelper.msecToDegrees(-277633842L)
        assertEquals(-12.026845, lat, 1e-6)
        assertEquals(-77.12051167, lon, 1e-6)

        val zeroGeo = ProveoGeoInfo(unitId = 1, latMsec = 0L, longMsec = 0L)
        assertFalse(zeroGeo.hasValidGps)

        val validGeo = ProveoGeoInfo(unitId = 9217, latMsec = -43296642L, longMsec = -277633842L)
        assertTrue(validGeo.hasValidGps)
        assertEquals(-12.026845, validGeo.latDeg, 1e-6)
    }

    @Test
    fun `decodes SSO login response live unit initial2 and geofence area`() {
        val loginRaw = """
            {
              "username": "T3BlcmFkb3I=",
              "status": true,
              "loginStatus": true,
              "accessToken": "sample-token-123",
              "timeZone": "America/Lima",
              "userId": 19,
              "tenantName": "Default",
              "superadmin": false,
              "serverVersion": "5.3.9",
              "unitPreference": {"unitIds": [1004, 9217], "localeId": 0}
            }
        """.trimIndent()
        val login = json.decodeFromString<ProveoLoginResponse>(loginRaw)
        assertTrue(login.loginStatus)
        assertEquals("sample-token-123", login.accessToken)
        assertEquals(listOf(1004, 9217), login.unitPreference?.unitIds)

        val initialRaw = """
            {
              "unitId": 9217,
              "area": null,
              "geoInfo": {
                "unitId": 9217,
                "latMsec": -43296642,
                "longMsec": -277633842,
                "areaId": 400,
                "area": "604",
                "beginTime": 1797452181000,
                "trusted": true,
                "reason": "GPS_HEADING_CHANGE"
              },
              "iconType": "SmallTractor",
              "keepAliveTime": 1797452103000,
              "measurements": [
                {"unitId": 0, "createTime": 1797452141000, "measurementDefnId": 26, "measurementValue": 20821485}
              ],
              "states": [
                {"unitId": 9217, "stateModelId": 2050, "stateId": 2052, "beginTime": 1797452092000.0, "remark": null, "areaId": null}
              ],
              "timestamp": 0.0,
              "unitName": "TR-238",
              "useInfo": {
                "unitId": 9217,
                "userKey": "KEY1",
                "userName": "SAMPLE_OPERATOR",
                "personalNumber": "1234",
                "beginTime": 1797450293000
              },
              "energyType": "Battery"
            }
        """.trimIndent()
        val item = json.decodeFromString<ProveoInitialSnapshotItem>(initialRaw)
        assertEquals("TR-238", item.unitName)
        assertEquals("604", item.geoInfo?.area)
        assertEquals(1, item.measurements.size)
        assertEquals("SAMPLE_OPERATOR", item.useInfo?.userName)

        val areaRaw = """
            {
              "areaId": 556,
              "areaName": "OMA - Cruce de Pista L5",
              "maxLatMsec": -43291164,
              "maxLongMsec": -277608354,
              "minLatMsec": -43293474,
              "minLongMsec": -277610523,
              "priority": 1,
              "deleted": false,
              "areaPoints": [
                {"point": 1, "longMsec": -277609062, "latMsec": -43291164},
                {"point": 2, "longMsec": -277608354, "latMsec": -43292561}
              ],
              "geofencing": true
            }
        """.trimIndent()
        val area = json.decodeFromString<ProveoArea>(areaRaw)
        assertEquals(556, area.areaId)
        assertEquals(2, area.areaPoints.size)
        assertTrue(area.geofencing)
    }

    @Test
    fun `decodes Standard Map position overview measurement and WebSocket frames`() {
        val posRaw = """
            {
              "unitId": 1004,
              "unitName": "PE-030",
              "areaName": "Cll3_15kmh",
              "trusted": false,
              "speed": 0.01852,
              "latitude": -43288872,
              "longitude": -277586592
            }
        """.trimIndent()
        val pos = json.decodeFromString<ProveoPositionItem>(posRaw)
        assertEquals("PE-030", pos.unitName)
        assertTrue(pos.hasValidGps)
        assertEquals(-12.02468667, pos.latDeg, 1e-6)

        val ovRaw = """
            {
              "unitId": 1008,
              "unitName": "PE-034",
              "areaId": 74,
              "areaName": "Nuevo PV1",
              "statusMap": [{"statusModelId": 2050, "statusStateId": 2054, "duration": 39265612526}]
            }
        """.trimIndent()
        val ov = json.decodeFromString<ProveoOverviewItem>(ovRaw)
        assertEquals(2054, ov.statusMap.first().statusStateId)

        val apiClient = ProveoApiClient(OkHttpClient())
        val geoFrame = apiClient.parseWsFrame(
            """{"messageType":"GEO","data":{"unitId":7075,"latMsec":-43303854,"longMsec":-277575558,"areaId":162,"area":"ALM","beginTime":1797451877000,"trusted":true}}""",
        )
        assertTrue(geoFrame is ProveoWsEvent.Geo)
        assertEquals(7075, (geoFrame as ProveoWsEvent.Geo).data.unitId)

        val stateFrame = apiClient.parseWsFrame(
            """{"messageType":"STATE","data":{"unitId":7075,"stateModelId":2010,"stateId":2012,"beginTime":1797451877000,"remark":null,"areaId":162}}""",
        )
        assertTrue(stateFrame is ProveoWsEvent.State)
        assertEquals(2012, (stateFrame as ProveoWsEvent.State).data.stateId)

        val kaFrame = apiClient.parseWsFrame(
            """{"messageType":"KEEP_ALIVE","data":{"unitId":7075,"createTime":1797451877000}}""",
        )
        assertTrue(kaFrame is ProveoWsEvent.KeepAlive)
        assertEquals(7075, (kaFrame as ProveoWsEvent.KeepAlive).unitId)
    }
}
