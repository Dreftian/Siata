package com.siata.app.core.model

import androidx.compose.ui.graphics.Color
import com.siata.app.core.network.SiataNetwork
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TalmitaModelsSerializationTest {

    private val json = SiataNetwork.json

    @Test
    fun `decodes OperadorCab and null validadni envelope`() {
        val validRaw = """
            {
              "d": {
                "NOMBRE":"MASKED_NAME","DE_AREA":"Rampa - Ata Dia","LIDER":"MASKED_LIDER",
                "CARGO":"Operador Lider","ID_EMPL":"00000000",
                "FE_VEN_LIC_MTC":"19/01/2031","FE_VEN_FOTO_LAP":"29/09/2026"
              }
            }
        """.trimIndent()
        val ok = json.decodeFromString<AsmxEnvelope<OperadorCab?>>(validRaw).d
        assertEquals("00000000", ok?.idEmpl)
        assertEquals("Rampa - Ata Dia", ok?.deArea)
        assertEquals("19/01/2031", ok?.feVenLicMtc)

        val nullRaw = """{"d": null}"""
        val denied = json.decodeFromString<AsmxEnvelope<OperadorCab?>>(nullRaw).d
        assertNull(denied)
    }

    @Test
    fun `decodes CalendarioDiaBe shift day off and Op_rol_preliminar null fields`() {
        val raw = """
            {
              "d": [
                {
                  "DIA":"05","FE_CALE":"05/12/2026","DE_TURNO":"Dia","TURNO":"06:30 A 15:30",
                  "SITUACION":"1","IMPRIMIR":1,"ID_HOR_EXTR":482389,"DESC_MES":"DICIEMBRE 2026",
                  "OTRO_MES":0,"HOY":0,"BLOQUE":0,"ID_HORA":null,"MES":"12","ANIO":"2026",
                  "DE_ID_HOR_EXTR":"482389","MARCA_ICON":"green-ok-icon0.png",
                  "HE_ICON":"warning-icon.png","TURNO1":"06:30 A 15:30","TURNO2":"",
                  "TURNABREV":"DI","VAL_ICON":"hourglass-icon.png"
                },
                {
                  "DIA":"06","FE_CALE":"06/12/2026","DE_TURNO":"Descanso","TURNO":"Descanso Diurno",
                  "SITUACION":"5","IMPRIMIR":0,"ID_HOR_EXTR":0,"DESC_MES":"DICIEMBRE 2026",
                  "OTRO_MES":0,"HOY":0,"BLOQUE":0,"ID_HORA":null,"MES":"12","ANIO":"2026",
                  "TURNO1":"DESCANSO","TURNO2":"","TURNABREV":"DE"
                },
                {
                  "DIA":"01","FE_CALE":"01/01/2027","DE_TURNO":"Sin Turno","TURNO":"",
                  "SITUACION":"-1","IMPRIMIR":0,"ID_HOR_EXTR":null,"DESC_MES":"ENERO 2027",
                  "OTRO_MES":-1,"HOY":0,"BLOQUE":0,"ID_HORA":null,"MES":null,"ANIO":null,
                  "TURNO1":null,"TURNO2":null,"TURNABREV":""
                }
              ]
            }
        """.trimIndent()

        val days = json.decodeFromString<AsmxEnvelope<List<CalendarioDiaBe>>>(raw).d
        assertEquals(3, days.size)
        assertEquals(482389, days[0].idHorExtr)
        assertEquals("DI", days[0].turnAbrev)
        assertEquals("5", days[1].situacion)
        assertEquals("DE", days[1].turnAbrev)
        assertEquals(-1, days[2].otroMes)
        assertNull(days[2].idHorExtr)
        assertNull(days[2].mes)
        assertNull(days[2].anio)
        assertNull(days[2].turno1)
    }

    @Test
    fun `decodes MarcacionDiaBe TicketHeDetalleBe CursoTalmitaBe and TalmitaCatalogItem`() {
        val marcRaw = """
            {
              "d": [
                {
                  "FE_CALE":"29/11/2026","FE_CALE_ICON":"","DE_TURNO":"RAMPA - D09 = 06:00 A 15:00",
                  "HORARIO":"29/11/2026 06:00","MARCA":"29/11/2026 06:30:40","ESTADO":"TARDANZA",
                  "PRIMER_VAL":"","PRIMER_VAL_ICON":"","SEGUNDO_VAL":"","SEGUNDO_VAL_ICON":"",
                  "TIPO":"CM-ENT","COLOR_INCONSIS":""
                }
              ]
            }
        """.trimIndent()
        val marks = json.decodeFromString<AsmxEnvelope<List<MarcacionDiaBe>>>(marcRaw).d
        assertEquals("TARDANZA", marks.first().estado)
        assertEquals("CM-ENT", marks.first().tipo)

        val ticketRaw = """
            {
              "d": [
                {
                  "NOMBRE":"MASKED_NAME","FECHA_IMPRESION":"15/12/2026 20:25",
                  "HORARIO":" D03 = 06:30 A 15:30","INICIO_HE":"05/12/2026 15:30",
                  "FIN_HE":"05/12/2026 16:20","CANTIDAD_HORAS":0,"SUPERVISOR":"MASKED_SUP",
                  "FE_ASIS_LLEG":"","FE_ASIS_SALI":"","ID_EMPL":"00000000","ESTADO":2,"ID_HOR_EXTR":0
                }
              ]
            }
        """.trimIndent()
        val tickets = json.decodeFromString<AsmxEnvelope<List<TicketHeDetalleBe>>>(ticketRaw).d
        assertEquals(2, tickets.first().estado)
        assertEquals(0, tickets.first().cantidadHoras)

        val cursosRaw = """
            {
              "d": [
                {
                  "ABREV":"C - SIG","DESCRIPCION":"CURSO DEL SISTEMA INTEGRADO DE GESTIÓN",
                  "FECDICTADO":"\/Date(1791781200000)\/","FECVIGENCIAFIN":"\/Date(1823378360000)\/",
                  "PROMEDIO":"100","ESTADO":"VIGENTE","COLOR":"LimeGreen",
                  "SFECDICTADO":"12/10/2026","SFECVENCIMIENTO":"12/10/2027",
                  "FECDICTADOPROGRAMADO":"12/10/2026 0:00"
                }
              ]
            }
        """.trimIndent()
        val cursos = json.decodeFromString<AsmxEnvelope<List<CursoTalmitaBe>>>(cursosRaw).d
        assertEquals("VIGENTE", cursos.first().estado)
        assertEquals(Color(0xFF32CD32), cursos.first().color.parseSiataCssColor())
        assertEquals(1791781200000L, cursos.first().fecDictado.parseMsJsonDateMillis())

        val turnoRaw = """
            {
              "d": [
                {"CODI":null,"DESCR":null,"ST_GRUPO":null,"CO_TURN":"1","DE_TURN":"Dia"},
                {"CODI":"","DESCR":"Volante T2","ST_GRUPO":null,"CO_TURN":"7","DE_TURN":"Volante T2"}
              ]
            }
        """.trimIndent()
        val turnos = json.decodeFromString<AsmxEnvelope<List<TalmitaCatalogItem>>>(turnoRaw).d
        assertEquals("1", turnos[0].code)
        assertEquals("Dia", turnos[0].label)
        assertEquals("Volante T2", turnos[1].label)
    }
}
