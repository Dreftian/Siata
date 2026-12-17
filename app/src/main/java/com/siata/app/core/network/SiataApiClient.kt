package com.siata.app.core.network

import com.siata.app.BuildConfig
import com.siata.app.core.model.AreaAtencionRol
import com.siata.app.core.model.AsmxEnvelope
import com.siata.app.core.model.AsmxFault
import com.siata.app.core.model.CalendarioDiaBe
import com.siata.app.core.model.ClienteBe
import com.siata.app.core.model.ControlPersonalResult
import com.siata.app.core.model.CursoTalmitaBe
import com.siata.app.core.model.EmpleadoConsulta
import com.siata.app.core.model.EstadoTurnoBe
import com.siata.app.core.model.ItinerarioListadoGenericoBe
import com.siata.app.core.model.ListaBe
import com.siata.app.core.model.LoginBe
import com.siata.app.core.model.MarcacionDiaBe
import com.siata.app.core.model.OperadorCab
import com.siata.app.core.model.PersonalBe
import com.siata.app.core.model.PizarraQueryParams
import com.siata.app.core.model.ServIndiPizarraBe
import com.siata.app.core.model.TalmitaCatalogItem
import com.siata.app.core.model.TicketHeDetalleBe
import com.siata.app.core.model.TicketHeResumenBe
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException

class SiataApiClient(
    private val client: OkHttpClient,
    private val baseUrl: String = DEFAULT_BASE_URL,
    private val talmitaBaseUrl: String = TALMITA_BASE_URL,
) {
    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    // --- LoginService.asmx ---

    suspend fun validarUsuario(
        userId: String,
        password: String,
        empresaId: String = "02",
        aeroId: Int = 1,
    ): ApiResult<List<LoginBe>> = postAsmx(
        service = LOGIN_SERVICE,
        method = "ValidarUsuario",
        payload = ValidarUsuarioReq(
            pidEmpl = userId.trim(),
            ppass = password,
            pIdEmpr = empresaId.ifBlank { "02" },
            pIdEmprAero = aeroId,
        ),
    )

    suspend fun recuperarPass(userId: String): ApiResult<List<LoginBe>> = postAsmx(
        service = LOGIN_SERVICE,
        method = "RecuperarPass",
        payload = RecuperarPassReq(pidEmpl = userId.trim()),
    )

    // --- ServicioATAService.asmx ---

    suspend fun listarGrupoCliente(): ApiResult<List<ClienteBe>> = postEmptyAsmx(
        service = SERVICIO_ATA_SERVICE,
        method = "Listar_Grupo_Cliente",
    )

    suspend fun listarCliente(grupoId: Int): ApiResult<List<ClienteBe>> = postAsmx(
        service = SERVICIO_ATA_SERVICE,
        method = "Listar_Cliente",
        payload = ListarClienteReq(pIdClieGrpo = grupoId),
    )

    suspend fun listarZonas(): ApiResult<List<ListaBe>> = postEmptyAsmx(
        service = SERVICIO_ATA_SERVICE,
        method = "Listar_Zonas",
    )

    suspend fun listarPizarraAta(
        params: PizarraQueryParams,
        aeroId: Int,
        roleId: Int,
    ): ApiResult<List<ItinerarioListadoGenericoBe>> = postAsmx(
        service = SERVICIO_ATA_SERVICE,
        method = "Listar_PizarraATA",
        payload = ListarPizarraAtaReq(
            pID_CLIE_GRPO = params.idClieGrpo,
            pID_CLIE = params.idClie,
            pID_FUSE = params.idFuse.toString(),
            pINTERVALO = params.intervalo,
            pTIPO = params.tipo.toString(),
            pID_ZONA = params.idZona.toString(),
            pID_EMPR_AERO = aeroId,
            pID_ROL = roleId.toString(),
        ),
    )

    suspend fun listadoPizarraServicioIndivid(
        aeroId: Int,
        empresaId: String,
        roleId: Int,
    ): ApiResult<List<ServIndiPizarraBe>> = postAsmx(
        service = SERVICIO_ATA_SERVICE,
        method = "ListadoPizarraServicioIndivid",
        payload = ServicioIndividReq(
            pIdEmprAero = aeroId,
            pIdEmpr = empresaId,
            pIdRol = roleId,
        ),
    )

    suspend fun listarArea(
        empresaId: String,
        aeroId: Int,
    ): ApiResult<List<AreaAtencionRol>> = postAsmx(
        service = SERVICIO_ATA_SERVICE,
        method = "Listar_Area",
        payload = EmpresaAeroReq(pIdEmpr = empresaId, pIdEmprAero = aeroId),
    )

    suspend fun listarPersonalTablet(
        turnoCode: String,
        idRolTurn: Int,
        situacion: Int,
        aeroId: Int,
    ): ApiResult<List<EmpleadoConsulta>> = postAsmx(
        service = SERVICIO_ATA_SERVICE,
        method = "Listar_Personal_Tablet",
        payload = ListarPersonalTabletReq(
            pCoTipoTurn = turnoCode,
            pIdRolTurn = idRolTurn,
            situacion = situacion,
            pIdEmprAero = aeroId,
        ),
    )

    // --- ControlPersonalService.asmx ---

    suspend fun buscarPersonal(
        search: String,
        aeroId: Int,
    ): ApiResult<List<PersonalBe>> = postAsmx(
        service = CONTROL_PERSONAL_SERVICE,
        method = "Buscar_Personal",
        payload = BuscarPersonalReq(
            pSearch = search.trim(),
            pIdEmprAero = aeroId,
        ),
    )

    suspend fun listarAreasControl(
        empresaId: String,
        aeroId: Int,
    ): ApiResult<List<AreaAtencionRol>> = postAsmx(
        service = CONTROL_PERSONAL_SERVICE,
        method = "Listar_Areas",
        payload = EmpresaAeroReq(pIdEmpr = empresaId, pIdEmprAero = aeroId),
    )

    suspend fun listarEstadoTurno(): ApiResult<List<EstadoTurnoBe>> = postEmptyAsmx(
        service = CONTROL_PERSONAL_SERVICE,
        method = "Listar_Estado_Turno",
    )

    suspend fun listarPersonalV2(
        idEmaeArat: Int,
        estado: Int,
        busqueda: String,
    ): ApiResult<ControlPersonalResult> = postAsmx(
        service = CONTROL_PERSONAL_SERVICE,
        method = "Listar_Personal_v2",
        payload = ListarPersonalV2Req(
            pIdEmaeArat = idEmaeArat,
            pEstado = estado,
            pBusqueda = busqueda.trim(),
        ),
    )

    // --- Talmita: /SIATA/Services/GestionControlHE.asmx ---

    suspend fun validadni(dni: String): ApiResult<OperadorCab?> = postTalmitaAsmx(
        method = "validadni",
        payload = TalmitaDniReq(dni = dni.trim()),
    )

    suspend fun validarDniTalmita(dni: String): ApiResult<OperadorCab?> = postTalmitaAsmx(
        method = "ValidarDNI",
        payload = TalmitaDniReq(dni = dni.trim()),
    )

    suspend fun cargarMesCalendario(
        dni: String,
        dia: Int,
        mes: Int,
        anio: Int,
        contmes: Int = 0,
    ): ApiResult<List<CalendarioDiaBe>> = postTalmitaAsmx(
        method = "cargar_mes_calendario",
        payload = TalmitaCalendarioReq(
            dni = dni.trim(),
            dia = dia,
            mes = mes,
            anio = anio,
            contmes = contmes,
        ),
    )

    suspend fun opRolPreliminar(
        dni: String,
        dia: Int,
        mes: Int,
        anio: Int,
        contmes: Int = 0,
    ): ApiResult<List<CalendarioDiaBe>> = postTalmitaAsmx(
        method = "Op_rol_preliminar",
        payload = TalmitaCalendarioReq(
            dni = dni.trim(),
            dia = dia,
            mes = mes,
            anio = anio,
            contmes = contmes,
        ),
    )

    suspend fun obtenerMarcacionPersonalxFecha(
        dni: String,
        dia: Int,
        mes: Int,
        anio: Int,
    ): ApiResult<List<MarcacionDiaBe>> = postTalmitaAsmx(
        method = "ObtenerMarcacionPersonalxFecha",
        payload = TalmitaFechaReq(dni = dni.trim(), dia = dia, mes = mes, anio = anio),
    )

    suspend fun obtenerTicketPersonalxFecha(
        dni: String,
        dia: Int,
        mes: Int,
        anio: Int,
    ): ApiResult<TicketHeResumenBe?> = postTalmitaAsmx(
        method = "ObtenerTicketPersonalxFecha",
        payload = TalmitaFechaReq(dni = dni.trim(), dia = dia, mes = mes, anio = anio),
    )

    suspend fun obtenerTicketPersonalHe(
        idHorExtr: Int,
        dni: String,
        dia: Int,
        mes: Int,
        anio: Int,
    ): ApiResult<List<TicketHeDetalleBe>> = postTalmitaAsmx(
        method = "ObtenerTicketPersonal_HE",
        payload = TalmitaTicketHeReq(
            pIdHorExtr = idHorExtr,
            dni = dni.trim(),
            dia = dia,
            mes = mes,
            anio = anio,
        ),
    )

    suspend fun cargaListaHistorialCursos(dni: String): ApiResult<List<CursoTalmitaBe>> =
        postTalmitaAsmx(
            method = "Carga_ListaHistorialCursos",
            payload = TalmitaDniReq(dni = dni.trim()),
        )

    suspend fun cargaListaCursosProgramados(dni: String): ApiResult<List<CursoTalmitaBe>> =
        postTalmitaAsmx(
            method = "Carga_ListaCursosProgramados",
            payload = TalmitaDniReq(dni = dni.trim()),
        )

    suspend fun iniTurno(empresaId: String = "02"): ApiResult<List<TalmitaCatalogItem>> =
        postTalmitaAsmx(
            method = "IniTurno",
            payload = TalmitaEmpresaReq(vIdEmpresa = empresaId),
        )

    private suspend inline fun <reified TRes> postEmptyAsmx(
        service: String,
        method: String,
    ): ApiResult<TRes> = executePostJson("${baseUrl.trimEnd('/')}/Services/$service/$method", "{}")

    private suspend inline fun <reified TReq, reified TRes> postAsmx(
        service: String,
        method: String,
        payload: TReq,
    ): ApiResult<TRes> {
        val bodyJson = SiataNetwork.json.encodeToString(payload)
        return executePostJson("${baseUrl.trimEnd('/')}/Services/$service/$method", bodyJson)
    }

    private suspend inline fun <reified TReq, reified TRes> postTalmitaAsmx(
        method: String,
        payload: TReq,
    ): ApiResult<TRes> {
        val bodyJson = SiataNetwork.json.encodeToString(payload)
        return executePostJson(
            "${talmitaBaseUrl.trimEnd('/')}/Services/$GESTION_CONTROL_HE_SERVICE/$method",
            bodyJson,
        )
    }

    private suspend inline fun <reified TRes> executePostJson(
        url: String,
        bodyJson: String,
    ): ApiResult<TRes> = withContext(Dispatchers.IO) {
        val request = Request.Builder()
            .url(url)
            .header("Accept", "application/json")
            .header("Content-Type", "application/json; charset=utf-8")
            .post(bodyJson.toRequestBody(jsonMediaType))
            .build()

        try {
            client.newCall(request).execute().use { response ->
                val rawBody = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    val faultMsg = runCatching {
                        SiataNetwork.json.decodeFromString<AsmxFault>(rawBody).Message
                    }.getOrNull()
                    return@withContext ApiResult.Error(
                        message = faultMsg?.takeIf { it.isNotBlank() }
                            ?: "Error HTTP ${response.code}: ${response.message}",
                        code = response.code,
                    )
                }
                if (rawBody.isBlank()) {
                    return@withContext ApiResult.Error("Respuesta vacía del servidor")
                }
                val envelope = SiataNetwork.json.decodeFromString<AsmxEnvelope<TRes>>(rawBody)
                ApiResult.Success(envelope.d)
            }
        } catch (e: IOException) {
            ApiResult.Error(message = e.message ?: "Sin conexión con el servidor Siata")
        } catch (e: Exception) {
            val detail = if (BuildConfig.DEBUG) " (${e.javaClass.simpleName}: ${e.message})" else ""
            ApiResult.Error(message = "Error al interpretar respuesta Siata$detail")
        }
    }

    @Serializable
    private data class ValidarUsuarioReq(
        @SerialName("PID_EMPL") val pidEmpl: String,
        @SerialName("PPASS") val ppass: String,
        @SerialName("pID_EMPR") val pIdEmpr: String,
        @SerialName("pID_EMPR_AERO") val pIdEmprAero: Int,
    )

    @Serializable
    private data class RecuperarPassReq(
        @SerialName("PID_EMPL") val pidEmpl: String,
    )

    @Serializable
    private data class ListarClienteReq(
        @SerialName("pID_CLIE_GRPO") val pIdClieGrpo: Int,
    )

    @Serializable
    private data class ListarPizarraAtaReq(
        @SerialName("pID_CLIE_GRPO") val pID_CLIE_GRPO: Int,
        @SerialName("pID_CLIE") val pID_CLIE: Int,
        @SerialName("pID_FUSE") val pID_FUSE: String,
        @SerialName("pINTERVALO") val pINTERVALO: String,
        @SerialName("pTIPO") val pTIPO: String,
        @SerialName("pID_ZONA") val pID_ZONA: String,
        @SerialName("pID_EMPR_AERO") val pID_EMPR_AERO: Int,
        @SerialName("pID_ROL") val pID_ROL: String,
    )

    @Serializable
    private data class ServicioIndividReq(
        @SerialName("pID_EMPR_AERO") val pIdEmprAero: Int,
        @SerialName("pID_EMPR") val pIdEmpr: String,
        @SerialName("pID_ROL") val pIdRol: Int,
    )

    @Serializable
    private data class EmpresaAeroReq(
        @SerialName("pID_EMPR") val pIdEmpr: String,
        @SerialName("pID_EMPR_AERO") val pIdEmprAero: Int,
    )

    @Serializable
    private data class ListarPersonalTabletReq(
        @SerialName("pCO_TIPO_TURN") val pCoTipoTurn: String,
        @SerialName("pID_ROL_TURN") val pIdRolTurn: Int,
        @SerialName("SITUACION") val situacion: Int,
        @SerialName("pID_EMPR_AERO") val pIdEmprAero: Int,
    )

    @Serializable
    private data class BuscarPersonalReq(
        @SerialName("pSearch") val pSearch: String,
        @SerialName("pID_EMPR_AERO") val pIdEmprAero: Int,
    )

    @Serializable
    private data class ListarPersonalV2Req(
        @SerialName("pID_EMAE_ARAT") val pIdEmaeArat: Int,
        @SerialName("pESTADO") val pEstado: Int,
        @SerialName("pBUSQUEDA") val pBusqueda: String,
    )

    @Serializable
    private data class TalmitaDniReq(
        @SerialName("dni") val dni: String,
    )

    @Serializable
    private data class TalmitaFechaReq(
        @SerialName("dni") val dni: String,
        @SerialName("dia") val dia: Int,
        @SerialName("mes") val mes: Int,
        @SerialName("anio") val anio: Int,
    )

    @Serializable
    private data class TalmitaCalendarioReq(
        @SerialName("dni") val dni: String,
        @SerialName("dia") val dia: Int,
        @SerialName("mes") val mes: Int,
        @SerialName("anio") val anio: Int,
        @SerialName("contmes") val contmes: Int,
    )

    @Serializable
    private data class TalmitaTicketHeReq(
        @SerialName("PID_HOR_EXTR") val pIdHorExtr: Int,
        @SerialName("dni") val dni: String,
        @SerialName("dia") val dia: Int,
        @SerialName("mes") val mes: Int,
        @SerialName("anio") val anio: Int,
    )

    @Serializable
    private data class TalmitaEmpresaReq(
        @SerialName("vIdEmpresa") val vIdEmpresa: String,
    )

    companion object {
        const val DEFAULT_BASE_URL = "https://sistemas.apptalma.com/siatatabletv2/"
        const val TALMITA_BASE_URL = "https://sistemas.apptalma.com/SIATA/"
        private const val LOGIN_SERVICE = "LoginService.asmx"
        private const val SERVICIO_ATA_SERVICE = "ServicioATAService.asmx"
        private const val CONTROL_PERSONAL_SERVICE = "ControlPersonalService.asmx"
        private const val GESTION_CONTROL_HE_SERVICE = "GestionControlHE.asmx"
    }
}
