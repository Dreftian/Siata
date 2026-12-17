package com.siata.app.feature.schedules

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.siata.app.SiataApplication
import com.siata.app.core.designsystem.SiataSkeletonCard
import com.siata.app.core.designsystem.SiataSurfaceCard
import com.siata.app.core.designsystem.SiataText
import com.siata.app.core.designsystem.SiataTheme
import kotlinx.coroutines.delay

@Composable
fun SchedulesScreen(
    initialDni: String? = null,
    onConsumeInitialDni: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val app = context.applicationContext as SiataApplication
    val viewModel: SchedulesViewModel = viewModel(
        factory = SchedulesViewModel.factory(app.container.siataRepository),
    )
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val metrics = SiataTheme.metrics
    val animationsEnabled = SiataTheme.animationsEnabled
    val windowInfo = SiataTheme.windowInfo
    val isTwoPane = windowInfo.widthDp >= 720.dp

    @Suppress("DEPRECATION")
    val clipboard = LocalClipboardManager.current

    var copiedDni by remember { mutableStateOf<String?>(null) }
    var copiedSerial by remember { mutableIntStateOf(0) }

    LaunchedEffect(copiedSerial) {
        if (copiedSerial > 0) {
            delay(1800L)
            copiedDni = null
        }
    }

    LaunchedEffect(initialDni) {
        if (!initialDni.isNullOrBlank()) {
            viewModel.consumeInitialDni(initialDni)
            onConsumeInitialDni()
        }
    }

    val handleCopyDni: (String) -> Unit = { dni ->
        if (dni.isNotBlank()) {
            clipboard.setText(AnnotatedString(dni))
            copiedDni = dni
            copiedSerial++
        }
    }

    val showCoursesCard = uiState.operator != null ||
        uiState.cursosHistorial.isNotEmpty() ||
        uiState.cursosProgramados.isNotEmpty() ||
        uiState.isLoadingCourses

    Box(modifier = modifier.fillMaxSize()) {
        if (isTwoPane) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = metrics.screenPadding)
                    .padding(top = metrics.sectionGap),
                verticalArrangement = Arrangement.spacedBy(metrics.sectionGap),
            ) {
                IntegrantesLookupPanel(
                    query = uiState.query,
                    hasSessionDni = !uiState.sessionDni.isNullOrBlank(),
                    isMyScheduleActive = uiState.isActiveDniSessionOwner,
                    activeDni = uiState.activeDni,
                    scheduleMode = uiState.scheduleMode,
                    scheduleViewMode = uiState.scheduleViewMode,
                    isSearchingPersonal = uiState.isSearchingPersonal,
                    searchErrorMessage = uiState.searchErrorMessage,
                    searchCandidates = uiState.searchCandidates,
                    showCandidates = uiState.showCandidates,
                    onQueryChange = viewModel::onQueryChange,
                    onSubmitQuery = viewModel::onSubmitQuery,
                    onSelectCandidate = viewModel::onSelectCandidate,
                    onDismissCandidates = viewModel::onDismissCandidates,
                    onLoadMySchedule = viewModel::onLoadMySchedule,
                    onOpenAreaPicker = viewModel::onOpenAreaPicker,
                    onSelectScheduleMode = viewModel::onScheduleModeSelected,
                    onSelectViewMode = viewModel::onScheduleViewModeSelected,
                    onRefreshCurrent = viewModel::onRefreshCurrent,
                )

                when {
                    uiState.isLoadingSchedule -> {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(metrics.sectionGap),
                        ) {
                            Column(
                                modifier = Modifier.weight(0.44f),
                                verticalArrangement = Arrangement.spacedBy(metrics.sectionGap),
                            ) {
                                SiataSkeletonCard()
                                SiataSkeletonCard()
                            }
                            Column(modifier = Modifier.weight(0.56f)) {
                                SiataSkeletonCard()
                            }
                        }
                    }
                    uiState.activeDni.isBlank() -> {
                        EmptySchedulePromptCard(
                            onOpenAreaPicker = viewModel::onOpenAreaPicker,
                        )
                    }
                    else -> {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(metrics.sectionGap),
                        ) {
                            // Left pane: Operator + HOY + Cursos
                            Column(
                                modifier = Modifier
                                    .weight(0.44f)
                                    .verticalScroll(rememberScrollState())
                                    .padding(bottom = 24.dp),
                                verticalArrangement = Arrangement.spacedBy(metrics.sectionGap),
                            ) {
                                val opError = uiState.operatorErrorMessage
                                if (opError != null && uiState.operator == null) {
                                    ScheduleErrorCard(
                                        message = opError,
                                        onRetry = viewModel::onRefreshCurrent,
                                    )
                                }

                                uiState.operator?.let { operator ->
                                    OperadorSummaryCard(
                                        operator = operator,
                                        operatorGrupo = uiState.operatorGrupo,
                                        operatorCategoria = uiState.operatorCategoria,
                                        isDniCopied = copiedDni == operator.idEmpl?.trim(),
                                        onCopyDni = handleCopyDni,
                                    )
                                }

                                uiState.todayCell?.let { todayCell ->
                                    HoyHighlightCard(
                                        todayCell = todayCell,
                                        onOpenDaySummary = viewModel::onOpenDaySummary,
                                    )
                                }

                                if (showCoursesCard) {
                                    CursosSectionCard(
                                        expanded = uiState.isCoursesExpanded,
                                        selectedTab = uiState.coursesTab,
                                        isLoading = uiState.isLoadingCourses,
                                        errorMessage = uiState.coursesErrorMessage,
                                        historial = uiState.cursosHistorial,
                                        programados = uiState.cursosProgramados,
                                        onToggleExpanded = viewModel::onToggleCoursesExpanded,
                                        onSelectTab = viewModel::onSelectCoursesTab,
                                    )
                                }
                            }

                            // Right pane: Calendario / Lista Detallada
                            Column(
                                modifier = Modifier
                                    .weight(0.56f)
                                    .verticalScroll(rememberScrollState())
                                    .padding(bottom = 24.dp),
                                verticalArrangement = Arrangement.spacedBy(metrics.sectionGap),
                            ) {
                                MonthlyCalendarCard(
                                    scheduleMode = uiState.scheduleMode,
                                    scheduleViewMode = uiState.scheduleViewMode,
                                    monthHeaderTitle = uiState.monthHeaderTitle,
                                    contmes = uiState.contmes,
                                    weekdayHeaders = uiState.weekdayHeaders,
                                    calendarDays = uiState.calendarDays,
                                    isLoading = uiState.isLoadingCalendarOnly,
                                    errorMessage = uiState.calendarErrorMessage,
                                    onSelectMode = viewModel::onScheduleModeSelected,
                                    onSelectViewMode = viewModel::onScheduleViewModeSelected,
                                    onStepMonth = viewModel::onStepMonth,
                                    onResetMonth = viewModel::onResetMonthOffset,
                                    onDayClick = viewModel::onOpenDaySummary,
                                )
                            }
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = metrics.screenPadding),
                contentPadding = PaddingValues(
                    top = metrics.sectionGap,
                    bottom = 24.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(metrics.sectionGap),
            ) {
                item(key = "lookup") {
                    IntegrantesLookupPanel(
                        query = uiState.query,
                        hasSessionDni = !uiState.sessionDni.isNullOrBlank(),
                        isMyScheduleActive = uiState.isActiveDniSessionOwner,
                        activeDni = uiState.activeDni,
                        scheduleMode = uiState.scheduleMode,
                        scheduleViewMode = uiState.scheduleViewMode,
                        isSearchingPersonal = uiState.isSearchingPersonal,
                        searchErrorMessage = uiState.searchErrorMessage,
                        searchCandidates = uiState.searchCandidates,
                        showCandidates = uiState.showCandidates,
                        onQueryChange = viewModel::onQueryChange,
                        onSubmitQuery = viewModel::onSubmitQuery,
                        onSelectCandidate = viewModel::onSelectCandidate,
                        onDismissCandidates = viewModel::onDismissCandidates,
                        onLoadMySchedule = viewModel::onLoadMySchedule,
                        onOpenAreaPicker = viewModel::onOpenAreaPicker,
                        onSelectScheduleMode = viewModel::onScheduleModeSelected,
                        onSelectViewMode = viewModel::onScheduleViewModeSelected,
                        onRefreshCurrent = viewModel::onRefreshCurrent,
                    )
                }

                if (uiState.isLoadingSchedule) {
                    items(3, key = { "skeleton_$it" }) {
                        SiataSkeletonCard()
                    }
                } else if (uiState.activeDni.isBlank()) {
                    item(key = "empty_prompt") {
                        EmptySchedulePromptCard(
                            onOpenAreaPicker = viewModel::onOpenAreaPicker,
                        )
                    }
                } else {
                    val opError = uiState.operatorErrorMessage
                    if (opError != null && uiState.operator == null) {
                        item(key = "op_error") {
                            ScheduleErrorCard(
                                message = opError,
                                onRetry = viewModel::onRefreshCurrent,
                            )
                        }
                    }

                    uiState.operator?.let { operator ->
                        item(key = "operator_card") {
                            OperadorSummaryCard(
                                operator = operator,
                                operatorGrupo = uiState.operatorGrupo,
                                operatorCategoria = uiState.operatorCategoria,
                                isDniCopied = copiedDni == operator.idEmpl?.trim(),
                                onCopyDni = handleCopyDni,
                            )
                        }
                    }

                    uiState.todayCell?.let { todayCell ->
                        item(key = "hoy_card") {
                            HoyHighlightCard(
                                todayCell = todayCell,
                                onOpenDaySummary = viewModel::onOpenDaySummary,
                            )
                        }
                    }

                    item(key = "calendar_card") {
                        MonthlyCalendarCard(
                            scheduleMode = uiState.scheduleMode,
                            scheduleViewMode = uiState.scheduleViewMode,
                            monthHeaderTitle = uiState.monthHeaderTitle,
                            contmes = uiState.contmes,
                            weekdayHeaders = uiState.weekdayHeaders,
                            calendarDays = uiState.calendarDays,
                            isLoading = uiState.isLoadingCalendarOnly,
                            errorMessage = uiState.calendarErrorMessage,
                            onSelectMode = viewModel::onScheduleModeSelected,
                            onSelectViewMode = viewModel::onScheduleViewModeSelected,
                            onStepMonth = viewModel::onStepMonth,
                            onResetMonth = viewModel::onResetMonthOffset,
                            onDayClick = viewModel::onOpenDaySummary,
                        )
                    }

                    if (showCoursesCard) {
                        item(key = "courses_card") {
                            CursosSectionCard(
                                expanded = uiState.isCoursesExpanded,
                                selectedTab = uiState.coursesTab,
                                isLoading = uiState.isLoadingCourses,
                                errorMessage = uiState.coursesErrorMessage,
                                historial = uiState.cursosHistorial,
                                programados = uiState.cursosProgramados,
                                onToggleExpanded = viewModel::onToggleCoursesExpanded,
                                onSelectTab = viewModel::onSelectCoursesTab,
                            )
                        }
                    }
                }
            }
        }

        // Floating DNI copied feedback pill
        val toastModifier = Modifier
            .align(Alignment.BottomCenter)
            .padding(bottom = 14.dp)
        if (animationsEnabled) {
            AnimatedVisibility(
                visible = copiedDni != null,
                enter = fadeIn(tween(140)) + slideInVertically { it / 2 },
                exit = fadeOut(tween(160)) + slideOutVertically { it / 2 },
                modifier = toastModifier,
            ) {
                CopiedDniToast(dni = copiedDni.orEmpty())
            }
        } else if (copiedDni != null) {
            Box(modifier = toastModifier) {
                CopiedDniToast(dni = copiedDni.orEmpty())
            }
        }
    }

    uiState.daySummary?.let { summary ->
        DaySummaryBottomSheet(
            state = summary,
            operatorName = uiState.operator?.nombre?.trim().orEmpty(),
            dni = uiState.activeDni,
            onDismiss = viewModel::onDismissDaySummary,
            onRetry = { viewModel.onOpenDaySummary(summary.cell) },
        )
    }

    if (uiState.areaPicker.isOpen) {
        AreaRosterPickerSheet(
            pickerState = uiState.areaPicker,
            onDismiss = viewModel::onDismissAreaPicker,
            onSelectArea = viewModel::onAreaSelected,
            onSelectTurno = viewModel::onAreaTurnoSelected,
            onFilterQueryChange = viewModel::onAreaFilterQueryChange,
            onRetry = viewModel::onRetryAreaPicker,
            onSelectMember = viewModel::onSelectAreaMember,
        )
    }
}

@Composable
private fun CopiedDniToast(dni: String) {
    val colors = SiataTheme.colors
    val metrics = SiataTheme.metrics
    val shape = RoundedCornerShape(metrics.cornerRadius)
    Row(
        modifier = Modifier
            .clip(shape)
            .background(colors.statusPositiveBg)
            .border(1.dp, colors.statusPositive.copy(alpha = 0.6f), shape)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(7.dp),
    ) {
        Icon(
            imageVector = Icons.Rounded.CheckCircle,
            contentDescription = null,
            tint = colors.statusPositive,
            modifier = Modifier.size(16.dp),
        )
        Text(
            text = "DNI $dni copiado",
            style = SiataText.TabularSmall.copy(fontWeight = FontWeight.SemiBold),
            color = colors.statusPositive,
        )
    }
}

@Composable
private fun EmptySchedulePromptCard(
    onOpenAreaPicker: () -> Unit,
) {
    val colors = SiataTheme.colors
    val metrics = SiataTheme.metrics
    SiataSurfaceCard {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.CalendarMonth,
                contentDescription = null,
                tint = colors.accent,
                modifier = Modifier.size(30.dp),
            )
            Text(
                text = "Integrantes y Horarios Actuales",
                style = MaterialTheme.typography.titleMedium,
                color = colors.textPrimary,
                textAlign = TextAlign.Center,
            )
            Text(
                text = "Ingresá un DNI, buscá por nombres/apellidos o elegí un integrante desde Por Área para ver su calendario, marcaciones, horas extras y cursos.",
                style = MaterialTheme.typography.bodySmall,
                color = colors.textSecondary,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(metrics.smallRadius))
                    .background(colors.accentMuted)
                    .border(1.dp, colors.accent, RoundedCornerShape(metrics.smallRadius))
                    .clickable(onClick = onOpenAreaPicker)
                    .padding(horizontal = 14.dp, vertical = 8.dp),
            ) {
                Text(
                    text = "Explorar Por Área",
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.accent,
                )
            }
        }
    }
}

@Composable
private fun ScheduleErrorCard(
    message: String,
    onRetry: () -> Unit,
) {
    val colors = SiataTheme.colors
    val metrics = SiataTheme.metrics
    SiataSurfaceCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.ErrorOutline,
                contentDescription = null,
                tint = colors.statusDanger,
                modifier = Modifier.size(20.dp),
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = colors.statusDanger,
                modifier = Modifier.weight(1f),
            )
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(metrics.smallRadius))
                    .background(colors.accentMuted)
                    .border(1.dp, colors.accent, RoundedCornerShape(metrics.smallRadius))
                    .clickable(onClick = onRetry)
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = null,
                    tint = colors.accent,
                    modifier = Modifier.size(14.dp),
                )
                Text(
                    text = "Reintentar",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.accent,
                )
            }
        }
    }
}
