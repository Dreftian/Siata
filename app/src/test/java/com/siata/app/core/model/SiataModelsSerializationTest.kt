package com.siata.app.core.model

import com.siata.app.core.network.SiataNetwork
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SiataModelsSerializationTest {

    private val json = SiataNetwork.json

    @Test
    fun `decodes ValidarUsuario AsmxEnvelope`() {
        val raw = """
            {
              "d": [
                {
                  "ID_EMPL": "00000000",
                  "DE_APEL_PATE": "APELLIDO",
                  "DE_NOMB": "NOMBRE",
                  "ID_ACT": 1.0,
                  "DE_ACTI": "ACTIVO",
                  "ID_CTRL_CTA": null,
                  "ID_EMPL_HASH": "abc123hash",
                  "MSG": "",
                  "URL": "Views/ServicioATA/frmPizarraATA.aspx",
                  "SERVICIO": "ATA",
                  "cID_EMPR": "02",
                  "cID_EMPR_AERO": 1.0,
                  "cDE_NOMB": "NOMBRE APELLIDO",
                  "cID_ROL": 5
                }
              ]
            }
        """.trimIndent()

        val envelope = json.decodeFromString<AsmxEnvelope<List<LoginBe>>>(raw)
        assertEquals(1, envelope.d.size)
        val item = envelope.d.first()
        assertEquals("00000000", item.idEmpl)
        assertEquals(1, item.idAct)
        assertNull(item.idCtrlCta)
        assertEquals("02", item.cIdEmpr)
        assertEquals(1, item.cIdEmprAero)
        assertEquals(5, item.cIdRol)
        assertEquals("abc123hash", item.idEmplHash)
    }

    @Test
    fun `decodes Listar_PizarraATA with case-sensitive ESTADO and Estado fields`() {
        val raw = """
            {
              "d": [
                {
                  "ID_ITIN": 2989110,
                  "TI_ATEN": "T",
                  "ETA": "1600",
                  "ATA": "1618",
                  "ETD": "1645",
                  "ATD": null,
                  "VUELOLL": "CPM       8838",
                  "VUELOSL": "CPM       8837",
                  "AERONAVE": "B-737-800F/ B-737-800F",
                  "MTRICULA": "HP-1522/ HP-1522",
                  "PEAL": "29",
                  "PEAS": "29",
                  "BODEGA": null,
                  "ESTADO": "0",
                  "ID_VUEL_ORG": null,
                  "VUEL_ORG": "PAPTY ",
                  "VUEL_DES": "PAPTY ",
                  "LIDER": "LIDER TEST",
                  "ST_ASIGN_AUTO": 0,
                  "ItinPasado": 0,
                  "Estado": 2,
                  "Confirmado": null,
                  "ST_ACU": false,
                  "ST_APU": false,
                  "TipoFuselaje": "1",
                  "ESTADO_ATENCION": 0,
                  "STYLEROW": "#8FB3D3",
                  "FUSELAJE": "<b>B-737-800F/ B-737-800F</b>",
                  "ORIGEN": "PAPTY ",
                  "DESTINO": "PAPTY ",
                  "ETA_TEXT": "<u>1600</u>",
                  "ETA_TEXT_TOOLTIP": "DATO ANTERIOR : 15/12/2026 16:45",
                  "ETA_TEXT_STYLE": "#CC0000",
                  "ETD_TEXT": "1645",
                  "ETD_TEXT_STYLE": "",
                  "MATRICULA": "HP-1522/ HP-1522",
                  "MATRICULA_TOOLTIP": "HP",
                  "PL": "29",
                  "PS": "29",
                  "LIDER_TEXT": "<b>LIDER TEST</b>",
                  "LIDER_TEXT_STYLE": "#CC0000",
                  "GPU": "NO",
                  "ACU": "NO",
                  "APU": "NO",
                  "OBS": ""
                }
              ]
            }
        """.trimIndent()

        val envelope = json.decodeFromString<AsmxEnvelope<List<ItinerarioListadoGenericoBe>>>(raw)
        assertEquals(1, envelope.d.size)
        val row = envelope.d.first()
        assertEquals(2989110, row.idItin)
        assertEquals("0", row.estadoText)
        assertEquals(2, row.estado)
        assertNull(row.idVuelOrg)
        assertEquals("CPM 8838", row.vueloLl.stripSiataHtml())
        assertEquals("1600", row.etaText.stripSiataHtml())
        assertEquals("#8FB3D3", row.styleRow)
    }

    @Test
    fun `decodes GrupoCliente Zonas and ServIndiPizarraBe`() {
        val gruposRaw = """
            {
              "d": [
                {"ID_EMPR":null,"ID_CLIE":0,"ID_CLIE_GRPO":null,"ID_CLIE_TIPO":null,"CO_IATA":null,"DE_CLIE":"TODOS","NU_DOCU":null,"ST_CLIE":null,"CO_USUA_MODI":null,"ERROR":false,"ERROR_MENSAJE":null,"FE_USUA_MODI":null},
                {"ID_EMPR":"02","ID_CLIE":9,"ID_CLIE_GRPO":0,"ID_CLIE_TIPO":1,"CO_IATA":"","DE_CLIE":" CHARTER","NU_DOCU":null,"ST_CLIE":1,"CO_USUA_MODI":null,"ERROR":false,"ERROR_MENSAJE":null,"FE_USUA_MODI":null}
              ]
            }
        """.trimIndent()
        val grupos = json.decodeFromString<AsmxEnvelope<List<ClienteBe>>>(gruposRaw).d
        assertEquals(2, grupos.size)
        assertEquals(0, grupos[0].idClie)
        assertNull(grupos[0].idClieGrpo)
        assertEquals(" CHARTER", grupos[1].deClie)

        val zonasRaw = """{"d":[{"ID_LISTA":-1,"ID_LISTA_PADRE":0,"DE_LISTA":"TODOS","CO_CODIGO_LISTA":null,"ST_LISTA":0}]}"""
        val zonas = json.decodeFromString<AsmxEnvelope<List<ListaBe>>>(zonasRaw).d
        assertEquals(-1, zonas.first().idLista)

        val remolqueRaw = """
            {
              "d": [
                {
                  "CO_TIP_SOLICITUD":"1","DE_TIPO_SOLICITUD":"OP","VUELO":"CM 493",
                  "DE_MATRI":"HP-1716","DE_NAVE":"B-737-800","FE_ETAX":"14/12/2026 18:57",
                  "FE_ETDX":"","DE_RESPONSABLE":"RESP","FEC_PROG":"\/Date(1797296400000)\/",
                  "PEA_ORIGEN":"203","PEA_DESTIN":"14","ID_EMPL":"00000000",
                  "DE_FEC_PROG":"14/12/2026 20:00","ID_SRV_INDI":5077898,"ID_SRV_INDI_PERS":3957066,
                  "ST_CONFIRM":1,"ST_SRV_ACTI":3,"ST_DEMORADO":0,"DE_ST_SERV_ACT":"Aten",
                  "CO_RSIR":"D01-0000662493","TI_ATEN":"R","DE_FE_REAL_REMOL":"","ESTADO_ACTIVIDAD":"D","TBL":""
                }
              ]
            }
        """.trimIndent()
        val remolques = json.decodeFromString<AsmxEnvelope<List<ServIndiPizarraBe>>>(remolqueRaw).d
        assertEquals(5077898, remolques.first().idSrvIndi)
        assertEquals(1797296400000L, remolques.first().fecProg.parseMsJsonDateMillis())
    }

    @Test
    fun `decodes EmpleadoConsulta PersonalBe and ControlPersonalResult`() {
        val tabletRaw = """
            {
              "d": [
                {
                  "ID_EMPL":"00000000","ID_GRPO":null,"NOMBRE":"APELLIDO, NOMBRE",
                  "DE_CATE":"OPL","LIDER":"SI","TURNO":" 06:30 - 15:30",
                  "ASISTENCIA":"06:58 - ","SITUACION":"TARDE",
                  "DISPONIBLE":"{ \"background-color\":\"green\", \"color\":\"green\" }",
                  "LIDER_STYLE":"{ \"background-color\":\"#A9BCF5\"  }"
                }
              ]
            }
        """.trimIndent()
        val tablet = json.decodeFromString<AsmxEnvelope<List<EmpleadoConsulta>>>(tabletRaw).d
        assertEquals("OPL", tablet.first().deCate)
        assertEquals("SI", tablet.first().lider)

        val buscarRaw = """
            {
              "d": [
                {
                  "ID_EMPL":"00000000","ID_GRPO":"000","ID_EMAE_ARAT":119,"DE_NOMB":"JUAN",
                  "DE_APEL_PATE":"LOPEZ","DE_APEL_MATE":"DIAZ","ST_LIDE_GRPO":false,
                  "ST_EMPL":true,"FE_ING":"\/Date(1797224400000)\/","FEC_CESE":null,
                  "ST_RESALTADO":0,"V_NOMBRE_COMPLETO":"LOPEZ DIAZ, JUAN","DE_AREA":"NO DEFINIDOS",
                  "DE_CATE":"AUXILIAR","DE_GRPO":"000 - NO DEFINIDO","ES_NUEVO":false,
                  "ID_ROL_TURN":20,"ESTADO":0
                }
              ]
            }
        """.trimIndent()
        val buscar = json.decodeFromString<AsmxEnvelope<List<PersonalBe>>>(buscarRaw).d
        assertFalse(buscar.first().stLideGrpo)
        assertTrue(buscar.first().stEmpl)
        assertEquals(1797224400000L, buscar.first().feIng.parseMsJsonDateMillis())

        val v2Raw = """
            {
              "d": {
                "Personal": [
                  {
                    "DE_CATE_FUNC":"OPE SNR.","ID_EMPL":"00000000","NOMBRE_COMPLETO":"APELLIDO, NOMBRE",
                    "DE_TURN":"09:00-18:00","LLEGADA_MARCADOR_TEXT":"15/12/26 08:32",
                    "SALIDA_MARCADOR_TEXT":"15/12/26 16:55","LLEGADA_FISICA_TEXT":"--",
                    "ESTADO":2,"ESTADO_TEXT":"RETR.","FE_CALE":"15/12/2026",
                    "ID_EMAE_ARAT":76,"STYLE_ROW":"{ \"color\":\"#C72525\", \"font-weight\": \"bold\" }","ABREVIATURA":"D06"
                  }
                ],
                "Disponible": 0,
                "Refrigerio": 0,
                "Falto": 5,
                "Apoyo": 0
              }
            }
        """.trimIndent()
        val v2 = json.decodeFromString<AsmxEnvelope<ControlPersonalResult>>(v2Raw).d
        assertEquals(1, v2.personal.size)
        assertEquals(5, v2.falto)
        assertEquals("RETR.", v2.personal.first().estadoText)
    }

    @Test
    fun `FlexibleIntSerializer handles ints decimals strings and nulls`() {
        val raw = """
            {
              "ID_EMAE_ARAT": 23.0,
              "ID_ROL_TURN": "37",
              "DE_AREA": "RDIA"
            }
        """.trimIndent()
        val area = json.decodeFromString<AreaAtencionRol>(raw)
        assertEquals(23, area.idEmaeArat)
        assertEquals(37, area.idRolTurn)
    }
}
