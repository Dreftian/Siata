package com.siata.app.feature.flights

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Refresh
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
import androidx.compose.ui.unit.dp
import com.siata.app.core.designsystem.SiataAccentCard
import com.siata.app.core.designsystem.SiataDataField
import com.siata.app.core.designsystem.SiataSearchField
import com.siata.app.core.designsystem.SiataSkeletonCard
import com.siata.app.core.designsystem.SiataStatusBadge
import com.siata.app.core.designsystem.SiataSurfaceCard
import com.siata.app.core.designsystem.SiataText
import com.siata.app.core.designsystem.SiataTheme

private enum class RemolqueBodyState {
    LOADING,
    ERROR,
    EMPTY,
    LIST,
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RemolqueSheet(
    uiState: FlightsUiState,
    onAction: (FlightsAction) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = SiataTheme.colors
    val metrics = SiataTheme.metrics
    val animationsEnabled = SiataTheme.animationsEnabled
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val bodyState = when {
        uiState.isLoadingRemolques && uiState.remolques.isEmpty() -> RemolqueBodyState.LOADING
        uiState.remolquesError != null && uiState.remolques.isEmpty() -> RemolqueBodyState.ERROR
        uiState.filteredRemolques.isEmpty() -> RemolqueBodyState.EMPTY
        else -> RemolqueBodyState.LIST
    }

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
                .padding(horizontal = metrics.screenPadding),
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
                    Text(
                        text = "Remolques y Servicios",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.textPrimary,
                    )
                    Text(
                        text = "${uiState.filteredRemolques.size}",
                        style = SiataText.TabularSmall,
                        color = colors.accent,
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(colors.accentMuted)
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { onAction(FlightsAction.RefreshRemolques) }) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Actualizar remolques",
                            tint = if (uiState.isLoadingRemolques) colors.accent else colors.textSecondary,
                            modifier = Modifier.size(18.dp),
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
            }

            SiataSearchField(
                value = uiState.remolquesSearchQuery,
                onValueChange = { onAction(FlightsAction.UpdateRemolquesSearch(it)) },
                placeholder = "Vuelo, matrícula, PEA o responsable...",
            )

            Spacer(modifier = Modifier.height(metrics.itemGap))

            if (animationsEnabled) {
                AnimatedContent(
                    targetState = bodyState,
                    transitionSpec = { fadeIn(tween(160)) togetherWith fadeOut(tween(120)) },
                    label = "remolqueBody",
                ) { state ->
                    RemolqueBodyContent(
                        state = state,
                        uiState = uiState,
                        onAction = onAction,
                    )
                }
            } else {
                RemolqueBodyContent(
                    state = bodyState,
                    uiState = uiState,
                    onAction = onAction,
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun RemolqueBodyContent(
    state: RemolqueBodyState,
    uiState: FlightsUiState,
    onAction: (FlightsAction) -> Unit,
) {
    val colors = SiataTheme.colors
    val metrics = SiataTheme.metrics

    when (state) {
        RemolqueBodyState.LOADING -> {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 240.dp, max = 440.dp),
                verticalArrangement = Arrangement.spacedBy(metrics.itemGap),
            ) {
                repeat(3) { SiataSkeletonCard() }
            }
        }
        RemolqueBodyState.ERROR -> {
            SiataSurfaceCard {
                Text(
                    text = "Error al cargar remolques",
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.statusDanger,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = uiState.remolquesError ?: "No se pudo consultar Servicios Individuales.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary,
                )
                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = { onAction(FlightsAction.RefreshRemolques) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.accent,
                        contentColor = colors.onAccent,
                    ),
                ) {
                    Text(text = "Reintentar", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
        RemolqueBodyState.EMPTY -> {
            SiataSurfaceCard {
                Text(
                    text = "Sin remolques coincidentes",
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.textPrimary,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (uiState.remolquesSearchQuery.isNotBlank()) {
                        "Probá limpiando el filtro de búsqueda."
                    } else {
                        "No hay servicios individuales activos en este momento."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary,
                )
            }
        }
        RemolqueBodyState.LIST -> {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 200.dp, max = 480.dp),
                verticalArrangement = Arrangement.spacedBy(metrics.itemGap),
                contentPadding = PaddingValues(bottom = 8.dp),
            ) {
                items(
                    items = uiState.filteredRemolques,
                    key = { it.uniqueKey },
                ) { item ->
                    RemolqueCard(item = item)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RemolqueCard(item: RemolqueItemUi) {
    val colors = SiataTheme.colors
    val metrics = SiataTheme.metrics

    val (badgeFg, badgeBg) = when {
        item.isDemorado -> colors.statusDanger to colors.statusDangerBg
        item.estadoLabel.equals("Aten", ignoreCase = true) || item.isConfirmado ->
            colors.statusPositive to colors.statusPositiveBg
        else -> colors.statusInfo to colors.statusInfoBg
    }

    SiataAccentCard(
        accentColor = badgeFg,
        tintWash = if (item.isDemorado) colors.statusDanger else null,
        highlighted = item.isDemorado,
        stripeWidth = 5.dp,
    ) {
        // Header: Vuelo + Tipo + Badges (wraps cleanly)
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = item.vuelo,
                style = SiataText.TabularCode,
                color = colors.flightArrival,
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .background(colors.flightArrivalBg)
                    .padding(horizontal = 6.dp, vertical = 2.dp),
            )
            if (item.tipoSolicitud.isNotEmpty()) {
                Text(
                    text = item.tipoSolicitud,
                    style = SiataText.MicroLabel,
                    color = colors.groupColor,
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(colors.groupBg)
                        .padding(horizontal = 6.dp, vertical = 3.dp),
                )
            }
            if (item.tiAten.isNotEmpty()) {
                Text(
                    text = formatRemolqueTiAten(item.tiAten),
                    style = SiataText.MicroLabel,
                    color = colors.textSecondary,
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(colors.surfaceSubtle)
                        .border(0.75.dp, colors.border, RoundedCornerShape(4.dp))
                        .padding(horizontal = 6.dp, vertical = 3.dp),
                )
            }
            if (item.isDemorado) {
                SiataStatusBadge(
                    label = "DEMORADO",
                    foreground = colors.statusDanger,
                    background = colors.statusDangerBg,
                )
            }
            if (item.estadoLabel.isNotEmpty()) {
                SiataStatusBadge(
                    label = item.estadoLabel,
                    foreground = badgeFg,
                    background = badgeBg,
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // PEA Origen -> Destino + Programado
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(metrics.smallRadius))
                    .background(colors.surfaceSubtle)
                    .border(0.75.dp, colors.border, RoundedCornerShape(metrics.smallRadius))
                    .padding(horizontal = 8.dp, vertical = 5.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = "PEA ORIGEN → DESTINO",
                    style = SiataText.MicroLabel,
                    color = colors.textMuted,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = item.peaOrigen,
                        style = SiataText.TabularCode,
                        color = colors.flightArrival,
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = colors.textMuted,
                        modifier = Modifier.size(12.dp),
                    )
                    Text(
                        text = item.peaDestin,
                        style = SiataText.TabularCode,
                        color = colors.flightDeparture,
                    )
                }
            }

            SiataDataField(
                label = "PROGRAMADO",
                value = item.fechaProg.ifEmpty { "--" },
                valueColor = colors.textPrimary,
                maxLines = 2,
                modifier = Modifier.weight(1f),
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Aeronave & Matrícula (zero truncation)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            SiataDataField(
                label = "AERONAVE",
                value = item.aeronave.ifEmpty { "--" },
                valueColor = colors.aircraftColor,
                badgeBg = colors.aircraftBg.copy(alpha = 0.55f),
                borderColor = colors.aircraftColor.copy(alpha = 0.25f),
                maxLines = 2,
                modifier = Modifier.weight(1f),
            )
            SiataDataField(
                label = "MATRÍCULA",
                value = item.matricula.ifEmpty { "--" },
                valueColor = colors.textPrimary,
                maxLines = 2,
                modifier = Modifier.weight(1f),
            )
        }

        if (item.responsable.isNotEmpty() || item.coRsir.isNotEmpty() || item.fechaReal.isNotEmpty()) {
            Spacer(modifier = Modifier.height(6.dp))
            SiataDataField(
                label = "RESPONSABLE",
                value = item.responsable.ifEmpty { "Sin responsable asignado" },
                valueColor = if (item.responsable.isNotEmpty()) colors.leaderColor else colors.textMuted,
                badgeBg = if (item.responsable.isNotEmpty()) colors.leaderBg.copy(alpha = 0.55f) else colors.surfaceSubtle,
                borderColor = if (item.responsable.isNotEmpty()) colors.leaderColor.copy(alpha = 0.28f) else colors.border,
                maxLines = 2,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        if (item.coRsir.isNotEmpty() || item.etaX.isNotEmpty() || item.etdX.isNotEmpty() || item.fechaReal.isNotEmpty()) {
            Spacer(modifier = Modifier.height(5.dp))
            HorizontalDivider(color = colors.border, thickness = 0.5.dp)
            Spacer(modifier = Modifier.height(5.dp))
            val metaParts = listOfNotNull(
                item.etaX.takeIf { it.isNotEmpty() }?.let { "ETAX: $it" },
                item.etdX.takeIf { it.isNotEmpty() }?.let { "ETDX: $it" },
                item.fechaReal.takeIf { it.isNotEmpty() }?.let { "REAL: $it" },
                item.coRsir.takeIf { it.isNotEmpty() }?.let { "RSIR: $it" },
            )
            Text(
                text = metaParts.joinToString(" · "),
                style = SiataText.TabularSmall,
                color = colors.textSecondary,
            )
        }
    }
}

private fun formatRemolqueTiAten(code: String): String = when (code.uppercase()) {
    "R" -> "R · Remolque"
    "T" -> "T · Tránsito"
    "O" -> "O · Origen"
    else -> code
}
