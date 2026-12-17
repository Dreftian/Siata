package com.siata.app.feature.flights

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.siata.app.core.datastore.FlightColumn
import com.siata.app.core.designsystem.SiataQuickFilterChip
import com.siata.app.core.designsystem.SiataSearchField
import com.siata.app.core.designsystem.SiataSectionHeader
import com.siata.app.core.designsystem.SiataText
import com.siata.app.core.designsystem.SiataTheme
import com.siata.app.core.model.ClienteBe
import com.siata.app.core.model.stripSiataHtml

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun FlightFiltersSheet(
    uiState: FlightsUiState,
    onAction: (FlightsAction) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = SiataTheme.colors
    val metrics = SiataTheme.metrics
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var airlineQuery by remember { mutableStateOf("") }

    val filteredClientes = remember(uiState.clientes, airlineQuery) {
        val q = airlineQuery.trim().lowercase()
        val list = if (uiState.clientes.none { it.idClie == 0 }) {
            listOf(ClienteBe(idClie = 0, deClie = "TODAS")) + uiState.clientes
        } else {
            uiState.clientes
        }
        if (q.isEmpty()) list
        else list.filter { cliente ->
            cliente.idClie == 0 ||
                cliente.deClie.stripSiataHtml().lowercase().contains(q) ||
                cliente.coIata.stripSiataHtml().lowercase().contains(q)
        }
    }

    val grupoItems = remember(uiState.gruposCliente) {
        if (uiState.gruposCliente.none { it.idClie == 0 }) {
            listOf(ClienteBe(idClie = 0, deClie = "TODOS")) + uiState.gruposCliente
        } else {
            uiState.gruposCliente
        }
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
            // Sheet Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column {
                    Text(
                        text = "Filtros de Pizarra",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.textPrimary,
                    )
                    Text(
                        text = "${uiState.allFlights.size} vuelos cargados",
                        style = SiataText.TabularSmall,
                        color = colors.textMuted,
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    if (uiState.activeServerFilterCount > 0 || uiState.selectedFilter != FlightBoardFilter.ALL) {
                        TextButton(
                            onClick = {
                                airlineQuery = ""
                                onAction(FlightsAction.ResetServerFilters)
                            },
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.RestartAlt,
                                contentDescription = null,
                                tint = colors.accent,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Restablecer",
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.accent,
                            )
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Cerrar filtros",
                            tint = colors.textSecondary,
                        )
                    }
                }
            }

            if (uiState.isLoadingCatalogs || uiState.isLoadingClientes) {
                LinearProgressIndicator(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(2.dp),
                    color = colors.accent,
                    trackColor = colors.surfaceSubtle,
                )
            } else {
                HorizontalDivider(color = colors.border, thickness = 1.dp)
            }

            Spacer(modifier = Modifier.height(metrics.sectionGap))

            // Intervalo + Tipo + Fuselaje
            SiataSectionHeader(title = "Intervalo y operación")
            Spacer(modifier = Modifier.height(6.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                FlightFilterCatalog.intervalos.forEach { option ->
                    SiataQuickFilterChip(
                        label = option.label,
                        selected = uiState.queryParams.intervalo == option.value,
                        selectedAccent = colors.flightArrival,
                        selectedBg = colors.flightArrivalBg,
                        onClick = { onAction(FlightsAction.SelectIntervalo(option.value)) },
                    )
                }
                FlightFilterCatalog.tipos.forEach { option ->
                    SiataQuickFilterChip(
                        label = if (option.value == -1) "Tipo: Todos" else "Tipo: ${option.label}",
                        selected = uiState.queryParams.tipo == option.value,
                        selectedAccent = colors.flightDeparture,
                        selectedBg = colors.flightDepartureBg,
                        onClick = { onAction(FlightsAction.SelectTipo(option.value)) },
                    )
                }
                FlightFilterCatalog.fuselajes.forEach { option ->
                    SiataQuickFilterChip(
                        label = if (option.value == 0) "Fuselaje: Todos" else "Fuselaje: ${option.label}",
                        selected = uiState.queryParams.idFuse == option.value,
                        selectedAccent = colors.aircraftColor,
                        selectedBg = colors.aircraftBg,
                        onClick = { onAction(FlightsAction.SelectFuselaje(option.value)) },
                    )
                }
            }

            Spacer(modifier = Modifier.height(metrics.sectionGap))
            SiataSectionHeader(title = "Visibilidad (ocultar)")
            Spacer(modifier = Modifier.height(6.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                SiataQuickFilterChip(
                    label = "Ya cayeron (ATA)",
                    selected = uiState.hideLandedFlights,
                    count = uiState.landedCount,
                    selectedAccent = colors.remarkColor,
                    selectedBg = colors.remarkBg,
                    onClick = { onAction(FlightsAction.ToggleHideLanded) },
                )
                SiataQuickFilterChip(
                    label = "Van a caer",
                    selected = uiState.hideIncomingSoonFlights,
                    count = uiState.incomingSoonCount,
                    selectedAccent = colors.remarkColor,
                    selectedBg = colors.remarkBg,
                    onClick = { onAction(FlightsAction.ToggleHideIncomingSoon) },
                )
                SiataQuickFilterChip(
                    label = "Faltan caer",
                    selected = uiState.hidePendingArrivalFlights,
                    count = uiState.pendingArrivalCount,
                    selectedAccent = colors.remarkColor,
                    selectedBg = colors.remarkBg,
                    onClick = { onAction(FlightsAction.ToggleHidePendingArrival) },
                )
            }

            Spacer(modifier = Modifier.height(metrics.sectionGap))
            SiataSectionHeader(
                title = "Columnas visibles",
                countText = "${uiState.visibleColumns.size}/${FlightColumn.entries.size}",
            )
            Spacer(modifier = Modifier.height(6.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                SiataQuickFilterChip(
                    label = "Todas (16)",
                    selected = uiState.visibleColumns == FlightColumn.ALL,
                    selectedAccent = colors.accent,
                    selectedBg = colors.accentMuted,
                    onClick = { onAction(FlightsAction.SetVisibleFlightColumns(FlightColumn.ALL)) },
                )
                SiataQuickFilterChip(
                    label = "Esenciales",
                    selected = uiState.visibleColumns == FlightColumn.ESSENTIAL_PRESET,
                    selectedAccent = colors.flightArrival,
                    selectedBg = colors.flightArrivalBg,
                    onClick = { onAction(FlightsAction.SetVisibleFlightColumns(FlightColumn.ESSENTIAL_PRESET)) },
                )
                SiataQuickFilterChip(
                    label = "Equipos",
                    selected = uiState.visibleColumns == FlightColumn.EQUIPMENT_PRESET,
                    selectedAccent = colors.flightDeparture,
                    selectedBg = colors.flightDepartureBg,
                    onClick = { onAction(FlightsAction.SetVisibleFlightColumns(FlightColumn.EQUIPMENT_PRESET)) },
                )
                SiataQuickFilterChip(
                    label = "Personalizar…",
                    selected = uiState.visibleColumns != FlightColumn.ALL &&
                        uiState.visibleColumns != FlightColumn.ESSENTIAL_PRESET &&
                        uiState.visibleColumns != FlightColumn.EQUIPMENT_PRESET,
                    selectedAccent = colors.leaderColor,
                    selectedBg = colors.leaderBg,
                    onClick = {
                        onDismiss()
                        onAction(FlightsAction.OpenColumnsSheet)
                    },
                )
            }

            if (uiState.zonas.isNotEmpty()) {
                Spacer(modifier = Modifier.height(metrics.sectionGap))
                SiataSectionHeader(title = "Zona")
                Spacer(modifier = Modifier.height(6.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    items(uiState.zonas, key = { it.idLista }) { zona ->
                        val label = zona.deLista.stripSiataHtml().ifEmpty { "Zona ${zona.idLista}" }
                        SiataQuickFilterChip(
                            label = label,
                            selected = uiState.queryParams.idZona == zona.idLista,
                            selectedAccent = colors.leaderColor,
                            selectedBg = colors.leaderBg,
                            onClick = { onAction(FlightsAction.SelectZona(zona.idLista)) },
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(metrics.sectionGap))

            // Grupo de Clientes
            SiataSectionHeader(
                title = "Grupo de clientes",
                countText = uiState.selectedGrupoLabel,
            )
            Spacer(modifier = Modifier.height(6.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                items(grupoItems, key = { it.idClie }) { grupo ->
                    val label = grupo.deClie.stripSiataHtml().ifEmpty { "Grupo ${grupo.idClie}" }
                    SiataQuickFilterChip(
                        label = label,
                        selected = uiState.queryParams.idClieGrpo == grupo.idClie,
                        selectedAccent = colors.groupColor,
                        selectedBg = colors.groupBg,
                        onClick = {
                            airlineQuery = ""
                            onAction(FlightsAction.SelectGrupo(grupo.idClie))
                        },
                    )
                }
            }

            Spacer(modifier = Modifier.height(metrics.sectionGap))

            // Aerolínea / Cliente
            SiataSectionHeader(
                title = "Aerolínea / Cliente",
                countText = "${filteredClientes.size}",
            )
            Spacer(modifier = Modifier.height(6.dp))
            SiataSearchField(
                value = airlineQuery,
                onValueChange = { airlineQuery = it },
                placeholder = "Buscar aerolínea o IATA...",
            )
            Spacer(modifier = Modifier.height(8.dp))

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 120.dp, max = 250.dp)
                    .clip(RoundedCornerShape(metrics.cornerRadius))
                    .background(colors.surfaceSubtle)
                    .border(1.dp, colors.border, RoundedCornerShape(metrics.cornerRadius)),
                contentPadding = PaddingValues(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                items(
                    items = filteredClientes,
                    key = { "${it.idClie}_${it.coIata.orEmpty()}" },
                ) { cliente ->
                    val selected = uiState.queryParams.idClie == cliente.idClie
                    val name = cliente.deClie.stripSiataHtml().ifEmpty { "Cliente ${cliente.idClie}" }
                    val iata = cliente.coIata.stripSiataHtml()
                    val rowShape = RoundedCornerShape(metrics.smallRadius)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(rowShape)
                            .background(if (selected) colors.accentMuted else colors.surface)
                            .border(
                                width = if (selected) 1.dp else 0.5.dp,
                                color = if (selected) colors.accent else colors.border,
                                shape = rowShape,
                            )
                            .clickable { onAction(FlightsAction.SelectCliente(cliente.idClie)) }
                            .padding(horizontal = 10.dp, vertical = if (metrics.isCompact) 7.dp else 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            if (iata.isNotEmpty()) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(if (selected) colors.accent.copy(alpha = 0.2f) else colors.surfaceSubtle)
                                        .padding(horizontal = 6.dp, vertical = 2.dp),
                                ) {
                                    Text(
                                        text = iata,
                                        style = SiataText.TabularSmall.copy(fontWeight = FontWeight.Bold),
                                        color = if (selected) colors.accent else colors.textSecondary,
                                    )
                                }
                            }
                            Text(
                                text = name,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (selected) colors.accent else colors.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        if (selected) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = "Seleccionado",
                                tint = colors.accent,
                                modifier = Modifier.size(16.dp),
                            )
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
                    text = "Ver ${uiState.filteredFlights.size} vuelos",
                    style = MaterialTheme.typography.labelLarge,
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}
