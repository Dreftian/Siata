package com.siata.app.feature.schedules

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.siata.app.core.data.SiataRepository
import com.siata.app.core.model.AreaAtencionRol
import com.siata.app.core.model.CalendarioDiaBe
import com.siata.app.core.model.CursoTalmitaBe
import com.siata.app.core.model.EmpleadoConsulta
import com.siata.app.core.model.MarcacionDiaBe
import com.siata.app.core.model.OperadorCab
import com.siata.app.core.model.PersonalBe
import com.siata.app.core.model.TicketHeDetalleBe
import com.siata.app.core.model.TicketHeResumenBe
import com.siata.app.core.model.stripSiataHtml
import com.siata.app.core.network.ApiResult
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

enum class ScheduleMode(val label: String) {
    ACTUAL("Horario Actual"),
    PRELIMINAR("Rol Preliminar"),
}

enum class ScheduleViewMode(val label: String) {
    CALENDARIO("Calendario"),
    LISTA("Lista Detallada"),
}

enum class CoursesTab(val label: String) {
    HISTORIAL("Historial"),
    PROGRAMADOS("Programados"),
}

enum class ShiftVisualKind {
    DIA,
    TARDE,
    NOCHE,
    DESCANSO,
    VOLANTE,
    CAPACITACION,
    SIN_TURNO,
}

@Immutable
data class AreaPickerTurnoOption(
    val code: String,
    val label: String,
)

@Immutable
data class DaySummaryState(
    val cell: CalendarioDiaBe,
    val date: LocalDate?,
    val dia: Int,
    val mes: Int,
    val anio: Int,
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val marcaciones: List<MarcacionDiaBe> = emptyList(),
    val heResumen: TicketHeResumenBe? = null,
    val heDetalle: List<TicketHeDetalleBe> = emptyList(),
)

@Immutable
data class AreaPickerState(
    val isOpen: Boolean = false,
    val isLoadingAreas: Boolean = false,
    val isLoadingRoster: Boolean = false,
    val errorMessage: String? = null,
    val areas: List<AreaAtencionRol> = emptyList(),
    val selectedArea: AreaAtencionRol? = null,
    val selectedTurnoCode: String = "0",
    val filterQuery: String = "",
    val members: List<EmpleadoConsulta> = emptyList(),
) {
    val filteredMembers: List<EmpleadoConsulta>
        get() {
            val q = filterQuery.trim()
            if (q.isEmpty()) return members
            return members.filter { emp ->
                emp.nombre.orEmpty().contains(q, ignoreCase = true) ||
                    emp.idEmpl.orEmpty().contains(q, ignoreCase = true) ||
                    emp.deCate.orEmpty().contains(q, ignoreCase = true) ||
                    emp.turno.orEmpty().contains(q, ignoreCase = true)
            }
        }
}

@Immutable
data class SchedulesUiState(
    val query: String = "",
    val sessionDni: String? = null,
    val sessionName: String = "",
    val activeDni: String = "",

    // Name search candidates (Buscar_Personal)
    val isSearchingPersonal: Boolean = false,
    val searchErrorMessage: String? = null,
    val searchCandidates: List<PersonalBe> = emptyList(),
    val showCandidates: Boolean = false,

    // Operator & Schedule
    val isLoadingSchedule: Boolean = false,
    val isLoadingCalendarOnly: Boolean = false,
    val operatorErrorMessage: String? = null,
    val calendarErrorMessage: String? = null,
    val operator: OperadorCab? = null,
    val operatorGrupo: String = "",
    val operatorCategoria: String = "",
    val scheduleMode: ScheduleMode = ScheduleMode.ACTUAL,
    val scheduleViewMode: ScheduleViewMode = ScheduleViewMode.CALENDARIO,
    val contmes: Int = 0,
    val calendarDays: List<CalendarioDiaBe> = emptyList(),

    // Courses
    val isCoursesExpanded: Boolean = true,
    val coursesTab: CoursesTab = CoursesTab.HISTORIAL,
    val isLoadingCourses: Boolean = false,
    val coursesErrorMessage: String? = null,
    val cursosHistorial: List<CursoTalmitaBe> = emptyList(),
    val cursosProgramados: List<CursoTalmitaBe> = emptyList(),

    // Day summary bottom sheet
    val daySummary: DaySummaryState? = null,

    // Area roster picker bottom sheet
    val areaPicker: AreaPickerState = AreaPickerState(),
) {
    val isActiveDniSessionOwner: Boolean
        get() = !sessionDni.isNullOrBlank() && activeDni == sessionDni

    val todayCell: CalendarioDiaBe?
        get() = findTodayCell(calendarDays)

    val weekdayHeaders: List<String>
        get() = deriveWeekdayHeaders(calendarDays)

    val monthHeaderTitle: String
        get() = resolveMonthHeaderTitle(calendarDays, scheduleMode, contmes)
}

class SchedulesViewModel(
    private val repository: SiataRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(SchedulesUiState())
    val uiState: StateFlow<SchedulesUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null
    private var loadPersonJob: Job? = null
    private var calendarJob: Job? = null
    private var daySummaryJob: Job? = null
    private var areaRosterJob: Job? = null
    private var initializedSession = false

    init {
        initializeSession()
    }

    private fun initializeSession() {
        viewModelScope.launch {
            val session = repository.currentSession()
            val validDni = session.userId.trim().takeIf { isValidDni(it) }
            _uiState.update {
                it.copy(
                    sessionDni = validDni,
                    sessionName = session.fullName.trim(),
                )
            }
            initializedSession = true
            if (validDni != null && _uiState.value.activeDni.isBlank()) {
                loadOperadorSchedule(dni = validDni, updateQueryField = true)
            }
        }
    }

    fun consumeInitialDni(dni: String) {
        val clean = dni.trim()
        if (clean.isEmpty()) return
        loadOperadorSchedule(dni = clean, updateQueryField = true)
    }

    fun onQueryChange(newQuery: String) {
        _uiState.update { it.copy(query = newQuery) }
        val trimmed = newQuery.trim()
        if (trimmed.isEmpty()) {
            searchJob?.cancel()
            _uiState.update {
                it.copy(
                    isSearchingPersonal = false,
                    searchErrorMessage = null,
                    searchCandidates = emptyList(),
                    showCandidates = false,
                )
            }
            return
        }

        if (trimmed.all(Char::isDigit)) {
            searchJob?.cancel()
            _uiState.update {
                it.copy(
                    isSearchingPersonal = false,
                    searchErrorMessage = null,
                    searchCandidates = emptyList(),
                    showCandidates = false,
                )
            }
            if (trimmed.length == 8 && trimmed != _uiState.value.activeDni) {
                loadOperadorSchedule(dni = trimmed, updateQueryField = false)
            }
        } else if (trimmed.length >= 2) {
            executeNameSearch(trimmed, immediate = false)
        } else {
            searchJob?.cancel()
            _uiState.update {
                it.copy(
                    isSearchingPersonal = false,
                    searchErrorMessage = null,
                    searchCandidates = emptyList(),
                    showCandidates = false,
                )
            }
        }
    }

    fun onSubmitQuery() {
        val trimmed = _uiState.value.query.trim()
        if (trimmed.isEmpty()) return
        if (trimmed.all(Char::isDigit)) {
            loadOperadorSchedule(dni = trimmed, updateQueryField = false)
        } else {
            executeNameSearch(trimmed, immediate = true)
        }
    }

    fun onSelectCandidate(person: PersonalBe) {
        val dni = person.idEmpl?.trim().orEmpty()
        if (dni.isBlank()) return
        _uiState.update { it.copy(showCandidates = false) }
        loadOperadorSchedule(
            dni = dni,
            updateQueryField = true,
            initialGrupo = person.deGrpo?.trim().orEmpty(),
            initialCategoria = person.deCate?.trim().orEmpty(),
        )
    }

    fun onDismissCandidates() {
        _uiState.update { it.copy(showCandidates = false) }
    }

    fun onLoadMySchedule() {
        val myDni = _uiState.value.sessionDni
        if (myDni.isNullOrBlank()) {
            _uiState.update {
                it.copy(
                    operatorErrorMessage = "Tu sesión actual (${if (it.sessionName.isNotBlank()) it.sessionName else "usuario"}) no tiene un DNI numérico asociado.",
                )
            }
            return
        }
        loadOperadorSchedule(dni = myDni, updateQueryField = true)
    }

    fun onRefreshCurrent() {
        val dni = _uiState.value.activeDni.trim()
        if (dni.isNotEmpty()) {
            loadOperadorSchedule(
                dni = dni,
                updateQueryField = false,
                keepModeAndOffset = true,
            )
        } else if (initializedSession) {
            onLoadMySchedule()
        }
    }

    fun onScheduleViewModeSelected(viewMode: ScheduleViewMode) {
        if (_uiState.value.scheduleViewMode == viewMode) return
        _uiState.update { it.copy(scheduleViewMode = viewMode) }
    }

    fun onScheduleModeSelected(mode: ScheduleMode) {
        val current = _uiState.value
        if (current.scheduleMode == mode) return
        _uiState.update {
            it.copy(
                scheduleMode = mode,
                contmes = 0,
                calendarErrorMessage = null,
            )
        }
        if (current.activeDni.isNotBlank()) {
            fetchCalendarOnly(
                dni = current.activeDni,
                mode = mode,
                contmes = 0,
            )
        }
    }

    fun onStepMonth(delta: Int) {
        val current = _uiState.value
        if (current.activeDni.isBlank()) return
        val nextOffset = current.contmes + delta
        _uiState.update { it.copy(contmes = nextOffset, calendarErrorMessage = null) }
        fetchCalendarOnly(
            dni = current.activeDni,
            mode = current.scheduleMode,
            contmes = nextOffset,
        )
    }

    fun onResetMonthOffset() {
        val current = _uiState.value
        if (current.activeDni.isBlank() || current.contmes == 0) return
        _uiState.update { it.copy(contmes = 0, calendarErrorMessage = null) }
        fetchCalendarOnly(
            dni = current.activeDni,
            mode = current.scheduleMode,
            contmes = 0,
        )
    }

    fun onToggleCoursesExpanded() {
        _uiState.update { it.copy(isCoursesExpanded = !it.isCoursesExpanded) }
    }

    fun onSelectCoursesTab(tab: CoursesTab) {
        _uiState.update { it.copy(coursesTab = tab) }
    }

    fun onOpenDaySummary(cell: CalendarioDiaBe) {
        val dni = _uiState.value.activeDni.trim()
        if (dni.isEmpty()) return
        val parsedDate = parseTalmitaDate(cell.feCale)
        val dia = parsedDate?.dayOfMonth ?: cell.dia?.trim()?.toIntOrNull() ?: return
        val mes = parsedDate?.monthValue ?: cell.mes?.trim()?.toIntOrNull() ?: return
        val anio = parsedDate?.year ?: cell.anio?.trim()?.toIntOrNull() ?: return

        daySummaryJob?.cancel()
        _uiState.update {
            it.copy(
                daySummary = DaySummaryState(
                    cell = cell,
                    date = parsedDate,
                    dia = dia,
                    mes = mes,
                    anio = anio,
                    isLoading = true,
                ),
            )
        }

        daySummaryJob = viewModelScope.launch {
            coroutineScope {
                val marcasDeferred = async {
                    repository.getTalmitaMarcaciones(dni = dni, dia = dia, mes = mes, anio = anio)
                }
                val ticketResumenDeferred = async {
                    repository.getTalmitaTicketHeResumen(dni = dni, dia = dia, mes = mes, anio = anio)
                }

                val marcasRes = marcasDeferred.await()
                val ticketRes = ticketResumenDeferred.await()

                val marcaciones = (marcasRes as? ApiResult.Success)?.data.orEmpty()
                val resumen = (ticketRes as? ApiResult.Success)?.data
                val heId = (resumen?.idHorExtr ?: cell.idHorExtr ?: 0)

                var heDetalle: List<TicketHeDetalleBe> = emptyList()
                var detalleError: String? = null
                if (heId > 0) {
                    when (val detRes = repository.getTalmitaTicketHeDetalle(
                        idHorExtr = heId,
                        dni = dni,
                        dia = dia,
                        mes = mes,
                        anio = anio,
                    )) {
                        is ApiResult.Success -> {
                            heDetalle = detRes.data.filter { it.idEmpl?.trim() != "-1" }
                        }
                        is ApiResult.Error -> {
                            detalleError = detRes.message
                        }
                    }
                }

                val errorMsg = listOfNotNull(
                    (marcasRes as? ApiResult.Error)?.message,
                    (ticketRes as? ApiResult.Error)?.message,
                    detalleError,
                ).firstOrNull()?.takeIf { marcaciones.isEmpty() && heDetalle.isEmpty() }

                _uiState.update { state ->
                    val currentSummary = state.daySummary ?: return@update state
                    if (currentSummary.dia != dia || currentSummary.mes != mes || currentSummary.anio != anio) {
                        return@update state
                    }
                    state.copy(
                        daySummary = currentSummary.copy(
                            isLoading = false,
                            errorMessage = errorMsg,
                            marcaciones = marcaciones,
                            heResumen = resumen,
                            heDetalle = heDetalle,
                        ),
                    )
                }
            }
        }
    }

    fun onDismissDaySummary() {
        daySummaryJob?.cancel()
        _uiState.update { it.copy(daySummary = null) }
    }

    fun onOpenAreaPicker() {
        val currentPicker = _uiState.value.areaPicker
        _uiState.update {
            it.copy(
                areaPicker = currentPicker.copy(
                    isOpen = true,
                    errorMessage = null,
                ),
            )
        }
        if (currentPicker.areas.isEmpty()) {
            loadAreasAndRoster()
        } else if (currentPicker.members.isEmpty() && currentPicker.selectedArea != null) {
            loadAreaMembers(currentPicker.selectedArea, currentPicker.selectedTurnoCode)
        }
    }

    fun onDismissAreaPicker() {
        _uiState.update {
            it.copy(areaPicker = it.areaPicker.copy(isOpen = false))
        }
    }

    fun onAreaSelected(area: AreaAtencionRol) {
        val turno = _uiState.value.areaPicker.selectedTurnoCode
        _uiState.update {
            it.copy(
                areaPicker = it.areaPicker.copy(
                    selectedArea = area,
                    errorMessage = null,
                ),
            )
        }
        loadAreaMembers(area, turno)
    }

    fun onAreaTurnoSelected(turnoCode: String) {
        val area = _uiState.value.areaPicker.selectedArea
        _uiState.update {
            it.copy(
                areaPicker = it.areaPicker.copy(
                    selectedTurnoCode = turnoCode,
                    errorMessage = null,
                ),
            )
        }
        if (area != null) {
            loadAreaMembers(area, turnoCode)
        }
    }

    fun onAreaFilterQueryChange(query: String) {
        _uiState.update {
            it.copy(areaPicker = it.areaPicker.copy(filterQuery = query))
        }
    }

    fun onRetryAreaPicker() {
        val picker = _uiState.value.areaPicker
        if (picker.areas.isEmpty()) {
            loadAreasAndRoster()
        } else if (picker.selectedArea != null) {
            loadAreaMembers(picker.selectedArea, picker.selectedTurnoCode)
        }
    }

    fun onSelectAreaMember(member: EmpleadoConsulta) {
        val dni = member.idEmpl?.trim().orEmpty()
        if (dni.isBlank()) return
        _uiState.update {
            it.copy(areaPicker = it.areaPicker.copy(isOpen = false))
        }
        loadOperadorSchedule(
            dni = dni,
            updateQueryField = true,
            initialCategoria = member.deCate?.trim().orEmpty(),
        )
    }

    private fun executeNameSearch(query: String, immediate: Boolean) {
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            if (!immediate) delay(280L)
            _uiState.update {
                it.copy(
                    isSearchingPersonal = true,
                    searchErrorMessage = null,
                    showCandidates = true,
                )
            }
            when (val res = repository.buscarPersonal(query)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isSearchingPersonal = false,
                            searchErrorMessage = null,
                            searchCandidates = res.data,
                            showCandidates = true,
                        )
                    }
                }
                is ApiResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isSearchingPersonal = false,
                            searchErrorMessage = res.message,
                            showCandidates = true,
                        )
                    }
                }
            }
        }
    }

    private fun loadOperadorSchedule(
        dni: String,
        updateQueryField: Boolean,
        keepModeAndOffset: Boolean = false,
        initialGrupo: String = "",
        initialCategoria: String = "",
    ) {
        val cleanDni = dni.trim()
        if (cleanDni.isEmpty()) return

        loadPersonJob?.cancel()
        calendarJob?.cancel()

        val targetMode = if (keepModeAndOffset) _uiState.value.scheduleMode else ScheduleMode.ACTUAL
        val targetContmes = if (keepModeAndOffset) _uiState.value.contmes else 0
        val preservedGrupo = if (keepModeAndOffset) _uiState.value.operatorGrupo else initialGrupo
        val preservedCat = if (keepModeAndOffset) _uiState.value.operatorCategoria else initialCategoria

        _uiState.update { state ->
            state.copy(
                query = if (updateQueryField) cleanDni else state.query,
                activeDni = cleanDni,
                showCandidates = false,
                operatorGrupo = preservedGrupo,
                operatorCategoria = preservedCat,
                scheduleMode = targetMode,
                contmes = targetContmes,
                isLoadingSchedule = true,
                isLoadingCalendarOnly = false,
                isLoadingCourses = true,
                operatorErrorMessage = null,
                calendarErrorMessage = null,
                coursesErrorMessage = null,
            )
        }

        val today = LocalDate.now()

        loadPersonJob = viewModelScope.launch {
            coroutineScope {
                val opDeferred = async { repository.getTalmitaOperador(cleanDni) }
                val calDeferred = async {
                    fetchCalendarSuspend(
                        dni = cleanDni,
                        today = today,
                        mode = targetMode,
                        contmes = targetContmes,
                    )
                }
                val personalDeferred = if (preservedGrupo.isBlank()) {
                    async { repository.buscarPersonal(cleanDni) }
                } else {
                    null
                }
                val histDeferred = async { repository.getTalmitaCursosHistorial(cleanDni) }
                val progDeferred = async { repository.getTalmitaCursosProgramados(cleanDni) }

                val opRes = opDeferred.await()
                val calRes = calDeferred.await()
                val personalRes = personalDeferred?.await()
                val matchedPersonal = (personalRes as? ApiResult.Success)?.data
                    ?.firstOrNull { it.idEmpl?.trim() == cleanDni }
                    ?: (personalRes as? ApiResult.Success)?.data?.firstOrNull()

                val resolvedGrupo = preservedGrupo.ifBlank {
                    matchedPersonal?.deGrpo?.trim().orEmpty()
                }
                val resolvedCategoria = preservedCat.ifBlank {
                    matchedPersonal?.deCate?.trim().orEmpty()
                }

                val parsedOperator = when (opRes) {
                    is ApiResult.Success -> {
                        val op = opRes.data
                        val id = op?.idEmpl?.trim().orEmpty()
                        if (op == null || id.isEmpty() || id == "-1") null else op
                    }
                    is ApiResult.Error -> null
                }

                val opError = when (opRes) {
                    is ApiResult.Error -> opRes.message
                    is ApiResult.Success -> if (parsedOperator == null) {
                        "No se encontró información en Talmita para el DNI $cleanDni"
                    } else {
                        null
                    }
                }

                val calDays = when (calRes) {
                    is ApiResult.Success -> {
                        val list = calRes.data
                        if (list.isNotEmpty() && list.first().feCale?.trim() == "-1") {
                            emptyList()
                        } else {
                            list
                        }
                    }
                    is ApiResult.Error -> emptyList()
                }

                val calError = when (calRes) {
                    is ApiResult.Error -> calRes.message
                    is ApiResult.Success -> {
                        val list = calRes.data
                        when {
                            list.isNotEmpty() && list.first().feCale?.trim() == "-1" ->
                                "No hay rol disponible para este período"
                            list.isEmpty() -> "Sin datos de calendario para el DNI $cleanDni"
                            else -> null
                        }
                    }
                }

                _uiState.update { state ->
                    state.copy(
                        isLoadingSchedule = false,
                        operator = parsedOperator,
                        operatorGrupo = resolvedGrupo,
                        operatorCategoria = resolvedCategoria,
                        operatorErrorMessage = opError,
                        calendarDays = calDays,
                        calendarErrorMessage = calError,
                    )
                }

                val histRes = histDeferred.await()
                val progRes = progDeferred.await()

                val histList = (histRes as? ApiResult.Success)?.data.orEmpty()
                val progList = (progRes as? ApiResult.Success)?.data.orEmpty()
                val courseErr = listOfNotNull(
                    (histRes as? ApiResult.Error)?.message,
                    (progRes as? ApiResult.Error)?.message,
                ).firstOrNull()?.takeIf { histList.isEmpty() && progList.isEmpty() }

                _uiState.update { state ->
                    state.copy(
                        isLoadingCourses = false,
                        cursosHistorial = histList,
                        cursosProgramados = progList,
                        coursesErrorMessage = courseErr,
                    )
                }
            }
        }
    }

    private fun fetchCalendarOnly(
        dni: String,
        mode: ScheduleMode,
        contmes: Int,
    ) {
        calendarJob?.cancel()
        val today = LocalDate.now()
        _uiState.update {
            it.copy(
                isLoadingCalendarOnly = true,
                calendarErrorMessage = null,
            )
        }
        calendarJob = viewModelScope.launch {
            when (val res = fetchCalendarSuspend(dni, today, mode, contmes)) {
                is ApiResult.Success -> {
                    val list = res.data
                    val invalidSentinel = list.isNotEmpty() && list.first().feCale?.trim() == "-1"
                    _uiState.update { state ->
                        state.copy(
                            isLoadingCalendarOnly = false,
                            calendarDays = if (invalidSentinel) emptyList() else list,
                            calendarErrorMessage = when {
                                invalidSentinel -> "No hay rol disponible para este período"
                                list.isEmpty() -> "Sin calendario para este mes"
                                else -> null
                            },
                        )
                    }
                }
                is ApiResult.Error -> {
                    _uiState.update { state ->
                        state.copy(
                            isLoadingCalendarOnly = false,
                            calendarErrorMessage = res.message,
                        )
                    }
                }
            }
        }
    }

    private suspend fun fetchCalendarSuspend(
        dni: String,
        today: LocalDate,
        mode: ScheduleMode,
        contmes: Int,
    ): ApiResult<List<CalendarioDiaBe>> {
        return when (mode) {
            ScheduleMode.ACTUAL -> repository.getTalmitaCalendario(
                dni = dni,
                dia = today.dayOfMonth,
                mes = today.monthValue,
                anio = today.year,
                contmes = contmes,
            )
            ScheduleMode.PRELIMINAR -> repository.getTalmitaRolPreliminar(
                dni = dni,
                dia = today.dayOfMonth,
                mes = today.monthValue,
                anio = today.year,
                contmes = contmes,
            )
        }
    }

    private fun loadAreasAndRoster() {
        areaRosterJob?.cancel()
        _uiState.update {
            it.copy(
                areaPicker = it.areaPicker.copy(
                    isLoadingAreas = true,
                    isLoadingRoster = true,
                    errorMessage = null,
                ),
            )
        }
        areaRosterJob = viewModelScope.launch {
            when (val areasRes = repository.getAreasAta()) {
                is ApiResult.Error -> {
                    _uiState.update {
                        it.copy(
                            areaPicker = it.areaPicker.copy(
                                isLoadingAreas = false,
                                isLoadingRoster = false,
                                errorMessage = areasRes.message,
                            ),
                        )
                    }
                }
                is ApiResult.Success -> {
                    val areas = areasRes.data
                    val defaultArea = pickDefaultAtaArea(areas)
                    _uiState.update {
                        it.copy(
                            areaPicker = it.areaPicker.copy(
                                isLoadingAreas = false,
                                areas = areas,
                                selectedArea = defaultArea,
                            ),
                        )
                    }
                    if (defaultArea != null) {
                        loadAreaMembersSuspend(defaultArea, _uiState.value.areaPicker.selectedTurnoCode)
                    } else {
                        _uiState.update {
                            it.copy(
                                areaPicker = it.areaPicker.copy(
                                    isLoadingRoster = false,
                                    errorMessage = "No se encontraron áreas ATA",
                                ),
                            )
                        }
                    }
                }
            }
        }
    }

    private fun loadAreaMembers(area: AreaAtencionRol, turnoCode: String) {
        areaRosterJob?.cancel()
        areaRosterJob = viewModelScope.launch {
            loadAreaMembersSuspend(area, turnoCode)
        }
    }

    private suspend fun loadAreaMembersSuspend(area: AreaAtencionRol, turnoCode: String) {
        _uiState.update {
            it.copy(
                areaPicker = it.areaPicker.copy(
                    isLoadingRoster = true,
                    errorMessage = null,
                ),
            )
        }
        when (
            val res = repository.getPersonalTablet(
                turnoCode = turnoCode,
                idRolTurn = area.idRolTurn,
                situacion = 0,
            )
        ) {
            is ApiResult.Success -> {
                _uiState.update {
                    it.copy(
                        areaPicker = it.areaPicker.copy(
                            isLoadingRoster = false,
                            errorMessage = null,
                            members = res.data,
                        ),
                    )
                }
            }
            is ApiResult.Error -> {
                _uiState.update {
                    it.copy(
                        areaPicker = it.areaPicker.copy(
                            isLoadingRoster = false,
                            errorMessage = res.message,
                        ),
                    )
                }
            }
        }
    }

    companion object {
        val AREA_PICKER_TURNOS = listOf(
            AreaPickerTurnoOption("0", "Todos"),
            AreaPickerTurnoOption("1", "Día"),
            AreaPickerTurnoOption("2", "Tarde"),
            AreaPickerTurnoOption("3", "Noche"),
            AreaPickerTurnoOption("4", "Volante 1"),
            AreaPickerTurnoOption("5", "Descanso"),
        )

        fun factory(repository: SiataRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return SchedulesViewModel(repository) as T
                }
            }
    }
}

// --- Pure helpers for Talmita schedule parsing & formatting ---

private val TALMITA_DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy")
private val SPANISH_LOCALE = Locale("es", "PE")

internal fun isValidDni(value: String): Boolean {
    val clean = value.trim()
    return clean.length >= 6 && clean.all(Char::isDigit)
}

internal fun parseTalmitaDate(feCale: String?): LocalDate? {
    val raw = feCale?.trim()?.takeIf { it.isNotEmpty() && it != "-1" } ?: return null
    return runCatching { LocalDate.parse(raw, TALMITA_DATE_FORMATTER) }.getOrNull()
}

internal fun cleanTalmitaTurnAbrev(raw: String?): String {
    if (raw.isNullOrBlank()) return ""
    return raw
        .replace("&#169;", "©", ignoreCase = true)
        .replace("&copy;", "©", ignoreCase = true)
        .stripSiataHtml()
        .trim()
}

internal fun resolveCellShiftPill(cell: CalendarioDiaBe): String {
    val cleanedAbrev = cleanTalmitaTurnAbrev(cell.turnAbrev)
    if (cleanedAbrev.isNotEmpty()) return cleanedAbrev
    return when (classifyShiftKind(cell)) {
        ShiftVisualKind.DIA -> "DI"
        ShiftVisualKind.TARDE -> "TA"
        ShiftVisualKind.NOCHE -> "NO"
        ShiftVisualKind.DESCANSO -> "DE"
        ShiftVisualKind.VOLANTE -> "VO"
        ShiftVisualKind.CAPACITACION -> "CA"
        ShiftVisualKind.SIN_TURNO -> "--"
    }
}

internal fun classifyShiftKind(cell: CalendarioDiaBe): ShiftVisualKind {
    val sit = cell.situacion?.trim().orEmpty()
    val deTurno = cell.deTurno?.trim().orEmpty().lowercase()
    val abrev = cleanTalmitaTurnAbrev(cell.turnAbrev).uppercase()
    val turno1 = cell.turno1?.trim().orEmpty().lowercase()

    return when {
        sit == "-1" || deTurno.contains("sin turno") -> ShiftVisualKind.SIN_TURNO
        sit == "99" || abrev.contains("©") -> ShiftVisualKind.CAPACITACION
        sit == "5" || abrev.startsWith("DE") || deTurno.contains("descanso") || turno1.contains("descanso") ->
            ShiftVisualKind.DESCANSO
        abrev.startsWith("NO") || deTurno.contains("noche") -> ShiftVisualKind.NOCHE
        abrev.startsWith("TA") || deTurno.contains("tarde") -> ShiftVisualKind.TARDE
        abrev.startsWith("VO") || abrev.startsWith("V1") || abrev.startsWith("V2") || deTurno.contains("volante") ->
            ShiftVisualKind.VOLANTE
        abrev.startsWith("DI") || deTurno.contains("dia") || deTurno.contains("día") || sit == "1" ->
            ShiftVisualKind.DIA
        else -> ShiftVisualKind.SIN_TURNO
    }
}

internal fun findTodayCell(days: List<CalendarioDiaBe>): CalendarioDiaBe? {
    if (days.isEmpty()) return null
    days.firstOrNull { it.hoy == 1 }?.let { return it }
    val today = LocalDate.now()
    return days.firstOrNull { parseTalmitaDate(it.feCale) == today && it.otroMes != -1 }
        ?: days.firstOrNull { parseTalmitaDate(it.feCale) == today }
}

internal fun deriveWeekdayHeaders(days: List<CalendarioDiaBe>): List<String> {
    if (days.size >= 7) {
        val parsed = (0 until 7).map { idx -> parseTalmitaDate(days[idx].feCale) }
        if (parsed.all { it != null }) {
            return parsed.map { date -> shortSpanishWeekday(date!!.dayOfWeek) }
        }
    }
    return listOf("DOM", "LUN", "MAR", "MIÉ", "JUE", "VIE", "SÁB")
}

internal fun shortSpanishWeekday(dayOfWeek: DayOfWeek): String = when (dayOfWeek) {
    DayOfWeek.SUNDAY -> "DOM"
    DayOfWeek.MONDAY -> "LUN"
    DayOfWeek.TUESDAY -> "MAR"
    DayOfWeek.WEDNESDAY -> "MIÉ"
    DayOfWeek.THURSDAY -> "JUE"
    DayOfWeek.FRIDAY -> "VIE"
    DayOfWeek.SATURDAY -> "SÁB"
}

internal fun resolveMonthHeaderTitle(
    days: List<CalendarioDiaBe>,
    mode: ScheduleMode,
    contmes: Int,
): String {
    val serverDesc = days.firstOrNull { !it.descMes.isNullOrBlank() }?.descMes?.trim()
    if (!serverDesc.isNullOrEmpty()) return serverDesc.uppercase(SPANISH_LOCALE)
    val base = LocalDate.now().withDayOfMonth(1)
    val targetMonth = base.plusMonths(
        contmes.toLong() + if (mode == ScheduleMode.PRELIMINAR) 1L else 0L,
    )
    val monthName = targetMonth.month.getDisplayName(TextStyle.FULL, SPANISH_LOCALE)
    return "${monthName.uppercase(SPANISH_LOCALE)} ${targetMonth.year}"
}

private fun pickDefaultAtaArea(areas: List<AreaAtencionRol>): AreaAtencionRol? {
    if (areas.isEmpty()) return null
    return areas.firstOrNull { it.idRolTurn == 37 }
        ?: areas.firstOrNull { it.deArea?.trim().equals("RDIA", ignoreCase = true) }
        ?: areas.firstOrNull { it.idRolTurn > 0 && it.idRolTurn != 23 }
        ?: areas.firstOrNull()
}
