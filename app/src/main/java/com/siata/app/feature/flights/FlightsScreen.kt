package com.siata.app.feature.flights

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed as gridItemsIndexed
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckBox
import androidx.compose.material.icons.rounded.CheckBoxOutlineBlank
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.ElectricalServices
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.TableRows
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material.icons.rounded.ViewColumn
import androidx.compose.material.icons.rounded.ViewCompact
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.siata.app.core.datastore.FlightColumn
import com.siata.app.core.datastore.FlightViewMode
import com.siata.app.core.designsystem.SiataColors
import com.siata.app.core.designsystem.SiataCompactFilterBox
import com.siata.app.core.designsystem.SiataCompactFilterOption
import com.siata.app.core.designsystem.SiataDataField
import com.siata.app.core.designsystem.SiataQuickFilterChip
import com.siata.app.core.designsystem.SiataRowTint
import com.siata.app.core.designsystem.SiataSearchField
import com.siata.app.core.designsystem.SiataSectionHeader
import com.siata.app.core.designsystem.SiataSkeletonCard
import com.siata.app.core.designsystem.SiataSurfaceCard
import com.siata.app.core.designsystem.SiataText
import com.siata.app.core.designsystem.SiataTheme
import com.siata.app.core.designsystem.SiataWindowSize
import com.siata.app.core.designsystem.siataRowColors
import com.siata.app.core.model.ListaBe
import com.siata.app.core.model.stripSiataHtml

private enum class FlightsBodyState {
    LOADING,
    ERROR,
    EMPTY,
    LIST,
}

private object TableColWidths {
    val vl = 86.dp
    val vs = 86.dp
    val tiAten = 46.dp
    val modelo = 128.dp
    val origen = 66.dp
    val destino = 66.dp
    val eta = 58.dp
    val etd = 58.dp
    val matricula = 118.dp
    val pl = 52.dp
    val ps = 52.dp
    val lider = 172.dp
    val gpu = 52.dp
    val acu = 52.dp
    val apu = 52.dp
    val obs = 62.dp
}

@Composable
fun FlightsScreen(
    uiState: FlightsUiState,
    onSearchQueryChange: (String) -> Unit,
    onFilterSelected: (FlightBoardFilter) -> Unit,
    onFlightToggleExpand: (String) -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    onAction: (FlightsAction) -> Unit = uiState.onAction,
) {
    val colors = SiataTheme.colors
    val metrics = SiataTheme.metrics
    val animationsEnabled = SiataTheme.animationsEnabled
    val windowInfo = SiataTheme.windowInfo
    val showKpiStrip = SiataTheme.showKpiStrip
    val compactFilterBox = SiataTheme.compactFilterBox
    val flightViewMode = SiataTheme.flightViewMode
    val useSiataWebColors = SiataTheme.useSiataWebColors

    val bodyState = when {
        uiState.isLoading && uiState.allFlights.isEmpty() -> FlightsBodyState.LOADING
        uiState.errorMessage != null && uiState.allFlights.isEmpty() -> FlightsBodyState.ERROR
        uiState.filteredFlights.isEmpty() -> FlightsBodyState.EMPTY
        else -> FlightsBodyState.LIST
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = metrics.screenPadding),
    ) {
        Spacer(modifier = Modifier.height(if (showKpiStrip) metrics.sectionGap else metrics.itemGap))

        if (showKpiStrip) {
            FlightKpiStrip(
                total = uiState.totalCount,
                active = uiState.activeCount,
                alerts = uiState.alertOrObsCount,
            )
            Spacer(modifier = Modifier.height(metrics.itemGap))
        }

        // Search + ViewMode toggle + Remolques + Manual Refresh Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            SiataSearchField(
                value = uiState.searchQuery,
                onValueChange = onSearchQueryChange,
                placeholder = if (windowInfo.isNarrow) {
                    "Vuelo, matrícula..."
                } else {
                    "Vuelo, matrícula, ruta, líder..."
                },
                modifier = Modifier.weight(1f),
            )
            ViewModeDropdownButton(
                mode = flightViewMode,
                onSelectMode = { mode -> onAction(FlightsAction.SetFlightViewMode(mode)) },
            )
            RemolquesQuickButton(
                count = uiState.remolquesCount,
                showLabel = windowInfo.isWideLayout,
                onClick = { onAction(FlightsAction.OpenRemolquesSheet) },
            )
            RefreshSquareButton(
                isRefreshing = uiState.isRefreshing,
                animationsEnabled = animationsEnabled,
                onClick = onRefresh,
            )
        }

        Spacer(modifier = Modifier.height(metrics.itemGap))

        if (compactFilterBox) {
            CompactFilterRow(
                uiState = uiState,
                onFilterSelected = onFilterSelected,
                onAction = onAction,
            )
        } else {
            ExpandedFlightFilterBar(
                uiState = uiState,
                onFilterSelected = onFilterSelected,
                onAction = onAction,
            )
        }

        Spacer(modifier = Modifier.height(metrics.itemGap))

        // Compact inline telemetry header
        val countLabel = if (uiState.filteredFlights.size != uiState.allFlights.size) {
            "${uiState.filteredFlights.size}/${uiState.allFlights.size}"
        } else {
            "${uiState.filteredFlights.size}"
        }
        SiataSectionHeader(
            title = if (showKpiStrip) {
                "Pizarra operativa"
            } else {
                "${uiState.totalCount} vuelos · ${uiState.activeCount} aten · ${uiState.alertOrObsCount} obs"
            },
            countText = if (showKpiStrip) countLabel else if (uiState.filteredFlights.size != uiState.allFlights.size) countLabel else null,
            trailing = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    val syncText = if (uiState.autoRefreshEnabled) {
                        "${uiState.refreshIntervalSeconds}s"
                    } else {
                        "MAN"
                    }
                    Text(
                        text = "$syncText · ${uiState.lastUpdated}",
                        style = SiataText.TabularSmall,
                        color = colors.textMuted,
                    )
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(
                                when {
                                    uiState.errorMessage != null -> colors.statusDanger
                                    uiState.isLiveMode -> colors.statusPositive
                                    else -> colors.secondaryAccent
                                },
                            ),
                    )
                }
            },
        )

        if (uiState.errorMessage != null && uiState.allFlights.isNotEmpty()) {
            Spacer(modifier = Modifier.height(metrics.itemGap))
            InlineErrorBanner(
                message = uiState.errorMessage,
                onRetry = onRefresh,
            )
        }

        Spacer(modifier = Modifier.height(metrics.itemGap))

        if (animationsEnabled) {
            AnimatedContent(
                targetState = bodyState,
                transitionSpec = {
                    fadeIn(tween(180)) togetherWith fadeOut(tween(140))
                },
                label = "flightsBody",
                modifier = Modifier.weight(1f),
            ) { state ->
                FlightsBodyContent(
                    state = state,
                    uiState = uiState,
                    flightViewMode = flightViewMode,
                    useSiataWebColors = useSiataWebColors,
                    gridColumns = windowInfo.recommendedGridColumns,
                    isNarrow = windowInfo.isNarrow,
                    onFlightToggleExpand = onFlightToggleExpand,
                    onRefresh = onRefresh,
                    onAction = onAction,
                )
            }
        } else {
            Box(modifier = Modifier.weight(1f)) {
                FlightsBodyContent(
                    state = bodyState,
                    uiState = uiState,
                    flightViewMode = flightViewMode,
                    useSiataWebColors = useSiataWebColors,
                    gridColumns = windowInfo.recommendedGridColumns,
                    isNarrow = windowInfo.isNarrow,
                    onFlightToggleExpand = onFlightToggleExpand,
                    onRefresh = onRefresh,
                    onAction = onAction,
                )
            }
        }
    }

    if (uiState.isFiltersSheetOpen) {
        FlightFiltersSheet(
            uiState = uiState,
            onAction = onAction,
            onDismiss = { onAction(FlightsAction.DismissFiltersSheet) },
        )
    }

    if (uiState.isColumnsSheetOpen) {
        FlightColumnsSheet(
            visibleColumns = uiState.visibleColumns,
            onAction = onAction,
            onDismiss = { onAction(FlightsAction.DismissColumnsSheet) },
        )
    }

    if (uiState.isRemolquesSheetOpen) {
        RemolqueSheet(
            uiState = uiState,
            onAction = onAction,
            onDismiss = { onAction(FlightsAction.DismissRemolquesSheet) },
        )
    }

    uiState.detailFlight?.let { detailFlight ->
        FlightDetailBottomSheet(
            flight = detailFlight,
            onDismiss = { onAction(FlightsAction.DismissFlightDetail) },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CompactFilterRow(
    uiState: FlightsUiState,
    onFilterSelected: (FlightBoardFilter) -> Unit,
    onAction: (FlightsAction) -> Unit,
) {
    val colors = SiataTheme.colors
    val filterOptions = remember(
        uiState.allFlights,
    ) {
        FlightBoardFilter.entries.map { filter ->
            val icon = when (filter) {
                FlightBoardFilter.ALL -> Icons.Rounded.FilterList
                FlightBoardFilter.ACTIVE -> Icons.Rounded.Flight
                FlightBoardFilter.WITH_LEADER -> Icons.Rounded.Person
                FlightBoardFilter.GPU_ACU -> Icons.Rounded.ElectricalServices
                FlightBoardFilter.WITH_OBS -> Icons.Rounded.WarningAmber
            }
            SiataCompactFilterOption(
                value = filter,
                label = filter.label,
                count = uiState.countFor(filter),
                icon = icon,
            )
        }
    }

    val (activeAccent, activeBg) = when (uiState.selectedFilter) {
        FlightBoardFilter.ALL -> colors.accent to colors.accentMuted
        FlightBoardFilter.ACTIVE -> colors.statusPositive to colors.statusPositiveBg
        FlightBoardFilter.WITH_LEADER -> colors.leaderColor to colors.leaderBg
        FlightBoardFilter.GPU_ACU -> colors.flightArrival to colors.flightArrivalBg
        FlightBoardFilter.WITH_OBS -> colors.remarkColor to colors.remarkBg
    }

    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        SiataCompactFilterBox(
            options = filterOptions,
            selectedValue = uiState.selectedFilter,
            onSelect = onFilterSelected,
            labelPrefix = "Filtro",
            activeHighlight = uiState.selectedFilter != FlightBoardFilter.ALL,
            accentColor = activeAccent,
            accentBg = activeBg,
        )

        HideFlightsDropdownBox(
            uiState = uiState,
            onAction = onAction,
        )

        val serverCount = uiState.activeServerFilterCount
        val webActive = serverCount > 0
        ServerChip(
            label = if (uiState.queryParams.idClie != 0) {
                uiState.selectedClienteLabel
            } else if (uiState.queryParams.idClieGrpo != 0) {
                uiState.selectedGrupoLabel
            } else {
                "Filtros Web"
            },
            selected = webActive,
            selectedAccent = if (SiataTheme.useSiataWebColors) colors.siataNavy else colors.groupColor,
            selectedBg = if (SiataTheme.useSiataWebColors) colors.siataNavy.copy(alpha = 0.16f) else colors.groupBg,
            leadingIcon = Icons.Rounded.Tune,
            badgeCount = serverCount.takeIf { it > 0 },
            showDropdownArrow = true,
            onClick = { onAction(FlightsAction.OpenFiltersSheet) },
        )

        val nextIntervalo = if (uiState.queryParams.intervalo == "1") "2" else "1"
        ServerChip(
            label = if (uiState.queryParams.intervalo == "2") "Por Día" else "-3/+6h",
            selected = uiState.queryParams.intervalo != "1",
            selectedAccent = colors.flightArrival,
            selectedBg = colors.flightArrivalBg,
            leadingIcon = Icons.Rounded.Schedule,
            showDropdownArrow = false,
            onClick = { onAction(FlightsAction.SelectIntervalo(nextIntervalo)) },
        )

        val colsCount = uiState.visibleColumns.size
        val totalCols = FlightColumn.entries.size
        ServerChip(
            label = "Columnas ($colsCount/$totalCols)",
            selected = colsCount < totalCols,
            selectedAccent = colors.aircraftColor,
            selectedBg = colors.aircraftBg,
            leadingIcon = Icons.Rounded.ViewColumn,
            showDropdownArrow = true,
            onClick = { onAction(FlightsAction.OpenColumnsSheet) },
        )
    }
}

@Composable
private fun HideFlightsDropdownBox(
    uiState: FlightsUiState,
    onAction: (FlightsAction) -> Unit,
) {
    val colors = SiataTheme.colors
    val metrics = SiataTheme.metrics
    var expanded by remember { mutableStateOf(false) }

    val hiddenCount = uiState.hiddenActiveCount
    val isActive = hiddenCount > 0
    val accentColor = colors.remarkColor
    val bgColor = if (isActive) colors.remarkBg else colors.surfaceSubtle
    val borderColor = if (isActive || expanded) accentColor else colors.border
    val fgColor = if (isActive) accentColor else colors.textSecondary
    val shape = RoundedCornerShape(metrics.smallRadius)

    Box {
        Row(
            modifier = Modifier
                .height(metrics.chipHeight + 2.dp)
                .clip(shape)
                .background(bgColor)
                .border(1.dp, borderColor, shape)
                .clickable { expanded = true }
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.VisibilityOff,
                contentDescription = null,
                tint = if (isActive) accentColor else colors.textMuted,
                modifier = Modifier.size(14.dp),
            )
            Text(
                text = if (isActive) "Ocultar ($hiddenCount)" else "Ocultar",
                style = MaterialTheme.typography.labelMedium,
                color = if (isActive) accentColor else colors.textPrimary,
                maxLines = 1,
            )
            Icon(
                imageVector = Icons.Rounded.ArrowDropDown,
                contentDescription = "Abrir opciones de visibilidad",
                tint = fgColor,
                modifier = Modifier.size(16.dp),
            )
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            containerColor = colors.surfaceElevated,
        ) {
            HideMenuItem(
                label = "Ya cayeron (con ATA)",
                count = uiState.landedCount,
                checked = uiState.hideLandedFlights,
                onClick = { onAction(FlightsAction.ToggleHideLanded) },
            )
            HideMenuItem(
                label = "Van a caer (próximos)",
                count = uiState.incomingSoonCount,
                checked = uiState.hideIncomingSoonFlights,
                onClick = { onAction(FlightsAction.ToggleHideIncomingSoon) },
            )
            HideMenuItem(
                label = "Faltan caer (pendientes)",
                count = uiState.pendingArrivalCount,
                checked = uiState.hidePendingArrivalFlights,
                onClick = { onAction(FlightsAction.ToggleHidePendingArrival) },
            )
        }
    }
}

@Composable
private fun HideMenuItem(
    label: String,
    count: Int,
    checked: Boolean,
    onClick: () -> Unit,
) {
    val colors = SiataTheme.colors
    DropdownMenuItem(
        text = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (checked) colors.remarkColor else colors.textPrimary,
                    fontWeight = if (checked) FontWeight.SemiBold else FontWeight.Normal,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = count.toString(),
                    style = SiataText.TabularSmall,
                    color = if (checked) colors.remarkColor else colors.textMuted,
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(if (checked) colors.remarkBg else colors.surfaceSubtle)
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                )
            }
        },
        leadingIcon = {
            Icon(
                imageVector = if (checked) Icons.Rounded.CheckBox else Icons.Rounded.CheckBoxOutlineBlank,
                contentDescription = null,
                tint = if (checked) colors.remarkColor else colors.textMuted,
                modifier = Modifier.size(18.dp),
            )
        },
        onClick = onClick,
    )
}

@Composable
private fun FlightsBodyContent(
    state: FlightsBodyState,
    uiState: FlightsUiState,
    flightViewMode: FlightViewMode,
    useSiataWebColors: Boolean,
    gridColumns: Int,
    isNarrow: Boolean,
    onFlightToggleExpand: (String) -> Unit,
    onRefresh: () -> Unit,
    onAction: (FlightsAction) -> Unit,
) {
    val colors = SiataTheme.colors
    val metrics = SiataTheme.metrics

    when (state) {
        FlightsBodyState.LOADING -> {
            LazyVerticalGrid(
                columns = GridCells.Fixed(gridColumns),
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(metrics.itemGap),
                verticalArrangement = Arrangement.spacedBy(metrics.itemGap),
                contentPadding = PaddingValues(bottom = 16.dp),
            ) {
                items(6, key = { "skeleton_$it" }) {
                    SiataSkeletonCard()
                }
            }
        }
        FlightsBodyState.ERROR -> {
            SiataSurfaceCard {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CloudOff,
                        contentDescription = null,
                        tint = colors.statusDanger,
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        text = "No se pudo cargar la pizarra",
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.statusDanger,
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = uiState.errorMessage ?: "Error de conexión con Siata.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary,
                )
                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = onRefresh,
                    shape = RoundedCornerShape(metrics.smallRadius),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.accent,
                        contentColor = colors.onAccent,
                    ),
                ) {
                    Text(text = "Reintentar", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
        FlightsBodyState.EMPTY -> {
            val hasFilters = uiState.searchQuery.isNotBlank() ||
                uiState.selectedFilter != FlightBoardFilter.ALL ||
                uiState.activeServerFilterCount > 0
            SiataSurfaceCard {
                Text(
                    text = "Sin vuelos coincidentes",
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.textPrimary,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (hasFilters) {
                        "Ajustá los filtros activos o limpiá la búsqueda para ver los vuelos disponibles."
                    } else {
                        "No hay itinerarios reportados para este rango horario."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary,
                )
                Spacer(modifier = Modifier.height(10.dp))
                if (hasFilters) {
                    Button(
                        onClick = { onAction(FlightsAction.ResetServerFilters) },
                        shape = RoundedCornerShape(metrics.smallRadius),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.accent,
                            contentColor = colors.onAccent,
                        ),
                    ) {
                        Text(text = "Limpiar filtros", style = MaterialTheme.typography.labelLarge)
                    }
                } else {
                    Button(
                        onClick = onRefresh,
                        shape = RoundedCornerShape(metrics.smallRadius),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.accent,
                            contentColor = colors.onAccent,
                        ),
                    ) {
                        Text(text = "Actualizar", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
        FlightsBodyState.LIST -> {
            when (flightViewMode) {
                FlightViewMode.HORIZONTAL_TABLE -> {
                    SiataHorizontalFlightsTable(
                        flights = uiState.filteredFlights,
                        visibleColumns = uiState.visibleColumns,
                        useSiataWebColors = useSiataWebColors,
                        onRowClick = { flight ->
                            onAction(FlightsAction.OpenFlightDetail(flight.uniqueKey))
                        },
                    )
                }
                FlightViewMode.RESPONSIVE_TABLE -> {
                    SiataResponsiveFlightsTable(
                        flights = uiState.filteredFlights,
                        visibleColumns = uiState.visibleColumns,
                        useSiataWebColors = useSiataWebColors,
                        windowSize = SiataTheme.windowSize,
                        onRowClick = { flight ->
                            onAction(FlightsAction.OpenFlightDetail(flight.uniqueKey))
                        },
                    )
                }
                FlightViewMode.CARDS -> {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(gridColumns),
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.spacedBy(metrics.itemGap),
                        verticalArrangement = Arrangement.spacedBy(metrics.itemGap),
                        contentPadding = PaddingValues(bottom = 16.dp),
                    ) {
                        gridItemsIndexed(
                            items = uiState.filteredFlights,
                            key = { _, it -> it.uniqueKey },
                        ) { index, flight ->
                            FlightBoardCard(
                                flight = flight,
                                index = index,
                                visibleColumns = uiState.visibleColumns,
                                useSiataWebColors = useSiataWebColors,
                                expanded = uiState.expandedFlightId == flight.uniqueKey,
                                isNarrow = isNarrow,
                                onClick = { onFlightToggleExpand(flight.uniqueKey) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SiataHorizontalFlightsTable(
    flights: List<FlightItemUi>,
    visibleColumns: Set<FlightColumn>,
    useSiataWebColors: Boolean,
    onRowClick: (FlightItemUi) -> Unit,
) {
    val colors = SiataTheme.colors
    val metrics = SiataTheme.metrics
    val scrollState = rememberScrollState()
    val shape = RoundedCornerShape(metrics.smallRadius)
    val activeColumns = remember(visibleColumns) {
        FlightColumn.entries.filter { it in visibleColumns }.ifEmpty { listOf(FlightColumn.VL) }
    }

    val headerBg = if (useSiataWebColors) colors.siataGridHeader else colors.surfaceElevated
    val headerText = if (useSiataWebColors) colors.siataGridHeaderText else colors.textPrimary
    val outerBorder = if (useSiataWebColors) colors.siataGridBorder else colors.border

    Column(
        modifier = Modifier
            .fillMaxSize()
            .clip(shape)
            .border(1.dp, outerBorder, shape),
    ) {
        // Sticky SIATA Table Header synchronized with horizontal scroll
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(scrollState)
                .background(headerBg)
                .height(IntrinsicSize.Min),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(modifier = Modifier.width(4.dp).fillMaxHeight().background(headerBg))
            activeColumns.forEachIndexed { idx, column ->
                val isLast = idx == activeColumns.lastIndex
                val (width, align) = horizontalColumnSpec(column)
                TableHeaderCell(
                    title = column.label,
                    width = width,
                    textColor = headerText,
                    borderColor = outerBorder,
                    align = align,
                    showDivider = !isLast,
                )
            }
        }

        HorizontalDivider(color = outerBorder, thickness = 1.dp)

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 16.dp),
        ) {
            itemsIndexed(
                items = flights,
                key = { _, it -> it.uniqueKey },
            ) { index, flight ->
                val rowTint = siataRowColors(
                    styleRow = flight.rowColor,
                    colors = colors,
                    useSiataWebColors = useSiataWebColors,
                    alternateRow = index % 2 == 1,
                )
                SiataHorizontalFlightRow(
                    flight = flight,
                    activeColumns = activeColumns,
                    rowTint = rowTint,
                    scrollState = scrollState,
                    onClick = { onRowClick(flight) },
                )
                HorizontalDivider(color = rowTint.borderColor, thickness = 0.75.dp)
            }
        }
    }
}

private fun horizontalColumnSpec(column: FlightColumn): Pair<Dp, TextAlign> = when (column) {
    FlightColumn.VL -> TableColWidths.vl to TextAlign.Start
    FlightColumn.VS -> TableColWidths.vs to TextAlign.Start
    FlightColumn.TI -> TableColWidths.tiAten to TextAlign.Center
    FlightColumn.MODELO -> TableColWidths.modelo to TextAlign.Start
    FlightColumn.ORIGEN -> TableColWidths.origen to TextAlign.Center
    FlightColumn.DESTINO -> TableColWidths.destino to TextAlign.Center
    FlightColumn.ETA -> TableColWidths.eta to TextAlign.Center
    FlightColumn.ETD -> TableColWidths.etd to TextAlign.Center
    FlightColumn.MATRICULA -> TableColWidths.matricula to TextAlign.Start
    FlightColumn.PL -> TableColWidths.pl to TextAlign.Center
    FlightColumn.PS -> TableColWidths.ps to TextAlign.Center
    FlightColumn.LIDER -> TableColWidths.lider to TextAlign.Start
    FlightColumn.GPU -> TableColWidths.gpu to TextAlign.Center
    FlightColumn.ACU -> TableColWidths.acu to TextAlign.Center
    FlightColumn.APU -> TableColWidths.apu to TextAlign.Center
    FlightColumn.OBS -> TableColWidths.obs to TextAlign.Center
}

@Composable
private fun TableHeaderCell(
    title: String,
    width: Dp,
    textColor: Color,
    borderColor: Color,
    align: TextAlign = TextAlign.Start,
    showDivider: Boolean = true,
) {
    Row(
        modifier = Modifier
            .width(width)
            .height(IntrinsicSize.Min),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = SiataText.MicroLabel.copy(fontWeight = FontWeight.Bold),
            color = textColor,
            textAlign = align,
            maxLines = 1,
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 6.dp, vertical = 7.dp),
        )
        if (showDivider) {
            Box(
                modifier = Modifier
                    .width(0.75.dp)
                    .fillMaxHeight()
                    .background(borderColor.copy(alpha = 0.75f)),
            )
        }
    }
}

@Composable
private fun SiataHorizontalFlightRow(
    flight: FlightItemUi,
    activeColumns: List<FlightColumn>,
    rowTint: SiataRowTint,
    scrollState: androidx.compose.foundation.ScrollState,
    onClick: () -> Unit,
) {
    val colors = SiataTheme.colors
    val metrics = SiataTheme.metrics
    val rowPadV = if (metrics.isCompact) 6.dp else 8.dp

    val etaColor = resolveTableCellColor(
        isAlert = flight.etaIsAlert,
        rawColor = flight.etaColor,
        rowTint = rowTint,
        colors = colors,
        fallback = rowTint.primaryText,
    )
    val etdColor = resolveTableCellColor(
        isAlert = flight.etdIsAlert,
        rawColor = flight.etdColor,
        rowTint = rowTint,
        colors = colors,
        fallback = rowTint.primaryText,
    )
    val liderColor = resolveTableCellColor(
        isAlert = flight.liderIsAlert,
        rawColor = flight.liderColor,
        rowTint = rowTint,
        colors = colors,
        fallback = if (flight.lider.isNotEmpty()) rowTint.primaryText else rowTint.secondaryText,
    )
    val gpuColor = resolveTableCellColor(
        isAlert = flight.gpuIsAlert,
        rawColor = flight.gpuColor,
        rowTint = rowTint,
        colors = colors,
        fallback = if (flight.hasGpu) rowTint.primaryText else rowTint.secondaryText,
    )
    val acuColor = resolveTableCellColor(
        isAlert = flight.acuIsAlert,
        rawColor = flight.acuColor,
        rowTint = rowTint,
        colors = colors,
        fallback = if (flight.hasAcu) rowTint.primaryText else rowTint.secondaryText,
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(scrollState)
            .background(rowTint.containerColor)
            .clickable(onClick = onClick)
            .height(IntrinsicSize.Min),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .width(4.dp)
                .fillMaxHeight()
                .background(rowTint.stripeColor),
        )
        activeColumns.forEachIndexed { idx, column ->
            val isLast = idx == activeColumns.lastIndex
            val (width, align) = horizontalColumnSpec(column)
            when (column) {
                FlightColumn.VL -> TableBodyCell(
                    text = flight.vueloLl.ifEmpty { "--" },
                    width = width,
                    color = rowTint.primaryText,
                    borderColor = rowTint.borderColor,
                    bold = flight.vueloLl.isNotEmpty(),
                    align = align,
                    showDivider = !isLast,
                    padV = rowPadV,
                )
                FlightColumn.VS -> TableBodyCell(
                    text = flight.vueloSl.ifEmpty { "--" },
                    width = width,
                    color = rowTint.primaryText,
                    borderColor = rowTint.borderColor,
                    bold = flight.vueloSl.isNotEmpty(),
                    align = align,
                    showDivider = !isLast,
                    padV = rowPadV,
                )
                FlightColumn.TI -> TableBodyCell(
                    text = flight.tiAten.ifEmpty { "--" },
                    width = width,
                    color = rowTint.secondaryText,
                    borderColor = rowTint.borderColor,
                    align = align,
                    showDivider = !isLast,
                    padV = rowPadV,
                )
                FlightColumn.MODELO -> TableBodyCell(
                    text = flight.aeronave.ifEmpty { "--" },
                    width = width,
                    color = rowTint.primaryText,
                    borderColor = rowTint.borderColor,
                    bold = true,
                    align = align,
                    maxLines = 2,
                    showDivider = !isLast,
                    padV = rowPadV,
                )
                FlightColumn.ORIGEN -> TableBodyCell(
                    text = flight.origen,
                    width = width,
                    color = rowTint.primaryText,
                    borderColor = rowTint.borderColor,
                    bold = true,
                    align = align,
                    showDivider = !isLast,
                    padV = rowPadV,
                )
                FlightColumn.DESTINO -> TableBodyCell(
                    text = flight.destino,
                    width = width,
                    color = rowTint.primaryText,
                    borderColor = rowTint.borderColor,
                    bold = true,
                    align = align,
                    showDivider = !isLast,
                    padV = rowPadV,
                )
                FlightColumn.ETA -> TableBodyCell(
                    text = flight.eta,
                    width = width,
                    color = etaColor,
                    borderColor = rowTint.borderColor,
                    bold = true,
                    align = align,
                    showDivider = !isLast,
                    padV = rowPadV,
                )
                FlightColumn.ETD -> TableBodyCell(
                    text = flight.etd,
                    width = width,
                    color = etdColor,
                    borderColor = rowTint.borderColor,
                    bold = true,
                    align = align,
                    showDivider = !isLast,
                    padV = rowPadV,
                )
                FlightColumn.MATRICULA -> TableBodyCell(
                    text = flight.matricula.ifEmpty { "--" },
                    width = width,
                    color = rowTint.primaryText,
                    borderColor = rowTint.borderColor,
                    align = align,
                    maxLines = 2,
                    showDivider = !isLast,
                    padV = rowPadV,
                )
                FlightColumn.PL -> TableBodyCell(
                    text = flight.pl,
                    width = width,
                    color = rowTint.primaryText,
                    borderColor = rowTint.borderColor,
                    bold = true,
                    align = align,
                    showDivider = !isLast,
                    padV = rowPadV,
                )
                FlightColumn.PS -> TableBodyCell(
                    text = flight.ps,
                    width = width,
                    color = rowTint.primaryText,
                    borderColor = rowTint.borderColor,
                    bold = true,
                    align = align,
                    showDivider = !isLast,
                    padV = rowPadV,
                )
                FlightColumn.LIDER -> TableBodyCell(
                    text = flight.lider.ifEmpty { "--" },
                    width = width,
                    color = liderColor,
                    borderColor = rowTint.borderColor,
                    bold = flight.liderIsAlert || flight.lider.isNotEmpty(),
                    align = align,
                    maxLines = 2,
                    showDivider = !isLast,
                    padV = rowPadV,
                )
                FlightColumn.GPU -> TableBodyCell(
                    text = flight.gpuText.ifEmpty { "NO" },
                    width = width,
                    color = gpuColor,
                    borderColor = rowTint.borderColor,
                    bold = flight.hasGpu || flight.gpuIsAlert,
                    align = align,
                    showDivider = !isLast,
                    padV = rowPadV,
                )
                FlightColumn.ACU -> TableBodyCell(
                    text = flight.acuText.ifEmpty { "NO" },
                    width = width,
                    color = acuColor,
                    borderColor = rowTint.borderColor,
                    bold = flight.hasAcu || flight.acuIsAlert,
                    align = align,
                    showDivider = !isLast,
                    padV = rowPadV,
                )
                FlightColumn.APU -> TableBodyCell(
                    text = flight.apuText.ifEmpty { "NO" },
                    width = width,
                    color = if (flight.hasApu) rowTint.primaryText else rowTint.secondaryText,
                    borderColor = rowTint.borderColor,
                    bold = flight.hasApu,
                    align = align,
                    showDivider = !isLast,
                    padV = rowPadV,
                )
                FlightColumn.OBS -> TableBodyCell(
                    text = if (flight.hasObs) "OBS" else "--",
                    width = width,
                    color = if (flight.hasObs) colors.siataAlertRed else rowTint.secondaryText,
                    borderColor = rowTint.borderColor,
                    bold = flight.hasObs,
                    align = align,
                    showDivider = !isLast,
                    padV = rowPadV,
                )
            }
        }
    }
}

@Composable
private fun TableBodyCell(
    text: String,
    width: Dp,
    color: Color,
    borderColor: Color,
    bold: Boolean = false,
    align: TextAlign = TextAlign.Start,
    maxLines: Int = 1,
    showDivider: Boolean = true,
    padV: Dp = 6.dp,
) {
    Row(
        modifier = Modifier
            .width(width)
            .height(IntrinsicSize.Min),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = text,
            style = SiataText.TabularSmall.copy(
                fontWeight = if (bold) FontWeight.Bold else FontWeight.Medium,
            ),
            color = color,
            textAlign = align,
            maxLines = maxLines,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 6.dp, vertical = padV),
        )
        if (showDivider) {
            Box(
                modifier = Modifier
                    .width(0.75.dp)
                    .fillMaxHeight()
                    .background(borderColor.copy(alpha = 0.55f)),
            )
        }
    }
}

@androidx.compose.runtime.Immutable
private data class ResponsiveLayoutMask(
    val showVl: Boolean,
    val showVs: Boolean,
    val showOrigen: Boolean,
    val showDestino: Boolean,
    val showEta: Boolean,
    val showEtd: Boolean,
    val showPl: Boolean,
    val showPs: Boolean,
    val showModelo: Boolean,
    val showMatricula: Boolean,
    val showLider: Boolean,
    val showGpu: Boolean,
    val showAcu: Boolean,
    val showApu: Boolean,
    val showObs: Boolean,
    val showTi: Boolean,
) {
    val showVlVs: Boolean get() = showVl || showVs
    val showRuta: Boolean get() = showOrigen || showDestino
    val showEtaEtd: Boolean get() = showEta || showEtd
    val showPlPs: Boolean get() = showPl || showPs
    val showTier1: Boolean get() = showVlVs || showRuta || showEtaEtd || showPlPs

    val showModeloMat: Boolean get() = showModelo || showMatricula
    val showEquips: Boolean get() = showGpu || showAcu || showApu || showObs
    val showEquipTi: Boolean get() = showEquips || showTi
    val showTier2: Boolean get() = showModeloMat || showLider || showEquipTi

    companion object {
        fun from(visible: Set<FlightColumn>): ResponsiveLayoutMask = ResponsiveLayoutMask(
            showVl = FlightColumn.VL in visible,
            showVs = FlightColumn.VS in visible,
            showOrigen = FlightColumn.ORIGEN in visible,
            showDestino = FlightColumn.DESTINO in visible,
            showEta = FlightColumn.ETA in visible,
            showEtd = FlightColumn.ETD in visible,
            showPl = FlightColumn.PL in visible,
            showPs = FlightColumn.PS in visible,
            showModelo = FlightColumn.MODELO in visible,
            showMatricula = FlightColumn.MATRICULA in visible,
            showLider = FlightColumn.LIDER in visible,
            showGpu = FlightColumn.GPU in visible,
            showAcu = FlightColumn.ACU in visible,
            showApu = FlightColumn.APU in visible,
            showObs = FlightColumn.OBS in visible,
            showTi = FlightColumn.TI in visible,
        )
    }
}

@Composable
private fun SiataResponsiveFlightsTable(
    flights: List<FlightItemUi>,
    visibleColumns: Set<FlightColumn>,
    useSiataWebColors: Boolean,
    windowSize: SiataWindowSize,
    onRowClick: (FlightItemUi) -> Unit,
) {
    val colors = SiataTheme.colors
    val metrics = SiataTheme.metrics
    val shape = RoundedCornerShape(metrics.smallRadius)
    val mask = remember(visibleColumns) { ResponsiveLayoutMask.from(visibleColumns) }

    val headerBg = if (useSiataWebColors) colors.siataGridHeader else colors.surfaceElevated
    val headerText = if (useSiataWebColors) colors.siataGridHeaderText else colors.textPrimary
    val outerBorder = if (useSiataWebColors) colors.siataGridBorder else colors.border
    val isDesktop = windowSize == SiataWindowSize.DESKTOP
    val isTablet = windowSize == SiataWindowSize.TABLET

    Column(
        modifier = Modifier
            .fillMaxSize()
            .clip(shape)
            .border(1.dp, outerBorder, shape),
    ) {
        // Sticky Responsive SIATA Header (zero horizontal scroll)
        if (isDesktop) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(headerBg)
                    .height(IntrinsicSize.Min),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(modifier = Modifier.width(4.dp).fillMaxHeight().background(headerBg))
                if (mask.showVlVs) {
                    val label = when {
                        mask.showVl && mask.showVs -> "VL / VS"
                        mask.showVl -> "VL"
                        else -> "VS"
                    }
                    ResponsiveHeaderCell(
                        title = label,
                        modifier = Modifier.weight(1.1f),
                        textColor = headerText,
                        borderColor = outerBorder,
                        showDivider = mask.showModeloMat || mask.showRuta || mask.showEtaEtd ||
                            mask.showPlPs || mask.showLider || mask.showEquips || mask.showTi,
                    )
                }
                if (mask.showModeloMat) {
                    val label = when {
                        mask.showModelo && mask.showMatricula -> "MODELO · MATRÍCULA"
                        mask.showModelo -> "MODELO"
                        else -> "MATRÍCULA"
                    }
                    ResponsiveHeaderCell(
                        title = label,
                        modifier = Modifier.weight(1.35f),
                        textColor = headerText,
                        borderColor = outerBorder,
                        showDivider = mask.showRuta || mask.showEtaEtd || mask.showPlPs ||
                            mask.showLider || mask.showEquips || mask.showTi,
                    )
                }
                if (mask.showRuta) {
                    val label = when {
                        mask.showOrigen && mask.showDestino -> "RUTA"
                        mask.showOrigen -> "ORIGEN"
                        else -> "DESTINO"
                    }
                    ResponsiveHeaderCell(
                        title = label,
                        modifier = Modifier.weight(0.95f),
                        textColor = headerText,
                        borderColor = outerBorder,
                        align = TextAlign.Center,
                        showDivider = mask.showEtaEtd || mask.showPlPs || mask.showLider || mask.showEquips || mask.showTi,
                    )
                }
                if (mask.showEtaEtd) {
                    val label = when {
                        mask.showEta && mask.showEtd -> "ETA / ETD"
                        mask.showEta -> "ETA"
                        else -> "ETD"
                    }
                    ResponsiveHeaderCell(
                        title = label,
                        modifier = Modifier.weight(0.9f),
                        textColor = headerText,
                        borderColor = outerBorder,
                        align = TextAlign.Center,
                        showDivider = mask.showPlPs || mask.showLider || mask.showEquips || mask.showTi,
                    )
                }
                if (mask.showPlPs) {
                    val label = when {
                        mask.showPl && mask.showPs -> "PL / PS"
                        mask.showPl -> "PL"
                        else -> "PS"
                    }
                    ResponsiveHeaderCell(
                        title = label,
                        modifier = Modifier.weight(0.8f),
                        textColor = headerText,
                        borderColor = outerBorder,
                        align = TextAlign.Center,
                        showDivider = mask.showLider || mask.showEquips || mask.showTi,
                    )
                }
                if (mask.showLider) {
                    ResponsiveHeaderCell(
                        title = "LÍDER",
                        modifier = Modifier.weight(1.4f),
                        textColor = headerText,
                        borderColor = outerBorder,
                        showDivider = mask.showEquips || mask.showTi,
                    )
                }
                if (mask.showEquips) {
                    ResponsiveHeaderCell(
                        title = if (mask.showObs) "EQUIPOS · OBS" else "EQUIPOS",
                        modifier = Modifier.weight(1.15f),
                        textColor = headerText,
                        borderColor = outerBorder,
                        align = TextAlign.Center,
                        showDivider = mask.showTi,
                    )
                }
                if (mask.showTi) {
                    ResponsiveHeaderCell(
                        title = "TI",
                        modifier = Modifier.weight(0.42f),
                        textColor = headerText,
                        borderColor = outerBorder,
                        align = TextAlign.Center,
                        showDivider = false,
                    )
                }
            }
        } else {
            val tier2ModeloWeight = if (isTablet) 1.3f else 1.15f
            val tier2LiderWeight = if (isTablet) 1.5f else 1.25f
            val tier2EquipWeight = if (isTablet) 1.05f else 1.0f

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(headerBg),
            ) {
                if (mask.showTier1) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(modifier = Modifier.width(4.dp).fillMaxHeight().background(headerBg))
                        if (mask.showVlVs) {
                            val label = when {
                                mask.showVl && mask.showVs -> "VL / VS"
                                mask.showVl -> "VL"
                                else -> "VS"
                            }
                            ResponsiveHeaderCell(
                                title = label,
                                modifier = Modifier.weight(1.1f),
                                textColor = headerText,
                                borderColor = outerBorder,
                                showDivider = mask.showRuta || mask.showEtaEtd || mask.showPlPs,
                            )
                        }
                        if (mask.showRuta) {
                            val label = when {
                                mask.showOrigen && mask.showDestino -> "RUTA"
                                mask.showOrigen -> "ORIGEN"
                                else -> "DESTINO"
                            }
                            ResponsiveHeaderCell(
                                title = label,
                                modifier = Modifier.weight(1.05f),
                                textColor = headerText,
                                borderColor = outerBorder,
                                align = TextAlign.Center,
                                showDivider = mask.showEtaEtd || mask.showPlPs,
                            )
                        }
                        if (mask.showEtaEtd) {
                            val label = when {
                                mask.showEta && mask.showEtd -> "ETA / ETD"
                                mask.showEta -> "ETA"
                                else -> "ETD"
                            }
                            ResponsiveHeaderCell(
                                title = label,
                                modifier = Modifier.weight(0.88f),
                                textColor = headerText,
                                borderColor = outerBorder,
                                align = TextAlign.Center,
                                showDivider = mask.showPlPs,
                            )
                        }
                        if (mask.showPlPs) {
                            val label = when {
                                mask.showPl && mask.showPs -> "PL / PS"
                                mask.showPl -> "PL"
                                else -> "PS"
                            }
                            ResponsiveHeaderCell(
                                title = label,
                                modifier = Modifier.weight(0.92f),
                                textColor = headerText,
                                borderColor = outerBorder,
                                align = TextAlign.Center,
                                showDivider = false,
                            )
                        }
                    }
                }
                if (mask.showTier1 && mask.showTier2) {
                    HorizontalDivider(color = outerBorder.copy(alpha = 0.7f), thickness = 0.5.dp)
                }
                if (mask.showTier2) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(modifier = Modifier.width(4.dp).fillMaxHeight().background(headerBg))
                        if (mask.showModeloMat) {
                            val label = when {
                                mask.showModelo && mask.showMatricula ->
                                    if (isTablet) "MODELO · MATRÍCULA" else "MODELO · MATR."
                                mask.showModelo -> "MODELO"
                                else -> "MATRÍCULA"
                            }
                            ResponsiveHeaderCell(
                                title = label,
                                modifier = Modifier.weight(tier2ModeloWeight),
                                textColor = headerText,
                                borderColor = outerBorder,
                                showDivider = mask.showLider || mask.showEquipTi,
                            )
                        }
                        if (mask.showLider) {
                            ResponsiveHeaderCell(
                                title = "LÍDER",
                                modifier = Modifier.weight(tier2LiderWeight),
                                textColor = headerText,
                                borderColor = outerBorder,
                                showDivider = mask.showEquipTi,
                            )
                        }
                        if (mask.showEquipTi) {
                            val label = when {
                                mask.showEquips && mask.showTi -> "EQUIPOS · TI"
                                mask.showEquips -> "EQUIPOS"
                                else -> "TI"
                            }
                            ResponsiveHeaderCell(
                                title = label,
                                modifier = Modifier.weight(tier2EquipWeight),
                                textColor = headerText,
                                borderColor = outerBorder,
                                align = TextAlign.End,
                                showDivider = false,
                            )
                        }
                    }
                }
            }
        }

        HorizontalDivider(color = outerBorder, thickness = 1.dp)

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 16.dp),
        ) {
            itemsIndexed(
                items = flights,
                key = { _, it -> it.uniqueKey },
            ) { index, flight ->
                val rowTint = siataRowColors(
                    styleRow = flight.rowColor,
                    colors = colors,
                    useSiataWebColors = useSiataWebColors,
                    alternateRow = index % 2 == 1,
                )
                if (isDesktop) {
                    ResponsiveDesktopFlightRow(
                        flight = flight,
                        mask = mask,
                        rowTint = rowTint,
                        onClick = { onRowClick(flight) },
                    )
                } else {
                    ResponsiveMobileFlightRow(
                        flight = flight,
                        mask = mask,
                        rowTint = rowTint,
                        isTablet = isTablet,
                        onClick = { onRowClick(flight) },
                    )
                }
                HorizontalDivider(color = rowTint.borderColor, thickness = 0.75.dp)
            }
        }
    }
}

@Composable
private fun ResponsiveHeaderCell(
    title: String,
    modifier: Modifier,
    textColor: Color,
    borderColor: Color,
    align: TextAlign = TextAlign.Start,
    showDivider: Boolean = true,
) {
    Row(
        modifier = modifier.height(IntrinsicSize.Min),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = SiataText.MicroLabel.copy(fontWeight = FontWeight.Bold),
            color = textColor,
            textAlign = align,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 5.dp, vertical = 4.dp),
        )
        if (showDivider) {
            Box(
                modifier = Modifier
                    .width(0.5.dp)
                    .fillMaxHeight()
                    .background(borderColor.copy(alpha = 0.75f)),
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ResponsiveMobileFlightRow(
    flight: FlightItemUi,
    mask: ResponsiveLayoutMask,
    rowTint: SiataRowTint,
    isTablet: Boolean,
    onClick: () -> Unit,
) {
    val colors = SiataTheme.colors
    val metrics = SiataTheme.metrics
    val padV = if (metrics.isCompact) 4.dp else 6.dp

    val etaColor = resolveTableCellColor(
        isAlert = flight.etaIsAlert,
        rawColor = flight.etaColor,
        rowTint = rowTint,
        colors = colors,
        fallback = rowTint.primaryText,
    )
    val etdColor = resolveTableCellColor(
        isAlert = flight.etdIsAlert,
        rawColor = flight.etdColor,
        rowTint = rowTint,
        colors = colors,
        fallback = rowTint.primaryText,
    )
    val liderColor = resolveTableCellColor(
        isAlert = flight.liderIsAlert,
        rawColor = flight.liderColor,
        rowTint = rowTint,
        colors = colors,
        fallback = if (flight.lider.isNotEmpty()) rowTint.primaryText else rowTint.secondaryText,
    )

    val tier2ModeloWeight = if (isTablet) 1.3f else 1.15f
    val tier2LiderWeight = if (isTablet) 1.5f else 1.25f
    val tier2EquipWeight = if (isTablet) 1.05f else 1.0f

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .background(rowTint.containerColor)
            .clickable(onClick = onClick),
    ) {
        Box(
            modifier = Modifier
                .width(4.dp)
                .fillMaxHeight()
                .background(rowTint.stripeColor),
        )
        Column(modifier = Modifier.weight(1f)) {
            if (mask.showTier1) {
                // Sub-row 1: VL/VS | ORIGEN -> DESTINO | ETA/ETD | PL/PS
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (mask.showVlVs) {
                        ResponsiveCellSlot(
                            modifier = Modifier.weight(1.1f),
                            borderColor = rowTint.borderColor,
                            padV = padV,
                            showDivider = mask.showRuta || mask.showEtaEtd || mask.showPlPs,
                        ) {
                            if (mask.showVl && flight.vueloLl.isNotEmpty()) {
                                Text(
                                    text = if (mask.showVs) "VL ${flight.vueloLl}" else flight.vueloLl,
                                    style = SiataText.TabularSmall.copy(fontWeight = FontWeight.Bold),
                                    color = rowTint.primaryText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            if (mask.showVs && flight.vueloSl.isNotEmpty()) {
                                Text(
                                    text = if (mask.showVl) "VS ${flight.vueloSl}" else flight.vueloSl,
                                    style = SiataText.TabularSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = if (mask.showVl) rowTint.secondaryText else rowTint.primaryText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            val noVlShown = !mask.showVl || flight.vueloLl.isEmpty()
                            val noVsShown = !mask.showVs || flight.vueloSl.isEmpty()
                            if (noVlShown && noVsShown) {
                                Text(
                                    text = if (flight.vueloLl.isEmpty() && flight.vueloSl.isEmpty()) {
                                        "ITIN ${flight.idItin}"
                                    } else {
                                        "--"
                                    },
                                    style = SiataText.TabularSmall.copy(fontWeight = FontWeight.Bold),
                                    color = rowTint.secondaryText,
                                    maxLines = 1,
                                )
                            }
                        }
                    }

                    if (mask.showRuta) {
                        ResponsiveCellSlot(
                            modifier = Modifier.weight(1.05f),
                            borderColor = rowTint.borderColor,
                            padV = padV,
                            horizontalAlignment = Alignment.CenterHorizontally,
                            showDivider = mask.showEtaEtd || mask.showPlPs,
                        ) {
                            when {
                                mask.showOrigen && mask.showDestino -> {
                                    if (isTablet) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                                        ) {
                                            Text(
                                                text = flight.origen,
                                                style = SiataText.TabularSmall.copy(fontWeight = FontWeight.Bold),
                                                color = rowTint.primaryText,
                                                maxLines = 1,
                                            )
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                                contentDescription = null,
                                                tint = rowTint.secondaryText,
                                                modifier = Modifier.size(10.dp),
                                            )
                                            Text(
                                                text = flight.destino,
                                                style = SiataText.TabularSmall.copy(fontWeight = FontWeight.Bold),
                                                color = rowTint.primaryText,
                                                maxLines = 1,
                                            )
                                        }
                                    } else {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                                        ) {
                                            Text(
                                                text = flight.origen,
                                                style = SiataText.TabularSmall.copy(fontWeight = FontWeight.Bold),
                                                color = rowTint.primaryText,
                                                maxLines = 1,
                                            )
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                                contentDescription = null,
                                                tint = rowTint.secondaryText,
                                                modifier = Modifier.size(10.dp),
                                            )
                                        }
                                        Text(
                                            text = flight.destino,
                                            style = SiataText.TabularSmall.copy(fontWeight = FontWeight.Bold),
                                            color = rowTint.primaryText,
                                            maxLines = 1,
                                        )
                                    }
                                }
                                mask.showOrigen -> {
                                    Text(
                                        text = flight.origen,
                                        style = SiataText.TabularSmall.copy(fontWeight = FontWeight.Bold),
                                        color = rowTint.primaryText,
                                        maxLines = 1,
                                    )
                                }
                                else -> {
                                    Text(
                                        text = flight.destino,
                                        style = SiataText.TabularSmall.copy(fontWeight = FontWeight.Bold),
                                        color = rowTint.primaryText,
                                        maxLines = 1,
                                    )
                                }
                            }
                            if (flight.ata.isNotEmpty() || flight.atd.isNotEmpty()) {
                                val realText = listOfNotNull(
                                    flight.ata.takeIf { it.isNotEmpty() }?.let { "A:$it" },
                                    flight.atd.takeIf { it.isNotEmpty() }?.let { "D:$it" },
                                ).joinToString(" ")
                                Text(
                                    text = realText,
                                    style = SiataText.MicroLabel,
                                    color = rowTint.secondaryText,
                                    maxLines = 1,
                                )
                            }
                        }
                    }

                    if (mask.showEtaEtd) {
                        ResponsiveCellSlot(
                            modifier = Modifier.weight(0.88f),
                            borderColor = rowTint.borderColor,
                            padV = padV,
                            horizontalAlignment = Alignment.CenterHorizontally,
                            showDivider = mask.showPlPs,
                        ) {
                            if (mask.showEta) {
                                Text(
                                    text = if (mask.showEtd) "ETA ${flight.eta}" else flight.eta,
                                    style = SiataText.TabularSmall.copy(fontWeight = FontWeight.Bold),
                                    color = etaColor,
                                    maxLines = 1,
                                )
                            }
                            if (mask.showEtd) {
                                Text(
                                    text = if (mask.showEta) "ETD ${flight.etd}" else flight.etd,
                                    style = SiataText.TabularSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = etdColor,
                                    maxLines = 1,
                                )
                            }
                        }
                    }

                    if (mask.showPlPs) {
                        ResponsiveCellSlot(
                            modifier = Modifier.weight(0.92f),
                            borderColor = rowTint.borderColor,
                            padV = padV,
                            horizontalAlignment = Alignment.CenterHorizontally,
                            showDivider = false,
                        ) {
                            if (mask.showPl) {
                                Text(
                                    text = if (mask.showPs) "PL ${flight.pl}" else flight.pl,
                                    style = SiataText.TabularSmall.copy(fontWeight = FontWeight.Bold),
                                    color = rowTint.primaryText,
                                    maxLines = 1,
                                )
                            }
                            if (mask.showPs) {
                                Text(
                                    text = if (mask.showPl) "PS ${flight.ps}" else flight.ps,
                                    style = SiataText.TabularSmall.copy(fontWeight = FontWeight.Bold),
                                    color = rowTint.primaryText,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
            }

            if (mask.showTier1 && mask.showTier2) {
                HorizontalDivider(color = rowTint.borderColor.copy(alpha = 0.45f), thickness = 0.5.dp)
            }

            if (mask.showTier2) {
                // Sub-row 2: MODELO · MATRÍCULA | LÍDER | GPU · ACU · APU · OBS + TI
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (mask.showModeloMat) {
                        ResponsiveCellSlot(
                            modifier = Modifier.weight(tier2ModeloWeight),
                            borderColor = rowTint.borderColor,
                            padV = padV,
                            showDivider = mask.showLider || mask.showEquipTi,
                        ) {
                            if (mask.showModelo) {
                                Text(
                                    text = flight.aeronave.ifEmpty { "--" },
                                    style = SiataText.TabularSmall.copy(fontWeight = FontWeight.Bold),
                                    color = rowTint.primaryText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            if (mask.showMatricula) {
                                Text(
                                    text = flight.matricula.ifEmpty { "--" },
                                    style = if (mask.showModelo) SiataText.MicroLabel else SiataText.TabularSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (mask.showModelo) rowTint.secondaryText else rowTint.primaryText,
                                    maxLines = if (isTablet) 1 else 2,
                                )
                            }
                        }
                    }

                    if (mask.showLider) {
                        ResponsiveCellSlot(
                            modifier = Modifier.weight(tier2LiderWeight),
                            borderColor = rowTint.borderColor,
                            padV = padV,
                            showDivider = mask.showEquipTi,
                        ) {
                            Text(
                                text = flight.lider.ifEmpty { "Sin líder" },
                                style = SiataText.TabularSmall.copy(
                                    fontWeight = if (flight.liderIsAlert || flight.lider.isNotEmpty()) {
                                        FontWeight.SemiBold
                                    } else {
                                        FontWeight.Normal
                                    },
                                ),
                                color = liderColor,
                                maxLines = if (isTablet) 1 else 2,
                            )
                        }
                    }

                    if (mask.showEquipTi) {
                        ResponsiveCellSlot(
                            modifier = Modifier.weight(tier2EquipWeight),
                            borderColor = rowTint.borderColor,
                            padV = padV,
                            horizontalAlignment = Alignment.End,
                            showDivider = false,
                        ) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(3.dp, Alignment.End),
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                if (mask.showGpu) {
                                    ResponsiveEquipTag(
                                        label = "GPU",
                                        active = flight.hasGpu,
                                        alert = flight.gpuIsAlert,
                                        activeFg = colors.statusPositive,
                                        activeBg = colors.statusPositiveBg,
                                        rowTint = rowTint,
                                    )
                                }
                                if (mask.showAcu) {
                                    ResponsiveEquipTag(
                                        label = "ACU",
                                        active = flight.hasAcu,
                                        alert = flight.acuIsAlert,
                                        activeFg = colors.flightArrival,
                                        activeBg = colors.flightArrivalBg,
                                        rowTint = rowTint,
                                    )
                                }
                                if (mask.showApu && flight.hasApu) {
                                    ResponsiveEquipTag(
                                        label = "APU",
                                        active = true,
                                        alert = false,
                                        activeFg = colors.aircraftColor,
                                        activeBg = colors.aircraftBg,
                                        rowTint = rowTint,
                                    )
                                }
                                if (mask.showObs && flight.hasObs) {
                                    ResponsiveEquipTag(
                                        label = "OBS",
                                        active = true,
                                        alert = true,
                                        activeFg = colors.siataAlertRed,
                                        activeBg = colors.remarkBg,
                                        rowTint = rowTint,
                                    )
                                }
                                if (mask.showTi && flight.tiAten.isNotEmpty()) {
                                    Text(
                                        text = flight.tiAten,
                                        style = SiataText.MicroLabel.copy(fontWeight = FontWeight.Bold),
                                        color = rowTint.primaryText,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(3.dp))
                                            .background(colors.surface.copy(alpha = 0.6f))
                                            .border(0.5.dp, rowTint.borderColor, RoundedCornerShape(3.dp))
                                            .padding(horizontal = 4.dp, vertical = 1.dp),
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ResponsiveDesktopFlightRow(
    flight: FlightItemUi,
    mask: ResponsiveLayoutMask,
    rowTint: SiataRowTint,
    onClick: () -> Unit,
) {
    val colors = SiataTheme.colors
    val metrics = SiataTheme.metrics
    val padV = if (metrics.isCompact) 5.dp else 7.dp

    val etaColor = resolveTableCellColor(flight.etaIsAlert, flight.etaColor, rowTint, colors, rowTint.primaryText)
    val etdColor = resolveTableCellColor(flight.etdIsAlert, flight.etdColor, rowTint, colors, rowTint.primaryText)
    val liderColor = resolveTableCellColor(
        flight.liderIsAlert,
        flight.liderColor,
        rowTint,
        colors,
        if (flight.lider.isNotEmpty()) rowTint.primaryText else rowTint.secondaryText,
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .background(rowTint.containerColor)
            .clickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .width(4.dp)
                .fillMaxHeight()
                .background(rowTint.stripeColor),
        )
        if (mask.showVlVs) {
            ResponsiveCellSlot(
                modifier = Modifier.weight(1.1f),
                borderColor = rowTint.borderColor,
                padV = padV,
                showDivider = mask.showModeloMat || mask.showRuta || mask.showEtaEtd ||
                    mask.showPlPs || mask.showLider || mask.showEquips || mask.showTi,
            ) {
                if (mask.showVl && flight.vueloLl.isNotEmpty()) {
                    Text(
                        text = if (mask.showVs) "VL ${flight.vueloLl}" else flight.vueloLl,
                        style = SiataText.TabularSmall.copy(fontWeight = FontWeight.Bold),
                        color = rowTint.primaryText,
                        maxLines = 1,
                    )
                }
                if (mask.showVs && flight.vueloSl.isNotEmpty()) {
                    Text(
                        text = if (mask.showVl) "VS ${flight.vueloSl}" else flight.vueloSl,
                        style = SiataText.TabularSmall,
                        color = if (mask.showVl) rowTint.secondaryText else rowTint.primaryText,
                        maxLines = 1,
                    )
                }
            }
        }
        if (mask.showModeloMat) {
            ResponsiveCellSlot(
                modifier = Modifier.weight(1.35f),
                borderColor = rowTint.borderColor,
                padV = padV,
                showDivider = mask.showRuta || mask.showEtaEtd || mask.showPlPs ||
                    mask.showLider || mask.showEquips || mask.showTi,
            ) {
                if (mask.showModelo) {
                    Text(
                        text = flight.aeronave.ifEmpty { "--" },
                        style = SiataText.TabularSmall.copy(fontWeight = FontWeight.Bold),
                        color = rowTint.primaryText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (mask.showMatricula) {
                    Text(
                        text = flight.matricula.ifEmpty { "--" },
                        style = if (mask.showModelo) SiataText.MicroLabel else SiataText.TabularSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (mask.showModelo) rowTint.secondaryText else rowTint.primaryText,
                        maxLines = 1,
                    )
                }
            }
        }
        if (mask.showRuta) {
            ResponsiveCellSlot(
                modifier = Modifier.weight(0.95f),
                borderColor = rowTint.borderColor,
                padV = padV,
                horizontalAlignment = Alignment.CenterHorizontally,
                showDivider = mask.showEtaEtd || mask.showPlPs || mask.showLider || mask.showEquips || mask.showTi,
            ) {
                val routeText = when {
                    mask.showOrigen && mask.showDestino -> "${flight.origen} → ${flight.destino}"
                    mask.showOrigen -> flight.origen
                    else -> flight.destino
                }
                Text(
                    text = routeText,
                    style = SiataText.TabularSmall.copy(fontWeight = FontWeight.Bold),
                    color = rowTint.primaryText,
                    maxLines = 1,
                )
            }
        }
        if (mask.showEtaEtd) {
            ResponsiveCellSlot(
                modifier = Modifier.weight(0.9f),
                borderColor = rowTint.borderColor,
                padV = padV,
                horizontalAlignment = Alignment.CenterHorizontally,
                showDivider = mask.showPlPs || mask.showLider || mask.showEquips || mask.showTi,
            ) {
                if (mask.showEta) {
                    Text(
                        text = if (mask.showEtd) "ETA ${flight.eta}" else flight.eta,
                        style = SiataText.TabularSmall.copy(fontWeight = FontWeight.Bold),
                        color = etaColor,
                        maxLines = 1,
                    )
                }
                if (mask.showEtd) {
                    Text(
                        text = if (mask.showEta) "ETD ${flight.etd}" else flight.etd,
                        style = SiataText.TabularSmall,
                        color = etdColor,
                        maxLines = 1,
                    )
                }
            }
        }
        if (mask.showPlPs) {
            ResponsiveCellSlot(
                modifier = Modifier.weight(0.8f),
                borderColor = rowTint.borderColor,
                padV = padV,
                horizontalAlignment = Alignment.CenterHorizontally,
                showDivider = mask.showLider || mask.showEquips || mask.showTi,
            ) {
                val posText = when {
                    mask.showPl && mask.showPs -> "PL ${flight.pl} · PS ${flight.ps}"
                    mask.showPl -> "PL ${flight.pl}"
                    else -> "PS ${flight.ps}"
                }
                Text(
                    text = posText,
                    style = SiataText.TabularSmall.copy(fontWeight = FontWeight.Bold),
                    color = rowTint.primaryText,
                    maxLines = 1,
                )
            }
        }
        if (mask.showLider) {
            ResponsiveCellSlot(
                modifier = Modifier.weight(1.4f),
                borderColor = rowTint.borderColor,
                padV = padV,
                showDivider = mask.showEquips || mask.showTi,
            ) {
                Text(
                    text = flight.lider.ifEmpty { "--" },
                    style = SiataText.TabularSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = liderColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (mask.showEquips) {
            ResponsiveCellSlot(
                modifier = Modifier.weight(1.15f),
                borderColor = rowTint.borderColor,
                padV = padV,
                horizontalAlignment = Alignment.CenterHorizontally,
                showDivider = mask.showTi,
            ) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    if (mask.showGpu) {
                        ResponsiveEquipTag("GPU", flight.hasGpu, flight.gpuIsAlert, colors.statusPositive, colors.statusPositiveBg, rowTint)
                    }
                    if (mask.showAcu) {
                        ResponsiveEquipTag("ACU", flight.hasAcu, flight.acuIsAlert, colors.flightArrival, colors.flightArrivalBg, rowTint)
                    }
                    if (mask.showApu && flight.hasApu) {
                        ResponsiveEquipTag("APU", true, false, colors.aircraftColor, colors.aircraftBg, rowTint)
                    }
                    if (mask.showObs && flight.hasObs) {
                        ResponsiveEquipTag("OBS", true, true, colors.siataAlertRed, colors.remarkBg, rowTint)
                    }
                }
            }
        }
        if (mask.showTi) {
            ResponsiveCellSlot(
                modifier = Modifier.weight(0.42f),
                borderColor = rowTint.borderColor,
                padV = padV,
                horizontalAlignment = Alignment.CenterHorizontally,
                showDivider = false,
            ) {
                Text(
                    text = flight.tiAten.ifEmpty { "--" },
                    style = SiataText.MicroLabel.copy(fontWeight = FontWeight.Bold),
                    color = rowTint.primaryText,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun ResponsiveCellSlot(
    modifier: Modifier,
    borderColor: Color,
    padV: Dp,
    horizontalAlignment: Alignment.Horizontal = Alignment.Start,
    showDivider: Boolean = true,
    content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit,
) {
    Row(
        modifier = modifier.height(IntrinsicSize.Min),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 5.dp, vertical = padV),
            horizontalAlignment = horizontalAlignment,
            verticalArrangement = Arrangement.spacedBy(1.dp),
            content = content,
        )
        if (showDivider) {
            Box(
                modifier = Modifier
                    .width(0.5.dp)
                    .fillMaxHeight()
                    .background(borderColor.copy(alpha = 0.55f)),
            )
        }
    }
}

@Composable
private fun ResponsiveEquipTag(
    label: String,
    active: Boolean,
    alert: Boolean,
    activeFg: Color,
    activeBg: Color,
    rowTint: SiataRowTint,
) {
    val colors = SiataTheme.colors
    val fg = when {
        alert -> colors.siataAlertRed
        active -> activeFg
        else -> rowTint.secondaryText.copy(alpha = 0.7f)
    }
    val bg = when {
        alert -> colors.statusDangerBg
        active -> activeBg
        else -> colors.surface.copy(alpha = 0.45f)
    }
    Text(
        text = label,
        style = SiataText.MicroLabel,
        color = fg,
        maxLines = 1,
        modifier = Modifier
            .clip(RoundedCornerShape(3.dp))
            .background(bg)
            .border(
                width = 0.5.dp,
                color = if (active || alert) fg.copy(alpha = 0.45f) else rowTint.borderColor.copy(alpha = 0.5f),
                shape = RoundedCornerShape(3.dp),
            )
            .padding(horizontal = 4.dp, vertical = 1.dp),
    )
}

@Composable
private fun FlightKpiStrip(
    total: Int,
    active: Int,
    alerts: Int,
) {
    val colors = SiataTheme.colors
    val metrics = SiataTheme.metrics
    SiataSurfaceCard(
        contentPaddingHorizontal = metrics.cardPaddingH,
        contentPaddingVertical = if (metrics.isCompact) 7.dp else 10.dp,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            KpiCell(
                label = "TOTAL VUELOS",
                value = total.toString(),
                valueColor = colors.flightArrival,
                modifier = Modifier.weight(1f),
            )
            VerticalCellDivider()
            KpiCell(
                label = "EN ATENCIÓN",
                value = active.toString(),
                valueColor = colors.statusPositive,
                modifier = Modifier.weight(1f),
            )
            VerticalCellDivider()
            KpiCell(
                label = "ALERTA / OBS",
                value = alerts.toString(),
                valueColor = if (alerts > 0) colors.remarkColor else colors.textSecondary,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun KpiCell(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier,
) {
    val colors = SiataTheme.colors
    Column(
        modifier = modifier.padding(horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = label,
            style = SiataText.MicroLabel,
            color = colors.textMuted,
            textAlign = TextAlign.Center,
            maxLines = 2,
        )
        Spacer(modifier = Modifier.height(1.dp))
        Text(
            text = value,
            style = SiataText.TabularCode,
            color = valueColor,
            maxLines = 1,
        )
    }
}

@Composable
private fun VerticalCellDivider() {
    Box(
        modifier = Modifier
            .width(1.dp)
            .height(24.dp)
            .background(SiataTheme.colors.border),
    )
}

@Composable
private fun ViewModeDropdownButton(
    mode: FlightViewMode,
    onSelectMode: (FlightViewMode) -> Unit,
) {
    val colors = SiataTheme.colors
    val metrics = SiataTheme.metrics
    val shape = RoundedCornerShape(metrics.cornerRadius)
    var expanded by remember { mutableStateOf(false) }

    val activeIcon = when (mode) {
        FlightViewMode.HORIZONTAL_TABLE -> Icons.Rounded.TableRows
        FlightViewMode.RESPONSIVE_TABLE -> Icons.Rounded.ViewCompact
        FlightViewMode.CARDS -> Icons.Rounded.ViewAgenda
    }

    Box {
        Row(
            modifier = Modifier
                .height(metrics.inputHeight)
                .clip(shape)
                .background(colors.accentMuted)
                .border(1.dp, if (expanded) colors.accent else colors.accent.copy(alpha = 0.65f), shape)
                .clickable { expanded = true }
                .padding(horizontal = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Icon(
                imageVector = activeIcon,
                contentDescription = "Vista: ${mode.label}",
                tint = colors.accent,
                modifier = Modifier.size(17.dp),
            )
            Icon(
                imageVector = Icons.Rounded.ArrowDropDown,
                contentDescription = null,
                tint = colors.accent,
                modifier = Modifier.size(15.dp),
            )
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            containerColor = colors.surfaceElevated,
        ) {
            FlightViewMode.entries.forEach { option ->
                val isSelected = option == mode
                val icon = when (option) {
                    FlightViewMode.HORIZONTAL_TABLE -> Icons.Rounded.TableRows
                    FlightViewMode.RESPONSIVE_TABLE -> Icons.Rounded.ViewCompact
                    FlightViewMode.CARDS -> Icons.Rounded.ViewAgenda
                }
                DropdownMenuItem(
                    text = {
                        Text(
                            text = option.label,
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (isSelected) colors.accent else colors.textPrimary,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = if (isSelected) colors.accent else colors.textSecondary,
                            modifier = Modifier.size(17.dp),
                        )
                    },
                    trailingIcon = if (isSelected) {
                        {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                tint = colors.accent,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    } else {
                        null
                    },
                    onClick = {
                        expanded = false
                        onSelectMode(option)
                    },
                )
            }
        }
    }
}

@Composable
private fun RemolquesQuickButton(
    count: Int,
    showLabel: Boolean,
    onClick: () -> Unit,
) {
    val colors = SiataTheme.colors
    val metrics = SiataTheme.metrics
    val shape = RoundedCornerShape(metrics.cornerRadius)

    Row(
        modifier = Modifier
            .height(metrics.inputHeight)
            .clip(shape)
            .background(colors.remarkBg.copy(alpha = 0.7f))
            .border(1.dp, colors.remarkColor.copy(alpha = 0.5f), shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Icon(
            imageVector = Icons.Rounded.LocalShipping,
            contentDescription = "Remolques y servicios",
            tint = colors.remarkColor,
            modifier = Modifier.size(16.dp),
        )
        if (showLabel) {
            Text(
                text = "Remolques",
                style = MaterialTheme.typography.labelMedium,
                color = colors.remarkColor,
            )
        }
        if (count > 0) {
            Text(
                text = count.toString(),
                style = SiataText.TabularSmall.copy(fontWeight = FontWeight.Bold),
                color = colors.remarkColor,
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .background(colors.surface.copy(alpha = 0.65f))
                    .padding(horizontal = 4.dp, vertical = 1.dp),
            )
        }
    }
}

@Composable
private fun RefreshSquareButton(
    isRefreshing: Boolean,
    animationsEnabled: Boolean,
    onClick: () -> Unit,
) {
    val colors = SiataTheme.colors
    val metrics = SiataTheme.metrics
    val shape = RoundedCornerShape(metrics.cornerRadius)

    val rotation = if (isRefreshing && animationsEnabled) {
        val transition = rememberInfiniteTransition(label = "refreshSpin")
        val angle by transition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(700, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "refreshAngle",
        )
        angle
    } else {
        0f
    }

    IconButton(
        onClick = onClick,
        modifier = Modifier
            .size(metrics.inputHeight)
            .clip(shape)
            .background(colors.surfaceSubtle)
            .border(1.dp, colors.border, shape),
    ) {
        Icon(
            imageVector = Icons.Rounded.Refresh,
            contentDescription = "Actualizar pizarra",
            tint = if (isRefreshing) colors.accent else colors.textSecondary,
            modifier = Modifier
                .size(18.dp)
                .rotate(rotation),
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ExpandedFlightFilterBar(
    uiState: FlightsUiState,
    onFilterSelected: (FlightBoardFilter) -> Unit,
    onAction: (FlightsAction) -> Unit,
) {
    val colors = SiataTheme.colors

    var zonaMenuOpen by remember { mutableStateOf(false) }
    var fuselajeMenuOpen by remember { mutableStateOf(false) }
    var tipoMenuOpen by remember { mutableStateOf(false) }

    val zonasList = remember(uiState.zonas) {
        if (uiState.zonas.isNotEmpty()) uiState.zonas
        else listOf(
            ListaBe(idLista = -1, deLista = "TODAS"),
            ListaBe(idLista = 1, deLista = "ZONA 1"),
            ListaBe(idLista = 2, deLista = "ZONA 2"),
            ListaBe(idLista = 3, deLista = "ZONA 3"),
        )
    }

    val intervaloLabel = if (uiState.queryParams.intervalo == "2") "Por Día" else "-3/+6 HRS"
    val fuselajeLabel = FlightFilterCatalog.fuselajes
        .firstOrNull { it.value == uiState.queryParams.idFuse }?.label ?: "Todos"
    val tipoLabel = FlightFilterCatalog.tipos
        .firstOrNull { it.value == uiState.queryParams.tipo }?.label ?: "Todos"

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            val airlineSelected = uiState.queryParams.idClieGrpo != 0 || uiState.queryParams.idClie != 0
            val airlineLabel = when {
                uiState.queryParams.idClie != 0 -> "Aerolínea: ${uiState.selectedClienteLabel}"
                uiState.queryParams.idClieGrpo != 0 -> "Grupo: ${uiState.selectedGrupoLabel}"
                else -> "Grupo / Aerolínea"
            }
            ServerChip(
                label = airlineLabel,
                selected = airlineSelected || uiState.activeServerFilterCount > 0,
                selectedAccent = colors.groupColor,
                selectedBg = colors.groupBg,
                badgeCount = uiState.activeServerFilterCount.takeIf { it > 0 },
                leadingIcon = Icons.Rounded.Tune,
                showDropdownArrow = false,
                onClick = { onAction(FlightsAction.OpenFiltersSheet) },
            )

            val nextIntervalo = if (uiState.queryParams.intervalo == "1") "2" else "1"
            ServerChip(
                label = "Intervalo: $intervaloLabel",
                selected = uiState.queryParams.intervalo != "1",
                selectedAccent = colors.flightArrival,
                selectedBg = colors.flightArrivalBg,
                leadingIcon = Icons.Rounded.Schedule,
                showDropdownArrow = false,
                onClick = { onAction(FlightsAction.SelectIntervalo(nextIntervalo)) },
            )

            Box {
                ServerChip(
                    label = if (uiState.queryParams.idZona == -1) "Zona: Todas" else "Zona: ${uiState.selectedZonaLabel}",
                    selected = uiState.queryParams.idZona != -1,
                    selectedAccent = colors.leaderColor,
                    selectedBg = colors.leaderBg,
                    onClick = { zonaMenuOpen = true },
                )
                ServerDropdownMenu(
                    expanded = zonaMenuOpen,
                    onDismissRequest = { zonaMenuOpen = false },
                    items = zonasList.map { zona ->
                        val text = zona.deLista.stripSiataHtml().ifEmpty { "Zona ${zona.idLista}" }
                        ServerOption(zona.idLista, text)
                    },
                    selectedValue = uiState.queryParams.idZona,
                    onSelect = { idZona ->
                        zonaMenuOpen = false
                        onAction(FlightsAction.SelectZona(idZona))
                    },
                )
            }

            Box {
                ServerChip(
                    label = "Fuselaje: $fuselajeLabel",
                    selected = uiState.queryParams.idFuse != 0,
                    selectedAccent = colors.aircraftColor,
                    selectedBg = colors.aircraftBg,
                    onClick = { fuselajeMenuOpen = true },
                )
                ServerDropdownMenu(
                    expanded = fuselajeMenuOpen,
                    onDismissRequest = { fuselajeMenuOpen = false },
                    items = FlightFilterCatalog.fuselajes,
                    selectedValue = uiState.queryParams.idFuse,
                    onSelect = { idFuse ->
                        fuselajeMenuOpen = false
                        onAction(FlightsAction.SelectFuselaje(idFuse))
                    },
                )
            }

            Box {
                ServerChip(
                    label = "Tipo: $tipoLabel",
                    selected = uiState.queryParams.tipo != -1,
                    selectedAccent = colors.flightDeparture,
                    selectedBg = colors.flightDepartureBg,
                    onClick = { tipoMenuOpen = true },
                )
                ServerDropdownMenu(
                    expanded = tipoMenuOpen,
                    onDismissRequest = { tipoMenuOpen = false },
                    items = FlightFilterCatalog.tipos,
                    selectedValue = uiState.queryParams.tipo,
                    onSelect = { tipo ->
                        tipoMenuOpen = false
                        onAction(FlightsAction.SelectTipo(tipo))
                    },
                )
            }
        }

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            FlightBoardFilter.entries.forEach { filter ->
                val (accent, bg) = when (filter) {
                    FlightBoardFilter.ALL -> colors.accent to colors.accentMuted
                    FlightBoardFilter.ACTIVE -> colors.statusPositive to colors.statusPositiveBg
                    FlightBoardFilter.WITH_LEADER -> colors.leaderColor to colors.leaderBg
                    FlightBoardFilter.GPU_ACU -> colors.flightArrival to colors.flightArrivalBg
                    FlightBoardFilter.WITH_OBS -> colors.remarkColor to colors.remarkBg
                }
                SiataQuickFilterChip(
                    label = filter.label,
                    selected = uiState.selectedFilter == filter,
                    count = uiState.countFor(filter),
                    selectedAccent = accent,
                    selectedBg = bg,
                    onClick = { onFilterSelected(filter) },
                )
            }
            SiataQuickFilterChip(
                label = "Ocultar ya cayeron",
                selected = uiState.hideLandedFlights,
                count = uiState.landedCount,
                selectedAccent = colors.remarkColor,
                selectedBg = colors.remarkBg,
                onClick = { onAction(FlightsAction.ToggleHideLanded) },
            )
            SiataQuickFilterChip(
                label = "Ocultar van a caer",
                selected = uiState.hideIncomingSoonFlights,
                count = uiState.incomingSoonCount,
                selectedAccent = colors.remarkColor,
                selectedBg = colors.remarkBg,
                onClick = { onAction(FlightsAction.ToggleHideIncomingSoon) },
            )
            SiataQuickFilterChip(
                label = "Ocultar faltan caer",
                selected = uiState.hidePendingArrivalFlights,
                count = uiState.pendingArrivalCount,
                selectedAccent = colors.remarkColor,
                selectedBg = colors.remarkBg,
                onClick = { onAction(FlightsAction.ToggleHidePendingArrival) },
            )
            val colsCount = uiState.visibleColumns.size
            val totalCols = FlightColumn.entries.size
            ServerChip(
                label = "Columnas ($colsCount/$totalCols)",
                selected = colsCount < totalCols,
                selectedAccent = colors.aircraftColor,
                selectedBg = colors.aircraftBg,
                leadingIcon = Icons.Rounded.ViewColumn,
                showDropdownArrow = true,
                onClick = { onAction(FlightsAction.OpenColumnsSheet) },
            )
        }
    }
}

@Composable
private fun ServerChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    selectedAccent: Color = SiataTheme.colors.accent,
    selectedBg: Color = SiataTheme.colors.accentMuted,
    leadingIcon: ImageVector? = null,
    badgeCount: Int? = null,
    showDropdownArrow: Boolean = true,
) {
    val colors = SiataTheme.colors
    val metrics = SiataTheme.metrics
    val shape = RoundedCornerShape(metrics.smallRadius)
    val bgColor = if (selected) selectedBg else colors.surfaceSubtle
    val borderColor = if (selected) selectedAccent else colors.border
    val fgColor = if (selected) selectedAccent else colors.textSecondary

    Row(
        modifier = Modifier
            .height(metrics.chipHeight + 2.dp)
            .clip(shape)
            .background(bgColor)
            .border(1.dp, borderColor, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = fgColor,
                modifier = Modifier.size(14.dp),
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = fgColor,
            maxLines = 1,
        )
        if (badgeCount != null) {
            Text(
                text = badgeCount.toString(),
                style = SiataText.TabularSmall,
                color = colors.onAccent,
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .background(selectedAccent)
                    .padding(horizontal = 4.dp, vertical = 1.dp),
            )
        }
        if (showDropdownArrow) {
            Icon(
                imageVector = Icons.Rounded.ArrowDropDown,
                contentDescription = null,
                tint = fgColor,
                modifier = Modifier.size(16.dp),
            )
        }
    }
}

@Composable
private fun <T> ServerDropdownMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    items: List<ServerOption<T>>,
    selectedValue: T,
    onSelect: (T) -> Unit,
) {
    val colors = SiataTheme.colors
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismissRequest,
        containerColor = colors.surfaceElevated,
    ) {
        items.forEach { option ->
            val isSelected = option.value == selectedValue
            DropdownMenuItem(
                text = {
                    Text(
                        text = option.label,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (isSelected) colors.accent else colors.textPrimary,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                    )
                },
                trailingIcon = if (isSelected) {
                    {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            tint = colors.accent,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                } else {
                    null
                },
                onClick = { onSelect(option.value) },
            )
        }
    }
}

@Composable
private fun InlineErrorBanner(
    message: String,
    onRetry: () -> Unit,
) {
    val colors = SiataTheme.colors
    val metrics = SiataTheme.metrics
    val shape = RoundedCornerShape(metrics.smallRadius)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.statusDangerBg)
            .border(1.dp, colors.statusDanger.copy(alpha = 0.45f), shape)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.weight(1f),
        ) {
            Icon(
                imageVector = Icons.Rounded.WarningAmber,
                contentDescription = null,
                tint = colors.statusDanger,
                modifier = Modifier.size(15.dp),
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = colors.statusDanger,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        TextButton(
            onClick = onRetry,
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
            modifier = Modifier.height(26.dp),
        ) {
            Text(
                text = "Reintentar",
                style = MaterialTheme.typography.labelMedium,
                color = colors.statusDanger,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FlightBoardCard(
    flight: FlightItemUi,
    index: Int,
    visibleColumns: Set<FlightColumn>,
    useSiataWebColors: Boolean,
    expanded: Boolean,
    isNarrow: Boolean,
    onClick: () -> Unit,
) {
    val colors = SiataTheme.colors
    val metrics = SiataTheme.metrics
    val animationsEnabled = SiataTheme.animationsEnabled
    val shape = RoundedCornerShape(metrics.cornerRadius)
    val mask = remember(visibleColumns) { ResponsiveLayoutMask.from(visibleColumns) }

    val rowTint = siataRowColors(
        styleRow = flight.rowColor,
        colors = colors,
        useSiataWebColors = useSiataWebColors,
        alternateRow = index % 2 == 1,
    )

    val chevronRotation by if (animationsEnabled) {
        animateFloatAsState(if (expanded) 180f else 0f, tween(180), label = "chevron")
    } else {
        rememberUpdatedState(if (expanded) 180f else 0f)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .clip(shape)
            .background(rowTint.containerColor)
            .border(
                width = if (expanded) 1.5.dp else metrics.borderWidth,
                color = if (expanded) colors.accent else rowTint.borderColor,
                shape = shape,
            )
            .clickable(onClick = onClick),
    ) {
        Box(
            modifier = Modifier
                .width(5.dp)
                .fillMaxHeight()
                .background(rowTint.stripeColor),
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = metrics.cardPaddingH, vertical = metrics.cardPaddingV),
        ) {
            // 1. Top Header: VL, VS, TI_ATEN spelled out, Airline + Chevron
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
                    val showVlTag = mask.showVl && flight.vueloLl.isNotEmpty()
                    val showVsTag = mask.showVs && flight.vueloSl.isNotEmpty()
                    val showTiTag = mask.showTi && flight.tiAtenLabel.isNotEmpty()
                    if (showVlTag) {
                        FlightCodeTag(
                            prefix = "VL",
                            code = flight.vueloLl,
                            foreground = colors.flightArrival,
                            background = colors.flightArrivalBg,
                        )
                    }
                    if (showVsTag) {
                        FlightCodeTag(
                            prefix = "VS",
                            code = flight.vueloSl,
                            foreground = colors.flightDeparture,
                            background = colors.flightDepartureBg,
                        )
                    }
                    if (!showVlTag && !showVsTag && !showTiTag && flight.airlineName.isEmpty()) {
                        FlightCodeTag(
                            prefix = "ITIN",
                            code = flight.idItin.toString(),
                            foreground = colors.accent,
                            background = colors.accentMuted,
                        )
                    }
                    if (showTiTag) {
                        Text(
                            text = flight.tiAtenLabel,
                            style = SiataText.MicroLabel,
                            color = rowTint.secondaryText,
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(colors.surface.copy(alpha = 0.65f))
                                .border(0.75.dp, rowTint.borderColor, RoundedCornerShape(4.dp))
                                .padding(horizontal = 6.dp, vertical = 3.dp),
                        )
                    }
                    if (flight.airlineName.isNotEmpty()) {
                        Text(
                            text = flight.airlineName,
                            style = SiataText.MicroLabel,
                            color = colors.groupColor,
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(colors.groupBg)
                                .padding(horizontal = 6.dp, vertical = 3.dp),
                        )
                    }
                }

                Icon(
                    imageVector = Icons.Rounded.ExpandMore,
                    contentDescription = if (expanded) "Contraer" else "Expandir",
                    tint = rowTint.secondaryText,
                    modifier = Modifier
                        .padding(start = 4.dp, top = 2.dp)
                        .size(18.dp)
                        .rotate(chevronRotation),
                )
            }

            // 2. Aircraft Model & Full Matrícula
            if (mask.showModeloMat) {
                Spacer(modifier = Modifier.height(if (metrics.isCompact) 6.dp else 8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    if (mask.showModelo) {
                        SiataDataField(
                            label = "MODELO (AERONAVE)",
                            value = flight.aeronave.ifEmpty { "--" },
                            valueColor = colors.aircraftColor,
                            badgeBg = colors.aircraftBg.copy(alpha = if (useSiataWebColors && colors.isLight) 0.72f else 0.55f),
                            borderColor = colors.aircraftColor.copy(alpha = 0.25f),
                            maxLines = 2,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    if (mask.showMatricula) {
                        SiataDataField(
                            label = "MATRÍCULA",
                            value = flight.matricula.ifEmpty { "--" },
                            valueColor = rowTint.primaryText,
                            badgeBg = colors.surface.copy(alpha = if (colors.isLight) 0.72f else 0.65f),
                            borderColor = rowTint.borderColor,
                            maxLines = 2,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            // 3. Route + ETA / ETD (+ ATA / ATD)
            if (mask.showRuta || mask.showEtaEtd) {
                Spacer(modifier = Modifier.height(6.dp))
                val etaColor = if (flight.etaIsAlert) {
                    colors.siataAlertRed
                } else {
                    adaptSiataForeground(flight.etaColor, colors, colors.flightArrival)
                }
                val etdColor = if (flight.etdIsAlert) {
                    colors.siataAlertRed
                } else {
                    adaptSiataForeground(flight.etdColor, colors, colors.flightDeparture)
                }
                val etaBg = if (flight.etaIsAlert) colors.statusDangerBg else colors.flightArrivalBg.copy(alpha = 0.65f)
                val etdBg = if (flight.etdIsAlert) colors.statusDangerBg else colors.flightDepartureBg.copy(alpha = 0.65f)

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(metrics.smallRadius))
                        .background(colors.surface.copy(alpha = if (colors.isLight) 0.72f else 0.75f))
                        .border(0.75.dp, rowTint.borderColor, RoundedCornerShape(metrics.smallRadius))
                        .padding(horizontal = 8.dp, vertical = if (metrics.isCompact) 6.dp else 8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    if (mask.showRuta) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                Text(
                                    text = "RUTA",
                                    style = SiataText.MicroLabel,
                                    color = rowTint.secondaryText,
                                )
                                if (mask.showOrigen) {
                                    Text(
                                        text = flight.origen,
                                        style = SiataText.TabularCode,
                                        color = colors.flightArrival,
                                    )
                                }
                                if (mask.showOrigen && mask.showDestino) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                        contentDescription = null,
                                        tint = rowTint.secondaryText,
                                        modifier = Modifier.size(13.dp),
                                    )
                                }
                                if (mask.showDestino) {
                                    Text(
                                        text = flight.destino,
                                        style = SiataText.TabularCode,
                                        color = colors.flightDeparture,
                                    )
                                }
                            }
                            if (flight.estadoText.isNotEmpty() && flight.estadoText != "0") {
                                Text(
                                    text = "EST ${flight.estadoText}",
                                    style = SiataText.MicroLabel,
                                    color = rowTint.secondaryText,
                                )
                            }
                        }
                    }

                    if (mask.showEtaEtd) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            if (mask.showEta) {
                                SiataDataField(
                                    label = if (flight.ata.isNotEmpty()) "ETA · ATA ${flight.ata}" else "ETA",
                                    value = flight.eta,
                                    valueColor = etaColor,
                                    badgeBg = etaBg,
                                    borderColor = etaColor.copy(alpha = 0.35f),
                                    emphasizeValue = true,
                                    maxLines = 1,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            if (mask.showEtd) {
                                SiataDataField(
                                    label = if (flight.atd.isNotEmpty()) "ETD · ATD ${flight.atd}" else "ETD",
                                    value = flight.etd,
                                    valueColor = etdColor,
                                    badgeBg = etdBg,
                                    borderColor = etdColor.copy(alpha = 0.35f),
                                    emphasizeValue = true,
                                    maxLines = 1,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }
                }
            }

            // 4. PEAL (PL), PEAS (PS), and Full LÍDER
            if (mask.showPlPs) {
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    if (mask.showPl) {
                        SiataDataField(
                            label = "PEAL (PL)",
                            value = flight.pl,
                            valueColor = colors.flightArrival,
                            badgeBg = colors.flightArrivalBg.copy(alpha = 0.65f),
                            borderColor = colors.flightArrival.copy(alpha = 0.3f),
                            emphasizeValue = true,
                            maxLines = 1,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    if (mask.showPs) {
                        SiataDataField(
                            label = "PEAS (PS)",
                            value = flight.ps,
                            valueColor = colors.flightDeparture,
                            badgeBg = colors.flightDepartureBg.copy(alpha = 0.65f),
                            borderColor = colors.flightDeparture.copy(alpha = 0.3f),
                            emphasizeValue = true,
                            maxLines = 1,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            if (mask.showLider) {
                Spacer(modifier = Modifier.height(6.dp))
                val hasLider = flight.lider.isNotEmpty()
                val liderValueColor = when {
                    !hasLider -> rowTint.secondaryText
                    flight.liderIsAlert -> colors.siataAlertRed
                    else -> adaptSiataForeground(flight.liderColor, colors, colors.leaderColor)
                }
                val liderBgColor = when {
                    !hasLider -> colors.surface.copy(alpha = 0.6f)
                    flight.liderIsAlert -> colors.statusDangerBg
                    else -> colors.leaderBg.copy(alpha = 0.7f)
                }
                SiataDataField(
                    label = "LÍDER",
                    value = flight.lider.ifEmpty { "Sin líder asignado" },
                    valueColor = liderValueColor,
                    badgeBg = liderBgColor,
                    borderColor = if (hasLider) liderValueColor.copy(alpha = 0.35f) else rowTint.borderColor,
                    maxLines = if (isNarrow) 3 else 2,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            // 5. Equipment & Obs Row
            val showAnyEquip = mask.showGpu || mask.showAcu || mask.showApu || (mask.showObs && flight.hasObs)
            if (showAnyEquip) {
                Spacer(modifier = Modifier.height(6.dp))
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    if (mask.showGpu) {
                        val gpuFg = when {
                            flight.gpuIsAlert -> colors.siataAlertRed
                            flight.hasGpu -> adaptSiataForeground(flight.gpuColor, colors, colors.statusPositive)
                            else -> rowTint.secondaryText
                        }
                        val gpuBg = when {
                            flight.gpuIsAlert -> colors.statusDangerBg
                            flight.hasGpu -> colors.statusPositiveBg
                            else -> colors.surface.copy(alpha = 0.6f)
                        }
                        EquipmentPill(
                            label = "GPU",
                            value = flight.gpuText.ifEmpty { "NO" },
                            foreground = gpuFg,
                            background = gpuBg,
                            active = flight.hasGpu || flight.gpuIsAlert,
                        )
                    }

                    if (mask.showAcu) {
                        val acuFg = when {
                            flight.acuIsAlert -> colors.siataAlertRed
                            flight.hasAcu -> adaptSiataForeground(flight.acuColor, colors, colors.statusPositive)
                            else -> rowTint.secondaryText
                        }
                        val acuBg = when {
                            flight.acuIsAlert -> colors.statusDangerBg
                            flight.hasAcu -> colors.statusPositiveBg
                            else -> colors.surface.copy(alpha = 0.6f)
                        }
                        EquipmentPill(
                            label = "ACU",
                            value = flight.acuText.ifEmpty { "NO" },
                            foreground = acuFg,
                            background = acuBg,
                            active = flight.hasAcu || flight.acuIsAlert,
                        )
                    }

                    if (mask.showApu) {
                        EquipmentPill(
                            label = "APU",
                            value = flight.apuText.ifEmpty { "NO" },
                            foreground = if (flight.hasApu) colors.statusPositive else rowTint.secondaryText,
                            background = if (flight.hasApu) colors.statusPositiveBg else colors.surface.copy(alpha = 0.6f),
                            active = flight.hasApu,
                        )
                    }

                    if (mask.showObs && flight.hasObs) {
                        val obsPreview = flight.deObse.takeIf { it.isNotEmpty() }
                            ?.let { if (it.length > 26) "OBS · ${it.take(26)}…" else "OBS · $it" }
                            ?: "OBS"
                        EquipmentPill(
                            label = obsPreview,
                            value = null,
                            foreground = colors.siataAlertRed,
                            background = colors.remarkBg,
                            active = true,
                        )
                    }
                }
            }

            // 6. Expandable Details Drawer
            if (animationsEnabled) {
                AnimatedVisibility(
                    visible = expanded,
                    enter = fadeIn(tween(140)) + expandVertically(
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioNoBouncy,
                            stiffness = Spring.StiffnessMediumLow,
                        ),
                    ),
                    exit = fadeOut(tween(110)) + shrinkVertically(
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioNoBouncy,
                            stiffness = Spring.StiffnessMediumLow,
                        ),
                    ),
                ) {
                    FlightExpandedDetails(flight = flight, rowTint = rowTint)
                }
            } else if (expanded) {
                FlightExpandedDetails(flight = flight, rowTint = rowTint)
            }
        }
    }
}

@Composable
private fun FlightCodeTag(
    prefix: String,
    code: String,
    foreground: Color,
    background: Color,
) {
    val shape = RoundedCornerShape(5.dp)
    Row(
        modifier = Modifier
            .clip(shape)
            .background(background)
            .border(0.75.dp, foreground.copy(alpha = 0.35f), shape)
            .padding(horizontal = 6.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = prefix,
            style = SiataText.MicroLabel,
            color = foreground.copy(alpha = 0.85f),
        )
        Text(
            text = code,
            style = SiataText.TabularCode,
            color = foreground,
        )
    }
}

@Composable
private fun EquipmentPill(
    label: String,
    value: String?,
    foreground: Color,
    background: Color,
    active: Boolean,
) {
    val colors = SiataTheme.colors
    val shape = RoundedCornerShape(4.dp)
    val text = if (value != null) "$label: $value" else label
    Text(
        text = text,
        style = SiataText.MicroLabel,
        color = foreground,
        modifier = Modifier
            .clip(shape)
            .background(background)
            .border(
                width = 0.75.dp,
                color = if (active) foreground.copy(alpha = 0.45f) else colors.border,
                shape = shape,
            )
            .padding(horizontal = 6.dp, vertical = 3.dp),
    )
}

@Composable
private fun FlightExpandedDetails(
    flight: FlightItemUi,
    rowTint: SiataRowTint,
) {
    val colors = SiataTheme.colors
    val metrics = SiataTheme.metrics

    Column(modifier = Modifier.fillMaxWidth()) {
        Spacer(modifier = Modifier.height(7.dp))
        HorizontalDivider(color = rowTint.borderColor, thickness = 0.75.dp)
        Spacer(modifier = Modifier.height(7.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            DetailMetric(
                label = "ATA",
                value = flight.ata.ifEmpty { "--" },
                labelColor = rowTint.secondaryText,
                valueColor = if (flight.ata.isNotEmpty()) colors.flightArrival else rowTint.secondaryText,
                modifier = Modifier.weight(1f),
            )
            DetailMetric(
                label = "ATD",
                value = flight.atd.ifEmpty { "--" },
                labelColor = rowTint.secondaryText,
                valueColor = if (flight.atd.isNotEmpty()) colors.flightDeparture else rowTint.secondaryText,
                modifier = Modifier.weight(1f),
            )
            DetailMetric(
                label = "TI. ATEN",
                value = flight.tiAtenLabel.ifEmpty { "--" },
                labelColor = rowTint.secondaryText,
                valueColor = rowTint.primaryText,
                modifier = Modifier.weight(1.2f),
            )
            DetailMetric(
                label = "ESTADO",
                value = flight.estadoText.ifEmpty { flight.estado.toString() },
                labelColor = rowTint.secondaryText,
                valueColor = rowTint.primaryText,
                modifier = Modifier.weight(0.9f),
            )
        }

        if (flight.deObse.isNotEmpty()) {
            Spacer(modifier = Modifier.height(6.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(metrics.smallRadius))
                    .background(colors.remarkBg)
                    .border(0.75.dp, colors.remarkColor.copy(alpha = 0.45f), RoundedCornerShape(metrics.smallRadius))
                    .padding(horizontal = 8.dp, vertical = 6.dp),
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
            Spacer(modifier = Modifier.height(6.dp))
            DetailLine(label = "UPD", value = flight.upd, rowTint = rowTint)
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
            Spacer(modifier = Modifier.height(6.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(metrics.smallRadius))
                    .background(colors.surface.copy(alpha = 0.72f))
                    .border(0.75.dp, rowTint.borderColor, RoundedCornerShape(metrics.smallRadius))
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                tooltips.forEach { (key, value) ->
                    DetailLine(label = key, value = value, rowTint = rowTint)
                }
            }
        }
    }
}

@Composable
private fun DetailMetric(
    label: String,
    value: String,
    labelColor: Color,
    valueColor: Color,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Text(text = label, style = SiataText.MicroLabel, color = labelColor)
        Text(
            text = value,
            style = SiataText.TabularSmall.copy(fontWeight = FontWeight.SemiBold),
            color = valueColor,
            maxLines = 2,
        )
    }
}

@Composable
private fun DetailLine(
    label: String,
    value: String,
    rowTint: SiataRowTint,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Text(
            text = "$label:",
            style = SiataText.MicroLabel,
            color = rowTint.secondaryText,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            color = rowTint.primaryText,
        )
    }
}

private fun resolveTableCellColor(
    isAlert: Boolean,
    rawColor: Color?,
    rowTint: SiataRowTint,
    colors: SiataColors,
    fallback: Color,
): Color {
    if (isAlert) return colors.siataAlertRed
    if (rawColor == null) return fallback
    val bgLum = rowTint.containerColor.luminance()
    val rawLum = rawColor.luminance()
    return when {
        bgLum < 0.35f && rawLum < 0.3f -> lerp(rawColor, Color.White, 0.45f)
        bgLum > 0.5f && rawLum > 0.65f -> lerp(rawColor, Color(0xFF0F172A), 0.5f)
        else -> rawColor
    }
}

private fun adaptSiataForeground(
    raw: Color?,
    colors: SiataColors,
    fallback: Color,
): Color {
    if (raw == null) return fallback
    if (raw.red > 0.55f && raw.green < 0.28f && raw.blue < 0.28f) {
        return colors.siataAlertRed
    }
    val lum = raw.luminance()
    return when {
        !colors.isLight && lum < 0.28f -> lerp(raw, Color.White, 0.38f)
        colors.isLight && lum > 0.65f -> lerp(raw, Color(0xFF0F172A), 0.45f)
        else -> raw
    }
}
