package com.siata.app.feature.flights

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Close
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.siata.app.core.designsystem.SiataDataField
import com.siata.app.core.designsystem.SiataText
import com.siata.app.core.designsystem.SiataTheme

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun FlightDetailBottomSheet(
    flight: FlightItemUi,
    onDismiss: () -> Unit,
) {
    val colors = SiataTheme.colors
    val metrics = SiataTheme.metrics
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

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
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                FlowRow(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    if (flight.vueloLl.isNotEmpty()) {
                        SheetTag(
                            label = "VL ${flight.vueloLl}",
                            foreground = colors.flightArrival,
                            background = colors.flightArrivalBg,
                        )
                    }
                    if (flight.vueloSl.isNotEmpty()) {
                        SheetTag(
                            label = "VS ${flight.vueloSl}",
                            foreground = colors.flightDeparture,
                            background = colors.flightDepartureBg,
                        )
                    }
                    if (flight.tiAtenLabel.isNotEmpty()) {
                        SheetTag(
                            label = flight.tiAtenLabel,
                            foreground = colors.textSecondary,
                            background = colors.surfaceSubtle,
                        )
                    }
                    if (flight.airlineName.isNotEmpty()) {
                        SheetTag(
                            label = flight.airlineName,
                            foreground = colors.groupColor,
                            background = colors.groupBg,
                        )
                    }
                }
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Cerrar detalle",
                        tint = colors.textSecondary,
                    )
                }
            }

            HorizontalDivider(color = colors.border, thickness = 1.dp)
            Spacer(modifier = Modifier.height(metrics.itemGap))

            // Route Banner
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(metrics.smallRadius))
                    .background(colors.surfaceSubtle)
                    .border(0.75.dp, colors.border, RoundedCornerShape(metrics.smallRadius))
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = "RUTA",
                        style = SiataText.MicroLabel,
                        color = colors.textMuted,
                    )
                    Text(
                        text = flight.origen,
                        style = SiataText.TabularCode,
                        color = colors.flightArrival,
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = colors.textMuted,
                        modifier = Modifier.size(14.dp),
                    )
                    Text(
                        text = flight.destino,
                        style = SiataText.TabularCode,
                        color = colors.flightDeparture,
                    )
                }
                Text(
                    text = "EST ${flight.estadoText.ifEmpty { flight.estado.toString() }}",
                    style = SiataText.MicroLabel,
                    color = colors.textSecondary,
                )
            }

            Spacer(modifier = Modifier.height(metrics.itemGap))

            // Modelo & Matricula
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                SiataDataField(
                    label = "MODELO (AERONAVE)",
                    value = flight.aeronave.ifEmpty { "--" },
                    valueColor = colors.aircraftColor,
                    badgeBg = colors.aircraftBg.copy(alpha = 0.55f),
                    borderColor = colors.aircraftColor.copy(alpha = 0.25f),
                    maxLines = 2,
                    modifier = Modifier.weight(1f),
                )
                SiataDataField(
                    label = "MATRÍCULA",
                    value = flight.matricula.ifEmpty { "--" },
                    valueColor = colors.textPrimary,
                    maxLines = 2,
                    modifier = Modifier.weight(1f),
                )
            }

            Spacer(modifier = Modifier.height(metrics.itemGap))

            // Times grid: ETA / ATA | ETD / ATD
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                SiataDataField(
                    label = "ETA",
                    value = flight.eta,
                    valueColor = if (flight.etaIsAlert) colors.siataAlertRed else colors.flightArrival,
                    badgeBg = if (flight.etaIsAlert) colors.statusDangerBg else colors.flightArrivalBg.copy(alpha = 0.5f),
                    borderColor = if (flight.etaIsAlert) colors.siataAlertRed.copy(alpha = 0.4f) else colors.flightArrival.copy(alpha = 0.3f),
                    emphasizeValue = true,
                    modifier = Modifier.weight(1f),
                )
                SiataDataField(
                    label = "ATA",
                    value = flight.ata.ifEmpty { "--" },
                    valueColor = if (flight.ata.isNotEmpty()) colors.flightArrival else colors.textMuted,
                    emphasizeValue = true,
                    modifier = Modifier.weight(1f),
                )
                SiataDataField(
                    label = "ETD",
                    value = flight.etd,
                    valueColor = if (flight.etdIsAlert) colors.siataAlertRed else colors.flightDeparture,
                    badgeBg = if (flight.etdIsAlert) colors.statusDangerBg else colors.flightDepartureBg.copy(alpha = 0.5f),
                    borderColor = if (flight.etdIsAlert) colors.siataAlertRed.copy(alpha = 0.4f) else colors.flightDeparture.copy(alpha = 0.3f),
                    emphasizeValue = true,
                    modifier = Modifier.weight(1f),
                )
                SiataDataField(
                    label = "ATD",
                    value = flight.atd.ifEmpty { "--" },
                    valueColor = if (flight.atd.isNotEmpty()) colors.flightDeparture else colors.textMuted,
                    emphasizeValue = true,
                    modifier = Modifier.weight(1f),
                )
            }

            Spacer(modifier = Modifier.height(metrics.itemGap))

            // PEAL / PEAS / LÍDER
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                SiataDataField(
                    label = "PEAL (PL)",
                    value = flight.pl,
                    valueColor = colors.flightArrival,
                    badgeBg = colors.flightArrivalBg.copy(alpha = 0.55f),
                    borderColor = colors.flightArrival.copy(alpha = 0.3f),
                    emphasizeValue = true,
                    modifier = Modifier.weight(1f),
                )
                SiataDataField(
                    label = "PEAS (PS)",
                    value = flight.ps,
                    valueColor = colors.flightDeparture,
                    badgeBg = colors.flightDepartureBg.copy(alpha = 0.55f),
                    borderColor = colors.flightDeparture.copy(alpha = 0.3f),
                    emphasizeValue = true,
                    modifier = Modifier.weight(1f),
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            val liderColor = when {
                flight.lider.isEmpty() -> colors.textMuted
                flight.liderIsAlert -> colors.siataAlertRed
                else -> colors.leaderColor
            }
            val liderBg = when {
                flight.lider.isEmpty() -> colors.surfaceSubtle
                flight.liderIsAlert -> colors.statusDangerBg
                else -> colors.leaderBg.copy(alpha = 0.6f)
            }
            SiataDataField(
                label = "LÍDER",
                value = flight.lider.ifEmpty { "Sin líder asignado" },
                valueColor = liderColor,
                badgeBg = liderBg,
                borderColor = if (flight.lider.isNotEmpty()) liderColor.copy(alpha = 0.35f) else colors.border,
                maxLines = 2,
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(modifier = Modifier.height(metrics.itemGap))

            // GPU / ACU / APU
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                SiataDataField(
                    label = "GPU",
                    value = flight.gpuText.ifEmpty { "NO" },
                    valueColor = when {
                        flight.gpuIsAlert -> colors.siataAlertRed
                        flight.hasGpu -> colors.statusPositive
                        else -> colors.textMuted
                    },
                    badgeBg = if (flight.hasGpu) colors.statusPositiveBg.copy(alpha = 0.6f) else colors.surfaceSubtle,
                    modifier = Modifier.weight(1f),
                )
                SiataDataField(
                    label = "ACU",
                    value = flight.acuText.ifEmpty { "NO" },
                    valueColor = when {
                        flight.acuIsAlert -> colors.siataAlertRed
                        flight.hasAcu -> colors.statusPositive
                        else -> colors.textMuted
                    },
                    badgeBg = if (flight.hasAcu) colors.statusPositiveBg.copy(alpha = 0.6f) else colors.surfaceSubtle,
                    modifier = Modifier.weight(1f),
                )
                SiataDataField(
                    label = "APU",
                    value = flight.apuText.ifEmpty { "NO" },
                    valueColor = if (flight.hasApu) colors.statusPositive else colors.textMuted,
                    badgeBg = if (flight.hasApu) colors.statusPositiveBg.copy(alpha = 0.6f) else colors.surfaceSubtle,
                    modifier = Modifier.weight(1f),
                )
            }

            if (flight.deObse.isNotEmpty()) {
                Spacer(modifier = Modifier.height(metrics.itemGap))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(metrics.smallRadius))
                        .background(colors.remarkBg)
                        .border(0.75.dp, colors.remarkColor.copy(alpha = 0.45f), RoundedCornerShape(metrics.smallRadius))
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                ) {
                    Text(
                        text = "OBSERVACIÓN (DE_OBSE)",
                        style = SiataText.MicroLabel,
                        color = colors.remarkColor,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = flight.deObse,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textPrimary,
                    )
                }
            }

            if (flight.upd.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                SheetMetaLine(label = "UPD", value = flight.upd)
            }

            val tooltips = listOfNotNull(
                flight.etaTooltip.takeIf { it.isNotEmpty() }?.let { "ETA" to it },
                flight.etdTooltip.takeIf { it.isNotEmpty() }?.let { "ETD" to it },
                flight.matriculaTooltip.takeIf { it.isNotEmpty() }?.let { "MATRÍCULA" to it },
                flight.liderTooltip.takeIf { it.isNotEmpty() }?.let { "LÍDER" to it },
                flight.gpuTooltip.takeIf { it.isNotEmpty() }?.let { "GPU" to it },
                flight.acuTooltip.takeIf { it.isNotEmpty() }?.let { "ACU" to it },
                flight.plTooltip.takeIf { it.isNotEmpty() }?.let { "PL" to it },
                flight.psTooltip.takeIf { it.isNotEmpty() }?.let { "PS" to it },
                flight.origenTooltip.takeIf { it.isNotEmpty() }?.let { "ORIGEN" to it },
                flight.destinoTooltip.takeIf { it.isNotEmpty() }?.let { "DESTINO" to it },
                flight.remo.takeIf { it.isNotEmpty() }?.let { "REMOLQUE" to it },
            )
            if (tooltips.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(metrics.smallRadius))
                        .background(colors.surfaceSubtle)
                        .border(0.75.dp, colors.border, RoundedCornerShape(metrics.smallRadius))
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    tooltips.forEach { (key, value) ->
                        SheetMetaLine(label = key, value = value)
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))
        }
    }
}

@Composable
private fun SheetTag(
    label: String,
    foreground: Color,
    background: Color,
) {
    val shape = RoundedCornerShape(5.dp)
    Text(
        text = label,
        style = SiataText.TabularSmall,
        color = foreground,
        modifier = Modifier
            .clip(shape)
            .background(background)
            .border(0.75.dp, foreground.copy(alpha = 0.35f), shape)
            .padding(horizontal = 7.dp, vertical = 3.dp),
    )
}

@Composable
private fun SheetMetaLine(
    label: String,
    value: String,
) {
    val colors = SiataTheme.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Text(
            text = "$label:",
            style = SiataText.MicroLabel,
            color = colors.textMuted,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            color = colors.textSecondary,
        )
    }
}
