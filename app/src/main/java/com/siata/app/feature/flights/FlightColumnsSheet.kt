package com.siata.app.feature.flights

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckBox
import androidx.compose.material.icons.rounded.CheckBoxOutlineBlank
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.unit.dp
import com.siata.app.core.datastore.FlightColumn
import com.siata.app.core.designsystem.SiataQuickFilterChip
import com.siata.app.core.designsystem.SiataSectionHeader
import com.siata.app.core.designsystem.SiataText
import com.siata.app.core.designsystem.SiataTheme

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun FlightColumnsSheet(
    visibleColumns: Set<FlightColumn>,
    onAction: (FlightsAction) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = SiataTheme.colors
    val metrics = SiataTheme.metrics
    val windowInfo = SiataTheme.windowInfo
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val columnCount = if (windowInfo.isWideLayout) 3 else 2

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.surface,
        contentColor = colors.textPrimary,
        scrimColor = colors.background.copy(alpha = 0.65f),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = metrics.screenPadding),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = "Columnas de Pizarra",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.textPrimary,
                        )
                        Text(
                            text = "${visibleColumns.size}/${FlightColumn.entries.size}",
                            style = SiataText.TabularSmall,
                            color = colors.accent,
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(colors.accentMuted)
                                .padding(horizontal = 6.dp, vertical = 2.dp),
                        )
                    }
                    Text(
                        text = "Sincronizado con Configuración · mínimo 1 columna",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textMuted,
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Cerrar",
                        tint = colors.textSecondary,
                    )
                }
            }

            HorizontalDivider(color = colors.border, thickness = 1.dp)
            Spacer(modifier = Modifier.height(metrics.sectionGap))

            SiataSectionHeader(title = "Presets rápidos")
            Spacer(modifier = Modifier.height(6.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                SiataQuickFilterChip(
                    label = "Todas (16)",
                    selected = visibleColumns == FlightColumn.ALL,
                    selectedAccent = colors.accent,
                    selectedBg = colors.accentMuted,
                    onClick = { onAction(FlightsAction.SetVisibleFlightColumns(FlightColumn.ALL)) },
                )
                SiataQuickFilterChip(
                    label = "Esenciales",
                    selected = visibleColumns == FlightColumn.ESSENTIAL_PRESET,
                    count = FlightColumn.ESSENTIAL_PRESET.size,
                    selectedAccent = colors.flightArrival,
                    selectedBg = colors.flightArrivalBg,
                    onClick = { onAction(FlightsAction.SetVisibleFlightColumns(FlightColumn.ESSENTIAL_PRESET)) },
                )
                SiataQuickFilterChip(
                    label = "Equipos",
                    selected = visibleColumns == FlightColumn.EQUIPMENT_PRESET,
                    count = FlightColumn.EQUIPMENT_PRESET.size,
                    selectedAccent = colors.flightDeparture,
                    selectedBg = colors.flightDepartureBg,
                    onClick = { onAction(FlightsAction.SetVisibleFlightColumns(FlightColumn.EQUIPMENT_PRESET)) },
                )
            }

            Spacer(modifier = Modifier.height(metrics.sectionGap))
            SiataSectionHeader(title = "Campos visibles")
            Spacer(modifier = Modifier.height(8.dp))

            val chunked = FlightColumn.entries.chunked(columnCount)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                chunked.forEach { rowColumns ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        rowColumns.forEach { column ->
                            val selected = column in visibleColumns
                            val isLastRemaining = selected && visibleColumns.size <= 1
                            ColumnCheckCell(
                                label = column.label,
                                selected = selected,
                                locked = isLastRemaining,
                                onClick = { onAction(FlightsAction.ToggleFlightColumn(column)) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                        repeat(columnCount - rowColumns.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(metrics.sectionGap))

            Button(
                onClick = onDismiss,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp),
                shape = RoundedCornerShape(metrics.cornerRadius),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.accent,
                    contentColor = colors.onAccent,
                ),
            ) {
                Text(
                    text = "Aplicar (${visibleColumns.size} columnas)",
                    style = MaterialTheme.typography.labelLarge,
                )
            }

            Spacer(modifier = Modifier.height(14.dp))
        }
    }
}

@Composable
private fun ColumnCheckCell(
    label: String,
    selected: Boolean,
    locked: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = SiataTheme.colors
    val metrics = SiataTheme.metrics
    val shape = RoundedCornerShape(metrics.smallRadius)
    val bgColor = if (selected) colors.accentMuted else colors.surfaceSubtle
    val borderColor = if (selected) colors.accent else colors.border
    val textColor = if (selected) colors.accent else colors.textSecondary

    Row(
        modifier = modifier
            .clip(shape)
            .background(bgColor)
            .border(1.dp, borderColor, shape)
            .clickable(enabled = !locked, onClick = onClick)
            .padding(horizontal = 10.dp, vertical = if (metrics.isCompact) 7.dp else 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(
            imageVector = if (selected) Icons.Rounded.CheckBox else Icons.Rounded.CheckBoxOutlineBlank,
            contentDescription = null,
            tint = if (locked) colors.textMuted else if (selected) colors.accent else colors.textMuted,
            modifier = Modifier.size(18.dp),
        )
        Text(
            text = label,
            style = SiataText.TabularSmall.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            ),
            color = textColor,
            maxLines = 1,
        )
    }
}
