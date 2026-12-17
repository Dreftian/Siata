package com.siata.app.feature.schedules

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.MoreTime
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.siata.app.core.designsystem.SiataAccentCard
import com.siata.app.core.designsystem.SiataCompactFilterBox
import com.siata.app.core.designsystem.SiataCompactFilterOption
import com.siata.app.core.designsystem.SiataQuickFilterChip
import com.siata.app.core.designsystem.SiataSearchField
import com.siata.app.core.designsystem.SiataStatusBadge
import com.siata.app.core.designsystem.SiataText
import com.siata.app.core.designsystem.SiataTheme
import com.siata.app.core.model.AreaAtencionRol
import com.siata.app.core.model.EmpleadoConsulta
import com.siata.app.core.model.MarcacionDiaBe
import com.siata.app.core.model.TicketHeDetalleBe
import com.siata.app.core.model.parseSiataCssColor
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DaySummaryBottomSheet(
    state: DaySummaryState,
    operatorName: String,
    dni: String,
    onDismiss: () -> Unit,
    onRetry: () -> Unit,
) {
    val colors = SiataTheme.colors
    val metrics = SiataTheme.metrics
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val cell = state.cell
    val shiftKind = classifyShiftKind(cell)
    val palette = shiftPalette(shiftKind)
    val pillCode = resolveCellShiftPill(cell)
    val dateTitle = state.date?.format(
        DateTimeFormatter.ofPattern("EEEE dd 'de' MMMM yyyy", Locale("es", "PE")),
    )?.replaceFirstChar { it.uppercase() }
        ?: "${state.dia.toString().padStart(2, '0')}/${state.mes.toString().padStart(2, '0')}/${state.anio}"

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.surface,
        contentColor = colors.textPrimary,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = metrics.screenPadding)
                .padding(bottom = 18.dp),
        ) {
            // Sheet header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = "RESUMEN DEL DÍA",
                            style = SiataText.MicroLabel,
                            color = colors.accent,
                        )
                        if (cell.hoy == 1) {
                            SiataStatusBadge(
                                label = "HOY",
                                foreground = colors.accent,
                                background = colors.accentMuted,
                                showDot = false,
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = dateTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.textPrimary,
                    )
                    if (operatorName.isNotBlank() || dni.isNotBlank()) {
                        Text(
                            text = listOf(operatorName, dni).filter { it.isNotBlank() }.joinToString(" · "),
                            style = SiataText.TabularSmall,
                            color = colors.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Cerrar",
                        tint = colors.textMuted,
                    )
                }
            }

            Spacer(modifier = Modifier.height(metrics.itemGap))

            // Scheduled shift banner
            val shiftShape = RoundedCornerShape(metrics.cornerRadius)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(shiftShape)
                    .background(colors.surfaceSubtle)
                    .border(1.dp, colors.border, shiftShape)
                    .padding(horizontal = metrics.cardPaddingH, vertical = metrics.cardPaddingV),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Schedule,
                        contentDescription = null,
                        tint = palette.fg,
                        modifier = Modifier.size(18.dp),
                    )
                    Column {
                        Text(
                            text = cell.deTurno?.trim()?.takeIf { it.isNotEmpty() } ?: "Sin Turno",
                            style = MaterialTheme.typography.titleSmall,
                            color = colors.textPrimary,
                        )
                        val turnoTimes = listOfNotNull(
                            cell.turno1?.trim()?.takeIf { it.isNotEmpty() },
                            cell.turno2?.trim()?.takeIf { it.isNotEmpty() },
                        ).joinToString(" · ")
                        Text(
                            text = turnoTimes.ifEmpty { cell.turno?.trim().orEmpty().ifEmpty { "Sin horario asignado" } },
                            style = SiataText.TabularSmall,
                            color = palette.fg,
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(metrics.smallRadius))
                        .background(palette.bg)
                        .border(1.dp, palette.border, RoundedCornerShape(metrics.smallRadius))
                        .padding(horizontal = 8.dp, vertical = 3.dp),
                ) {
                    Text(
                        text = pillCode,
                        style = SiataText.TabularSmall.copy(fontWeight = FontWeight.Bold),
                        color = palette.fg,
                    )
                }
            }

            Spacer(modifier = Modifier.height(metrics.sectionGap))

            if (state.isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 28.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(26.dp),
                            strokeWidth = 2.5.dp,
                            color = colors.accent,
                        )
                        Text(
                            text = "Cargando marcaciones y horas extras...",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary,
                        )
                    }
                }
            } else if (state.errorMessage != null) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(metrics.cornerRadius))
                        .background(colors.statusDangerBg)
                        .border(1.dp, colors.statusDanger.copy(alpha = 0.4f), RoundedCornerShape(metrics.cornerRadius))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = state.errorMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.statusDanger,
                    )
                    Text(
                        text = "Reintentar",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.accent,
                        modifier = Modifier
                            .clip(RoundedCornerShape(metrics.smallRadius))
                            .clickable(onClick = onRetry)
                            .padding(vertical = 2.dp),
                    )
                }
            } else {
                // Marcaciones section
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AccessTime,
                        contentDescription = null,
                        tint = colors.accent,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = "MARCACIONES (${state.marcaciones.size})",
                        style = SiataText.MicroLabel,
                        color = colors.textMuted,
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                if (state.marcaciones.isEmpty()) {
                    EmptySummaryBox("No hay marcaciones registradas en este día.")
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        state.marcaciones.forEach { marca ->
                            MarcacionRowCard(marca)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(metrics.sectionGap))

                // Horas Extras section
                val heId = state.heResumen?.idHorExtr ?: cell.idHorExtr ?: 0
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MoreTime,
                        contentDescription = null,
                        tint = colors.remarkColor,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = if (heId > 0) "HORAS EXTRAS · TICKET #$heId" else "HORAS EXTRAS",
                        style = SiataText.MicroLabel,
                        color = colors.textMuted,
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                if (heId <= 0 && state.heDetalle.isEmpty()) {
                    EmptySummaryBox("Sin horas extras registradas en este día.")
                } else if (state.heDetalle.isEmpty()) {
                    EmptySummaryBox("Ticket #$heId registrado (sin detalle adicional disponible).")
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        state.heDetalle.forEach { detalle ->
                            HeDetalleCard(detalle)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptySummaryBox(text: String) {
    val colors = SiataTheme.colors
    val metrics = SiataTheme.metrics
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(metrics.smallRadius))
            .background(colors.surfaceSubtle)
            .border(1.dp, colors.border, RoundedCornerShape(metrics.smallRadius))
            .padding(horizontal = 10.dp, vertical = 10.dp),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = colors.textSecondary,
        )
    }
}

@Composable
private fun MarcacionRowCard(marca: MarcacionDiaBe) {
    val colors = SiataTheme.colors
    val metrics = SiataTheme.metrics
    val useSiataWebColors = SiataTheme.useSiataWebColors
    val shape = RoundedCornerShape(metrics.smallRadius)
    val tipo = marca.tipo?.trim()?.takeIf { it.isNotEmpty() } ?: "MARCA"
    val estado = marca.estado?.trim().orEmpty()
    val isAlert = estado.contains("TARDANZA", ignoreCase = true) ||
        estado.contains("FALTA", ignoreCase = true) ||
        estado.contains("INCONS", ignoreCase = true)
    val parsedInconsis = marca.colorInconsis.parseSiataCssColor()
    val alertColor = if (useSiataWebColors) colors.siataAlertRed else colors.statusDanger
    val estadoFg = when {
        estado.contains("FALTA", ignoreCase = true) || estado.contains("INCONS", ignoreCase = true) ->
            alertColor
        estado.contains("TARDANZA", ignoreCase = true) ->
            if (useSiataWebColors) colors.siataAlertRed else colors.statusWarning
        parsedInconsis != null -> parsedInconsis
        else -> colors.statusPositive
    }
    val estadoBg = when {
        estado.contains("FALTA", ignoreCase = true) || estado.contains("INCONS", ignoreCase = true) ->
            colors.statusDangerBg
        estado.contains("TARDANZA", ignoreCase = true) -> colors.statusWarningBg
        else -> colors.statusPositiveBg
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.surfaceSubtle)
            .border(
                1.dp,
                if (isAlert) estadoFg.copy(alpha = 0.45f) else colors.border,
                shape,
            )
            .padding(horizontal = 10.dp, vertical = 8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(colors.accentMuted)
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                ) {
                    Text(
                        text = tipo,
                        style = SiataText.MicroLabel,
                        color = colors.accent,
                    )
                }
                if (marca.deTurno?.isNotBlank() == true) {
                    Text(
                        text = marca.deTurno.trim(),
                        style = SiataText.TabularSmall,
                        color = colors.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            if (estado.isNotEmpty()) {
                SiataStatusBadge(
                    label = estado,
                    foreground = estadoFg,
                    background = estadoBg,
                    showDot = true,
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "HORARIO",
                    style = SiataText.MicroLabel,
                    color = colors.textMuted,
                )
                Text(
                    text = marca.horario?.trim()?.takeIf { it.isNotEmpty() } ?: "--",
                    style = SiataText.TabularSmall.copy(fontWeight = FontWeight.Medium),
                    color = colors.textPrimary,
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "MARCA REAL",
                    style = SiataText.MicroLabel,
                    color = colors.textMuted,
                )
                Text(
                    text = marca.marca?.trim()?.takeIf { it.isNotEmpty() } ?: "--",
                    style = SiataText.TabularSmall.copy(fontWeight = FontWeight.Bold),
                    color = if (isAlert) estadoFg else colors.statusPositive,
                )
            }
        }

        val vals = listOfNotNull(
            marca.primerVal?.trim()?.takeIf { it.isNotEmpty() }?.let { "1° Val: $it" },
            marca.segundoVal?.trim()?.takeIf { it.isNotEmpty() }?.let { "2° Val: $it" },
        )
        if (vals.isNotEmpty()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = vals.joinToString(" · "),
                style = MaterialTheme.typography.bodySmall,
                color = colors.textSecondary,
            )
        }
    }
}

@Composable
private fun HeDetalleCard(detalle: TicketHeDetalleBe) {
    val colors = SiataTheme.colors

    SiataAccentCard(
        accentColor = colors.remarkColor,
        tintWash = colors.remarkBg,
        stripeWidth = 3.5.dp,
        contentPaddingHorizontal = 10.dp,
        contentPaddingVertical = 8.dp,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = detalle.horario?.trim()?.takeIf { it.isNotEmpty() } ?: "Ticket Horas Extras",
                style = MaterialTheme.typography.titleSmall,
                color = colors.textPrimary,
                modifier = Modifier.weight(1f),
            )
            if (detalle.cantidadHoras != null && detalle.cantidadHoras > 0) {
                SiataStatusBadge(
                    label = "${detalle.cantidadHoras} HRS",
                    foreground = colors.remarkColor,
                    background = colors.remarkBg,
                    showDot = false,
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "INICIO HE",
                    style = SiataText.MicroLabel,
                    color = colors.textMuted,
                )
                Text(
                    text = detalle.inicioHe?.trim()?.takeIf { it.isNotEmpty() } ?: "--",
                    style = SiataText.TabularSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.textPrimary,
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "FIN HE",
                    style = SiataText.MicroLabel,
                    color = colors.textMuted,
                )
                Text(
                    text = detalle.finHe?.trim()?.takeIf { it.isNotEmpty() } ?: "--",
                    style = SiataText.TabularSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.textPrimary,
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "SUPERVISOR",
                    style = SiataText.MicroLabel,
                    color = colors.textMuted,
                )
                Text(
                    text = detalle.supervisor?.trim()?.takeIf { it.isNotEmpty() } ?: "--",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary,
                )
            }
            if (!detalle.fechaImpresion.isNullOrBlank()) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "IMPRESIÓN",
                        style = SiataText.MicroLabel,
                        color = colors.textMuted,
                    )
                    Text(
                        text = detalle.fechaImpresion.trim(),
                        style = SiataText.TabularSmall,
                        color = colors.textSecondary,
                    )
                }
            }
        }

        val asis = listOfNotNull(
            detalle.feAsisLleg?.trim()?.takeIf { it.isNotEmpty() }?.let { "Lleg: $it" },
            detalle.feAsisSali?.trim()?.takeIf { it.isNotEmpty() }?.let { "Sal: $it" },
        )
        if (asis.isNotEmpty()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = asis.joinToString(" · "),
                style = SiataText.TabularSmall,
                color = colors.textMuted,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AreaRosterPickerSheet(
    pickerState: AreaPickerState,
    onDismiss: () -> Unit,
    onSelectArea: (AreaAtencionRol) -> Unit,
    onSelectTurno: (String) -> Unit,
    onFilterQueryChange: (String) -> Unit,
    onRetry: () -> Unit,
    onSelectMember: (EmpleadoConsulta) -> Unit,
) {
    val colors = SiataTheme.colors
    val metrics = SiataTheme.metrics
    val compactFilterBox = SiataTheme.compactFilterBox
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.surface,
        contentColor = colors.textPrimary,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = metrics.screenPadding)
                .padding(bottom = 14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Groups,
                        contentDescription = null,
                        tint = colors.accent,
                        modifier = Modifier.size(18.dp),
                    )
                    Column {
                        Text(
                            text = "INTEGRANTES POR ÁREA",
                            style = SiataText.MicroLabel,
                            color = colors.accent,
                        )
                        Text(
                            text = "Tocá a un integrante para ver su horario",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary,
                        )
                    }
                }
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Cerrar",
                        tint = colors.textMuted,
                    )
                }
            }

            Spacer(modifier = Modifier.height(metrics.itemGap))

            if (compactFilterBox) {
                val areaOptions = pickerState.areas.map { area ->
                    SiataCompactFilterOption(
                        value = area.idRolTurn,
                        label = area.deArea?.trim()?.takeIf { it.isNotEmpty() } ?: "Área ${area.idRolTurn}",
                    )
                }
                val turnoOptions = SchedulesViewModel.AREA_PICKER_TURNOS.map { option ->
                    SiataCompactFilterOption(
                        value = option.code,
                        label = option.label,
                    )
                }
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    if (areaOptions.isNotEmpty()) {
                        SiataCompactFilterBox(
                            options = areaOptions,
                            selectedValue = pickerState.selectedArea?.idRolTurn ?: areaOptions.first().value,
                            onSelect = { selectedId ->
                                pickerState.areas.firstOrNull { it.idRolTurn == selectedId }?.let(onSelectArea)
                            },
                            labelPrefix = "Área",
                            activeHighlight = true,
                            accentColor = colors.aircraftColor,
                            accentBg = colors.aircraftBg,
                        )
                    }
                    SiataCompactFilterBox(
                        options = turnoOptions,
                        selectedValue = pickerState.selectedTurnoCode,
                        onSelect = onSelectTurno,
                        labelPrefix = "Turno",
                        activeHighlight = pickerState.selectedTurnoCode != "0",
                        accentColor = colors.accent,
                        accentBg = colors.accentMuted,
                    )
                }
            } else {
                // Areas row
                if (pickerState.areas.isNotEmpty()) {
                    Text(
                        text = "ÁREA DE ATENCIÓN",
                        style = SiataText.MicroLabel,
                        color = colors.textMuted,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        itemsIndexed(
                            items = pickerState.areas,
                            key = { index, it -> "${it.idRolTurn}_${it.idEmaeArat}_$index" },
                        ) { _, area ->
                            val label = area.deArea?.trim()?.takeIf { it.isNotEmpty() } ?: "Área ${area.idRolTurn}"
                            SiataQuickFilterChip(
                                label = label,
                                selected = pickerState.selectedArea?.idRolTurn == area.idRolTurn,
                                onClick = { onSelectArea(area) },
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(metrics.itemGap))
                }

                // Turno chips
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    items(
                        items = SchedulesViewModel.AREA_PICKER_TURNOS,
                        key = { it.code },
                    ) { option ->
                        SiataQuickFilterChip(
                            label = option.label,
                            selected = pickerState.selectedTurnoCode == option.code,
                            onClick = { onSelectTurno(option.code) },
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(metrics.itemGap))

            SiataSearchField(
                value = pickerState.filterQuery,
                onValueChange = onFilterQueryChange,
                placeholder = "Filtrar por nombre, DNI o categoría...",
            )

            Spacer(modifier = Modifier.height(metrics.itemGap))
            HorizontalDivider(color = colors.border)
            Spacer(modifier = Modifier.height(6.dp))

            when {
                pickerState.isLoadingAreas || pickerState.isLoadingRoster -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(24.dp),
                                strokeWidth = 2.5.dp,
                                color = colors.accent,
                            )
                            Text(
                                text = "Cargando integrantes del área...",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary,
                            )
                        }
                    }
                }
                pickerState.errorMessage != null -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = pickerState.errorMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.statusDanger,
                        )
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(metrics.smallRadius))
                                .background(colors.accentMuted)
                                .border(1.dp, colors.accent, RoundedCornerShape(metrics.smallRadius))
                                .clickable(onClick = onRetry)
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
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
                pickerState.filteredMembers.isEmpty() -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "No hay integrantes para este filtro.",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary,
                        )
                    }
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 360.dp),
                        contentPadding = PaddingValues(vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        itemsIndexed(
                            items = pickerState.filteredMembers,
                            key = { index, it -> "${it.idEmpl.orEmpty()}_${it.nombre.orEmpty()}_$index" },
                        ) { _, member ->
                            AreaMemberRow(
                                member = member,
                                onClick = { onSelectMember(member) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AreaMemberRow(
    member: EmpleadoConsulta,
    onClick: () -> Unit,
) {
    val colors = SiataTheme.colors
    val metrics = SiataTheme.metrics
    val shape = RoundedCornerShape(metrics.smallRadius)
    val dni = member.idEmpl?.trim().orEmpty()
    val nombre = member.nombre?.trim()?.takeIf { it.isNotEmpty() } ?: "Sin nombre"
    val turno = member.turno?.trim()?.takeIf { it.isNotEmpty() } ?: "--"
    val cate = member.deCate?.trim().orEmpty()
    val sitText = (member.situacionText ?: member.situacion)?.trim().orEmpty()
    val liderName = (member.nombreLider ?: member.lider)?.trim().orEmpty()

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.surfaceSubtle)
            .border(1.dp, colors.border, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 8.dp),
        ) {
            Text(
                text = nombre,
                style = MaterialTheme.typography.titleSmall,
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(2.dp))
            val meta = listOfNotNull(
                cate.takeIf { it.isNotEmpty() },
                turno.takeIf { it != "--" }?.let { "Turno: $it" },
                liderName.takeIf { it.isNotEmpty() }?.let { "Líder: $it" },
            ).joinToString(" · ")
            if (meta.isNotEmpty()) {
                Text(
                    text = meta,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            if (dni.isNotEmpty()) {
                Text(
                    text = dni,
                    style = SiataText.TabularSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.accent,
                )
            }
            if (sitText.isNotEmpty()) {
                val sitColor = when {
                    sitText.contains("FALTA", ignoreCase = true) || sitText.contains("INCONS", ignoreCase = true) ->
                        colors.statusDanger
                    sitText.contains("TARDE", ignoreCase = true) -> colors.statusWarning
                    else -> colors.statusPositive
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = sitText,
                        style = SiataText.MicroLabel,
                        color = sitColor,
                        maxLines = 1,
                    )
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = null,
                        tint = colors.textMuted,
                        modifier = Modifier.size(14.dp),
                    )
                }
            }
        }
    }
}
