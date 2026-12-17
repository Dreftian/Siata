package com.siata.app.feature.person

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.siata.app.core.designsystem.SiataAccentCard
import com.siata.app.core.designsystem.SiataDataField
import com.siata.app.core.designsystem.SiataRowTint
import com.siata.app.core.designsystem.SiataSearchField
import com.siata.app.core.designsystem.SiataStatusBadge
import com.siata.app.core.designsystem.SiataText
import com.siata.app.core.designsystem.SiataTheme
import com.siata.app.core.designsystem.siataRowColors
import com.siata.app.core.model.formatMsJsonDate
import com.siata.app.core.model.parseSiataCssColor

@Composable
fun PersonKpiStrip(
    kpis: RosterKpis,
    modifier: Modifier = Modifier,
) {
    val colors = SiataTheme.colors
    val metrics = SiataTheme.metrics
    val useSiataWebColors = SiataTheme.useSiataWebColors
    val isNarrow = SiataTheme.windowInfo.isNarrow
    val shape = RoundedCornerShape(metrics.cornerRadius)
    val verticalPad = if (metrics.isCompact) 7.dp else 9.dp
    val col3Color = if (useSiataWebColors) colors.siataAlertRed else colors.statusWarning
    val col4Color = if (useSiataWebColors) colors.siataAlertRed else colors.statusDanger

    if (isNarrow) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .clip(shape)
                .background(colors.surface)
                .border(metrics.borderWidth, colors.border, shape),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = verticalPad),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                KpiColumn(
                    label = kpis.col1Label,
                    value = kpis.col1Value,
                    valueColor = colors.textPrimary,
                    modifier = Modifier.weight(1f),
                )
                KpiDivider()
                KpiColumn(
                    label = kpis.col2Label,
                    value = kpis.col2Value,
                    valueColor = colors.statusPositive,
                    modifier = Modifier.weight(1f),
                )
            }
            HorizontalDivider(color = colors.border, thickness = 0.75.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = verticalPad),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                KpiColumn(
                    label = kpis.col3Label,
                    value = kpis.col3Value,
                    valueColor = col3Color,
                    modifier = Modifier.weight(1f),
                )
                KpiDivider()
                KpiColumn(
                    label = kpis.col4Label,
                    value = kpis.col4Value,
                    valueColor = col4Color,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    } else {
        Row(
            modifier = modifier
                .fillMaxWidth()
                .clip(shape)
                .background(colors.surface)
                .border(metrics.borderWidth, colors.border, shape)
                .padding(vertical = verticalPad),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            KpiColumn(
                label = kpis.col1Label,
                value = kpis.col1Value,
                valueColor = colors.textPrimary,
                modifier = Modifier.weight(1f),
            )
            KpiDivider()
            KpiColumn(
                label = kpis.col2Label,
                value = kpis.col2Value,
                valueColor = colors.statusPositive,
                modifier = Modifier.weight(1f),
            )
            KpiDivider()
            KpiColumn(
                label = kpis.col3Label,
                value = kpis.col3Value,
                valueColor = col3Color,
                modifier = Modifier.weight(1f),
            )
            KpiDivider()
            KpiColumn(
                label = kpis.col4Label,
                value = kpis.col4Value,
                valueColor = col4Color,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PersonInlineKpiBar(
    kpis: RosterKpis,
    modifier: Modifier = Modifier,
) {
    val colors = SiataTheme.colors
    val useSiataWebColors = SiataTheme.useSiataWebColors
    val alertColor = if (useSiataWebColors) colors.siataAlertRed else colors.statusDanger
    val warnColor = if (useSiataWebColors) colors.siataAlertRed else colors.statusWarning

    FlowRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        InlineKpiBadge(
            label = kpis.col1Label,
            value = kpis.col1Value,
            fg = colors.textPrimary,
            bg = colors.surfaceSubtle,
            border = colors.border,
        )
        InlineKpiBadge(
            label = kpis.col2Label,
            value = kpis.col2Value,
            fg = colors.statusPositive,
            bg = colors.statusPositiveBg,
            border = colors.statusPositive.copy(alpha = 0.35f),
        )
        InlineKpiBadge(
            label = kpis.col3Label,
            value = kpis.col3Value,
            fg = warnColor,
            bg = if (useSiataWebColors) warnColor.copy(alpha = 0.13f) else colors.statusWarningBg,
            border = warnColor.copy(alpha = 0.35f),
        )
        InlineKpiBadge(
            label = kpis.col4Label,
            value = kpis.col4Value,
            fg = alertColor,
            bg = if (useSiataWebColors) alertColor.copy(alpha = 0.13f) else colors.statusDangerBg,
            border = alertColor.copy(alpha = 0.35f),
        )
    }
}

@Composable
private fun InlineKpiBadge(
    label: String,
    value: Int,
    fg: Color,
    bg: Color,
    border: Color,
) {
    val metrics = SiataTheme.metrics
    val shape = RoundedCornerShape(metrics.smallRadius)
    Row(
        modifier = Modifier
            .clip(shape)
            .background(bg)
            .border(0.75.dp, border, shape)
            .padding(horizontal = 7.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = label.uppercase(),
            style = SiataText.MicroLabel,
            color = fg.copy(alpha = 0.85f),
            maxLines = 1,
        )
        Text(
            text = value.toString(),
            style = SiataText.TabularSmall.copy(fontWeight = FontWeight.Bold),
            color = fg,
            maxLines = 1,
        )
    }
}

@Composable
private fun KpiColumn(
    label: String,
    value: Int,
    valueColor: Color,
    modifier: Modifier = Modifier,
) {
    val colors = SiataTheme.colors
    Column(
        modifier = modifier.padding(horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = value.toString(),
            style = SiataText.TabularCode.copy(fontWeight = FontWeight.Bold),
            color = valueColor,
            maxLines = 1,
        )
        Spacer(modifier = Modifier.height(1.dp))
        Text(
            text = label.uppercase(),
            style = SiataText.MicroLabel,
            color = colors.textMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun KpiDivider() {
    Box(
        modifier = Modifier
            .width(1.dp)
            .height(24.dp)
            .background(SiataTheme.colors.border),
    )
}

@Composable
fun PersonalSearchCard(
    item: SearchPersonItem,
    expanded: Boolean,
    isDniCopied: Boolean,
    onCopyDni: (String) -> Unit,
    onOpenSchedule: (String) -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    alternateRow: Boolean = false,
) {
    val colors = SiataTheme.colors
    val metrics = SiataTheme.metrics
    val animationsEnabled = SiataTheme.animationsEnabled
    val useSiataWebColors = SiataTheme.useSiataWebColors
    val isNarrow = SiataTheme.windowInfo.isNarrow
    val p = item.raw

    val chevronRotation by if (animationsEnabled) {
        animateFloatAsState(if (expanded) 180f else 0f, tween(180), label = "searchChevron")
    } else {
        rememberUpdatedState(if (expanded) 180f else 0f)
    }

    val inactiveColor = if (useSiataWebColors) colors.siataAlertRed else colors.statusDanger
    val statusFg = if (p.stEmpl) colors.statusPositive else inactiveColor
    val statusBg = if (p.stEmpl) colors.statusPositiveBg else inactiveColor.copy(alpha = 0.14f)
    val statusLabel = if (p.stEmpl) "ACTIVO" else "INACTIVO"
    val stripeColor = if (p.stLideGrpo && p.stEmpl) colors.leaderColor else statusFg
    val tintWash = when {
        p.stLideGrpo -> colors.leaderColor
        !p.stEmpl -> inactiveColor
        else -> null
    }

    val rowTint = if (useSiataWebColors) {
        siataRowColors(
            styleRow = tintWash,
            colors = colors,
            useSiataWebColors = true,
            alternateRow = alternateRow,
        ).copy(stripeColor = stripeColor)
    } else {
        null
    }

    val primaryTextColor = rowTint?.primaryText ?: colors.textPrimary
    val mutedTextColor = rowTint?.secondaryText ?: colors.textMuted

    PersonRowCardContainer(
        rowTint = rowTint,
        fallbackAccent = stripeColor,
        fallbackTintWash = tintWash,
        highlighted = expanded,
        onClick = onClick,
        modifier = modifier,
    ) {
        // Header Row: Full wrapped name + Leader/Status badges + Chevron
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = item.fullName,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = primaryTextColor,
                maxLines = 2,
                softWrap = true,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp),
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                if (p.stLideGrpo) {
                    LeaderMiniBadge()
                }
                SiataStatusBadge(
                    label = statusLabel,
                    foreground = statusFg,
                    background = statusBg,
                )
                Icon(
                    imageVector = Icons.Rounded.ExpandMore,
                    contentDescription = null,
                    tint = mutedTextColor,
                    modifier = Modifier
                        .size(16.dp)
                        .rotate(chevronRotation),
                )
            }
        }

        Spacer(modifier = Modifier.height(if (metrics.isCompact) 6.dp else 8.dp))

        val categoryText = p.deCate?.trim().orEmpty().ifBlank { "--" }
        val groupText = p.deGrpo?.trim().orEmpty().ifBlank { "--" }
        val areaText = p.deArea?.trim().orEmpty().ifBlank { "--" }

        // Color-differentiated SiataDataField blocks (no truncation)
        if (isNarrow) {
            Column(verticalArrangement = Arrangement.spacedBy(metrics.itemGap)) {
                SiataDataField(
                    label = "DNI",
                    value = item.dni,
                    valueColor = colors.accent,
                    labelColor = colors.accent.copy(alpha = 0.85f),
                    badgeBg = colors.accentMuted,
                    borderColor = colors.accent.copy(alpha = 0.35f),
                    maxLines = 1,
                    emphasizeValue = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                SiataDataField(
                    label = "CATEGORÍA",
                    value = categoryText,
                    valueColor = colors.flightDeparture,
                    labelColor = colors.flightDeparture.copy(alpha = 0.85f),
                    badgeBg = colors.flightDepartureBg,
                    borderColor = colors.flightDeparture.copy(alpha = 0.35f),
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth(),
                )
                SiataDataField(
                    label = "GRUPO",
                    value = groupText,
                    valueColor = colors.groupColor,
                    labelColor = colors.groupColor.copy(alpha = 0.85f),
                    badgeBg = colors.groupBg,
                    borderColor = colors.groupColor.copy(alpha = 0.42f),
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth(),
                )
                SiataDataField(
                    label = "ÁREA",
                    value = areaText,
                    valueColor = colors.aircraftColor,
                    labelColor = colors.aircraftColor.copy(alpha = 0.85f),
                    badgeBg = colors.aircraftBg,
                    borderColor = colors.aircraftColor.copy(alpha = 0.35f),
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(metrics.itemGap)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(metrics.itemGap),
                ) {
                    SiataDataField(
                        label = "DNI",
                        value = item.dni,
                        valueColor = colors.accent,
                        labelColor = colors.accent.copy(alpha = 0.85f),
                        badgeBg = colors.accentMuted,
                        borderColor = colors.accent.copy(alpha = 0.35f),
                        maxLines = 1,
                        emphasizeValue = true,
                        modifier = Modifier.weight(0.9f),
                    )
                    SiataDataField(
                        label = "CATEGORÍA",
                        value = categoryText,
                        valueColor = colors.flightDeparture,
                        labelColor = colors.flightDeparture.copy(alpha = 0.85f),
                        badgeBg = colors.flightDepartureBg,
                        borderColor = colors.flightDeparture.copy(alpha = 0.35f),
                        maxLines = 2,
                        modifier = Modifier.weight(1.1f),
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(metrics.itemGap),
                ) {
                    SiataDataField(
                        label = "GRUPO",
                        value = groupText,
                        valueColor = colors.groupColor,
                        labelColor = colors.groupColor.copy(alpha = 0.85f),
                        badgeBg = colors.groupBg,
                        borderColor = colors.groupColor.copy(alpha = 0.42f),
                        maxLines = 2,
                        modifier = Modifier.weight(1f),
                    )
                    SiataDataField(
                        label = "ÁREA",
                        value = areaText,
                        valueColor = colors.aircraftColor,
                        labelColor = colors.aircraftColor.copy(alpha = 0.85f),
                        badgeBg = colors.aircraftBg,
                        borderColor = colors.aircraftColor.copy(alpha = 0.35f),
                        maxLines = 2,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(if (metrics.isCompact) 6.dp else 8.dp))

        PersonCardActionBar(
            dni = item.dni,
            isDniCopied = isDniCopied,
            onCopyDni = onCopyDni,
            onOpenSchedule = onOpenSchedule,
        )

        ExpandableSection(visible = expanded, animationsEnabled = animationsEnabled) {
            val ingresoFormatted = p.feIng.formatMsJsonDate("dd/MM/yyyy").ifBlank { "--" }
            val centroCostoText = p.deCentroCosto?.trim()?.takeIf { it.isNotEmpty() }
                ?: p.centroCosto?.trim()?.takeIf { it.isNotEmpty() }
                ?: "--"
            val cargoText = p.deCarg?.trim()?.takeIf { it.isNotEmpty() } ?: "--"
            val modalidadText = p.modalidad?.trim()?.takeIf { it.isNotEmpty() } ?: "--"
            val estadoDetail = "${if (p.stEmpl) "Activo" else "Inactivo"} (Cód. ${p.estado})"

            Column(modifier = Modifier.fillMaxWidth()) {
                Spacer(modifier = Modifier.height(7.dp))
                HorizontalDivider(color = rowTint?.borderColor ?: colors.border, thickness = 0.75.dp)
                Spacer(modifier = Modifier.height(7.dp))

                DetailPairRow(
                    leftLabel = "MODALIDAD",
                    leftValue = modalidadText,
                    rightLabel = "CARGO",
                    rightValue = cargoText,
                    labelColor = mutedTextColor,
                    valueColor = primaryTextColor.copy(alpha = 0.88f),
                )
                Spacer(modifier = Modifier.height(5.dp))
                DetailPairRow(
                    leftLabel = "CENTRO DE COSTO",
                    leftValue = centroCostoText,
                    rightLabel = "F. INGRESO",
                    rightValue = ingresoFormatted,
                    labelColor = mutedTextColor,
                    valueColor = primaryTextColor.copy(alpha = 0.88f),
                )
                Spacer(modifier = Modifier.height(5.dp))
                val ceseFormatted = p.fecCese.formatMsJsonDate("dd/MM/yyyy")
                DetailPairRow(
                    leftLabel = "LÍDER DE GRUPO",
                    leftValue = if (p.stLideGrpo) "Sí (Líder)" else "No",
                    rightLabel = if (ceseFormatted.isNotBlank()) "F. CESE" else "ESTADO",
                    rightValue = ceseFormatted.ifBlank { estadoDetail },
                    labelColor = mutedTextColor,
                    valueColor = primaryTextColor.copy(alpha = 0.88f),
                )
            }
        }
    }
}

@Composable
fun AtaPersonCard(
    item: AtaPersonItem,
    expanded: Boolean,
    isDniCopied: Boolean,
    onCopyDni: (String) -> Unit,
    onOpenSchedule: (String) -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    alternateRow: Boolean = false,
) {
    val colors = SiataTheme.colors
    val metrics = SiataTheme.metrics
    val animationsEnabled = SiataTheme.animationsEnabled
    val useSiataWebColors = SiataTheme.useSiataWebColors
    val isNarrow = SiataTheme.windowInfo.isNarrow
    val emp = item.raw

    val chevronRotation by if (animationsEnabled) {
        animateFloatAsState(if (expanded) 180f else 0f, tween(180), label = "ataChevron")
    } else {
        rememberUpdatedState(if (expanded) 180f else 0f)
    }

    val availabilityColor = emp.disponible.parseSiataCssColor(preferBackground = true)
    val isLeader = emp.lider.equals("SI", ignoreCase = true)
    val leaderCssColor = emp.liderStyle.parseSiataCssColor(preferBackground = true)
    val serverRowColor = emp.styleRow.parseSiataCssColor(preferBackground = true)
        ?: if (isLeader) leaderCssColor else null
    val statusText = (emp.situacionText ?: emp.situacion)?.trim().orEmpty()
    val (statusFg, statusBg) = resolveAtaStatusColors(
        statusText = statusText,
        availabilityColor = availabilityColor,
        useSiataWebColors = useSiataWebColors,
    )
    val badgeLabel = statusText.ifBlank {
        if (!emp.asistencia.isNullOrBlank()) "PRESENTE" else "PROGRAMADO"
    }
    val stripeColor = availabilityColor ?: statusFg
    val tintWash = serverRowColor ?: availabilityColor

    val rowTint = if (useSiataWebColors) {
        siataRowColors(
            styleRow = serverRowColor,
            colors = colors,
            useSiataWebColors = true,
            alternateRow = alternateRow,
        ).copy(stripeColor = stripeColor)
    } else {
        null
    }

    val primaryTextColor = rowTint?.primaryText ?: colors.textPrimary
    val mutedTextColor = rowTint?.secondaryText ?: colors.textMuted

    PersonRowCardContainer(
        rowTint = rowTint,
        fallbackAccent = stripeColor,
        fallbackTintWash = tintWash,
        highlighted = expanded,
        onClick = onClick,
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp),
            ) {
                AvailabilityDot(color = stripeColor)
                Text(
                    text = item.fullName,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = primaryTextColor,
                    maxLines = 2,
                    softWrap = true,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                if (isLeader) {
                    LeaderMiniBadge(accentOverride = leaderCssColor)
                }
                SiataStatusBadge(
                    label = badgeLabel,
                    foreground = statusFg,
                    background = statusBg,
                )
                Icon(
                    imageVector = Icons.Rounded.ExpandMore,
                    contentDescription = null,
                    tint = mutedTextColor,
                    modifier = Modifier
                        .size(16.dp)
                        .rotate(chevronRotation),
                )
            }
        }

        Spacer(modifier = Modifier.height(if (metrics.isCompact) 6.dp else 8.dp))

        val categoryText = emp.deCate?.trim().orEmpty().ifBlank { "--" }
        val turnoText = emp.turno?.trim().orEmpty().ifBlank { "--" }
        val asistenciaText = emp.asistencia?.trim().orEmpty().ifBlank { "--" }
        val hasAlertStatus = statusText.contains("FALTA", true) ||
            statusText.contains("TARDE", true) ||
            statusText.contains("INCONS", true)
        val asistenciaFg = if (hasAlertStatus) statusFg else colors.flightArrival
        val asistenciaBg = if (hasAlertStatus) statusBg else colors.flightArrivalBg

        Column(verticalArrangement = Arrangement.spacedBy(metrics.itemGap)) {
            if (isNarrow) {
                SiataDataField(
                    label = "DNI",
                    value = item.dni,
                    valueColor = colors.accent,
                    labelColor = colors.accent.copy(alpha = 0.85f),
                    badgeBg = colors.accentMuted,
                    borderColor = colors.accent.copy(alpha = 0.35f),
                    maxLines = 1,
                    emphasizeValue = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                SiataDataField(
                    label = "CATEGORÍA",
                    value = categoryText,
                    valueColor = colors.flightDeparture,
                    labelColor = colors.flightDeparture.copy(alpha = 0.85f),
                    badgeBg = colors.flightDepartureBg,
                    borderColor = colors.flightDeparture.copy(alpha = 0.35f),
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth(),
                )
                SiataDataField(
                    label = "TURNO",
                    value = turnoText,
                    valueColor = colors.flightArrival,
                    labelColor = colors.flightArrival.copy(alpha = 0.85f),
                    badgeBg = colors.flightArrivalBg,
                    borderColor = colors.flightArrival.copy(alpha = 0.35f),
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth(),
                )
                SiataDataField(
                    label = "ASISTENCIA",
                    value = asistenciaText,
                    valueColor = asistenciaFg,
                    labelColor = asistenciaFg.copy(alpha = 0.85f),
                    badgeBg = asistenciaBg,
                    borderColor = asistenciaFg.copy(alpha = 0.35f),
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth(),
                )
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(metrics.itemGap),
                ) {
                    SiataDataField(
                        label = "DNI",
                        value = item.dni,
                        valueColor = colors.accent,
                        labelColor = colors.accent.copy(alpha = 0.85f),
                        badgeBg = colors.accentMuted,
                        borderColor = colors.accent.copy(alpha = 0.35f),
                        maxLines = 1,
                        emphasizeValue = true,
                        modifier = Modifier.weight(0.9f),
                    )
                    SiataDataField(
                        label = "CATEGORÍA",
                        value = categoryText,
                        valueColor = colors.flightDeparture,
                        labelColor = colors.flightDeparture.copy(alpha = 0.85f),
                        badgeBg = colors.flightDepartureBg,
                        borderColor = colors.flightDeparture.copy(alpha = 0.35f),
                        maxLines = 2,
                        modifier = Modifier.weight(1.1f),
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(metrics.itemGap),
                ) {
                    SiataDataField(
                        label = "TURNO",
                        value = turnoText,
                        valueColor = colors.flightArrival,
                        labelColor = colors.flightArrival.copy(alpha = 0.85f),
                        badgeBg = colors.flightArrivalBg,
                        borderColor = colors.flightArrival.copy(alpha = 0.35f),
                        maxLines = 2,
                        modifier = Modifier.weight(1f),
                    )
                    SiataDataField(
                        label = "ASISTENCIA",
                        value = asistenciaText,
                        valueColor = asistenciaFg,
                        labelColor = asistenciaFg.copy(alpha = 0.85f),
                        badgeBg = asistenciaBg,
                        borderColor = asistenciaFg.copy(alpha = 0.35f),
                        maxLines = 2,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            val liderName = emp.nombreLider?.trim().orEmpty()
            val groupId = emp.idGrpo?.trim().orEmpty()
            if (liderName.isNotEmpty() || groupId.isNotEmpty()) {
                if (isNarrow) {
                    if (liderName.isNotEmpty()) {
                        SiataDataField(
                            label = "LÍDER",
                            value = liderName,
                            valueColor = colors.leaderColor,
                            labelColor = colors.leaderColor.copy(alpha = 0.85f),
                            badgeBg = colors.leaderBg,
                            borderColor = colors.leaderColor.copy(alpha = 0.38f),
                            maxLines = 2,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    if (groupId.isNotEmpty()) {
                        SiataDataField(
                            label = "GRUPO",
                            value = groupId,
                            valueColor = colors.groupColor,
                            labelColor = colors.groupColor.copy(alpha = 0.85f),
                            badgeBg = colors.groupBg,
                            borderColor = colors.groupColor.copy(alpha = 0.42f),
                            maxLines = 2,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(metrics.itemGap),
                    ) {
                        if (liderName.isNotEmpty()) {
                            SiataDataField(
                                label = "LÍDER",
                                value = liderName,
                                valueColor = colors.leaderColor,
                                labelColor = colors.leaderColor.copy(alpha = 0.85f),
                                badgeBg = colors.leaderBg,
                                borderColor = colors.leaderColor.copy(alpha = 0.38f),
                                maxLines = 2,
                                modifier = Modifier.weight(1f),
                            )
                        }
                        if (groupId.isNotEmpty()) {
                            SiataDataField(
                                label = "GRUPO",
                                value = groupId,
                                valueColor = colors.groupColor,
                                labelColor = colors.groupColor.copy(alpha = 0.85f),
                                badgeBg = colors.groupBg,
                                borderColor = colors.groupColor.copy(alpha = 0.42f),
                                maxLines = 2,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(if (metrics.isCompact) 6.dp else 8.dp))

        PersonCardActionBar(
            dni = item.dni,
            isDniCopied = isDniCopied,
            onCopyDni = onCopyDni,
            onOpenSchedule = onOpenSchedule,
        )

        ExpandableSection(visible = expanded, animationsEnabled = animationsEnabled) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Spacer(modifier = Modifier.height(7.dp))
                HorizontalDivider(color = rowTint?.borderColor ?: colors.border, thickness = 0.75.dp)
                Spacer(modifier = Modifier.height(7.dp))

                DetailPairRow(
                    leftLabel = "LÍDER ASIGNADO",
                    leftValue = emp.nombreLider?.trim().orEmpty().ifBlank { if (isLeader) "Es líder" else "--" },
                    rightLabel = "PRESENTE",
                    rightValue = emp.presente?.trim().orEmpty().ifBlank { "--" },
                    labelColor = mutedTextColor,
                    valueColor = primaryTextColor.copy(alpha = 0.88f),
                )
                Spacer(modifier = Modifier.height(5.dp))
                DetailPairRow(
                    leftLabel = "GRUPO",
                    leftValue = emp.idGrpo?.trim().orEmpty().ifBlank { "--" },
                    rightLabel = "SITUACIÓN",
                    rightValue = statusText.ifBlank { "Normal" },
                    labelColor = mutedTextColor,
                    valueColor = primaryTextColor.copy(alpha = 0.88f),
                )
            }
        }
    }
}

@Composable
fun ControlPersonCard(
    item: ControlPersonItem,
    expanded: Boolean,
    isDniCopied: Boolean,
    onCopyDni: (String) -> Unit,
    onOpenSchedule: (String) -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    alternateRow: Boolean = false,
) {
    val colors = SiataTheme.colors
    val metrics = SiataTheme.metrics
    val animationsEnabled = SiataTheme.animationsEnabled
    val useSiataWebColors = SiataTheme.useSiataWebColors
    val isNarrow = SiataTheme.windowInfo.isNarrow
    val cp = item.raw

    val chevronRotation by if (animationsEnabled) {
        animateFloatAsState(if (expanded) 180f else 0f, tween(180), label = "ctrlChevron")
    } else {
        rememberUpdatedState(if (expanded) 180f else 0f)
    }

    val rowColor = cp.styleRow.parseSiataCssColor(preferBackground = true)
    val estadoText = cp.estadoText?.trim().orEmpty().ifBlank { "EST. ${cp.estado}" }
    val (statusFg, statusBg) = resolveControlStatusColors(
        statusText = estadoText,
        rowColor = rowColor,
        useSiataWebColors = useSiataWebColors,
    )
    val stripeColor = rowColor ?: statusFg

    val rowTint = if (useSiataWebColors) {
        siataRowColors(
            styleRow = rowColor,
            colors = colors,
            useSiataWebColors = true,
            alternateRow = alternateRow,
        ).copy(stripeColor = stripeColor)
    } else {
        null
    }

    val primaryTextColor = rowTint?.primaryText ?: colors.textPrimary
    val mutedTextColor = rowTint?.secondaryText ?: colors.textMuted

    val llegada = cp.llegadaMarcadorText?.trim()?.takeIf { it.isNotEmpty() && it != "--" }
    val salida = cp.salidaMarcadorText?.trim()?.takeIf { it.isNotEmpty() && it != "--" }
    val marcacionText = when {
        llegada != null && salida != null -> "${llegada.takeLast(5)} - ${salida.takeLast(5)}"
        llegada != null -> "${llegada.takeLast(5)} - --"
        salida != null -> "-- - ${salida.takeLast(5)}"
        else -> "--"
    }

    PersonRowCardContainer(
        rowTint = rowTint,
        fallbackAccent = stripeColor,
        fallbackTintWash = stripeColor,
        highlighted = expanded,
        onClick = onClick,
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp),
            ) {
                AvailabilityDot(color = stripeColor)
                Text(
                    text = item.fullName,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = primaryTextColor,
                    maxLines = 2,
                    softWrap = true,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                SiataStatusBadge(
                    label = estadoText,
                    foreground = statusFg,
                    background = statusBg,
                )
                Icon(
                    imageVector = Icons.Rounded.ExpandMore,
                    contentDescription = null,
                    tint = mutedTextColor,
                    modifier = Modifier
                        .size(16.dp)
                        .rotate(chevronRotation),
                )
            }
        }

        Spacer(modifier = Modifier.height(if (metrics.isCompact) 6.dp else 8.dp))

        val categoryText = cp.deCateFunc?.trim().orEmpty().ifBlank { "--" }
        val turnoText = cp.deTurn?.trim().orEmpty().ifBlank { "--" }
        val abrevText = cp.abreviatura?.trim().orEmpty()

        Column(verticalArrangement = Arrangement.spacedBy(metrics.itemGap)) {
            if (isNarrow) {
                SiataDataField(
                    label = "DNI",
                    value = item.dni,
                    valueColor = colors.accent,
                    labelColor = colors.accent.copy(alpha = 0.85f),
                    badgeBg = colors.accentMuted,
                    borderColor = colors.accent.copy(alpha = 0.35f),
                    maxLines = 1,
                    emphasizeValue = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                SiataDataField(
                    label = "CATEGORÍA",
                    value = categoryText,
                    valueColor = colors.flightDeparture,
                    labelColor = colors.flightDeparture.copy(alpha = 0.85f),
                    badgeBg = colors.flightDepartureBg,
                    borderColor = colors.flightDeparture.copy(alpha = 0.35f),
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth(),
                )
                SiataDataField(
                    label = "TURNO",
                    value = turnoText,
                    valueColor = colors.flightArrival,
                    labelColor = colors.flightArrival.copy(alpha = 0.85f),
                    badgeBg = colors.flightArrivalBg,
                    borderColor = colors.flightArrival.copy(alpha = 0.35f),
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth(),
                )
                SiataDataField(
                    label = "MARCACIÓN",
                    value = marcacionText,
                    valueColor = statusFg,
                    labelColor = statusFg.copy(alpha = 0.85f),
                    badgeBg = statusBg,
                    borderColor = statusFg.copy(alpha = 0.35f),
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth(),
                )
                if (abrevText.isNotEmpty()) {
                    SiataDataField(
                        label = "GRUPO / CÓD.",
                        value = abrevText,
                        valueColor = colors.groupColor,
                        labelColor = colors.groupColor.copy(alpha = 0.85f),
                        badgeBg = colors.groupBg,
                        borderColor = colors.groupColor.copy(alpha = 0.42f),
                        maxLines = 1,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(metrics.itemGap),
                ) {
                    SiataDataField(
                        label = "DNI",
                        value = item.dni,
                        valueColor = colors.accent,
                        labelColor = colors.accent.copy(alpha = 0.85f),
                        badgeBg = colors.accentMuted,
                        borderColor = colors.accent.copy(alpha = 0.35f),
                        maxLines = 1,
                        emphasizeValue = true,
                        modifier = Modifier.weight(0.9f),
                    )
                    SiataDataField(
                        label = "CATEGORÍA",
                        value = categoryText,
                        valueColor = colors.flightDeparture,
                        labelColor = colors.flightDeparture.copy(alpha = 0.85f),
                        badgeBg = colors.flightDepartureBg,
                        borderColor = colors.flightDeparture.copy(alpha = 0.35f),
                        maxLines = 2,
                        modifier = Modifier.weight(1.1f),
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(metrics.itemGap),
                ) {
                    SiataDataField(
                        label = "TURNO",
                        value = turnoText,
                        valueColor = colors.flightArrival,
                        labelColor = colors.flightArrival.copy(alpha = 0.85f),
                        badgeBg = colors.flightArrivalBg,
                        borderColor = colors.flightArrival.copy(alpha = 0.35f),
                        maxLines = 2,
                        modifier = Modifier.weight(1f),
                    )
                    SiataDataField(
                        label = "MARCACIÓN",
                        value = marcacionText,
                        valueColor = statusFg,
                        labelColor = statusFg.copy(alpha = 0.85f),
                        badgeBg = statusBg,
                        borderColor = statusFg.copy(alpha = 0.35f),
                        maxLines = 2,
                        modifier = Modifier.weight(1f),
                    )
                }
                if (abrevText.isNotEmpty()) {
                    SiataDataField(
                        label = "GRUPO / CÓD.",
                        value = abrevText,
                        valueColor = colors.groupColor,
                        labelColor = colors.groupColor.copy(alpha = 0.85f),
                        badgeBg = colors.groupBg,
                        borderColor = colors.groupColor.copy(alpha = 0.42f),
                        maxLines = 1,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(if (metrics.isCompact) 6.dp else 8.dp))

        PersonCardActionBar(
            dni = item.dni,
            isDniCopied = isDniCopied,
            onCopyDni = onCopyDni,
            onOpenSchedule = onOpenSchedule,
        )

        ExpandableSection(visible = expanded, animationsEnabled = animationsEnabled) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Spacer(modifier = Modifier.height(7.dp))
                HorizontalDivider(color = rowTint?.borderColor ?: colors.border, thickness = 0.75.dp)
                Spacer(modifier = Modifier.height(7.dp))

                DetailPairRow(
                    leftLabel = "LLEGADA MARCADOR",
                    leftValue = cp.llegadaMarcadorText?.trim().orEmpty().ifBlank { "--" },
                    rightLabel = "SALIDA MARCADOR",
                    rightValue = cp.salidaMarcadorText?.trim().orEmpty().ifBlank { "--" },
                    labelColor = mutedTextColor,
                    valueColor = primaryTextColor.copy(alpha = 0.88f),
                )
                Spacer(modifier = Modifier.height(5.dp))
                DetailPairRow(
                    leftLabel = "LLEGADA FÍSICA",
                    leftValue = cp.llegadaFisicaText?.trim().orEmpty().ifBlank { "--" },
                    rightLabel = "DIFERENCIA",
                    rightValue = cp.diferencia?.trim().orEmpty().ifBlank { "--" },
                    labelColor = mutedTextColor,
                    valueColor = primaryTextColor.copy(alpha = 0.88f),
                )
                Spacer(modifier = Modifier.height(5.dp))
                val refrig = listOfNotNull(
                    cp.inicioRefrigerioText?.trim()?.takeIf { it.isNotEmpty() && it != "--" },
                    cp.finRefrigerioText?.trim()?.takeIf { it.isNotEmpty() && it != "--" },
                ).joinToString(" - ").ifBlank { "--" }
                val apoyo = listOfNotNull(
                    cp.inicioApoyoText?.trim()?.takeIf { it.isNotEmpty() && it != "--" },
                    cp.finApoyoText?.trim()?.takeIf { it.isNotEmpty() && it != "--" },
                ).joinToString(" - ").ifBlank { "--" }
                DetailPairRow(
                    leftLabel = "REFRIGERIO",
                    leftValue = refrig,
                    rightLabel = "APOYO",
                    rightValue = apoyo,
                    labelColor = mutedTextColor,
                    valueColor = primaryTextColor.copy(alpha = 0.88f),
                )
                Spacer(modifier = Modifier.height(5.dp))
                DetailPairRow(
                    leftLabel = "FIN TURNO",
                    leftValue = cp.finTurnoText?.trim().orEmpty().ifBlank { "--" },
                    rightLabel = "FECHA",
                    rightValue = cp.feCale?.trim().orEmpty().ifBlank { "--" },
                    labelColor = mutedTextColor,
                    valueColor = primaryTextColor.copy(alpha = 0.88f),
                )
            }
        }
    }
}

@Composable
private fun PersonRowCardContainer(
    rowTint: SiataRowTint?,
    fallbackAccent: Color,
    fallbackTintWash: Color?,
    highlighted: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    if (rowTint == null) {
        SiataAccentCard(
            accentColor = fallbackAccent,
            tintWash = fallbackTintWash,
            highlighted = highlighted,
            onClick = onClick,
            modifier = modifier,
            content = content,
        )
        return
    }

    val metrics = SiataTheme.metrics
    val animationsEnabled = SiataTheme.animationsEnabled
    val shape = RoundedCornerShape(metrics.cornerRadius)
    val sizeModifier = if (animationsEnabled) {
        Modifier.animateContentSize(
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioNoBouncy,
                stiffness = Spring.StiffnessMediumLow,
            ),
        )
    } else {
        Modifier
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .clip(shape)
            .background(rowTint.containerColor, shape)
            .border(
                width = metrics.borderWidth,
                color = if (highlighted) rowTint.stripeColor.copy(alpha = 0.85f) else rowTint.borderColor,
                shape = shape,
            )
            .clickable(onClick = onClick)
            .then(sizeModifier),
    ) {
        Box(
            modifier = Modifier
                .width(4.5.dp)
                .fillMaxHeight()
                .background(rowTint.stripeColor),
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = metrics.cardPaddingH, vertical = metrics.cardPaddingV),
            content = content,
        )
    }
}

@Composable
private fun PersonCardActionBar(
    dni: String,
    isDniCopied: Boolean,
    onCopyDni: (String) -> Unit,
    onOpenSchedule: (String) -> Unit,
) {
    val colors = SiataTheme.colors
    val metrics = SiataTheme.metrics
    val animationsEnabled = SiataTheme.animationsEnabled
    val isNarrow = SiataTheme.windowInfo.isNarrow
    val enabled = dni.isNotBlank()
    val shape = RoundedCornerShape(metrics.smallRadius)
    val rowHeight = if (metrics.isCompact) 28.dp else 32.dp

    val copyTint by if (animationsEnabled) {
        animateColorAsState(
            targetValue = if (isDniCopied) colors.statusPositive else colors.textSecondary,
            animationSpec = tween(180),
            label = "actionCopyTint",
        )
    } else {
        rememberUpdatedState(if (isDniCopied) colors.statusPositive else colors.textSecondary)
    }
    val copyBg = if (isDniCopied) colors.statusPositiveBg else colors.surfaceSubtle
    val copyBorder = if (isDniCopied) colors.statusPositive.copy(alpha = 0.55f) else colors.border

    val copyPill: @Composable (Modifier) -> Unit = { pillModifier ->
        Row(
            modifier = pillModifier
                .height(rowHeight)
                .clip(shape)
                .background(copyBg)
                .border(0.75.dp, copyBorder, shape)
                .clickable(enabled = enabled) { onCopyDni(dni) }
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterHorizontally),
        ) {
            Icon(
                imageVector = if (isDniCopied) Icons.Rounded.Check else Icons.Rounded.ContentCopy,
                contentDescription = "Copiar DNI",
                tint = if (enabled) copyTint else colors.textMuted,
                modifier = Modifier.size(13.dp),
            )
            Text(
                text = if (isDniCopied) "Copiado" else "Copiar DNI",
                style = MaterialTheme.typography.labelMedium,
                color = if (enabled) copyTint else colors.textMuted,
                maxLines = 1,
            )
        }
    }

    val schedulePill: @Composable (Modifier) -> Unit = { pillModifier ->
        Row(
            modifier = pillModifier
                .height(rowHeight)
                .clip(shape)
                .background(if (enabled) colors.leaderBg else colors.surfaceSubtle)
                .border(
                    width = 0.75.dp,
                    color = if (enabled) colors.leaderColor.copy(alpha = 0.50f) else colors.border,
                    shape = shape,
                )
                .clickable(enabled = enabled) { onOpenSchedule(dni) }
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterHorizontally),
        ) {
            Icon(
                imageVector = Icons.Rounded.CalendarMonth,
                contentDescription = "Ver Horario",
                tint = if (enabled) colors.leaderColor else colors.textMuted,
                modifier = Modifier.size(13.dp),
            )
            Text(
                text = "Ver Horario",
                style = MaterialTheme.typography.labelMedium,
                color = if (enabled) colors.leaderColor else colors.textMuted,
                maxLines = 1,
            )
        }
    }

    if (isNarrow) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(metrics.itemGap),
        ) {
            copyPill(Modifier.fillMaxWidth())
            schedulePill(Modifier.fillMaxWidth())
        }
    } else {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(metrics.itemGap),
        ) {
            copyPill(Modifier.weight(1f))
            schedulePill(Modifier.weight(1f))
        }
    }
}

@Composable
private fun DetailPairRow(
    leftLabel: String,
    leftValue: String,
    rightLabel: String,
    rightValue: String,
    labelColor: Color = SiataTheme.colors.textMuted,
    valueColor: Color = SiataTheme.colors.textSecondary,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = leftLabel,
                style = SiataText.MicroLabel,
                color = labelColor,
                maxLines = 1,
            )
            Text(
                text = leftValue,
                style = SiataText.TabularSmall,
                color = valueColor,
                maxLines = 2,
                softWrap = true,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = rightLabel,
                style = SiataText.MicroLabel,
                color = labelColor,
                maxLines = 1,
            )
            Text(
                text = rightValue,
                style = SiataText.TabularSmall,
                color = valueColor,
                maxLines = 2,
                softWrap = true,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun AvailabilityDot(color: Color) {
    val colors = SiataTheme.colors
    Box(
        modifier = Modifier
            .size(10.dp)
            .clip(CircleShape)
            .background(color)
            .border(1.dp, colors.borderStrong.copy(alpha = 0.75f), CircleShape),
    )
}

@Composable
private fun LeaderMiniBadge(accentOverride: Color? = null) {
    val colors = SiataTheme.colors
    val metrics = SiataTheme.metrics
    val fg = colors.leaderColor
    val bg = accentOverride?.copy(alpha = 0.22f) ?: colors.leaderBg
    val shape = RoundedCornerShape(metrics.smallRadius)
    Row(
        modifier = Modifier
            .clip(shape)
            .background(bg)
            .border(0.75.dp, fg.copy(alpha = 0.50f), shape)
            .padding(horizontal = 6.dp, vertical = metrics.badgePaddingV),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        Icon(
            imageVector = Icons.Rounded.Shield,
            contentDescription = null,
            tint = fg,
            modifier = Modifier.size(10.dp),
        )
        Text(
            text = "LÍDER",
            style = SiataText.MicroLabel,
            color = fg,
            maxLines = 1,
        )
    }
}

@Composable
private fun ExpandableSection(
    visible: Boolean,
    animationsEnabled: Boolean,
    content: @Composable () -> Unit,
) {
    if (animationsEnabled) {
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(tween(150)) + expandVertically(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMediumLow,
                ),
            ),
            exit = fadeOut(tween(120)) + shrinkVertically(tween(160)),
        ) {
            content()
        }
    } else if (visible) {
        content()
    }
}

@Composable
private fun resolveAtaStatusColors(
    statusText: String,
    availabilityColor: Color?,
    useSiataWebColors: Boolean,
): Pair<Color, Color> {
    val colors = SiataTheme.colors
    val upper = statusText.uppercase()
    val alertRed = if (useSiataWebColors) colors.siataAlertRed else colors.statusDanger
    val alertRedBg = if (useSiataWebColors) colors.siataAlertRed.copy(alpha = 0.14f) else colors.statusDangerBg
    return when {
        upper.contains("FALTA") || upper.contains("INCONS") ->
            alertRed to alertRedBg
        upper.contains("TARDE") ->
            if (useSiataWebColors) {
                colors.siataAlertRed to colors.siataAlertRed.copy(alpha = 0.14f)
            } else {
                colors.statusWarning to colors.statusWarningBg
            }
        upper.contains("DESCANSO") ->
            colors.shiftRest to colors.shiftRestBg
        availabilityColor != null && availabilityColor.green > availabilityColor.red && availabilityColor.green > availabilityColor.blue ->
            colors.statusPositive to colors.statusPositiveBg
        availabilityColor != null && availabilityColor.red > availabilityColor.green && availabilityColor.red > availabilityColor.blue ->
            alertRed to alertRedBg
        else -> colors.statusPositive to colors.statusPositiveBg
    }
}

@Composable
private fun resolveControlStatusColors(
    statusText: String,
    rowColor: Color?,
    useSiataWebColors: Boolean,
): Pair<Color, Color> {
    val colors = SiataTheme.colors
    val upper = statusText.uppercase()
    val alertRed = if (useSiataWebColors) colors.siataAlertRed else colors.statusDanger
    val alertRedBg = if (useSiataWebColors) colors.siataAlertRed.copy(alpha = 0.14f) else colors.statusDangerBg
    return when {
        upper.contains("FALT") || upper.contains("AUS") || upper.contains("INCONS") ->
            alertRed to alertRedBg
        upper.contains("RETR") || upper.contains("TARD") ->
            if (useSiataWebColors) {
                colors.siataAlertRed to colors.siataAlertRed.copy(alpha = 0.14f)
            } else {
                colors.statusWarning to colors.statusWarningBg
            }
        upper.contains("REFR") || upper.contains("APOY") ->
            colors.remarkColor to colors.remarkBg
        upper.contains("DISP") || upper.contains("ASIS") || upper.contains("PRES") ->
            colors.statusPositive to colors.statusPositiveBg
        rowColor != null && rowColor.red > rowColor.green ->
            alertRed to alertRedBg
        else -> colors.statusNeutral to colors.statusNeutralBg
    }
}

data class PickerItem<T>(
    val id: String,
    val title: String,
    val subtitle: String? = null,
    val selected: Boolean,
    val value: T,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> PersonPickerSheet(
    title: String,
    items: List<PickerItem<T>>,
    searchable: Boolean = items.size > 7,
    onSelect: (T) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = SiataTheme.colors
    val metrics = SiataTheme.metrics
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var filter by remember { mutableStateOf("") }

    val visibleItems = remember(items, filter) {
        val q = filter.trim()
        if (q.isEmpty()) items else items.filter {
            it.title.contains(q, ignoreCase = true) ||
                (it.subtitle?.contains(q, ignoreCase = true) == true)
        }
    }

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
            Text(
                text = title.uppercase(),
                style = SiataText.MicroLabel,
                color = colors.accent,
            )
            Spacer(modifier = Modifier.height(8.dp))

            if (searchable) {
                SiataSearchField(
                    value = filter,
                    onValueChange = { filter = it },
                    placeholder = "Filtrar opción...",
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 380.dp),
                verticalArrangement = Arrangement.spacedBy(metrics.itemGap),
                contentPadding = PaddingValues(vertical = 2.dp),
            ) {
                items(
                    items = visibleItems,
                    key = { it.id },
                ) { option ->
                    val shape = RoundedCornerShape(metrics.smallRadius)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(shape)
                            .background(if (option.selected) colors.accentMuted else colors.surfaceSubtle)
                            .border(
                                width = 1.dp,
                                color = if (option.selected) colors.accent else colors.border,
                                shape = shape,
                            )
                            .clickable {
                                onSelect(option.value)
                                onDismiss()
                            }
                            .padding(horizontal = 12.dp, vertical = if (metrics.isCompact) 9.dp else 11.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = option.title,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (option.selected) colors.accent else colors.textPrimary,
                                maxLines = 2,
                                softWrap = true,
                                overflow = TextOverflow.Ellipsis,
                            )
                            if (!option.subtitle.isNullOrBlank()) {
                                Text(
                                    text = option.subtitle,
                                    style = SiataText.TabularSmall,
                                    color = colors.textMuted,
                                    maxLines = 1,
                                )
                            }
                        }
                        if (option.selected) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                tint = colors.accent,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}
