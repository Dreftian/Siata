package com.siata.app.core.model

import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import kotlinx.serialization.json.JsonDecoder
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.intOrNull

/**
 * Decodes ASP.NET `decimal` / `int` / numeric string values safely into [Int]
 * even if the server emits `23`, `23.0`, `"23"`, or `null`.
 */
object FlexibleIntSerializer : KSerializer<Int> {
    override val descriptor: SerialDescriptor =
        PrimitiveSerialDescriptor("FlexibleInt", PrimitiveKind.INT)

    override fun deserialize(decoder: Decoder): Int {
        if (decoder is JsonDecoder) {
            val element = decoder.decodeJsonElement()
            val primitive = element as? JsonPrimitive ?: return 0
            primitive.intOrNull?.let { return it }
            primitive.doubleOrNull?.let { return it.toInt() }
            primitive.contentOrNull?.trim()?.toDoubleOrNull()?.let { return it.toInt() }
            return 0
        }
        return decoder.decodeInt()
    }

    override fun serialize(encoder: Encoder, value: Int) {
        encoder.encodeInt(value)
    }
}

object FlexibleNullableIntSerializer : KSerializer<Int?> {
    override val descriptor: SerialDescriptor =
        PrimitiveSerialDescriptor("FlexibleNullableInt", PrimitiveKind.INT)

    override fun deserialize(decoder: Decoder): Int? {
        if (decoder is JsonDecoder) {
            val element = decoder.decodeJsonElement()
            val primitive = element as? JsonPrimitive ?: return null
            if (!primitive.isString && primitive.contentOrNull == "null") return null
            primitive.intOrNull?.let { return it }
            primitive.doubleOrNull?.let { return it.toInt() }
            return primitive.contentOrNull?.trim()?.toDoubleOrNull()?.toInt()
        }
        return decoder.decodeInt()
    }

    override fun serialize(encoder: Encoder, value: Int?) {
        if (value == null) encoder.encodeInt(0) else encoder.encodeInt(value)
    }
}

object FlexibleLongSerializer : KSerializer<Long> {
    override val descriptor: SerialDescriptor =
        PrimitiveSerialDescriptor("FlexibleLong", PrimitiveKind.LONG)

    override fun deserialize(decoder: Decoder): Long {
        if (decoder is JsonDecoder) {
            val element = decoder.decodeJsonElement()
            val primitive = element as? JsonPrimitive ?: return 0L
            primitive.contentOrNull?.trim()?.let { raw ->
                raw.toLongOrNull()?.let { return it }
                raw.toDoubleOrNull()?.let { return it.toLong() }
            }
            return 0L
        }
        return decoder.decodeLong()
    }

    override fun serialize(encoder: Encoder, value: Long) {
        encoder.encodeLong(value)
    }
}

@Serializable
data class AsmxEnvelope<T>(
    val d: T,
)

@Serializable
data class AsmxFault(
    val Message: String? = null,
    val ExceptionType: String? = null,
)

@Serializable
data class AuthSession(
    val userId: String = "",
    val fullName: String = "",
    val empresaId: String = "02",
    val aeroId: Int = 1,
    val roleId: Int = 0,
    val servicio: String = "",
    val hash: String = "",
    val menuRoutes: List<String> = emptyList(),
) {
    val isLoggedIn: Boolean
        get() = userId.isNotBlank() && hash.isNotBlank()
}

// --- LoginService.asmx ---

@Serializable
data class LoginBe(
    @SerialName("ID_EMPL") val idEmpl: String? = null,
    @SerialName("DE_APEL_PATE") val deApelPate: String? = null,
    @SerialName("DE_NOMB") val deNomb: String? = null,
    @SerialName("ID_ACT") @Serializable(with = FlexibleNullableIntSerializer::class) val idAct: Int? = null,
    @SerialName("DE_ACTI") val deActi: String? = null,
    @SerialName("ID_CTRL_CTA") @Serializable(with = FlexibleNullableIntSerializer::class) val idCtrlCta: Int? = null,
    @SerialName("ID_EMPL_HASH") val idEmplHash: String? = null,
    @SerialName("MSG") val msg: String? = null,
    @SerialName("URL") val url: String? = null,
    @SerialName("SERVICIO") val servicio: String? = null,
    @SerialName("cID_EMPR") val cIdEmpr: String? = null,
    @SerialName("cID_EMPR_AERO") @Serializable(with = FlexibleNullableIntSerializer::class) val cIdEmprAero: Int? = null,
    @SerialName("cDE_NOMB") val cDeNomb: String? = null,
    @SerialName("cID_ROL") @Serializable(with = FlexibleNullableIntSerializer::class) val cIdRol: Int? = null,
)

// --- ServicioATAService.asmx & ControlPersonalService.asmx shared ---

@Serializable
data class ClienteBe(
    @SerialName("CO_USUA_MODI") val coUsuaModi: String? = null,
    @SerialName("ERROR") val error: Boolean = false,
    @SerialName("ERROR_MENSAJE") val errorMensaje: String? = null,
    @SerialName("FE_USUA_MODI") val feUsuaModi: String? = null,
    @SerialName("ID_EMPR") val idEmpr: String? = null,
    @SerialName("ID_CLIE") @Serializable(with = FlexibleIntSerializer::class) val idClie: Int = 0,
    @SerialName("ID_CLIE_GRPO") @Serializable(with = FlexibleNullableIntSerializer::class) val idClieGrpo: Int? = null,
    @SerialName("ID_CLIE_TIPO") @Serializable(with = FlexibleNullableIntSerializer::class) val idClieTipo: Int? = null,
    @SerialName("CO_IATA") val coIata: String? = null,
    @SerialName("DE_CLIE") val deClie: String? = null,
    @SerialName("NU_DOCU") val nuDocu: String? = null,
    @SerialName("ST_CLIE") @Serializable(with = FlexibleNullableIntSerializer::class) val stClie: Int? = null,
)

@Serializable
data class ListaBe(
    @SerialName("ID_LISTA") @Serializable(with = FlexibleIntSerializer::class) val idLista: Int = 0,
    @SerialName("ID_LISTA_PADRE") @Serializable(with = FlexibleIntSerializer::class) val idListaPadre: Int = 0,
    @SerialName("DE_LISTA") val deLista: String? = null,
    @SerialName("CO_CODIGO_LISTA") val coCodigoLista: String? = null,
    @SerialName("ST_LISTA") @Serializable(with = FlexibleIntSerializer::class) val stLista: Int = 0,
)

@Serializable
data class AreaAtencionRol(
    @SerialName("ID_EMAE_ARAT") @Serializable(with = FlexibleIntSerializer::class) val idEmaeArat: Int = 0,
    @SerialName("ID_ROL_TURN") @Serializable(with = FlexibleIntSerializer::class) val idRolTurn: Int = 0,
    @SerialName("DE_AREA") val deArea: String? = null,
)

@Serializable
data class PizarraQueryParams(
    val idClieGrpo: Int = 0,
    val idClie: Int = 0,
    val idFuse: Int = 0,       // 0=TODOS, 1=ANCHO, 2=ANGOSTO
    val intervalo: String = "1", // 1=-3/+6 HRS, 2=POR DIA
    val tipo: Int = -1,        // -1=TODOS, 1=NAC, 0=INTER
    val idZona: Int = -1,      // -1=TODOS, 1..3=ZONA 1..3
)

@Serializable
data class ItinerarioListadoGenericoBe(
    @SerialName("ID_ITIN") @Serializable(with = FlexibleIntSerializer::class) val idItin: Int = 0,
    @SerialName("TI_ATEN") val tiAten: String? = null,
    @SerialName("ETA") val eta: String? = null,
    @SerialName("ATA") val ata: String? = null,
    @SerialName("ETD") val etd: String? = null,
    @SerialName("ATD") val atd: String? = null,
    @SerialName("VUELOLL") val vueloLl: String? = null,
    @SerialName("VUELOSL") val vueloSl: String? = null,
    @SerialName("AERONAVE") val aeronave: String? = null,
    @SerialName("MTRICULA") val mtricula: String? = null,
    @SerialName("PEAL") val peal: String? = null,
    @SerialName("PEAS") val peas: String? = null,
    @SerialName("BODEGA") val bodega: String? = null,
    @SerialName("ESTADO") val estadoText: String? = null,
    @SerialName("ID_VUEL_ORG") @Serializable(with = FlexibleNullableIntSerializer::class) val idVuelOrg: Int? = null,
    @SerialName("VUEL_ORG") val vuelOrg: String? = null,
    @SerialName("VUEL_DES") val vuelDes: String? = null,
    @SerialName("LIDER") val lider: String? = null,
    @SerialName("ST_ASIGN_AUTO") @Serializable(with = FlexibleIntSerializer::class) val stAsignAuto: Int = 0,
    @SerialName("ItinPasado") @Serializable(with = FlexibleIntSerializer::class) val itinPasado: Int = 0,
    @SerialName("Estado") @Serializable(with = FlexibleIntSerializer::class) val estado: Int = 0,
    @SerialName("Confirmado") val confirmado: String? = null,
    @SerialName("CAMBIO_L") val cambioL: String? = null,
    @SerialName("CAMBIO_S") val cambioS: String? = null,
    @SerialName("UsuarioMod") val usuarioMod: String? = null,
    @SerialName("FechaMod") val fechaMod: String? = null,
    @SerialName("ID_ITIN_VUEL") @Serializable(with = FlexibleIntSerializer::class) val idItinVuel: Int = 0,
    @SerialName("REACCION") val reaccion: String? = null,
    @SerialName("Real1") val real1: String? = null,
    @SerialName("Real2") val real2: String? = null,
    @SerialName("Itin_L") @Serializable(with = FlexibleIntSerializer::class) val itinL: Int = 0,
    @SerialName("Itin_S") @Serializable(with = FlexibleIntSerializer::class) val itinS: Int = 0,
    @SerialName("ST_ACU") val stAcu: Boolean = false,
    @SerialName("ST_APU") val stApu: Boolean = false,
    @SerialName("Remo") val remo: String? = null,
    @SerialName("UPD") val upd: String? = null,
    @SerialName("TipoFuselaje") val tipoFuselaje: String? = null,
    @SerialName("ETA_CONF") val etaConf: String? = null,
    @SerialName("ETA_") val etaAlt: String? = null,
    @SerialName("ETD_") val etdAlt: String? = null,
    @SerialName("UPD1") val upd1: String? = null,
    @SerialName("ESTADO_ATENCION") @Serializable(with = FlexibleIntSerializer::class) val estadoAtencion: Int = 0,
    @SerialName("DE_OBSE") val deObse: String? = null,
    @SerialName("Vuelo_L") val vueloL: String? = null,
    @SerialName("Vuelo_S") val vueloS: String? = null,
    @SerialName("DE_MATRL_L") val deMatrlL: String? = null,
    @SerialName("DE_MATRS_S") val deMatrsS: String? = null,
    @SerialName("PEAS_L") val peasL: String? = null,
    @SerialName("PEAS_S") val peasS: String? = null,
    @SerialName("NAVEL_L") val navelL: String? = null,
    @SerialName("NAVEL_S") val navelS: String? = null,
    @SerialName("DE_CLIE") val deClie: String? = null,
    @SerialName("STYLEROW") val styleRow: String? = null,
    @SerialName("FUSELAJE") val fuselaje: String? = null,
    @SerialName("ORIGEN") val origen: String? = null,
    @SerialName("ORIGEN_TOOLTIP") val origenTooltip: String? = null,
    @SerialName("ORIGEN_STYLE") val origenStyle: String? = null,
    @SerialName("DESTINO") val destino: String? = null,
    @SerialName("DESTINO_TOOLTIP") val destinoTooltip: String? = null,
    @SerialName("DESTINO_STYLE") val destinoStyle: String? = null,
    @SerialName("ETA_TEXT") val etaText: String? = null,
    @SerialName("ETA_TEXT_TOOLTIP") val etaTextTooltip: String? = null,
    @SerialName("ETA_TEXT_STYLE") val etaTextStyle: String? = null,
    @SerialName("ETD_TEXT") val etdText: String? = null,
    @SerialName("ETD_TEXT_TOOLTIP") val etdTextTooltip: String? = null,
    @SerialName("ETD_TEXT_STYLE") val etdTextStyle: String? = null,
    @SerialName("MATRICULA") val matricula: String? = null,
    @SerialName("MATRICULA_TOOLTIP") val matriculaTooltip: String? = null,
    @SerialName("MATRICULA_STYLE") val matriculaStyle: String? = null,
    @SerialName("PL") val pl: String? = null,
    @SerialName("PL_TOOLTIP") val plTooltip: String? = null,
    @SerialName("PL_STYLE") val plStyle: String? = null,
    @SerialName("PS") val ps: String? = null,
    @SerialName("PS_TOOLTIP") val psTooltip: String? = null,
    @SerialName("PS_STYLE") val psStyle: String? = null,
    @SerialName("LIDER_TEXT") val liderText: String? = null,
    @SerialName("LIDER_TEXT_TOOLTIP") val liderTextTooltip: String? = null,
    @SerialName("LIDER_TEXT_STYLE") val liderTextStyle: String? = null,
    @SerialName("GPU") val gpu: String? = null,
    @SerialName("ACU") val acu: String? = null,
    @SerialName("GPU_TOOLTIP") val gpuTooltip: String? = null,
    @SerialName("ACU_TOOLTIP") val acuTooltip: String? = null,
    @SerialName("GPU_TEXT_STYLE") val gpuTextStyle: String? = null,
    @SerialName("ACU_TEXT_STYLE") val acuTextStyle: String? = null,
    @SerialName("APU") val apu: String? = null,
    @SerialName("OBS") val obs: String? = null,
)

@Serializable
data class ServIndiPizarraBe(
    @SerialName("CO_TIP_SOLICITUD") val coTipSolicitud: String? = null,
    @SerialName("DE_TIPO_SOLICITUD") val deTipoSolicitud: String? = null,
    @SerialName("VUELO") val vuelo: String? = null,
    @SerialName("DE_MATRI") val deMatri: String? = null,
    @SerialName("DE_NAVE") val deNave: String? = null,
    @SerialName("FE_ETAX") val feEtax: String? = null,
    @SerialName("FE_ETDX") val feEtdx: String? = null,
    @SerialName("DE_RESPONSABLE") val deResponsable: String? = null,
    @SerialName("FEC_PROG") val fecProg: String? = null,
    @SerialName("PEA_ORIGEN") val peaOrigen: String? = null,
    @SerialName("PEA_DESTIN") val peaDestin: String? = null,
    @SerialName("ID_EMPL") val idEmpl: String? = null,
    @SerialName("DE_FEC_PROG") val deFecProg: String? = null,
    @SerialName("ID_SRV_INDI") @Serializable(with = FlexibleIntSerializer::class) val idSrvIndi: Int = 0,
    @SerialName("ID_SRV_INDI_PERS") @Serializable(with = FlexibleIntSerializer::class) val idSrvIndiPers: Int = 0,
    @SerialName("ST_CONFIRM") @Serializable(with = FlexibleIntSerializer::class) val stConfirm: Int = 0,
    @SerialName("ST_SRV_ACTI") @Serializable(with = FlexibleIntSerializer::class) val stSrvActi: Int = 0,
    @SerialName("ST_DEMORADO") @Serializable(with = FlexibleIntSerializer::class) val stDemorado: Int = 0,
    @SerialName("DE_TIPO_SOL_RPT") val deTipoSolRpt: String? = null,
    @SerialName("DE_RESPONSABLE_RPT") val deResponsableRpt: String? = null,
    @SerialName("DE_ST_SERV_ACT") val deStServAct: String? = null,
    @SerialName("CO_RSIR") val coRsir: String? = null,
    @SerialName("TI_ATEN") val tiAten: String? = null,
    @SerialName("DE_FE_REAL_REMOL") val deFeRealRemol: String? = null,
    @SerialName("ESTADO_ACTIVIDAD") val estadoActividad: String? = null,
    @SerialName("TBL") val tbl: String? = null,
)

@Serializable
data class EmpleadoConsulta(
    @SerialName("ID_EMPL") val idEmpl: String? = null,
    @SerialName("ID_GRPO") val idGrpo: String? = null,
    @SerialName("NOMBRE") val nombre: String? = null,
    @SerialName("DE_CATE") val deCate: String? = null,
    @SerialName("LIDER") val lider: String? = null,
    @SerialName("TURNO") val turno: String? = null,
    @SerialName("ASISTENCIA") val asistencia: String? = null,
    @SerialName("SITUACION") val situacion: String? = null,
    @SerialName("DISPONIBLE") val disponible: String? = null,
    @SerialName("PRESENTE") val presente: String? = null,
    @SerialName("STYLE") val style: String? = null,
    @SerialName("NOMBRE_LIDER") val nombreLider: String? = null,
    @SerialName("RN") val rn: String? = null,
    @SerialName("STYLEROW") val styleRow: String? = null,
    @SerialName("SITUACION_TEXT") val situacionText: String? = null,
    @SerialName("LIDER_STYLE") val liderStyle: String? = null,
)

// --- ControlPersonalService.asmx ---

@Serializable
data class PersonalBe(
    @SerialName("ID_EMPL") val idEmpl: String? = null,
    @SerialName("ID_GRPO") val idGrpo: String? = null,
    @SerialName("ID_EMAE_ARAT") @Serializable(with = FlexibleIntSerializer::class) val idEmaeArat: Int = 0,
    @SerialName("DE_NOMB") val deNomb: String? = null,
    @SerialName("DE_APEL_PATE") val deApelPate: String? = null,
    @SerialName("DE_APEL_MATE") val deApelMate: String? = null,
    @SerialName("ST_LIDE_GRPO") val stLideGrpo: Boolean = false,
    @SerialName("ID_EMPR") val idEmpr: String? = null,
    @SerialName("ST_GRPO_OTRO") val stGrpoOtro: Boolean = false,
    @SerialName("ST_EMAE_ARAT_OTRO") val stEmaeAratOtro: Boolean = false,
    @SerialName("ST_CATE") val stCate: String? = null,
    @SerialName("ST_AUTO") @Serializable(with = FlexibleIntSerializer::class) val stAuto: Int = 0,
    @SerialName("ST_EMPL") val stEmpl: Boolean = false,
    @SerialName("DE_CARG") val deCarg: String? = null,
    @SerialName("ID_CARG") val idCarg: String? = null,
    @SerialName("FE_ING") val feIng: String? = null,
    @SerialName("CENTRO_COSTO") val centroCosto: String? = null,
    @SerialName("FEC_CESE") val fecCese: String? = null,
    @SerialName("ST_RESALTADO") @Serializable(with = FlexibleIntSerializer::class) val stResaltado: Int = 0,
    @SerialName("MODALIDAD") val modalidad: String? = null,
    @SerialName("FEC_MODI_CESE") val fecModiCese: String? = null,
    @SerialName("CO_USUA_MODI_CESE") val coUsuaModiCese: String? = null,
    @SerialName("V_NOMBRE_COMPLETO") val vNombreCompleto: String? = null,
    @SerialName("DE_AREA") val deArea: String? = null,
    @SerialName("DE_CATE") val deCate: String? = null,
    @SerialName("DE_GRPO") val deGrpo: String? = null,
    @SerialName("CO_CATE") val coCate: String? = null,
    @SerialName("ES_NUEVO") val esNuevo: Boolean = false,
    @SerialName("DE_CENTRO_COSTO") val deCentroCosto: String? = null,
    @SerialName("ID_ROL_TURN") @Serializable(with = FlexibleIntSerializer::class) val idRolTurn: Int = 0,
    @SerialName("ID_AREA") val idArea: String? = null,
    @SerialName("CO_TIPO_TURN") val coTipoTurn: String? = null,
    @SerialName("ESTADO") @Serializable(with = FlexibleIntSerializer::class) val estado: Int = 0,
)

@Serializable
data class EstadoTurnoBe(
    @SerialName("ID_EST") @Serializable(with = FlexibleIntSerializer::class) val idEst: Int = 0,
    @SerialName("DE_EST") val deEst: String? = null,
)

@Serializable
data class ControlPersonalBe(
    @SerialName("DE_CATE_FUNC") val deCateFunc: String? = null,
    @SerialName("ID_EMPL") val idEmpl: String? = null,
    @SerialName("NOMBRE_COMPLETO") val nombreCompleto: String? = null,
    @SerialName("DE_TURN") val deTurn: String? = null,
    @SerialName("LLEGADA_MARCADOR") val llegadaMarcador: String? = null,
    @SerialName("SALIDA_MARCADOR") val salidaMarcador: String? = null,
    @SerialName("LLEGADA_MARCADOR_TEXT") val llegadaMarcadorText: String? = null,
    @SerialName("SALIDA_MARCADOR_TEXT") val salidaMarcadorText: String? = null,
    @SerialName("LLEGADA_FISICA") val llegadaFisica: String? = null,
    @SerialName("LLEGADA_FISICA_TEXT") val llegadaFisicaText: String? = null,
    @SerialName("DIFERENCIA") val diferencia: String? = null,
    @SerialName("INICIO_REFRIGERIO") val inicioRefrigerio: String? = null,
    @SerialName("INICIO_REFRIGERIO_TEXT") val inicioRefrigerioText: String? = null,
    @SerialName("FIN_REFRIGERIO") val finRefrigerio: String? = null,
    @SerialName("FIN_REFRIGERIO_TEXT") val finRefrigerioText: String? = null,
    @SerialName("INICIO_APOYO") val inicioApoyo: String? = null,
    @SerialName("INICIO_APOYO_TEXT") val inicioApoyoText: String? = null,
    @SerialName("FIN_APOYO") val finApoyo: String? = null,
    @SerialName("FIN_APOYO_TEXT") val finApoyoText: String? = null,
    @SerialName("FIN_TURNO") val finTurno: String? = null,
    @SerialName("FIN_TURNO_TEXT") val finTurnoText: String? = null,
    @SerialName("ESTADO") @Serializable(with = FlexibleIntSerializer::class) val estado: Int = 0,
    @SerialName("ESTADO_TEXT") val estadoText: String? = null,
    @SerialName("FE_CALE") val feCale: String? = null,
    @SerialName("ID_EMAE_ARAT") @Serializable(with = FlexibleIntSerializer::class) val idEmaeArat: Int = 0,
    @SerialName("STYLE_ROW") val styleRow: String? = null,
    @SerialName("ABREVIATURA") val abreviatura: String? = null,
)

@Serializable
data class ControlPersonalResult(
    @SerialName("Personal") val personal: List<ControlPersonalBe> = emptyList(),
    @SerialName("Disponible") @Serializable(with = FlexibleIntSerializer::class) val disponible: Int = 0,
    @SerialName("Refrigerio") @Serializable(with = FlexibleIntSerializer::class) val refrigerio: Int = 0,
    @SerialName("Falto") @Serializable(with = FlexibleIntSerializer::class) val falto: Int = 0,
    @SerialName("Apoyo") @Serializable(with = FlexibleIntSerializer::class) val apoyo: Int = 0,
)

// --- Talmita (/SIATA/Services/GestionControlHE.asmx) ---

@Serializable
data class OperadorCab(
    @SerialName("NOMBRE") val nombre: String? = null,
    @SerialName("DE_AREA") val deArea: String? = null,
    @SerialName("LIDER") val lider: String? = null,
    @SerialName("CARGO") val cargo: String? = null,
    @SerialName("ID_EMPL") val idEmpl: String? = null,
    @SerialName("FE_VEN_LIC_MTC") val feVenLicMtc: String? = null,
    @SerialName("FE_VEN_FOTO_LAP") val feVenFotoLap: String? = null,
)

@Serializable
data class CalendarioDiaBe(
    @SerialName("DIA") val dia: String? = null,
    @SerialName("FE_CALE") val feCale: String? = null,
    @SerialName("DE_TURNO") val deTurno: String? = null,
    @SerialName("TURNO") val turno: String? = null,
    @SerialName("SITUACION") val situacion: String? = null,
    @SerialName("IMPRIMIR") @Serializable(with = FlexibleNullableIntSerializer::class) val imprimir: Int? = null,
    @SerialName("ID_HOR_EXTR") @Serializable(with = FlexibleNullableIntSerializer::class) val idHorExtr: Int? = null,
    @SerialName("DESC_MES") val descMes: String? = null,
    @SerialName("OTRO_MES") @Serializable(with = FlexibleNullableIntSerializer::class) val otroMes: Int? = null,
    @SerialName("HOY") @Serializable(with = FlexibleNullableIntSerializer::class) val hoy: Int? = null,
    @SerialName("BLOQUE") @Serializable(with = FlexibleNullableIntSerializer::class) val bloque: Int? = null,
    @SerialName("ID_HORA") val idHora: String? = null,
    @SerialName("MES") val mes: String? = null,
    @SerialName("ANIO") val anio: String? = null,
    @SerialName("DE_ID_HOR_EXTR") val deIdHorExtr: String? = null,
    @SerialName("MARCA_ICON") val marcaIcon: String? = null,
    @SerialName("HE_ICON") val heIcon: String? = null,
    @SerialName("TURNO1") val turno1: String? = null,
    @SerialName("TURNO2") val turno2: String? = null,
    @SerialName("TURNABREV") val turnAbrev: String? = null,
    @SerialName("VAL_ICON") val valIcon: String? = null,
)

@Serializable
data class MarcacionDiaBe(
    @SerialName("FE_CALE") val feCale: String? = null,
    @SerialName("FE_CALE_ICON") val feCaleIcon: String? = null,
    @SerialName("DE_TURNO") val deTurno: String? = null,
    @SerialName("HORARIO") val horario: String? = null,
    @SerialName("MARCA") val marca: String? = null,
    @SerialName("ESTADO") val estado: String? = null,
    @SerialName("PRIMER_VAL") val primerVal: String? = null,
    @SerialName("PRIMER_VAL_ICON") val primerValIcon: String? = null,
    @SerialName("SEGUNDO_VAL") val segundoVal: String? = null,
    @SerialName("SEGUNDO_VAL_ICON") val segundoValIcon: String? = null,
    @SerialName("TIPO") val tipo: String? = null,
    @SerialName("COLOR_INCONSIS") val colorInconsis: String? = null,
)

typealias TicketHeResumenBe = CalendarioDiaBe

@Serializable
data class TicketHeDetalleBe(
    @SerialName("NOMBRE") val nombre: String? = null,
    @SerialName("FECHA_IMPRESION") val fechaImpresion: String? = null,
    @SerialName("HORARIO") val horario: String? = null,
    @SerialName("INICIO_HE") val inicioHe: String? = null,
    @SerialName("FIN_HE") val finHe: String? = null,
    @SerialName("CANTIDAD_HORAS") @Serializable(with = FlexibleNullableIntSerializer::class) val cantidadHoras: Int? = null,
    @SerialName("SUPERVISOR") val supervisor: String? = null,
    @SerialName("FE_ASIS_LLEG") val feAsisLleg: String? = null,
    @SerialName("FE_ASIS_SALI") val feAsisSali: String? = null,
    @SerialName("ID_EMPL") val idEmpl: String? = null,
    @SerialName("ESTADO") @Serializable(with = FlexibleNullableIntSerializer::class) val estado: Int? = null,
    @SerialName("ID_HOR_EXTR") @Serializable(with = FlexibleNullableIntSerializer::class) val idHorExtr: Int? = null,
)

@Serializable
data class CursoTalmitaBe(
    @SerialName("ABREV") val abrev: String? = null,
    @SerialName("DESCRIPCION") val descripcion: String? = null,
    @SerialName("FECDICTADO") val fecDictado: String? = null,
    @SerialName("FECVIGENCIAFIN") val fecVigenciaFin: String? = null,
    @SerialName("PROMEDIO") val promedio: String? = null,
    @SerialName("ESTADO") val estado: String? = null,
    @SerialName("PERSONAID") val personaId: String? = null,
    @SerialName("NOMBRE_COMPLETO") val nombreCompleto: String? = null,
    @SerialName("EMPRESAID") val empresaId: String? = null,
    @SerialName("CODIGO") val codigo: String? = null,
    @SerialName("TIPO") val tipo: String? = null,
    @SerialName("UBICACION") val ubicacion: String? = null,
    @SerialName("COLOR") val color: String? = null,
    @SerialName("SFECDICTADO") val sFecDictado: String? = null,
    @SerialName("SFECVENCIMIENTO") val sFecVencimiento: String? = null,
    @SerialName("FECDICTADOPROGRAMADO") val fecDictadoProgramado: String? = null,
)

@Serializable
data class TalmitaCatalogItem(
    @SerialName("CODI") val codi: String? = null,
    @SerialName("DESCR") val descr: String? = null,
    @SerialName("ST_GRUPO") val stGrupo: String? = null,
    @SerialName("CO_TURN") val coTurn: String? = null,
    @SerialName("DE_TURN") val deTurn: String? = null,
    @SerialName("ID_AREA") val idArea: String? = null,
    @SerialName("DE_AREA") val deArea: String? = null,
    @SerialName("CO_CATE") val coCate: String? = null,
    @SerialName("DE_CATE") val deCate: String? = null,
    @SerialName("DE_CATE_FUNC") val deCateFunc: String? = null,
) {
    val code: String
        get() = (coTurn ?: idArea ?: coCate ?: codi).orEmpty().trim()
    val label: String
        get() = (deTurn ?: deArea ?: deCate ?: descr ?: deCateFunc).orEmpty().trim()
}

// --- UI filter enum used by PersonLookup ---

@Serializable
enum class PersonSearchMode(val label: String) {
    ALL("Todo"),
    DNI("DNI"),
    NAME("Nombre"),
}
