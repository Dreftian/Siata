package com.siata.app.core.data

import com.siata.app.core.datastore.SettingsRepository
import com.siata.app.core.model.AreaAtencionRol
import com.siata.app.core.model.AuthSession
import com.siata.app.core.model.CalendarioDiaBe
import com.siata.app.core.model.ClienteBe
import com.siata.app.core.model.ControlPersonalResult
import com.siata.app.core.model.CursoTalmitaBe
import com.siata.app.core.model.EmpleadoConsulta
import com.siata.app.core.model.EstadoTurnoBe
import com.siata.app.core.model.ItinerarioListadoGenericoBe
import com.siata.app.core.model.ListaBe
import com.siata.app.core.model.MarcacionDiaBe
import com.siata.app.core.model.OperadorCab
import com.siata.app.core.model.PersonalBe
import com.siata.app.core.model.PizarraQueryParams
import com.siata.app.core.model.ServIndiPizarraBe
import com.siata.app.core.model.TalmitaCatalogItem
import com.siata.app.core.model.TicketHeDetalleBe
import com.siata.app.core.model.TicketHeResumenBe
import com.siata.app.core.network.ApiResult
import com.siata.app.core.network.SiataApiClient
import kotlinx.coroutines.flow.first

/**
 * Unified Siata data repository contract.
 * Exposes live ASMX operations (Auth, Pizarra ATA, Remolques, Consulta Personal, Control Personal)
 * plus compatibility methods for existing placeholder ViewModels until dedicated UI workers wire them.
 */
interface SiataRepository {
    val isLiveMode: Boolean
    val endpointSummary: String

    // --- Authentication / Session ---
    suspend fun currentSession(): AuthSession
    suspend fun login(
        userId: String,
        password: String,
        empresaId: String = "02",
        aeroId: Int = 1,
    ): ApiResult<AuthSession>
    suspend fun loginWithDni(
        dni: String,
        empresaId: String = "02",
        aeroId: Int = 1,
    ): ApiResult<AuthSession>
    suspend fun logout()
    suspend fun recoverPassword(userId: String): ApiResult<String>

    // --- Talmita Schedules, Markings, Overtime & Courses (GestionControlHE.asmx) ---
    suspend fun getTalmitaOperador(dni: String): ApiResult<OperadorCab?>
    suspend fun getTalmitaCalendario(
        dni: String,
        dia: Int,
        mes: Int,
        anio: Int,
        contmes: Int = 0,
    ): ApiResult<List<CalendarioDiaBe>>
    suspend fun getTalmitaRolPreliminar(
        dni: String,
        dia: Int,
        mes: Int,
        anio: Int,
        contmes: Int = 0,
    ): ApiResult<List<CalendarioDiaBe>>
    suspend fun getTalmitaMarcaciones(
        dni: String,
        dia: Int,
        mes: Int,
        anio: Int,
    ): ApiResult<List<MarcacionDiaBe>>
    suspend fun getTalmitaTicketHeResumen(
        dni: String,
        dia: Int,
        mes: Int,
        anio: Int,
    ): ApiResult<TicketHeResumenBe?>
    suspend fun getTalmitaTicketHeDetalle(
        idHorExtr: Int,
        dni: String,
        dia: Int,
        mes: Int,
        anio: Int,
    ): ApiResult<List<TicketHeDetalleBe>>
    suspend fun getTalmitaCursosHistorial(dni: String): ApiResult<List<CursoTalmitaBe>>
    suspend fun getTalmitaCursosProgramados(dni: String): ApiResult<List<CursoTalmitaBe>>
    suspend fun getTalmitaTurnosCatalog(empresaId: String = "02"): ApiResult<List<TalmitaCatalogItem>>

    // --- Flights Board (ServicioATAService.asmx) ---
    suspend fun getGrupoClientes(): ApiResult<List<ClienteBe>>
    suspend fun getClientes(grupoId: Int = 0): ApiResult<List<ClienteBe>>
    suspend fun getZonas(): ApiResult<List<ListaBe>>
    suspend fun getPizarraAta(
        params: PizarraQueryParams = PizarraQueryParams(),
    ): ApiResult<List<ItinerarioListadoGenericoBe>>
    suspend fun getServiciosIndividuales(): ApiResult<List<ServIndiPizarraBe>>

    // --- Person Lookup & Roster (ServicioATAService.asmx & ControlPersonalService.asmx) ---
    suspend fun getAreasAta(): ApiResult<List<AreaAtencionRol>>
    suspend fun getPersonalTablet(
        turnoCode: String = "0",
        idRolTurn: Int = 23,
        situacion: Int = 0,
    ): ApiResult<List<EmpleadoConsulta>>
    suspend fun buscarPersonal(query: String): ApiResult<List<PersonalBe>>
    suspend fun getControlAreas(): ApiResult<List<AreaAtencionRol>>
    suspend fun getEstadosTurno(): ApiResult<List<EstadoTurnoBe>>
    suspend fun getControlPersonalV2(
        idEmaeArat: Int,
        estado: Int = 0,
        busqueda: String = "",
    ): ApiResult<ControlPersonalResult>
}

class LiveSiataRepository(
    private val api: SiataApiClient,
    private val settingsRepository: SettingsRepository,
) : SiataRepository {

    override val isLiveMode: Boolean = true
    override val endpointSummary: String = "sistemas.apptalma.com/siatatabletv2"

    override suspend fun currentSession(): AuthSession {
        return settingsRepository.authSessionFlow.first()
    }

    override suspend fun login(
        userId: String,
        password: String,
        empresaId: String,
        aeroId: Int,
    ): ApiResult<AuthSession> {
        if (userId.isBlank() || password.isBlank()) {
            return ApiResult.Error("Ingresá usuario y contraseña")
        }
        return when (val res = api.validarUsuario(userId, password, empresaId, aeroId)) {
            is ApiResult.Error -> res
            is ApiResult.Success -> {
                val entries = res.data
                if (entries.isEmpty()) {
                    return ApiResult.Error("Usuario o contraseña incorrectos, o sin acceso a Siata")
                }
                val first = entries.first()
                val msg = first.msg?.trim().orEmpty()
                val hash = first.idEmplHash?.trim().orEmpty()
                if (hash.isEmpty() && msg.isNotEmpty() && first.idEmpl.isNullOrBlank()) {
                    return ApiResult.Error(msg)
                }
                val computedName = first.cDeNomb?.trim()?.takeIf { it.isNotEmpty() }
                    ?: listOfNotNull(
                        first.deNomb?.trim(),
                        first.deApelPate?.trim(),
                    ).filter { it.isNotEmpty() }.joinToString(" ")
                        .ifBlank { userId.trim() }

                val session = AuthSession(
                    userId = first.idEmpl?.trim().takeUnless { it.isNullOrEmpty() } ?: userId.trim(),
                    fullName = computedName,
                    empresaId = first.cIdEmpr?.trim().takeUnless { it.isNullOrEmpty() } ?: empresaId,
                    aeroId = first.cIdEmprAero ?: aeroId,
                    roleId = first.cIdRol ?: 0,
                    servicio = first.servicio?.trim().orEmpty(),
                    hash = hash.ifEmpty { "authenticated" },
                    menuRoutes = entries.mapNotNull { it.url?.trim()?.takeIf { u -> u.isNotEmpty() } }
                        .distinct(),
                )
                settingsRepository.saveAuthSession(session)
                ApiResult.Success(session)
            }
        }
    }

    override suspend fun loginWithDni(
        dni: String,
        empresaId: String,
        aeroId: Int,
    ): ApiResult<AuthSession> {
        val cleanDni = dni.trim()
        if (cleanDni.isBlank()) {
            return ApiResult.Error("Ingresá tu DNI")
        }
        return when (val res = api.validadni(cleanDni)) {
            is ApiResult.Error -> res
            is ApiResult.Success -> {
                val op = res.data
                val opId = op?.idEmpl?.trim().orEmpty()
                if (op == null || opId.isEmpty() || opId == "-1") {
                    return ApiResult.Error("DNI no autorizado o sin acceso en Talmita")
                }
                val session = AuthSession(
                    userId = opId,
                    fullName = op.nombre?.trim().takeUnless { it.isNullOrEmpty() } ?: cleanDni,
                    empresaId = empresaId.ifBlank { "02" },
                    aeroId = aeroId,
                    roleId = 0,
                    servicio = "TALMITA",
                    hash = "talmita-dni",
                    menuRoutes = emptyList(),
                )
                settingsRepository.saveAuthSession(session)
                ApiResult.Success(session)
            }
        }
    }

    override suspend fun logout() {
        settingsRepository.clearAuthSession()
    }

    override suspend fun getTalmitaOperador(dni: String): ApiResult<OperadorCab?> =
        api.validarDniTalmita(dni)

    override suspend fun getTalmitaCalendario(
        dni: String,
        dia: Int,
        mes: Int,
        anio: Int,
        contmes: Int,
    ): ApiResult<List<CalendarioDiaBe>> =
        api.cargarMesCalendario(dni = dni, dia = dia, mes = mes, anio = anio, contmes = contmes)

    override suspend fun getTalmitaRolPreliminar(
        dni: String,
        dia: Int,
        mes: Int,
        anio: Int,
        contmes: Int,
    ): ApiResult<List<CalendarioDiaBe>> =
        api.opRolPreliminar(dni = dni, dia = dia, mes = mes, anio = anio, contmes = contmes)

    override suspend fun getTalmitaMarcaciones(
        dni: String,
        dia: Int,
        mes: Int,
        anio: Int,
    ): ApiResult<List<MarcacionDiaBe>> =
        api.obtenerMarcacionPersonalxFecha(dni = dni, dia = dia, mes = mes, anio = anio)

    override suspend fun getTalmitaTicketHeResumen(
        dni: String,
        dia: Int,
        mes: Int,
        anio: Int,
    ): ApiResult<TicketHeResumenBe?> =
        api.obtenerTicketPersonalxFecha(dni = dni, dia = dia, mes = mes, anio = anio)

    override suspend fun getTalmitaTicketHeDetalle(
        idHorExtr: Int,
        dni: String,
        dia: Int,
        mes: Int,
        anio: Int,
    ): ApiResult<List<TicketHeDetalleBe>> =
        api.obtenerTicketPersonalHe(
            idHorExtr = idHorExtr,
            dni = dni,
            dia = dia,
            mes = mes,
            anio = anio,
        )

    override suspend fun getTalmitaCursosHistorial(dni: String): ApiResult<List<CursoTalmitaBe>> =
        api.cargaListaHistorialCursos(dni)

    override suspend fun getTalmitaCursosProgramados(dni: String): ApiResult<List<CursoTalmitaBe>> =
        api.cargaListaCursosProgramados(dni)

    override suspend fun getTalmitaTurnosCatalog(empresaId: String): ApiResult<List<TalmitaCatalogItem>> =
        api.iniTurno(empresaId)

    override suspend fun recoverPassword(userId: String): ApiResult<String> {
        if (userId.isBlank()) return ApiResult.Error("Ingresá tu usuario/DNI")
        return when (val res = api.recuperarPass(userId)) {
            is ApiResult.Error -> res
            is ApiResult.Success -> {
                val msg = res.data.firstOrNull()?.msg?.takeIf { it.isNotBlank() }
                    ?: "Solicitud procesada"
                ApiResult.Success(msg)
            }
        }
    }

    override suspend fun getGrupoClientes(): ApiResult<List<ClienteBe>> = api.listarGrupoCliente()

    override suspend fun getClientes(grupoId: Int): ApiResult<List<ClienteBe>> =
        api.listarCliente(grupoId)

    override suspend fun getZonas(): ApiResult<List<ListaBe>> = api.listarZonas()

    override suspend fun getPizarraAta(
        params: PizarraQueryParams,
    ): ApiResult<List<ItinerarioListadoGenericoBe>> {
        val session = currentSession()
        return api.listarPizarraAta(
            params = params,
            aeroId = session.aeroId,
            roleId = session.roleId,
        )
    }

    override suspend fun getServiciosIndividuales(): ApiResult<List<ServIndiPizarraBe>> {
        val session = currentSession()
        return api.listadoPizarraServicioIndivid(
            aeroId = session.aeroId,
            empresaId = session.empresaId,
            roleId = session.roleId,
        )
    }

    override suspend fun getAreasAta(): ApiResult<List<AreaAtencionRol>> {
        val session = currentSession()
        return api.listarArea(
            empresaId = session.empresaId,
            aeroId = session.aeroId,
        )
    }

    override suspend fun getPersonalTablet(
        turnoCode: String,
        idRolTurn: Int,
        situacion: Int,
    ): ApiResult<List<EmpleadoConsulta>> {
        val session = currentSession()
        return api.listarPersonalTablet(
            turnoCode = turnoCode,
            idRolTurn = idRolTurn,
            situacion = situacion,
            aeroId = session.aeroId,
        )
    }

    override suspend fun buscarPersonal(query: String): ApiResult<List<PersonalBe>> {
        val session = currentSession()
        return api.buscarPersonal(search = query, aeroId = session.aeroId)
    }

    override suspend fun getControlAreas(): ApiResult<List<AreaAtencionRol>> {
        val session = currentSession()
        return api.listarAreasControl(
            empresaId = session.empresaId,
            aeroId = session.aeroId,
        )
    }

    override suspend fun getEstadosTurno(): ApiResult<List<EstadoTurnoBe>> =
        api.listarEstadoTurno()

    override suspend fun getControlPersonalV2(
        idEmaeArat: Int,
        estado: Int,
        busqueda: String,
    ): ApiResult<ControlPersonalResult> =
        api.listarPersonalV2(idEmaeArat = idEmaeArat, estado = estado, busqueda = busqueda)
}
