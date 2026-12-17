package com.siata.app.feature.schedules

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.FactCheck
import androidx.compose.material.icons.automirrored.rounded.ViewList
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.siata.app.core.designsystem.SiataAccentCard
import com.siata.app.core.designsystem.SiataCompactFilterBox
import com.siata.app.core.designsystem.SiataCompactFilterOption
import com.siata.app.core.designsystem.SiataDataField
import com.siata.app.core.designsystem.SiataQuickFilterChip
import com.siata.app.core.designsystem.SiataSearchField
import com.siata.app.core.designsystem.SiataStatusBadge
import com.siata.app.core.designsystem.SiataSurfaceCard
import com.siata.app.core.designsystem.SiataText
import com.siata.app.core.designsystem.SiataTheme
import com.siata.app.core.designsystem.siataRowColors
import com.siata.app.core.model.CalendarioDiaBe
import com.siata.app.core.model.CursoTalmitaBe
import com.siata.app.core.model.OperadorCab
import com.siata.app.core.model.PersonalBe
import com.siata.app.core.model.parseSiataCssColor
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Immutable
internal data class ShiftPaletteColors(
    val fg: Color,
    val bg: Color,
    val border: Color,
)

@Composable
internal fun shiftPalette(kind: ShiftVisualKind): ShiftPaletteColors {
    val colors = SiataTheme.colors
    return when (kind) {
        ShiftVisualKind.DIA -> ShiftPaletteColors(
            fg = colors.shiftDay,
            bg = colors.shiftDayBg,
            border = colors.shiftDay.copy(alpha = 0.42f),
        )
        ShiftVisualKind.TARDE -> ShiftPaletteColors(
            fg = colors.shiftAfternoon,
            bg = colors.shiftAfternoonBg,
            border = colors.shiftAfternoon.copy(alpha = 0.42f),
        )
        ShiftVisualKind.NOCHE -> ShiftPaletteColors(
            fg = colors.shiftNight,
            bg = colors.shiftNightBg,
            border = colors.shiftNight.copy(alpha = 0.42f),
        )
        ShiftVisualKind.DESCANSO -> ShiftPaletteColors(
            fg = colors.shiftRest,
            bg = colors.shiftRestBg,
            border = colors.shiftRest.copy(alpha = 0.42f),
        )
        ShiftVisualKind.VOLANTE -> ShiftPaletteColors(
            fg = colors.shiftVolante,
            bg = colors.shiftVolanteBg,
            border = colors.shiftVolante.copy(alpha = 0.42f),
        )
        ShiftVisualKind.CAPACITACION -> ShiftPaletteColors(
            fg = colors.accent,
            bg = colors.accentMuted,
            border = colors.accent.copy(alpha = 0.45f),
        )
        ShiftVisualKind.SIN_TURNO -> ShiftPaletteColors(
            fg = colors.statusNeutral,
            bg = colors.surfaceSubtle,
            border = colors.border,
        )
    }
}

@Composable
internal fun iconSemanticColor(iconName: String?): Color? {
    val clean = iconName?.trim()?.lowercase().orEmpty()
    if (clean.isEmpty()) return null
    val colors = SiataTheme.colors
    val useSiataWebColors = SiataTheme.useSiataWebColors
    return when {
        clean.contains("green") || clean.contains("ok") || clean.contains("check") -> colors.statusPositive
        clean.contains("red") || clean.contains("cross") || clean.contains("error") ->
            if (useSiataWebColors) colors.siataAlertRed else colors.statusDanger
        clean.contains("warn") || clean.contains("hour") || clean.contains("yellow") || clean.contains("orange") ->
            colors.remarkColor
        clean.contains("blue") || clean.contains("info") -> colors.statusInfo
        else -> colors.textSecondary
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun IntegrantesLookupPanel(
    query: String,
    hasSessionDni: Boolean,
    isMyScheduleActive: Boolean,
    activeDni: String,
    scheduleMode: ScheduleMode,
    scheduleViewMode: ScheduleViewMode,
    isSearchingPersonal: Boolean,
    searchErrorMessage: String?,
    searchCandidates: List<PersonalBe>,
    showCandidates: Boolean,
    onQueryChange: (String) -> Unit,
    onSubmitQuery: () -> Unit,
    onSelectCandidate: (PersonalBe) -> Unit,
    onDismissCandidates: () -> Unit,
    onLoadMySchedule: () -> Unit,
    onOpenAreaPicker: () -> Unit,
    onSelectScheduleMode: (ScheduleMode) -> Unit,
    onSelectViewMode: (ScheduleViewMode) -> Unit,
    onRefreshCurrent: () -> Unit,
) {
    val colors = SiataTheme.colors
    val metrics = SiataTheme.metrics
    val animationsEnabled = SiataTheme.animationsEnabled
    val compactFilterBox = SiataTheme.compactFilterBox
    val useSiataWebColors = SiataTheme.useSiataWebColors
    val trimmed = query.trim()
    val isNumericQuery = trimmed.isNotEmpty() && trimmed.all(Char::isDigit)

    val viewModeOptions = listOf(
        SiataCompactFilterOption(ScheduleViewMode.CALENDARIO, "Calendario", icon = Icons.Rounded.GridView),
        SiataCompactFilterOption(ScheduleViewMode.LISTA, "Lista Detallada", icon = Icons.AutoMirrored.Rounded.ViewList),
    )
    val periodOptions = listOf(
        SiataCompactFilterOption(ScheduleMode.ACTUAL, "Actual", icon = Icons.Rounded.CalendarMonth),
        SiataCompactFilterOption(ScheduleMode.PRELIMINAR, "Preliminar", icon = Icons.Rounded.Today),
    )

    SiataSurfaceCard(
        contentPaddingVertical = if (compactFilterBox) 7.dp else metrics.cardPaddingV,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(metrics.itemGap),
        ) {
            SiataSearchField(
                value = query,
                onValueChange = onQueryChange,
                placeholder = "DNI o Nombres / Apellidos...",
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Text,
                    imeAction = ImeAction.Search,
                ),
                onSearch = onSubmitQuery,
                modifier = Modifier.weight(1f),
            )

            if (trimmed.isNotEmpty()) {
                val btnShape = RoundedCornerShape(metrics.cornerRadius)
                Box(
                    modifier = Modifier
                        .height(metrics.inputHeight)
                        .clip(btnShape)
                        .background(if (isNumericQuery) colors.accent else colors.accentMuted)
                        .border(
                            1.dp,
                            if (isNumericQuery) colors.accent else colors.accent.copy(alpha = 0.45f),
                            btnShape,
                        )
                        .clickable(onClick = onSubmitQuery)
                        .padding(horizontal = 12.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = "Consultar",
                        tint = if (isNumericQuery) colors.onAccent else colors.accent,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(if (compactFilterBox) 6.dp else metrics.itemGap))

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            if (hasSessionDni) {
                QuickActionPill(
                    label = "Mi Horario",
                    icon = Icons.Rounded.Person,
                    selected = isMyScheduleActive,
                    accentColor = colors.leaderColor,
                    accentBg = colors.leaderBg,
                    onClick = onLoadMySchedule,
                )
            }
            QuickActionPill(
                label = "Por Área",
                icon = Icons.Rounded.Groups,
                selected = false,
                accentColor = colors.groupColor,
                accentBg = colors.groupBg,
                onClick = onOpenAreaPicker,
            )
            if (compactFilterBox && activeDni.isNotBlank()) {
                SiataCompactFilterBox(
                    options = viewModeOptions,
                    selectedValue = scheduleViewMode,
                    onSelect = onSelectViewMode,
                    labelPrefix = "Vista",
                    activeHighlight = scheduleViewMode == ScheduleViewMode.LISTA,
                    accentColor = if (useSiataWebColors) colors.siataTeal else colors.accent,
                    accentBg = colors.accentMuted,
                )
                SiataCompactFilterBox(
                    options = periodOptions,
                    selectedValue = scheduleMode,
                    onSelect = onSelectScheduleMode,
                    labelPrefix = "Periodo",
                    activeHighlight = scheduleMode == ScheduleMode.PRELIMINAR,
                    accentColor = colors.leaderColor,
                    accentBg = colors.leaderBg,
                )
            }
            if (activeDni.isNotBlank()) {
                QuickActionPill(
                    label = if (compactFilterBox) "" else "Actualizar",
                    icon = Icons.Rounded.Refresh,
                    selected = false,
                    accentColor = colors.accent,
                    accentBg = colors.accentMuted,
                    onClick = onRefreshCurrent,
                )
            }
        }

        SiataCollapsibleContent(
            visible = showCandidates,
            animationsEnabled = animationsEnabled,
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Spacer(modifier = Modifier.height(metrics.itemGap))
                HorizontalDivider(color = colors.border)
                Spacer(modifier = Modifier.height(metrics.itemGap))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = when {
                            isSearchingPersonal -> "BUSCANDO INTEGRANTES..."
                            searchErrorMessage != null -> "ERROR DE BÚSQUEDA"
                            else -> "INTEGRANTES (${searchCandidates.size})"
                        },
                        style = SiataText.MicroLabel,
                        color = colors.textMuted,
                    )
                    Text(
                        text = "Cerrar",
                        style = SiataText.TabularSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = colors.accent,
                        modifier = Modifier
                            .clip(RoundedCornerShape(metrics.smallRadius))
                            .clickable(onClick = onDismissCandidates)
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                when {
                    isSearchingPersonal -> {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 10.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = colors.accent,
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Consultando personal...",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary,
                            )
                        }
                    }
                    searchErrorMessage != null -> {
                        Text(
                            text = searchErrorMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.statusDanger,
                            modifier = Modifier.padding(vertical = 6.dp),
                        )
                    }
                    searchCandidates.isEmpty() -> {
                        Text(
                            text = "No se encontraron integrantes para \"$trimmed\".",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary,
                            modifier = Modifier.padding(vertical = 6.dp),
                        )
                    }
                    else -> {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            searchCandidates.take(12).forEach { person ->
                                PersonalCandidateRow(
                                    person = person,
                                    onClick = { onSelectCandidate(person) },
                                )
                            }
                            if (searchCandidates.size > 12) {
                                Text(
                                    text = "Mostrando 12 de ${searchCandidates.size} resultados. Refiná tu búsqueda.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.textMuted,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickActionPill(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    accentColor: Color,
    accentBg: Color,
    onClick: () -> Unit,
) {
    val colors = SiataTheme.colors
    val metrics = SiataTheme.metrics
    val shape = RoundedCornerShape(metrics.smallRadius)
    val bg = if (selected) accentBg else colors.surfaceSubtle
    val border = if (selected) accentColor else colors.border
    val fg = if (selected) accentColor else colors.textSecondary

    Row(
        modifier = Modifier
            .height(metrics.chipHeight)
            .clip(shape)
            .background(bg)
            .border(1.dp, border, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (selected) accentColor else colors.textMuted,
            modifier = Modifier.size(14.dp),
        )
        if (label.isNotEmpty()) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = fg,
                maxLines = 1,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PersonalCandidateRow(
    person: PersonalBe,
    onClick: () -> Unit,
) {
    val colors = SiataTheme.colors
    val metrics = SiataTheme.metrics
    val stripeColor = if (person.stLideGrpo) colors.leaderColor else colors.groupColor
    val dni = person.idEmpl?.trim().orEmpty()
    val fullName = person.vNombreCompleto?.trim()?.takeIf { it.isNotEmpty() }
        ?: listOfNotNull(
            person.deApelPate?.trim(),
            person.deApelMate?.trim(),
            person.deNomb?.trim(),
        ).filter { it.isNotEmpty() }.joinToString(" ").ifBlank { "Sin nombre" }

    val grupo = person.deGrpo?.trim().orEmpty()
    val area = person.deArea?.trim().orEmpty()
    val categoria = person.deCate?.trim().orEmpty()

    SiataAccentCard(
        accentColor = stripeColor,
        onClick = onClick,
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
                text = fullName,
                style = MaterialTheme.typography.titleSmall,
                color = colors.textPrimary,
                maxLines = 2,
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp),
            )

            if (dni.isNotEmpty()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Text(
                        text = dni,
                        style = SiataText.TabularSmall.copy(fontWeight = FontWeight.Bold),
                        color = colors.accent,
                    )
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = null,
                        tint = colors.textMuted,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
        }

        if (person.stLideGrpo || grupo.isNotEmpty() || area.isNotEmpty() || categoria.isNotEmpty()) {
            Spacer(modifier = Modifier.height(6.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                if (person.stLideGrpo) {
                    SiataStatusBadge(
                        label = "LÍDER",
                        foreground = colors.leaderColor,
                        background = colors.leaderBg,
                        showDot = true,
                    )
                }
                if (grupo.isNotEmpty()) {
                    CandidateTagPill(
                        label = "GRP: $grupo",
                        fg = colors.groupColor,
                        bg = colors.groupBg,
                        cornerRadius = metrics.smallRadius,
                    )
                }
                if (area.isNotEmpty()) {
                    CandidateTagPill(
                        label = area,
                        fg = colors.aircraftColor,
                        bg = colors.aircraftBg,
                        cornerRadius = metrics.smallRadius,
                    )
                }
                if (categoria.isNotEmpty()) {
                    CandidateTagPill(
                        label = categoria,
                        fg = colors.flightDeparture,
                        bg = colors.flightDepartureBg,
                        cornerRadius = metrics.smallRadius,
                    )
                }
            }
        }
    }
}

@Composable
private fun CandidateTagPill(
    label: String,
    fg: Color,
    bg: Color,
    cornerRadius: androidx.compose.ui.unit.Dp,
) {
    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = Modifier
            .clip(shape)
            .background(bg)
            .border(0.75.dp, fg.copy(alpha = 0.35f), shape)
            .padding(horizontal = 6.dp, vertical = 2.dp),
    ) {
        Text(
            text = label,
            style = SiataText.TabularSmall.copy(fontWeight = FontWeight.SemiBold),
            color = fg,
            maxLines = 2,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OperadorSummaryCard(
    operator: OperadorCab,
    operatorGrupo: String,
    operatorCategoria: String,
    isDniCopied: Boolean,
    onCopyDni: (String) -> Unit,
) {
    val colors = SiataTheme.colors
    val metrics = SiataTheme.metrics
    val isNarrow = SiataTheme.windowInfo.isNarrow
    val dni = operator.idEmpl?.trim().orEmpty()
    val cargoDisplay = listOfNotNull(
        operator.cargo?.trim()?.takeIf { it.isNotEmpty() },
        operatorCategoria.trim().takeIf {
            it.isNotEmpty() && !it.equals(operator.cargo?.trim(), ignoreCase = true)
        },
    ).joinToString(" · ").ifEmpty { "--" }

    SiataAccentCard(
        accentColor = colors.leaderColor,
        tintWash = colors.leaderBg,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp),
            ) {
                Text(
                    text = "INTEGRANTE TALMITA",
                    style = SiataText.MicroLabel,
                    color = colors.leaderColor,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = operator.nombre?.trim()?.takeIf { it.isNotEmpty() } ?: "Sin nombre",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.textPrimary,
                    maxLines = 2,
                )
            }

            if (dni.isNotEmpty()) {
                val shape = RoundedCornerShape(metrics.smallRadius)
                val pillBg = if (isDniCopied) colors.statusPositiveBg else colors.surfaceSubtle
                val pillBorder = if (isDniCopied) colors.statusPositive else colors.accent.copy(alpha = 0.55f)
                val pillFg = if (isDniCopied) colors.statusPositive else colors.accent

                Row(
                    modifier = Modifier
                        .clip(shape)
                        .background(pillBg)
                        .border(1.dp, pillBorder, shape)
                        .clickable { onCopyDni(dni) }
                        .padding(horizontal = 8.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Badge,
                        contentDescription = null,
                        tint = pillFg,
                        modifier = Modifier.size(14.dp),
                    )
                    Text(
                        text = dni,
                        style = SiataText.TabularSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (isDniCopied) colors.statusPositive else colors.textPrimary,
                    )
                    Icon(
                        imageVector = if (isDniCopied) Icons.Rounded.Check else Icons.Rounded.ContentCopy,
                        contentDescription = "Copiar DNI",
                        tint = if (isDniCopied) colors.statusPositive else colors.textMuted,
                        modifier = Modifier.size(13.dp),
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(metrics.itemGap))

        if (isNarrow) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                SiataDataField(
                    label = "GRUPO",
                    value = operatorGrupo.ifBlank { "--" },
                    valueColor = colors.groupColor,
                    labelColor = colors.groupColor,
                    badgeBg = colors.groupBg,
                    borderColor = colors.groupColor.copy(alpha = 0.4f),
                    modifier = Modifier.fillMaxWidth(),
                )
                SiataDataField(
                    label = "ÁREA",
                    value = operator.deArea?.trim()?.takeIf { it.isNotEmpty() } ?: "--",
                    valueColor = colors.aircraftColor,
                    labelColor = colors.aircraftColor,
                    badgeBg = colors.aircraftBg,
                    borderColor = colors.aircraftColor.copy(alpha = 0.4f),
                    modifier = Modifier.fillMaxWidth(),
                )
                SiataDataField(
                    label = "CARGO / CATEGORÍA",
                    value = cargoDisplay,
                    valueColor = colors.flightDeparture,
                    labelColor = colors.flightDeparture,
                    badgeBg = colors.flightDepartureBg,
                    borderColor = colors.flightDeparture.copy(alpha = 0.4f),
                    modifier = Modifier.fillMaxWidth(),
                )
                SiataDataField(
                    label = "LÍDER",
                    value = operator.lider?.trim()?.takeIf { it.isNotEmpty() } ?: "--",
                    valueColor = colors.leaderColor,
                    labelColor = colors.leaderColor,
                    badgeBg = colors.leaderBg,
                    borderColor = colors.leaderColor.copy(alpha = 0.4f),
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    SiataDataField(
                        label = "LIC. MTC",
                        value = operator.feVenLicMtc?.trim()?.takeIf { it.isNotEmpty() } ?: "--",
                        modifier = Modifier.weight(1f),
                    )
                    SiataDataField(
                        label = "FOTO LAP",
                        value = operator.feVenFotoLap?.trim()?.takeIf { it.isNotEmpty() } ?: "--",
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    SiataDataField(
                        label = "GRUPO",
                        value = operatorGrupo.ifBlank { "--" },
                        valueColor = colors.groupColor,
                        labelColor = colors.groupColor,
                        badgeBg = colors.groupBg,
                        borderColor = colors.groupColor.copy(alpha = 0.4f),
                        modifier = Modifier.weight(1f),
                    )
                    SiataDataField(
                        label = "ÁREA",
                        value = operator.deArea?.trim()?.takeIf { it.isNotEmpty() } ?: "--",
                        valueColor = colors.aircraftColor,
                        labelColor = colors.aircraftColor,
                        badgeBg = colors.aircraftBg,
                        borderColor = colors.aircraftColor.copy(alpha = 0.4f),
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    SiataDataField(
                        label = "CARGO / CATEGORÍA",
                        value = cargoDisplay,
                        valueColor = colors.flightDeparture,
                        labelColor = colors.flightDeparture,
                        badgeBg = colors.flightDepartureBg,
                        borderColor = colors.flightDeparture.copy(alpha = 0.4f),
                        modifier = Modifier.weight(1f),
                    )
                    SiataDataField(
                        label = "LÍDER",
                        value = operator.lider?.trim()?.takeIf { it.isNotEmpty() } ?: "--",
                        valueColor = colors.leaderColor,
                        labelColor = colors.leaderColor,
                        badgeBg = colors.leaderBg,
                        borderColor = colors.leaderColor.copy(alpha = 0.4f),
                        modifier = Modifier.weight(1f),
                    )
                }
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    SiataDataField(
                        label = "VENC. LIC. MTC",
                        value = operator.feVenLicMtc?.trim()?.takeIf { it.isNotEmpty() } ?: "--",
                        modifier = Modifier.weight(1f),
                    )
                    SiataDataField(
                        label = "VENC. FOTO LAP",
                        value = operator.feVenFotoLap?.trim()?.takeIf { it.isNotEmpty() } ?: "--",
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HoyHighlightCard(
    todayCell: CalendarioDiaBe,
    onOpenDaySummary: (CalendarioDiaBe) -> Unit,
) {
    val colors = SiataTheme.colors
    val metrics = SiataTheme.metrics
    val shiftKind = classifyShiftKind(todayCell)
    val palette = shiftPalette(shiftKind)
    val pillCode = resolveCellShiftPill(todayCell)
    val turno1 = todayCell.turno1?.trim().orEmpty()
    val turno2 = todayCell.turno2?.trim().orEmpty()
    val shiftTitle = todayCell.deTurno?.trim()?.takeIf { it.isNotEmpty() } ?: "Sin Turno"
    val dateLabel = parseTalmitaDate(todayCell.feCale)?.let { d ->
        d.format(DateTimeFormatter.ofPattern("EEE dd MMM yyyy", Locale("es", "PE"))).uppercase()
    } ?: todayCell.feCale?.trim().orEmpty()

    SiataAccentCard(
        accentColor = palette.fg,
        tintWash = palette.bg,
        highlighted = true,
        onClick = { onOpenDaySummary(todayCell) },
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.weight(1f),
            ) {
                SiataStatusBadge(
                    label = "HOY",
                    foreground = colors.accent,
                    background = colors.accentMuted,
                    showDot = true,
                )
                if (dateLabel.isNotEmpty()) {
                    Text(
                        text = dateLabel,
                        style = SiataText.TabularSmall,
                        color = colors.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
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

        Spacer(modifier = Modifier.height(metrics.itemGap))

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Column(modifier = Modifier.padding(end = 8.dp)) {
                Text(
                    text = shiftTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.textPrimary,
                )
                val timeDisplay = listOf(turno1, turno2).filter { it.isNotEmpty() }.joinToString(" · ")
                if (timeDisplay.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = timeDisplay,
                        style = SiataText.TabularTime,
                        color = palette.fg,
                    )
                }
            }

            val btnShape = RoundedCornerShape(metrics.smallRadius)
            Row(
                modifier = Modifier
                    .clip(btnShape)
                    .background(colors.accent)
                    .clickable { onOpenDaySummary(todayCell) }
                    .padding(horizontal = 10.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.FactCheck,
                    contentDescription = null,
                    tint = colors.onAccent,
                    modifier = Modifier.size(15.dp),
                )
                Text(
                    text = "Resumen del Día",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.onAccent,
                )
            }
        }

        val marcaColor = iconSemanticColor(todayCell.marcaIcon)
        val heColor = iconSemanticColor(todayCell.heIcon)
        val valColor = iconSemanticColor(todayCell.valIcon)
        val hasHe = (todayCell.idHorExtr ?: 0) > 0 || heColor != null || valColor != null

        if (marcaColor != null || hasHe) {
            Spacer(modifier = Modifier.height(metrics.itemGap))
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                if (marcaColor != null) {
                    val isIncons = todayCell.marcaIcon?.contains("red", ignoreCase = true) == true
                    HoyIndicatorChip(
                        label = if (isIncons) "Marcación observada" else "Marcación OK",
                        dotColor = marcaColor,
                    )
                }
                if (hasHe) {
                    HoyIndicatorChip(
                        label = if ((todayCell.idHorExtr ?: 0) > 0) "HE #${todayCell.idHorExtr}" else "HE registrada",
                        dotColor = heColor ?: valColor ?: colors.remarkColor,
                    )
                }
            }
        }
    }
}

@Composable
private fun HoyIndicatorChip(
    label: String,
    dotColor: Color,
) {
    val colors = SiataTheme.colors
    val metrics = SiataTheme.metrics
    val shape = RoundedCornerShape(metrics.smallRadius)
    Row(
        modifier = Modifier
            .clip(shape)
            .background(colors.surfaceSubtle)
            .border(1.dp, colors.border, shape)
            .padding(horizontal = 7.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(dotColor),
        )
        Text(
            text = label,
            style = SiataText.TabularSmall,
            color = colors.textSecondary,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MonthlyCalendarCard(
    scheduleMode: ScheduleMode,
    scheduleViewMode: ScheduleViewMode,
    monthHeaderTitle: String,
    contmes: Int,
    weekdayHeaders: List<String>,
    calendarDays: List<CalendarioDiaBe>,
    isLoading: Boolean,
    errorMessage: String?,
    onSelectMode: (ScheduleMode) -> Unit,
    onSelectViewMode: (ScheduleViewMode) -> Unit,
    onStepMonth: (Int) -> Unit,
    onResetMonth: () -> Unit,
    onDayClick: (CalendarioDiaBe) -> Unit,
) {
    val colors = SiataTheme.colors
    val metrics = SiataTheme.metrics
    val compactFilterBox = SiataTheme.compactFilterBox
    val useSiataWebColors = SiataTheme.useSiataWebColors
    val today = LocalDate.now()

    SiataSurfaceCard {
        if (!compactFilterBox) {
            ScheduleSegmentedBar(
                selected = scheduleMode,
                onSelect = onSelectMode,
            )

            Spacer(modifier = Modifier.height(metrics.itemGap))
        }

        // Month stepper bar (Talmita SIATA Navy/Green header when useSiataWebColors = true)
        val headerShape = RoundedCornerShape(metrics.smallRadius)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .then(
                    if (useSiataWebColors) {
                        Modifier
                            .clip(headerShape)
                            .background(colors.siataNavy)
                            .padding(horizontal = 6.dp, vertical = 5.dp)
                    } else {
                        Modifier
                    },
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            CalendarStepButton(
                icon = Icons.Rounded.ChevronLeft,
                contentDescription = "Mes anterior",
                onClick = { onStepMonth(-1) },
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(horizontal = 4.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.CalendarMonth,
                    contentDescription = null,
                    tint = if (useSiataWebColors) Color.White else colors.accent,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = monthHeaderTitle,
                    style = SiataText.TabularCode,
                    color = if (useSiataWebColors) Color.White else colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (scheduleMode == ScheduleMode.PRELIMINAR && compactFilterBox) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(colors.siataBannerGreen)
                            .padding(horizontal = 5.dp, vertical = 1.dp),
                    ) {
                        Text(
                            text = "PRELIM.",
                            style = SiataText.MicroLabel.copy(fontSize = 9.sp),
                            color = Color.White,
                        )
                    }
                }
                if (contmes != 0) {
                    val resetShape = RoundedCornerShape(metrics.smallRadius)
                    Row(
                        modifier = Modifier
                            .clip(resetShape)
                            .background(if (useSiataWebColors) colors.siataBannerGreen else colors.accentMuted)
                            .border(
                                1.dp,
                                if (useSiataWebColors) colors.siataGridBorder else colors.accent.copy(alpha = 0.5f),
                                resetShape,
                            )
                            .clickable(onClick = onResetMonth)
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Today,
                            contentDescription = "Volver al actual",
                            tint = if (useSiataWebColors) Color.White else colors.accent,
                            modifier = Modifier.size(12.dp),
                        )
                        Text(
                            text = "Hoy",
                            style = SiataText.MicroLabel,
                            color = if (useSiataWebColors) Color.White else colors.accent,
                        )
                    }
                }
            }

            CalendarStepButton(
                icon = Icons.Rounded.ChevronRight,
                contentDescription = "Mes siguiente",
                onClick = { onStepMonth(1) },
            )
        }

        if (!compactFilterBox) {
            Spacer(modifier = Modifier.height(metrics.itemGap))

            // Dual View Toggle: Calendario vs Lista Detallada
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                ViewModePill(
                    label = ScheduleViewMode.CALENDARIO.label,
                    icon = Icons.Rounded.GridView,
                    selected = scheduleViewMode == ScheduleViewMode.CALENDARIO,
                    onClick = { onSelectViewMode(ScheduleViewMode.CALENDARIO) },
                )
                ViewModePill(
                    label = ScheduleViewMode.LISTA.label,
                    icon = Icons.AutoMirrored.Rounded.ViewList,
                    selected = scheduleViewMode == ScheduleViewMode.LISTA,
                    onClick = { onSelectViewMode(ScheduleViewMode.LISTA) },
                )
            }
        }

        Spacer(modifier = Modifier.height(metrics.itemGap))

        when {
            isLoading -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(260.dp),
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
                            text = "Cargando horario...",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary,
                        )
                    }
                }
            }
            errorMessage != null && calendarDays.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 20.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = errorMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary,
                        textAlign = TextAlign.Center,
                    )
                }
            }
            calendarDays.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 20.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "Sin datos de calendario disponibles.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary,
                    )
                }
            }
            scheduleViewMode == ScheduleViewMode.CALENDARIO -> {
                // 7-column weekday header row derived from feCale
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(metrics.smallRadius))
                        .background(if (useSiataWebColors) colors.siataGridHeader else colors.surfaceSubtle)
                        .then(
                            if (useSiataWebColors) {
                                Modifier.border(
                                    1.dp,
                                    colors.siataGridBorder,
                                    RoundedCornerShape(metrics.smallRadius),
                                )
                            } else {
                                Modifier
                            },
                        )
                        .padding(vertical = 5.dp),
                ) {
                    weekdayHeaders.forEach { header ->
                        Text(
                            text = header,
                            style = SiataText.MicroLabel,
                            color = if (useSiataWebColors) colors.siataGridHeaderText else colors.textMuted,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                val rows = calendarDays.chunked(7)
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    rows.forEach { week ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            for (col in 0 until 7) {
                                val cell = week.getOrNull(col)
                                if (cell != null) {
                                    CalendarDayCell(
                                        cell = cell,
                                        today = today,
                                        onClick = { onDayClick(cell) },
                                        modifier = Modifier.weight(1f),
                                    )
                                } else {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }
            else -> {
                val displayDays = calendarDays.filter { it.otroMes != -1 }.ifEmpty { calendarDays }
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    displayDays.forEachIndexed { index, cell ->
                        DetailedScheduleDayRow(
                            cell = cell,
                            today = today,
                            alternateRow = index % 2 == 1,
                            onClick = { onDayClick(cell) },
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(metrics.itemGap))
        HorizontalDivider(color = colors.border)
        Spacer(modifier = Modifier.height(8.dp))

        CalendarLegendStrip()
    }
}

@Composable
private fun ViewModePill(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val colors = SiataTheme.colors
    val metrics = SiataTheme.metrics
    val shape = RoundedCornerShape(metrics.smallRadius)
    val bg = if (selected) colors.accentMuted else colors.surfaceSubtle
    val border = if (selected) colors.accent else colors.border
    val fg = if (selected) colors.accent else colors.textSecondary

    Row(
        modifier = Modifier
            .height(metrics.chipHeight)
            .clip(shape)
            .background(bg)
            .border(1.dp, border, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = fg,
            modifier = Modifier.size(14.dp),
        )
        if (label.isNotEmpty()) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = fg,
                maxLines = 1,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DetailedScheduleDayRow(
    cell: CalendarioDiaBe,
    today: LocalDate,
    alternateRow: Boolean,
    onClick: () -> Unit,
) {
    val colors = SiataTheme.colors
    val metrics = SiataTheme.metrics
    val useSiataWebColors = SiataTheme.useSiataWebColors
    val parsedDate = parseTalmitaDate(cell.feCale)
    val isToday = cell.hoy == 1 || (parsedDate == today && cell.otroMes != -1)
    val shiftKind = classifyShiftKind(cell)
    val palette = shiftPalette(shiftKind)
    val pillCode = resolveCellShiftPill(cell)

    val rowTint = siataRowColors(
        styleRow = null,
        colors = colors,
        useSiataWebColors = useSiataWebColors,
        alternateRow = alternateRow,
    )

    val dayName = parsedDate?.let { shortSpanishWeekday(it.dayOfWeek) } ?: "--"
    val fullDate = cell.feCale?.trim()?.takeIf { it.isNotEmpty() } ?: "--"
    val shiftTitle = cell.deTurno?.trim()?.takeIf { it.isNotEmpty() } ?: "Sin Turno"
    val hoursText = listOfNotNull(
        cell.turno1?.trim()?.takeIf { it.isNotEmpty() },
        cell.turno2?.trim()?.takeIf { it.isNotEmpty() },
    ).joinToString(" · ").ifEmpty {
        cell.turno?.trim()?.takeIf { it.isNotEmpty() } ?: "Sin horario asignado"
    }

    val marcaColor = iconSemanticColor(cell.marcaIcon)
    val heColor = iconSemanticColor(cell.heIcon)
    val valColor = iconSemanticColor(cell.valIcon)
    val hasHe = (cell.idHorExtr ?: 0) > 0 || heColor != null || valColor != null
    val isIncons = cell.marcaIcon?.contains("red", ignoreCase = true) == true
    val stripeColor = when {
        isToday -> colors.accent
        isIncons && useSiataWebColors -> colors.siataAlertRed
        else -> palette.fg
    }
    val rowBg = if (isToday) {
        palette.bg
    } else {
        rowTint.containerColor
    }

    SiataAccentCard(
        accentColor = stripeColor,
        tintWash = rowBg,
        highlighted = isToday,
        onClick = onClick,
        stripeWidth = 4.5.dp,
        contentPaddingHorizontal = 10.dp,
        contentPaddingVertical = 8.dp,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.weight(1f),
            ) {
                Text(
                    text = "$dayName $fullDate",
                    style = SiataText.TabularSmall.copy(fontWeight = FontWeight.Bold),
                    color = if (isToday) colors.accent else rowTint.primaryText,
                    maxLines = 1,
                )
                if (isToday) {
                    SiataStatusBadge(
                        label = "HOY",
                        foreground = colors.accent,
                        background = colors.accentMuted,
                        showDot = true,
                    )
                }
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(metrics.smallRadius))
                    .background(palette.bg)
                    .border(1.dp, palette.border, RoundedCornerShape(metrics.smallRadius))
                    .padding(horizontal = 7.dp, vertical = 2.dp),
            ) {
                Text(
                    text = pillCode,
                    style = SiataText.MicroLabel,
                    color = palette.fg,
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp),
            ) {
                Text(
                    text = shiftTitle,
                    style = MaterialTheme.typography.titleSmall,
                    color = rowTint.primaryText,
                )
                Text(
                    text = hoursText,
                    style = SiataText.TabularSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = palette.fg,
                )
            }

            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = "Ver detalle",
                tint = rowTint.secondaryText,
                modifier = Modifier.size(16.dp),
            )
        }

        if (marcaColor != null || hasHe) {
            Spacer(modifier = Modifier.height(6.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                if (marcaColor != null) {
                    HoyIndicatorChip(
                        label = if (isIncons) "Marcación obs." else "Marcación OK",
                        dotColor = marcaColor,
                    )
                }
                if (hasHe) {
                    HoyIndicatorChip(
                        label = if ((cell.idHorExtr ?: 0) > 0) "HE #${cell.idHorExtr}" else "HE",
                        dotColor = heColor ?: valColor ?: colors.remarkColor,
                    )
                }
            }
        }
    }
}

@Composable
private fun CalendarStepButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
) {
    val colors = SiataTheme.colors
    val metrics = SiataTheme.metrics
    val shape = RoundedCornerShape(metrics.smallRadius)
    Box(
        modifier = Modifier
            .size(32.dp)
            .clip(shape)
            .background(colors.surfaceSubtle)
            .border(1.dp, colors.border, shape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = colors.textPrimary,
            modifier = Modifier.size(18.dp),
        )
    }
}

@Composable
private fun ScheduleSegmentedBar(
    selected: ScheduleMode,
    onSelect: (ScheduleMode) -> Unit,
) {
    val colors = SiataTheme.colors
    val metrics = SiataTheme.metrics
    val animationsEnabled = SiataTheme.animationsEnabled
    val trackShape = RoundedCornerShape(metrics.cornerRadius)
    val thumbShape = RoundedCornerShape(metrics.smallRadius)
    val barHeight = if (metrics.isCompact) 36.dp else 40.dp

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .height(barHeight)
            .clip(trackShape)
            .background(colors.surfaceSubtle)
            .border(metrics.borderWidth, colors.border, trackShape)
            .padding(3.dp),
    ) {
        val segmentWidth = maxWidth / 2
        val targetOffset = if (selected == ScheduleMode.ACTUAL) 0.dp else segmentWidth
        val thumbOffset by if (animationsEnabled) {
            animateDpAsState(targetOffset, tween(180), label = "schedModeThumb")
        } else {
            rememberUpdatedState(targetOffset)
        }

        Box(
            modifier = Modifier
                .offset(x = thumbOffset)
                .width(segmentWidth)
                .fillMaxHeight()
                .clip(thumbShape)
                .background(colors.accentMuted)
                .border(1.dp, colors.accent.copy(alpha = 0.55f), thumbShape),
        )

        Row(modifier = Modifier.fillMaxWidth().fillMaxHeight()) {
            ScheduleMode.entries.forEach { mode ->
                val isSelected = mode == selected
                val textColor by if (animationsEnabled) {
                    animateColorAsState(
                        if (isSelected) colors.accent else colors.textSecondary,
                        tween(160),
                        label = "schedModeText",
                    )
                } else {
                    rememberUpdatedState(if (isSelected) colors.accent else colors.textSecondary)
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(thumbShape)
                        .clickable { onSelect(mode) },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = mode.label,
                        style = MaterialTheme.typography.labelLarge,
                        color = textColor,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
private fun CalendarDayCell(
    cell: CalendarioDiaBe,
    today: LocalDate,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = SiataTheme.colors
    val metrics = SiataTheme.metrics
    val isNarrow = SiataTheme.windowInfo.isNarrow
    val useSiataWebColors = SiataTheme.useSiataWebColors
    val isOtroMes = cell.otroMes == -1
    val parsedDate = parseTalmitaDate(cell.feCale)
    val isToday = cell.hoy == 1 || (parsedDate == today && !isOtroMes)
    val shiftKind = classifyShiftKind(cell)
    val palette = shiftPalette(shiftKind)
    val pillText = resolveCellShiftPill(cell)

    val marcaDot = iconSemanticColor(cell.marcaIcon)
    val heDot = iconSemanticColor(cell.heIcon) ?: if ((cell.idHorExtr ?: 0) > 0) colors.remarkColor else null
    val valDot = iconSemanticColor(cell.valIcon)

    val shape = RoundedCornerShape(metrics.smallRadius)
    val cellBg = when {
        isToday -> colors.accentMuted
        isOtroMes -> colors.surfaceSubtle.copy(alpha = 0.45f)
        useSiataWebColors && shiftKind == ShiftVisualKind.DESCANSO -> colors.siataGridAltRow
        else -> colors.surfaceSubtle
    }
    val cellBorderColor = when {
        isToday -> colors.accent
        useSiataWebColors -> colors.siataGridBorder.copy(alpha = 0.55f)
        else -> colors.border
    }
    val cellBorderWidth = if (isToday) 1.5.dp else 0.75.dp
    val dayNumber = cell.dia?.trim()?.takeIf { it.isNotEmpty() }
        ?: parsedDate?.dayOfMonth?.toString()?.padStart(2, '0')
        ?: "--"

    Column(
        modifier = modifier
            .height(if (isNarrow || metrics.isCompact) 54.dp else 60.dp)
            .alpha(if (isOtroMes) 0.42f else 1f)
            .clip(shape)
            .background(cellBg)
            .border(cellBorderWidth, cellBorderColor, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = if (isNarrow) 2.dp else 3.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = dayNumber,
            style = SiataText.TabularSmall.copy(
                fontSize = if (isNarrow) 10.sp else 10.5.sp,
                fontWeight = if (isToday) FontWeight.ExtraBold else FontWeight.SemiBold,
            ),
            color = if (isToday) colors.accent else colors.textPrimary,
            maxLines = 1,
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(4.dp))
                .background(palette.bg)
                .border(0.7.dp, palette.border, RoundedCornerShape(4.dp))
                .padding(vertical = 2.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = pillText,
                style = SiataText.MicroLabel.copy(
                    fontSize = if (isNarrow) 8.5.sp else 9.5.sp,
                    letterSpacing = 0.2.sp,
                ),
                color = palette.fg,
                maxLines = 1,
                overflow = TextOverflow.Clip,
            )
        }

        // Status dots row (marcaIcon, heIcon, valIcon)
        Row(
            modifier = Modifier.height(6.dp),
            horizontalArrangement = Arrangement.spacedBy(3.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (marcaDot != null) {
                Box(
                    modifier = Modifier
                        .size(5.dp)
                        .clip(CircleShape)
                        .background(marcaDot),
                )
            }
            if (heDot != null) {
                Box(
                    modifier = Modifier
                        .size(5.dp)
                        .clip(CircleShape)
                        .background(heDot),
                )
            }
            if (valDot != null) {
                Box(
                    modifier = Modifier
                        .size(5.dp)
                        .clip(CircleShape)
                        .background(valDot),
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CalendarLegendStrip() {
    val colors = SiataTheme.colors
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = "LEYENDA DE TURNOS",
            style = SiataText.MicroLabel,
            color = colors.textMuted,
        )
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            LegendPill("DI", "Día", shiftPalette(ShiftVisualKind.DIA))
            LegendPill("TA", "Tarde", shiftPalette(ShiftVisualKind.TARDE))
            LegendPill("NO", "Noche", shiftPalette(ShiftVisualKind.NOCHE))
            LegendPill("DE", "Descanso", shiftPalette(ShiftVisualKind.DESCANSO))
            LegendPill("V1/V2", "Volante", shiftPalette(ShiftVisualKind.VOLANTE))
            LegendDot("Marca OK", colors.statusPositive)
            LegendDot(
                "Obs.",
                if (SiataTheme.useSiataWebColors) colors.siataAlertRed else colors.statusDanger,
            )
            LegendDot("HE", colors.remarkColor)
        }
    }
}

@Composable
private fun LegendPill(code: String, label: String, palette: ShiftPaletteColors) {
    val colors = SiataTheme.colors
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(4.dp))
                .background(palette.bg)
                .border(0.7.dp, palette.border, RoundedCornerShape(4.dp))
                .padding(horizontal = 5.dp, vertical = 1.dp),
        ) {
            Text(
                text = code,
                style = SiataText.MicroLabel.copy(fontSize = 9.sp),
                color = palette.fg,
            )
        }
        Text(
            text = label,
            style = SiataText.TabularSmall.copy(fontSize = 10.sp),
            color = colors.textSecondary,
        )
    }
}

@Composable
private fun LegendDot(label: String, color: Color) {
    val colors = SiataTheme.colors
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(color),
        )
        Text(
            text = label,
            style = SiataText.TabularSmall.copy(fontSize = 10.sp),
            color = colors.textSecondary,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CursosSectionCard(
    expanded: Boolean,
    selectedTab: CoursesTab,
    isLoading: Boolean,
    errorMessage: String?,
    historial: List<CursoTalmitaBe>,
    programados: List<CursoTalmitaBe>,
    onToggleExpanded: () -> Unit,
    onSelectTab: (CoursesTab) -> Unit,
) {
    val colors = SiataTheme.colors
    val metrics = SiataTheme.metrics
    val animationsEnabled = SiataTheme.animationsEnabled
    val totalCount = historial.size + programados.size
    val chevronRotation by if (animationsEnabled) {
        animateFloatAsState(if (expanded) 180f else 0f, tween(180), label = "coursesChevron")
    } else {
        rememberUpdatedState(if (expanded) 180f else 0f)
    }

    SiataSurfaceCard {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onToggleExpanded),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.weight(1f),
            ) {
                Icon(
                    imageVector = Icons.Rounded.School,
                    contentDescription = null,
                    tint = colors.accent,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = "CURSOS Y CERTIFICACIONES",
                    style = SiataText.MicroLabel,
                    color = colors.textPrimary,
                )
                Text(
                    text = totalCount.toString(),
                    style = SiataText.TabularSmall,
                    color = colors.accent,
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(colors.accentMuted)
                        .padding(horizontal = 5.dp, vertical = 1.dp),
                )
            }

            Icon(
                imageVector = Icons.Rounded.ExpandMore,
                contentDescription = if (expanded) "Contraer" else "Expandir",
                tint = colors.textMuted,
                modifier = Modifier
                    .size(18.dp)
                    .rotate(chevronRotation),
            )
        }

        SiataCollapsibleContent(
            visible = expanded,
            animationsEnabled = animationsEnabled,
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Spacer(modifier = Modifier.height(metrics.itemGap))

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(metrics.itemGap),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    SiataQuickFilterChip(
                        label = CoursesTab.HISTORIAL.label,
                        selected = selectedTab == CoursesTab.HISTORIAL,
                        count = historial.size,
                        onClick = { onSelectTab(CoursesTab.HISTORIAL) },
                    )
                    SiataQuickFilterChip(
                        label = CoursesTab.PROGRAMADOS.label,
                        selected = selectedTab == CoursesTab.PROGRAMADOS,
                        count = programados.size,
                        onClick = { onSelectTab(CoursesTab.PROGRAMADOS) },
                    )
                }

                Spacer(modifier = Modifier.height(metrics.itemGap))

                when {
                    isLoading -> {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = colors.accent,
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Cargando cursos...",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary,
                            )
                        }
                    }
                    errorMessage != null && historial.isEmpty() && programados.isEmpty() -> {
                        Text(
                            text = errorMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.statusDanger,
                        )
                    }
                    else -> {
                        val activeList = when (selectedTab) {
                            CoursesTab.HISTORIAL -> historial
                            CoursesTab.PROGRAMADOS -> programados
                        }
                        if (activeList.isEmpty()) {
                            Text(
                                text = if (selectedTab == CoursesTab.HISTORIAL) {
                                    "Sin historial de cursos registrado."
                                } else {
                                    "Sin cursos programados."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary,
                                modifier = Modifier.padding(vertical = 6.dp),
                            )
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                activeList.forEach { curso ->
                                    CourseItemRow(
                                        curso = curso,
                                        isProgramado = selectedTab == CoursesTab.PROGRAMADOS,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CourseItemRow(
    curso: CursoTalmitaBe,
    isProgramado: Boolean,
) {
    val colors = SiataTheme.colors
    val metrics = SiataTheme.metrics
    val abrev = curso.abrev?.trim()?.takeIf { it.isNotEmpty() }
        ?: curso.codigo?.trim()?.takeIf { it.isNotEmpty() }
        ?: "CURSO"
    val desc = curso.descripcion?.trim()?.takeIf { it.isNotEmpty() } ?: "Sin descripción"
    val estado = curso.estado?.trim().orEmpty()
    val parsedColor = curso.color.parseSiataCssColor()
    val estadoFg = when {
        estado.contains("VIGENTE", ignoreCase = true) -> colors.statusPositive
        estado.contains("VENC", ignoreCase = true) || estado.contains("CADUC", ignoreCase = true) ->
            colors.statusDanger
        parsedColor != null -> parsedColor
        else -> colors.statusInfo
    }
    val estadoBg = when {
        estado.contains("VIGENTE", ignoreCase = true) -> colors.statusPositiveBg
        estado.contains("VENC", ignoreCase = true) || estado.contains("CADUC", ignoreCase = true) ->
            colors.statusDangerBg
        else -> estadoFg.copy(alpha = if (colors.isLight) 0.14f else 0.18f)
    }

    SiataAccentCard(
        accentColor = if (estado.isNotEmpty()) estadoFg else colors.accent,
        stripeWidth = 3.5.dp,
        contentPaddingHorizontal = 10.dp,
        contentPaddingVertical = 8.dp,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.weight(1f),
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(colors.accentMuted)
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                ) {
                    Text(
                        text = abrev,
                        style = SiataText.MicroLabel,
                        color = colors.accent,
                        maxLines = 1,
                    )
                }
                if (curso.tipo?.isNotBlank() == true) {
                    Text(
                        text = curso.tipo.trim(),
                        style = SiataText.MicroLabel,
                        color = colors.textMuted,
                        maxLines = 1,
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

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = desc,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
            color = colors.textPrimary,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis,
        )

        Spacer(modifier = Modifier.height(4.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            val dateText = if (isProgramado) {
                listOfNotNull(
                    curso.fecDictadoProgramado?.trim()?.takeIf { it.isNotEmpty() },
                    curso.ubicacion?.trim()?.takeIf { it.isNotEmpty() },
                ).joinToString(" · ")
            } else {
                val start = curso.sFecDictado?.trim().orEmpty()
                val end = curso.sFecVencimiento?.trim().orEmpty()
                when {
                    start.isNotEmpty() && end.isNotEmpty() -> "$start – $end"
                    start.isNotEmpty() -> start
                    end.isNotEmpty() -> "Vence: $end"
                    else -> ""
                }
            }
            Text(
                text = dateText.ifEmpty { "--" },
                style = SiataText.TabularSmall,
                color = colors.textSecondary,
                maxLines = 2,
                modifier = Modifier.weight(1f),
            )

            val promedio = curso.promedio?.trim()?.takeIf { it.isNotEmpty() }
            if (promedio != null) {
                Text(
                    text = "Nota: $promedio",
                    style = SiataText.TabularSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.textPrimary,
                )
            }
        }
    }
}

@Composable
private fun SiataCollapsibleContent(
    visible: Boolean,
    animationsEnabled: Boolean,
    content: @Composable () -> Unit,
) {
    if (animationsEnabled) {
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(tween(150)) + expandVertically(),
            exit = fadeOut(tween(120)) + shrinkVertically(),
        ) {
            content()
        }
    } else if (visible) {
        content()
    }
}
