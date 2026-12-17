package com.siata.app.feature.proveo

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SatelliteAlt
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.foundation.layout.widthIn
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.siata.app.SiataApplication
import com.siata.app.core.datastore.ProveoMapMode
import com.siata.app.core.datastore.ProveoTileLayer
import com.siata.app.core.designsystem.SiataAccentCard
import com.siata.app.core.designsystem.SiataDataField
import com.siata.app.core.designsystem.SiataSearchField
import com.siata.app.core.designsystem.SiataStatusBadge
import com.siata.app.core.designsystem.SiataSurfaceCard
import com.siata.app.core.designsystem.SiataText
import com.siata.app.core.designsystem.SiataTheme
import java.util.Locale

@Composable
fun ProveoScreen(
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val app = context.applicationContext as SiataApplication
    val container = app.container

    val viewModel: ProveoViewModel = viewModel(
        factory = ProveoViewModel.factory(
            proveoRepository = container.proveoRepository,
            settingsRepository = container.settingsRepository,
        ),
    )

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val colors = SiataTheme.colors
    val metrics = SiataTheme.metrics
    val windowInfo = SiataTheme.windowInfo
    val isTabletOrLandscape = windowInfo.widthDp >= 720.dp
    val focusManager = LocalFocusManager.current

    var searchDropdownDismissed by rememberSaveable { mutableStateOf(false) }
    var isBottomDrawerExpanded by rememberSaveable { mutableStateOf(false) }
    var isDetailCardExpanded by rememberSaveable { mutableStateOf(true) }

    val onSearchResultTap: (ProveoUnitUi) -> Unit = { unit ->
        searchDropdownDismissed = true
        isBottomDrawerExpanded = false
        isDetailCardExpanded = true
        focusManager.clearFocus()
        viewModel.selectUnit(unit.unitId, centerCamera = true)
    }

    if (uiState.isExtrasSheetOpen) {
        ProveoExtrasSheet(
            uiState = uiState,
            onDismiss = viewModel::dismissExtrasSheet,
            onSelectTab = viewModel::selectExtrasTab,
            onToggleType = viewModel::toggleTypeFilter,
            onToggleStandardGroup = viewModel::toggleStandardGroupFilter,
            onSelectStateFilter = viewModel::setStateFilter,
            onClearFilters = viewModel::clearAllFilters,
            onJumpToArea = viewModel::jumpToArea,
            onSelectNotificationUnit = { unitId ->
                viewModel.selectUnit(unitId, centerCamera = true)
            },
            onSwitchToLiveMap = {
                viewModel.setMapMode(ProveoMapMode.LIVE_MAP)
            },
            onSaveCredentials = viewModel::saveCredentialsAndReconnect,
            onReconnectSession = viewModel::reconnectSession,
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background),
    ) {
        if (isTabletOrLandscape) {
            // Side-by-side layout for tablets / landscape (>= 720.dp)
            Row(modifier = Modifier.fillMaxSize()) {
                // Left: Map + Compact mode/layer controls bar
                Column(
                    modifier = Modifier
                        .weight(1.35f)
                        .fillMaxHeight(),
                ) {
                    ProveoModeLayerBar(
                        mapMode = uiState.mapMode,
                        tileLayer = uiState.tileLayer,
                        activeFilterCount = uiState.activeFilterCount,
                        notificationCount = uiState.notifications.size,
                        onSelectMapMode = viewModel::setMapMode,
                        onSelectTileLayer = viewModel::setTileLayer,
                        onOpenExtras = { viewModel.openExtrasSheet() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(colors.surface)
                            .padding(horizontal = metrics.screenPadding, vertical = 6.dp),
                    )
                    HorizontalDivider(color = colors.border, thickness = 1.dp)

                    Box(modifier = Modifier.weight(1f).fillMaxWidth().clipToBounds()) {
                        ProveoMapArea(
                            uiState = uiState,
                            okHttpClient = container.okHttpClient,
                            onSelectUnit = { unitId ->
                                viewModel.selectUnit(unitId, centerCamera = false)
                            },
                            onCenterLim = viewModel::centerOnLim,
                            onRefresh = viewModel::refreshNow,
                            onConnectCredentials = viewModel::saveCredentialsAndReconnect,
                            onOpenAccount = { viewModel.openExtrasSheet(ProveoExtrasTab.ACCOUNT) },
                            onDismissBanner = viewModel::dismissBanner,
                        )
                    }
                }

                // Vertical separator
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .fillMaxHeight()
                        .background(colors.border),
                )

                // Right: Search + Selected Unit Detail + Equipment List
                Column(
                    modifier = Modifier
                        .weight(0.95f)
                        .fillMaxHeight()
                        .background(colors.background)
                        .padding(metrics.screenPadding),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    SiataSearchField(
                        value = uiState.searchQuery,
                        onValueChange = {
                            searchDropdownDismissed = false
                            viewModel.updateSearchQuery(it)
                        },
                        placeholder = "Buscar equipo, área u operador...",
                        onSearch = {
                            uiState.filteredUnits.firstOrNull()?.let(onSearchResultTap)
                        },
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "EQUIPOS (${uiState.filteredUnits.size}/${uiState.units.size})",
                            style = SiataText.MicroLabel,
                            color = colors.textMuted,
                        )
                        if (uiState.activeFilterCount > 0) {
                            Text(
                                text = "Limpiar filtros (${uiState.activeFilterCount})",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.accent,
                                modifier = Modifier.clickable(onClick = viewModel::clearAllFilters),
                            )
                        }
                    }

                    uiState.selectedUnit?.let { selected ->
                        ProveoUnitDetailCard(
                            unit = selected,
                            isLoadingDetails = uiState.isLoadingUnitDetails,
                            expanded = true,
                            onToggleExpand = null,
                            onCenter = { viewModel.selectUnit(selected.unitId, centerCamera = true) },
                            onClose = { viewModel.selectUnit(null) },
                        )
                    }

                    LazyColumn(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        contentPadding = PaddingValues(bottom = 8.dp),
                    ) {
                        items(uiState.filteredUnits, key = { it.unitId }) { unit ->
                            ProveoUnitListRow(
                                unit = unit,
                                selected = unit.unitId == uiState.selectedUnitId,
                                onClick = { onSearchResultTap(unit) },
                            )
                        }
                    }
                }
            }
        } else {
            // Phone layout (< 720.dp): Search-First Compact Header -> Primary Map -> Collapsible Bottom Drawer/Strip
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.surface)
                    .padding(horizontal = metrics.screenPadding, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                SiataSearchField(
                    value = uiState.searchQuery,
                    onValueChange = {
                        searchDropdownDismissed = false
                        viewModel.updateSearchQuery(it)
                    },
                    placeholder = "Buscar equipo, área u operador...",
                    onSearch = {
                        uiState.filteredUnits.firstOrNull()?.let(onSearchResultTap)
                    },
                )
                ProveoModeLayerBar(
                    mapMode = uiState.mapMode,
                    tileLayer = uiState.tileLayer,
                    activeFilterCount = uiState.activeFilterCount,
                    notificationCount = uiState.notifications.size,
                    onSelectMapMode = viewModel::setMapMode,
                    onSelectTileLayer = viewModel::setTileLayer,
                    onOpenExtras = { viewModel.openExtrasSheet() },
                )
            }
            HorizontalDivider(color = colors.border, thickness = 1.dp)

            // Map primary area + instant search overlay
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clipToBounds(),
            ) {
                ProveoMapArea(
                    uiState = uiState,
                    okHttpClient = container.okHttpClient,
                    onSelectUnit = { unitId ->
                        isDetailCardExpanded = true
                        viewModel.selectUnit(unitId, centerCamera = false)
                    },
                    onCenterLim = viewModel::centerOnLim,
                    onRefresh = viewModel::refreshNow,
                    onConnectCredentials = viewModel::saveCredentialsAndReconnect,
                    onOpenAccount = { viewModel.openExtrasSheet(ProveoExtrasTab.ACCOUNT) },
                    onDismissBanner = viewModel::dismissBanner,
                )

                // Instant Search Results Dropdown over top of map when typing
                val showSearchOverlay = uiState.searchQuery.isNotBlank() && !searchDropdownDismissed
                if (showSearchOverlay) {
                    ProveoSearchResultsOverlay(
                        results = uiState.filteredUnits,
                        totalLoaded = uiState.units.size,
                        onSelectResult = onSearchResultTap,
                        onDismiss = {
                            searchDropdownDismissed = true
                            focusManager.clearFocus()
                        },
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(horizontal = metrics.screenPadding, vertical = 6.dp),
                    )
                }
            }

            // Collapsible / compact bottom strip for matching equipment & selected unit detail card
            ProveoPhoneBottomDrawer(
                uiState = uiState,
                isDrawerExpanded = isBottomDrawerExpanded,
                isDetailExpanded = isDetailCardExpanded,
                onToggleDrawer = { isBottomDrawerExpanded = !isBottomDrawerExpanded },
                onToggleDetailExpanded = { isDetailCardExpanded = !isDetailCardExpanded },
                onSelectUnit = onSearchResultTap,
                onCenterSelected = { unitId ->
                    viewModel.selectUnit(unitId, centerCamera = true)
                },
                onCloseSelected = { viewModel.selectUnit(null) },
                onClearFilters = viewModel::clearAllFilters,
            )
        }
    }
}

@Composable
private fun ProveoModeLayerBar(
    mapMode: ProveoMapMode,
    tileLayer: ProveoTileLayer,
    activeFilterCount: Int,
    notificationCount: Int,
    onSelectMapMode: (ProveoMapMode) -> Unit,
    onSelectTileLayer: (ProveoTileLayer) -> Unit,
    onOpenExtras: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = SiataTheme.colors
    val metrics = SiataTheme.metrics

    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        // Live Map vs Standard Map segmented control
        Row(
            modifier = Modifier
                .height(metrics.chipHeight)
                .clip(RoundedCornerShape(metrics.smallRadius))
                .background(colors.surfaceSubtle)
                .border(1.dp, colors.border, RoundedCornerShape(metrics.smallRadius))
                .padding(2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SegmentPill(
                label = "Live Map",
                selected = mapMode == ProveoMapMode.LIVE_MAP,
                selectedColor = colors.flightDeparture,
                onClick = { onSelectMapMode(ProveoMapMode.LIVE_MAP) },
            )
            SegmentPill(
                label = "Standard",
                selected = mapMode == ProveoMapMode.STANDARD_MAP,
                selectedColor = colors.accent,
                onClick = { onSelectMapMode(ProveoMapMode.STANDARD_MAP) },
            )
        }

        // Calle vs Satélite segmented control
        Row(
            modifier = Modifier
                .height(metrics.chipHeight)
                .clip(RoundedCornerShape(metrics.smallRadius))
                .background(colors.surfaceSubtle)
                .border(1.dp, colors.border, RoundedCornerShape(metrics.smallRadius))
                .padding(2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SegmentPill(
                label = "Calle",
                icon = Icons.Rounded.Layers,
                selected = tileLayer == ProveoTileLayer.STREET,
                selectedColor = colors.accent,
                onClick = { onSelectTileLayer(ProveoTileLayer.STREET) },
            )
            SegmentPill(
                label = "Satélite",
                icon = Icons.Rounded.SatelliteAlt,
                selected = tileLayer == ProveoTileLayer.SATELLITE,
                selectedColor = colors.accent,
                onClick = { onSelectTileLayer(ProveoTileLayer.SATELLITE) },
            )
        }

        // Más ▾ button opening ProveoExtrasSheet
        val hasBadge = activeFilterCount > 0 || notificationCount > 0
        Row(
            modifier = Modifier
                .height(metrics.chipHeight)
                .clip(RoundedCornerShape(metrics.smallRadius))
                .background(if (activeFilterCount > 0) colors.accentMuted else colors.surfaceSubtle)
                .border(
                    width = 1.dp,
                    color = if (activeFilterCount > 0) colors.accent else colors.border,
                    shape = RoundedCornerShape(metrics.smallRadius),
                )
                .clickable(onClick = onOpenExtras)
                .padding(horizontal = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.Tune,
                contentDescription = null,
                tint = if (activeFilterCount > 0) colors.accent else colors.textSecondary,
                modifier = Modifier.size(14.dp),
            )
            Text(
                text = "Más",
                style = MaterialTheme.typography.labelMedium,
                color = if (activeFilterCount > 0) colors.accent else colors.textPrimary,
            )
            if (hasBadge) {
                val badgeVal = if (activeFilterCount > 0) activeFilterCount else notificationCount
                Text(
                    text = badgeVal.toString(),
                    style = SiataText.MicroLabel,
                    color = if (activeFilterCount > 0) colors.accent else colors.statusWarning,
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(if (activeFilterCount > 0) colors.surface else colors.statusWarningBg)
                        .padding(horizontal = 4.dp, vertical = 1.dp),
                )
            }
            Icon(
                imageVector = Icons.Rounded.ArrowDropDown,
                contentDescription = null,
                tint = if (activeFilterCount > 0) colors.accent else colors.textMuted,
                modifier = Modifier.size(16.dp),
            )
        }
    }
}

@Composable
private fun SegmentPill(
    label: String,
    selected: Boolean,
    selectedColor: Color,
    onClick: () -> Unit,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
) {
    val colors = SiataTheme.colors
    val shape = RoundedCornerShape(5.dp)
    Row(
        modifier = Modifier
            .fillMaxHeight()
            .clip(shape)
            .background(if (selected) selectedColor.copy(alpha = 0.22f) else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) selectedColor else colors.textMuted,
                modifier = Modifier.size(13.dp),
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) selectedColor else colors.textSecondary,
            maxLines = 1,
        )
    }
}

@Composable
private fun ProveoMapArea(
    uiState: ProveoUiState,
    okHttpClient: okhttp3.OkHttpClient,
    onSelectUnit: (Int) -> Unit,
    onCenterLim: () -> Unit,
    onRefresh: () -> Unit,
    onConnectCredentials: (String, String) -> Unit,
    onOpenAccount: () -> Unit,
    onDismissBanner: () -> Unit,
) {
    val colors = SiataTheme.colors

    Box(modifier = Modifier.fillMaxSize()) {
        ProveoMapCanvas(
            units = uiState.filteredUnits,
            areas = uiState.areas,
            selectedUnitId = uiState.selectedUnitId,
            mapMode = uiState.mapMode,
            tileLayer = uiState.tileLayer,
            cameraTarget = uiState.cameraTarget,
            wsConnected = uiState.wsConnected,
            wsStatusDetail = uiState.wsStatusDetail,
            isRefreshing = uiState.isRefreshing,
            plottedCount = uiState.plottedGpsCount,
            totalCount = uiState.filteredUnits.size,
            okHttpClient = okHttpClient,
            onSelectUnit = onSelectUnit,
            onCenterLim = onCenterLim,
            onRefresh = onRefresh,
        )

        if (uiState.requiresCredentials) {
            ProveoConnectCard(
                initialUsername = uiState.proveoUsername,
                isAuthenticating = uiState.isAuthenticating,
                authStatusMessage = uiState.authStatusMessage,
                onConnect = onConnectCredentials,
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
            )
        } else if (uiState.isLoading) {
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .clip(RoundedCornerShape(12.dp))
                    .background(colors.surface.copy(alpha = 0.92f))
                    .border(1.dp, colors.border, RoundedCornerShape(12.dp))
                    .padding(horizontal = 18.dp, vertical = 14.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.5.dp,
                        color = colors.accent,
                    )
                    Text(
                        text = "Conectando con Proveo GSE…",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textPrimary,
                    )
                }
            }
        }

        if (!uiState.requiresCredentials) {
            uiState.errorMessage?.let { err ->
                SiataSurfaceCard(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(start = 10.dp, end = 64.dp, bottom = 10.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WarningAmber,
                            contentDescription = null,
                            tint = colors.statusDanger,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = err,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textPrimary,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = onRefresh,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.accent,
                                contentColor = colors.onAccent,
                            ),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = null,
                                modifier = Modifier.size(15.dp),
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Reintentar")
                        }
                        TextButton(onClick = onOpenAccount) {
                            Text("Cuenta Proveo")
                        }
                    }
                }
            }
        }

        uiState.statusBannerMessage?.let { msg ->
            Row(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 46.dp, start = 16.dp, end = 16.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(colors.statusWarningBg.copy(alpha = 0.95f))
                    .border(1.dp, colors.statusWarning, RoundedCornerShape(8.dp))
                    .clickable(onClick = onDismissBanner)
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = msg,
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.statusWarning,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Cerrar",
                    tint = colors.statusWarning,
                    modifier = Modifier.size(14.dp),
                )
            }
        }
    }
}

@Composable
private fun ProveoConnectCard(
    initialUsername: String,
    isAuthenticating: Boolean,
    authStatusMessage: String?,
    onConnect: (String, String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = SiataTheme.colors
    var username by rememberSaveable(initialUsername) { mutableStateOf(initialUsername) }
    var password by rememberSaveable { mutableStateOf("") }
    var showPassword by rememberSaveable { mutableStateOf(false) }

    SiataSurfaceCard(
        modifier = modifier
            .widthIn(max = 380.dp)
            .verticalScroll(rememberScrollState()),
        highlighted = true,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.Key,
                contentDescription = null,
                tint = colors.accent,
                modifier = Modifier.size(19.dp),
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Conectar a Proveo GSE",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.textPrimary,
                )
                Text(
                    text = "Ingresá tu ID y contraseña de Talma Proveo para cargar el mapa en vivo.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary,
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = username,
            onValueChange = { username = it },
            label = { Text("ID / Usuario") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Contraseña") },
            singleLine = true,
            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                IconButton(onClick = { showPassword = !showPassword }) {
                    Icon(
                        imageVector = if (showPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                        contentDescription = if (showPassword) "Ocultar contraseña" else "Mostrar contraseña",
                    )
                }
            },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(
                onDone = {
                    if (!isAuthenticating) {
                        onConnect(username, password)
                    }
                },
            ),
            modifier = Modifier.fillMaxWidth(),
        )

        authStatusMessage?.let { msg ->
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = msg,
                style = MaterialTheme.typography.bodySmall,
                color = if (msg.startsWith("Error") || msg.startsWith("Ingresá")) {
                    colors.statusDanger
                } else {
                    colors.statusPositive
                },
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Button(
            onClick = { onConnect(username, password) },
            enabled = !isAuthenticating && username.isNotBlank() && password.isNotBlank(),
            colors = ButtonDefaults.buttonColors(
                containerColor = colors.accent,
                contentColor = colors.onAccent,
            ),
            modifier = Modifier.fillMaxWidth(),
        ) {
            if (isAuthenticating) {
                CircularProgressIndicator(
                    modifier = Modifier.size(16.dp),
                    strokeWidth = 2.dp,
                    color = colors.onAccent,
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Conectando…")
            } else {
                Text("Conectar")
            }
        }
    }
}

@Composable
private fun ProveoSearchResultsOverlay(
    results: List<ProveoUnitUi>,
    totalLoaded: Int,
    onSelectResult: (ProveoUnitUi) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = SiataTheme.colors
    val metrics = SiataTheme.metrics
    val shape = RoundedCornerShape(metrics.cornerRadius)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.surface.copy(alpha = 0.97f))
            .border(1.dp, colors.borderStrong, shape)
            .padding(8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "COINCIDENCIAS (${results.size}/$totalLoaded)",
                style = SiataText.MicroLabel,
                color = colors.accent,
            )
            Text(
                text = "Ocultar",
                style = MaterialTheme.typography.labelSmall,
                color = colors.textMuted,
                modifier = Modifier.clickable(onClick = onDismiss),
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        if (results.isEmpty()) {
            Text(
                text = "Sin equipos que coincidan con la búsqueda.",
                style = MaterialTheme.typography.bodySmall,
                color = colors.textMuted,
                modifier = Modifier.padding(vertical = 8.dp),
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 230.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                items(results.take(40), key = { it.unitId }) { unit ->
                    ProveoUnitListRow(
                        unit = unit,
                        selected = false,
                        onClick = { onSelectResult(unit) },
                    )
                }
            }
        }
    }
}

@Composable
private fun ProveoPhoneBottomDrawer(
    uiState: ProveoUiState,
    isDrawerExpanded: Boolean,
    isDetailExpanded: Boolean,
    onToggleDrawer: () -> Unit,
    onToggleDetailExpanded: () -> Unit,
    onSelectUnit: (ProveoUnitUi) -> Unit,
    onCenterSelected: (Int) -> Unit,
    onCloseSelected: () -> Unit,
    onClearFilters: () -> Unit,
) {
    val colors = SiataTheme.colors
    val metrics = SiataTheme.metrics

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.surface)
            .border(1.dp, colors.border),
    ) {
        // Selected Unit Detail Card (if selected)
        uiState.selectedUnit?.let { selected ->
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = metrics.screenPadding, vertical = 6.dp),
            ) {
                ProveoUnitDetailCard(
                    unit = selected,
                    isLoadingDetails = uiState.isLoadingUnitDetails,
                    expanded = isDetailExpanded,
                    onToggleExpand = onToggleDetailExpanded,
                    onCenter = { onCenterSelected(selected.unitId) },
                    onClose = onCloseSelected,
                )
            }
        }

        // Collapsible drawer handle bar for matching equipment list
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onToggleDrawer)
                .padding(horizontal = metrics.screenPadding, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.LocalShipping,
                    contentDescription = null,
                    tint = colors.accent,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = "Equipos (${uiState.filteredUnits.size})",
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.textPrimary,
                )
                Text(
                    text = "· ${uiState.plottedGpsCount} GPS · ${uiState.lastUpdatedLabel}",
                    style = SiataText.TabularSmall,
                    color = colors.textMuted,
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                if (uiState.activeFilterCount > 0) {
                    Text(
                        text = "Limpiar",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.accent,
                        modifier = Modifier.clickable(onClick = onClearFilters),
                    )
                }
                Icon(
                    imageVector = if (isDrawerExpanded) Icons.Rounded.ExpandMore else Icons.Rounded.ExpandLess,
                    contentDescription = if (isDrawerExpanded) "Colapsar lista" else "Expandir lista",
                    tint = colors.textSecondary,
                    modifier = Modifier.size(20.dp),
                )
            }
        }

        AnimatedVisibility(visible = isDrawerExpanded) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 220.dp)
                    .padding(horizontal = metrics.screenPadding),
                verticalArrangement = Arrangement.spacedBy(5.dp),
                contentPadding = PaddingValues(bottom = 8.dp),
            ) {
                items(uiState.filteredUnits, key = { it.unitId }) { unit ->
                    ProveoUnitListRow(
                        unit = unit,
                        selected = unit.unitId == uiState.selectedUnitId,
                        onClick = { onSelectUnit(unit) },
                    )
                }
            }
        }
    }
}

@Composable
private fun ProveoUnitListRow(
    unit: ProveoUnitUi,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val colors = SiataTheme.colors
    val metrics = SiataTheme.metrics
    val shape = RoundedCornerShape(metrics.smallRadius)
    val stateColor = parseProveoColor(unit.primaryState?.colorHex)
        ?: if (unit.hasValidGps) colors.statusPositive else colors.textMuted

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(if (selected) colors.accentMuted else colors.surfaceSubtle)
            .border(1.dp, if (selected) colors.accent else colors.border, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 9.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            modifier = Modifier
                .size(9.dp)
                .clip(CircleShape)
                .background(stateColor),
        )
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = unit.unitName,
                    style = SiataText.TabularCode,
                    color = if (selected) colors.accent else colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (unit.unitTypeName.isNotBlank()) {
                    Text(
                        text = unit.unitTypeName,
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            val secondary = buildString {
                if (unit.areaName.isNotBlank()) append(unit.areaName)
                if (unit.userName.isNotBlank()) {
                    if (isNotEmpty()) append(" · ")
                    append(unit.userName)
                }
                if (isEmpty()) {
                    append(if (unit.hasValidGps) "Con posición GPS" else "Sin GPS")
                }
            }
            Text(
                text = secondary,
                style = MaterialTheme.typography.bodySmall,
                color = colors.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        unit.primaryState?.let { st ->
            SiataStatusBadge(
                label = st.stateName,
                foreground = stateColor,
                background = stateColor.copy(alpha = 0.14f),
                showDot = false,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProveoUnitDetailCard(
    unit: ProveoUnitUi,
    isLoadingDetails: Boolean,
    expanded: Boolean,
    onToggleExpand: (() -> Unit)?,
    onCenter: () -> Unit,
    onClose: () -> Unit,
) {
    val colors = SiataTheme.colors
    val primaryState = unit.primaryState
    val stateColor = parseProveoColor(primaryState?.colorHex) ?: colors.accent

    SiataAccentCard(
        accentColor = stateColor,
        tintWash = stateColor,
        highlighted = true,
    ) {
        // Header: unitName + primaryState + actions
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
                        text = unit.unitName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    primaryState?.let { st ->
                        SiataStatusBadge(
                            label = st.stateName,
                            foreground = stateColor,
                            background = stateColor.copy(alpha = 0.16f),
                        )
                    }
                }
                val subtitle = listOfNotNull(
                    unit.unitTypeName.takeIf { it.isNotBlank() },
                    unit.adminDetails?.registration?.takeIf { it.isNotBlank() },
                    unit.energyType.takeIf { it.isNotBlank() },
                ).joinToString(" · ")
                if (subtitle.isNotBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                if (isLoadingDetails) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = colors.accent,
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                }
                IconButton(onClick = onCenter, modifier = Modifier.size(30.dp)) {
                    Icon(
                        imageVector = Icons.Rounded.MyLocation,
                        contentDescription = "Centrar en mapa",
                        tint = colors.accent,
                        modifier = Modifier.size(17.dp),
                    )
                }
                if (onToggleExpand != null) {
                    IconButton(onClick = onToggleExpand, modifier = Modifier.size(30.dp)) {
                        Icon(
                            imageVector = if (expanded) Icons.Rounded.ExpandMore else Icons.Rounded.ExpandLess,
                            contentDescription = if (expanded) "Contraer" else "Expandir",
                            tint = colors.textSecondary,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
                IconButton(onClick = onClose, modifier = Modifier.size(30.dp)) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Cerrar ficha",
                        tint = colors.textMuted,
                        modifier = Modifier.size(17.dp),
                    )
                }
            }
        }

        if (!expanded) {
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (unit.areaName.isNotBlank()) {
                    Text(
                        text = "Área: ${unit.areaName}",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (unit.userName.isNotBlank()) {
                    Text(
                        text = "Op: ${unit.userName}",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.leaderColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            return@SiataAccentCard
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Core operational fields: Area, Operador, Posición/Velocidad, KeepAlive
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            SiataDataField(
                label = "Área",
                value = unit.areaName.ifBlank { unit.positionText.ifBlank { "--" } },
                valueColor = colors.flightArrival,
                modifier = Modifier.weight(1f),
            )
            val opText = buildString {
                append(unit.userName.ifBlank { "--" })
                if (unit.personalNumber.isNotBlank()) {
                    append(" (${unit.personalNumber})")
                }
            }
            SiataDataField(
                label = "Operador",
                value = opText,
                valueColor = if (unit.userName.isNotBlank()) colors.leaderColor else colors.textMuted,
                modifier = Modifier.weight(1f),
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            val posOrSpeed = buildString {
                if (unit.speed != null) {
                    append(String.format(Locale.US, "%.1f km/h · ", unit.speed))
                }
                if (unit.hasValidGps) {
                    append(String.format(Locale.US, "%.5f, %.5f", unit.latDeg, unit.lonDeg))
                } else {
                    append("Sin GPS")
                }
            }
            SiataDataField(
                label = if (unit.speed != null) "Velocidad / Posición" else "Posición GPS",
                value = posOrSpeed,
                modifier = Modifier.weight(1.35f),
            )
            SiataDataField(
                label = "KeepAlive",
                value = formatProveoTime(unit.keepAliveTime),
                modifier = Modifier.weight(0.65f),
            )
        }

        // Additional states if multiple
        if (unit.states.size > 1) {
            Spacer(modifier = Modifier.height(6.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                unit.states.forEach { st ->
                    val c = parseProveoColor(st.colorHex) ?: colors.textSecondary
                    SiataStatusBadge(
                        label = "${st.modelName}: ${st.stateName}",
                        foreground = c,
                        background = c.copy(alpha = 0.13f),
                        showDot = true,
                    )
                }
            }
        }

        // Measurements
        if (unit.measurements.isNotEmpty()) {
            Spacer(modifier = Modifier.height(6.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                unit.measurements.take(6).forEach { m ->
                    val formattedVal = if (m.value % 1.0 == 0.0) {
                        m.value.toInt().toString()
                    } else {
                        String.format(Locale.US, "%.1f", m.value)
                    }
                    SiataDataField(
                        label = m.label,
                        value = if (m.unit.isNotBlank()) "$formattedVal ${m.unit}" else formattedVal,
                        emphasizeValue = true,
                    )
                }
            }
        }

        // Extra details from getStandardUnitDetails or remark
        val extraInfo = listOfNotNull(
            unit.adminDetails?.brand?.takeIf { it.isNotBlank() }?.let { brand ->
                listOfNotNull(brand, unit.adminDetails.model?.takeIf { it.isNotBlank() }).joinToString(" ")
            },
            unit.adminDetails?.serialNumber?.takeIf { it.isNotBlank() }?.let { "S/N: $it" },
            unit.remark.takeIf { it.isNotBlank() },
        ).joinToString(" · ")
        if (extraInfo.isNotBlank()) {
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = extraInfo,
                style = MaterialTheme.typography.bodySmall,
                color = colors.textMuted,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
