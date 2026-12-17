package com.siata.app.feature.settings

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudQueue
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.TableRows
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material.icons.rounded.ViewCompact
import androidx.compose.material.icons.rounded.ViewWeek
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.siata.app.BuildConfig
import com.siata.app.core.datastore.FlightColumn
import com.siata.app.core.datastore.FlightViewMode
import com.siata.app.core.datastore.ProveoMapMode
import com.siata.app.core.datastore.ProveoTileLayer
import com.siata.app.core.datastore.UserPreferences
import com.siata.app.core.designsystem.SiataQuickFilterChip
import com.siata.app.core.designsystem.SiataSectionHeader
import com.siata.app.core.designsystem.SiataStatusBadge
import com.siata.app.core.designsystem.SiataSurfaceCard
import com.siata.app.core.designsystem.SiataText
import com.siata.app.core.designsystem.SiataTheme
import com.siata.app.core.designsystem.SiataThemeMode
import com.siata.app.core.designsystem.paletteFor

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    preferences: UserPreferences,
    isLiveMode: Boolean,
    endpointSummary: String,
    onSelectTheme: (SiataThemeMode) -> Unit,
    onToggleCompact: (Boolean) -> Unit,
    onToggleAnimations: (Boolean) -> Unit,
    onToggleAutoRefresh: (Boolean) -> Unit,
    onSelectRefreshInterval: (Int) -> Unit,
    onSelectFlightViewMode: (FlightViewMode) -> Unit,
    onToggleSiataWebColors: (Boolean) -> Unit,
    onToggleCompactFilterBox: (Boolean) -> Unit,
    onToggleShowKpiStrip: (Boolean) -> Unit,
    onToggleHideLandedFlights: (Boolean) -> Unit,
    onToggleHideIncomingSoonFlights: (Boolean) -> Unit,
    onToggleHidePendingArrivalFlights: (Boolean) -> Unit,
    onToggleFlightColumn: (FlightColumn, Boolean) -> Unit,
    onSelectFlightColumnsPreset: (Set<FlightColumn>) -> Unit,
    onSelectProveoMapMode: (ProveoMapMode) -> Unit,
    onSelectProveoTileLayer: (ProveoTileLayer) -> Unit,
    onSaveProveoCredentials: (String, String) -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = SiataTheme.colors
    val metrics = SiataTheme.metrics
    val animationsEnabled = SiataTheme.animationsEnabled
    val windowInfo = SiataTheme.windowInfo
    val session = preferences.authSession

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (windowInfo.maxFormWidth != Dp.Unspecified) {
                        Modifier.widthIn(max = windowInfo.maxFormWidth)
                    } else {
                        Modifier
                    },
                )
                .verticalScroll(rememberScrollState())
                .padding(horizontal = metrics.screenPadding),
        ) {
            Spacer(modifier = Modifier.height(metrics.sectionGap))

            SiataSectionHeader(title = "Apariencia y tema")
            Spacer(modifier = Modifier.height(metrics.itemGap))

            if (windowInfo.isNarrow) {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(metrics.itemGap),
                    verticalArrangement = Arrangement.spacedBy(metrics.itemGap),
                    maxItemsInEachRow = 2,
                ) {
                    SiataThemeMode.entries.forEach { mode ->
                        ThemePreviewTile(
                            mode = mode,
                            selected = preferences.themeMode == mode,
                            onClick = { onSelectTheme(mode) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(metrics.itemGap),
                ) {
                    SiataThemeMode.entries.forEach { mode ->
                        ThemePreviewTile(
                            mode = mode,
                            selected = preferences.themeMode == mode,
                            onClick = { onSelectTheme(mode) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(metrics.sectionGap + 2.dp))

            SiataSectionHeader(title = "Colores y vista SIATA")
            Spacer(modifier = Modifier.height(metrics.itemGap))

            SiataSurfaceCard {
                SettingSwitchRow(
                    title = "Colores SIATA Web",
                    subtitle = "Paleta Talma (#0F438B, #A7C942, #006300) y tintes completos de fila STYLEROW",
                    checked = preferences.useSiataWebColors,
                    onCheckedChange = onToggleSiataWebColors,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    ColorSwatchPill("Navy", colors.siataNavy)
                    ColorSwatchPill("Tabla", colors.siataGridHeader)
                    ColorSwatchPill("Banner", colors.siataBannerGreen)
                    ColorSwatchPill("Teal", colors.siataTeal)
                }

                HorizontalDivider(
                    color = colors.border,
                    thickness = 0.75.dp,
                    modifier = Modifier.padding(vertical = 8.dp),
                )

                Text(
                    text = "Vista de Vuelos",
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.textPrimary,
                )
                Text(
                    text = "Elegí entre tabla horizontal SIATA, tabla responsiva sin scroll o tarjetas",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary,
                )
                Spacer(modifier = Modifier.height(6.dp))
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    FlightViewMode.entries.forEach { mode ->
                        val selected = preferences.flightViewMode == mode
                        val shape = RoundedCornerShape(metrics.smallRadius)
                        Row(
                            modifier = Modifier
                                .height(36.dp)
                                .clip(shape)
                                .background(if (selected) colors.accentMuted else colors.surfaceSubtle)
                                .border(
                                    1.dp,
                                    if (selected) colors.accent else colors.border,
                                    shape,
                                )
                                .clickable { onSelectFlightViewMode(mode) }
                                .padding(horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                        ) {
                            Icon(
                                imageVector = when (mode) {
                                    FlightViewMode.HORIZONTAL_TABLE -> Icons.Rounded.TableRows
                                    FlightViewMode.RESPONSIVE_TABLE -> Icons.Rounded.ViewCompact
                                    FlightViewMode.CARDS -> Icons.Rounded.ViewAgenda
                                },
                                contentDescription = null,
                                tint = if (selected) colors.accent else colors.textMuted,
                                modifier = Modifier.size(15.dp),
                            )
                            Text(
                                text = mode.label,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) colors.accent else colors.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }

                HorizontalDivider(
                    color = colors.border,
                    thickness = 0.75.dp,
                    modifier = Modifier.padding(vertical = 8.dp),
                )
                SettingSwitchRow(
                    title = "Filtros en cuadro compacto",
                    subtitle = "Usa menús desplegables compactos para ahorrar espacio vertical",
                    checked = preferences.compactFilterBox,
                    onCheckedChange = onToggleCompactFilterBox,
                )
                HorizontalDivider(
                    color = colors.border,
                    thickness = 0.75.dp,
                    modifier = Modifier.padding(vertical = 8.dp),
                )
                SettingSwitchRow(
                    title = "Mostrar barra KPI resumen",
                    subtitle = "Muestra contadores superiores en Vuelos y Personas",
                    checked = preferences.showKpiStrip,
                    onCheckedChange = onToggleShowKpiStrip,
                )
            }

            Spacer(modifier = Modifier.height(metrics.sectionGap + 2.dp))

            SiataSectionHeader(title = "Visibilidad de vuelos")
            Spacer(modifier = Modifier.height(metrics.itemGap))

            SiataSurfaceCard {
                SettingSwitchRow(
                    title = "Ocultar vuelos que ya cayeron",
                    subtitle = "Con ATA registrado",
                    checked = preferences.hideLandedFlights,
                    onCheckedChange = onToggleHideLandedFlights,
                )
                HorizontalDivider(
                    color = colors.border,
                    thickness = 0.75.dp,
                    modifier = Modifier.padding(vertical = 8.dp),
                )
                SettingSwitchRow(
                    title = "Ocultar vuelos que van a caer",
                    subtitle = "Arribos próximos en ruta",
                    checked = preferences.hideIncomingSoonFlights,
                    onCheckedChange = onToggleHideIncomingSoonFlights,
                )
                HorizontalDivider(
                    color = colors.border,
                    thickness = 0.75.dp,
                    modifier = Modifier.padding(vertical = 8.dp),
                )
                SettingSwitchRow(
                    title = "Ocultar vuelos que faltan caer",
                    subtitle = "Arribos pendientes programados",
                    checked = preferences.hidePendingArrivalFlights,
                    onCheckedChange = onToggleHidePendingArrivalFlights,
                )
            }

            Spacer(modifier = Modifier.height(metrics.sectionGap + 2.dp))

            SiataSectionHeader(
                title = "Columnas de Pizarra",
                countText = "${preferences.visibleFlightColumns.size}/${FlightColumn.entries.size}",
            )
            Spacer(modifier = Modifier.height(metrics.itemGap))

            FlightColumnsSettingsCard(
                visibleColumns = preferences.visibleFlightColumns,
                animationsEnabled = animationsEnabled,
                onToggleColumn = onToggleFlightColumn,
                onSelectPreset = onSelectFlightColumnsPreset,
            )

            Spacer(modifier = Modifier.height(metrics.sectionGap + 2.dp))

            SiataSectionHeader(title = "Interfaz y operación")
            Spacer(modifier = Modifier.height(metrics.itemGap))

            SiataSurfaceCard {
                SettingSwitchRow(
                    title = "Modo compacto y simétrico",
                    subtitle = "Grillas densas, espaciado mínimo y lectura simétrica",
                    checked = preferences.compactMode,
                    onCheckedChange = onToggleCompact,
                )
                HorizontalDivider(
                    color = colors.border,
                    thickness = 0.75.dp,
                    modifier = Modifier.padding(vertical = 8.dp),
                )
                SettingSwitchRow(
                    title = "Animaciones y transiciones",
                    subtitle = "Crossfade de tema, tarjetas con resorte y skeleton shimmer",
                    checked = preferences.animationsEnabled,
                    onCheckedChange = onToggleAnimations,
                )
                HorizontalDivider(
                    color = colors.border,
                    thickness = 0.75.dp,
                    modifier = Modifier.padding(vertical = 8.dp),
                )
                SettingSwitchRow(
                    title = "Auto-actualización",
                    subtitle = "Refresca la pizarra de vuelos automáticamente",
                    checked = preferences.autoRefreshEnabled,
                    onCheckedChange = onToggleAutoRefresh,
                )

                if (animationsEnabled) {
                    AnimatedVisibility(
                        visible = preferences.autoRefreshEnabled,
                        enter = fadeIn(tween(150)) + expandVertically(tween(180)),
                        exit = fadeOut(tween(120)) + shrinkVertically(tween(160)),
                    ) {
                        AutoRefreshIntervalRow(
                            selectedSeconds = preferences.refreshIntervalSeconds,
                            onSelectRefreshInterval = onSelectRefreshInterval,
                        )
                    }
                } else if (preferences.autoRefreshEnabled) {
                    AutoRefreshIntervalRow(
                        selectedSeconds = preferences.refreshIntervalSeconds,
                        onSelectRefreshInterval = onSelectRefreshInterval,
                    )
                }
            }

            Spacer(modifier = Modifier.height(metrics.sectionGap + 2.dp))

            SiataSectionHeader(title = "Sesión y conexión Siata")
            Spacer(modifier = Modifier.height(metrics.itemGap))

            SiataSurfaceCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AccountCircle,
                            contentDescription = null,
                            tint = colors.accent,
                            modifier = Modifier.size(22.dp),
                        )
                        Column {
                            Text(
                                text = session.fullName.ifBlank { session.userId.ifBlank { "Sin sesión" } },
                                style = MaterialTheme.typography.titleSmall,
                                color = colors.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "ID ${session.userId} · EMPR ${session.empresaId} · AERO ${session.aeroId} · ROL ${session.roleId}",
                                style = SiataText.TabularSmall,
                                color = colors.textMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    if (session.isLoggedIn) {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(metrics.smallRadius))
                                .background(colors.statusDangerBg)
                                .border(
                                    1.dp,
                                    colors.statusDanger.copy(alpha = 0.4f),
                                    RoundedCornerShape(metrics.smallRadius),
                                )
                                .clickable(onClick = onLogout)
                                .padding(horizontal = 8.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Logout,
                                contentDescription = "Cerrar sesión",
                                tint = colors.statusDanger,
                                modifier = Modifier.size(13.dp),
                            )
                            Text(
                                text = "Salir",
                                style = SiataText.MicroLabel,
                                color = colors.statusDanger,
                            )
                        }
                    }
                }

                HorizontalDivider(
                    color = colors.border,
                    thickness = 0.75.dp,
                    modifier = Modifier.padding(vertical = 8.dp),
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CloudQueue,
                            contentDescription = null,
                            tint = colors.accent,
                            modifier = Modifier.size(18.dp),
                        )
                        Column {
                            Text(
                                text = "Servidor ASMX",
                                style = MaterialTheme.typography.titleSmall,
                                color = colors.textPrimary,
                            )
                            Text(
                                text = endpointSummary,
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    SiataStatusBadge(
                        label = if (isLiveMode) "LIVE ASMX" else "PREVIEW",
                        foreground = if (isLiveMode) colors.statusPositive else colors.secondaryAccent,
                        background = if (isLiveMode) colors.statusPositiveBg else colors.statusWarningBg,
                    )
                }
            }

            Spacer(modifier = Modifier.height(metrics.sectionGap + 2.dp))

            SiataSectionHeader(title = "Proveo GSE (Mapas)")
            Spacer(modifier = Modifier.height(metrics.itemGap))

            ProveoSettingsCard(
                preferences = preferences,
                animationsEnabled = animationsEnabled,
                onSelectMapMode = onSelectProveoMapMode,
                onSelectTileLayer = onSelectProveoTileLayer,
                onSaveCredentials = onSaveProveoCredentials,
            )

            Spacer(modifier = Modifier.height(metrics.sectionGap + 2.dp))

            SiataSectionHeader(title = "Acerca de")
            Spacer(modifier = Modifier.height(metrics.itemGap))

            SiataSurfaceCard(highlighted = true) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Info,
                            contentDescription = null,
                            tint = colors.accent,
                            modifier = Modifier.size(18.dp),
                        )
                        Column {
                            Text(
                                text = "Creado por: Dreftian",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = colors.textPrimary,
                            )
                            Text(
                                text = "Siata Operaciones Móvil · v${BuildConfig.VERSION_NAME}",
                                style = SiataText.TabularSmall,
                                color = colors.textSecondary,
                            )
                        }
                    }
                    SiataStatusBadge(
                        label = "SIATA V2",
                        foreground = colors.accent,
                        background = colors.accentMuted,
                        showDot = false,
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FlightColumnsSettingsCard(
    visibleColumns: Set<FlightColumn>,
    animationsEnabled: Boolean,
    onToggleColumn: (FlightColumn, Boolean) -> Unit,
    onSelectPreset: (Set<FlightColumn>) -> Unit,
) {
    val colors = SiataTheme.colors
    val metrics = SiataTheme.metrics
    var expanded by rememberSaveable { mutableStateOf(false) }

    SiataSurfaceCard {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = !expanded },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f),
            ) {
                Icon(
                    imageVector = Icons.Rounded.ViewWeek,
                    contentDescription = null,
                    tint = colors.accent,
                    modifier = Modifier.size(18.dp),
                )
                Column {
                    Text(
                        text = "Campos visibles en Pizarra",
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.textPrimary,
                    )
                    Text(
                        text = "${visibleColumns.size} de ${FlightColumn.entries.size} columnas activas",
                        style = SiataText.TabularSmall,
                        color = colors.textSecondary,
                    )
                }
            }
            Icon(
                imageVector = Icons.Rounded.ExpandMore,
                contentDescription = if (expanded) "Contraer" else "Expandir",
                tint = colors.textMuted,
                modifier = Modifier
                    .size(18.dp)
                    .rotate(if (expanded) 180f else 0f),
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Quick preset buttons
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            SiataQuickFilterChip(
                label = "Todas",
                selected = visibleColumns.size == FlightColumn.entries.size,
                onClick = { onSelectPreset(FlightColumn.ALL) },
            )
            SiataQuickFilterChip(
                label = "Esenciales",
                selected = visibleColumns == FlightColumn.ESSENTIAL_PRESET,
                onClick = { onSelectPreset(FlightColumn.ESSENTIAL_PRESET) },
            )
            SiataQuickFilterChip(
                label = "Equipos",
                selected = visibleColumns == FlightColumn.EQUIPMENT_PRESET,
                onClick = { onSelectPreset(FlightColumn.EQUIPMENT_PRESET) },
            )
        }

        if (animationsEnabled) {
            AnimatedVisibility(
                visible = expanded,
                enter = fadeIn(tween(150)) + expandVertically(tween(180)),
                exit = fadeOut(tween(120)) + shrinkVertically(tween(160)),
            ) {
                FlightColumnsChipGrid(
                    visibleColumns = visibleColumns,
                    onToggleColumn = onToggleColumn,
                )
            }
        } else if (expanded) {
            FlightColumnsChipGrid(
                visibleColumns = visibleColumns,
                onToggleColumn = onToggleColumn,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FlightColumnsChipGrid(
    visibleColumns: Set<FlightColumn>,
    onToggleColumn: (FlightColumn, Boolean) -> Unit,
) {
    val colors = SiataTheme.colors
    val metrics = SiataTheme.metrics
    Column(modifier = Modifier.fillMaxWidth()) {
        HorizontalDivider(
            color = colors.border,
            thickness = 0.75.dp,
            modifier = Modifier.padding(vertical = 8.dp),
        )
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            FlightColumn.entries.forEach { col ->
                val isChecked = col in visibleColumns
                val canUncheck = visibleColumns.size > 1 || !isChecked
                val shape = RoundedCornerShape(metrics.smallRadius)
                Row(
                    modifier = Modifier
                        .height(metrics.chipHeight)
                        .clip(shape)
                        .background(if (isChecked) colors.accentMuted else colors.surfaceSubtle)
                        .border(
                            1.dp,
                            if (isChecked) colors.accent else colors.border,
                            shape,
                        )
                        .clickable(enabled = canUncheck) {
                            onToggleColumn(col, !isChecked)
                        }
                        .padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    if (isChecked) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            tint = colors.accent,
                            modifier = Modifier.size(13.dp),
                        )
                    }
                    Text(
                        text = col.label,
                        style = SiataText.TabularSmall,
                        color = if (isChecked) colors.accent else colors.textSecondary,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProveoSettingsCard(
    preferences: UserPreferences,
    animationsEnabled: Boolean,
    onSelectMapMode: (ProveoMapMode) -> Unit,
    onSelectTileLayer: (ProveoTileLayer) -> Unit,
    onSaveCredentials: (String, String) -> Unit,
) {
    val colors = SiataTheme.colors
    val metrics = SiataTheme.metrics
    var showCredentials by rememberSaveable { mutableStateOf(false) }
    var username by rememberSaveable(preferences.proveoUsername) {
        mutableStateOf(preferences.proveoUsername)
    }
    var password by rememberSaveable(preferences.proveoPassword) {
        mutableStateOf(preferences.proveoPassword)
    }

    SiataSurfaceCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Map,
                    contentDescription = null,
                    tint = colors.flightDeparture,
                    modifier = Modifier.size(18.dp),
                )
                Column {
                    Text(
                        text = "Portal Talma Proveo",
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.textPrimary,
                    )
                    Text(
                        text = if (preferences.proveoUsername.isBlank()) {
                            "Sin configurar · map.talma.proveo.com"
                        } else {
                            "Cuenta: ${preferences.proveoUsername} · map.talma.proveo.com"
                        },
                        style = SiataText.TabularSmall,
                        color = colors.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            SiataStatusBadge(
                label = preferences.proveoMapMode.label,
                foreground = colors.flightDeparture,
                background = colors.flightDepartureBg,
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Modo de mapa predeterminado",
            style = MaterialTheme.typography.labelMedium,
            color = colors.textSecondary,
        )
        Spacer(modifier = Modifier.height(4.dp))
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            ProveoMapMode.entries.forEach { mode ->
                SiataQuickFilterChip(
                    label = mode.label,
                    selected = preferences.proveoMapMode == mode,
                    selectedAccent = colors.flightDeparture,
                    selectedBg = colors.flightDepartureBg,
                    onClick = { onSelectMapMode(mode) },
                )
            }
            ProveoTileLayer.entries.forEach { layer ->
                SiataQuickFilterChip(
                    label = layer.label,
                    selected = preferences.proveoTileLayer == layer,
                    onClick = { onSelectTileLayer(layer) },
                )
            }
        }

        HorizontalDivider(
            color = colors.border,
            thickness = 0.75.dp,
            modifier = Modifier.padding(vertical = 8.dp),
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { showCredentials = !showCredentials },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "Credenciales SSO Proveo",
                style = MaterialTheme.typography.labelMedium,
                color = colors.textSecondary,
            )
            Icon(
                imageVector = Icons.Rounded.ExpandMore,
                contentDescription = null,
                tint = colors.textMuted,
                modifier = Modifier
                    .size(16.dp)
                    .rotate(if (showCredentials) 180f else 0f),
            )
        }

        val credsBody: @Composable () -> Unit = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ProveoInlineField(
                        label = "USUARIO",
                        value = username,
                        placeholder = "Usuario Proveo",
                        onValueChange = { username = it },
                        isPassword = false,
                        modifier = Modifier.weight(1f),
                    )
                    ProveoInlineField(
                        label = "CLAVE",
                        value = password,
                        placeholder = "Contraseña",
                        onValueChange = { password = it },
                        isPassword = true,
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(metrics.smallRadius))
                            .background(colors.flightDepartureBg)
                            .border(
                                1.dp,
                                colors.flightDeparture.copy(alpha = 0.55f),
                                RoundedCornerShape(metrics.smallRadius),
                            )
                            .clickable {
                                onSaveCredentials(username, password)
                                showCredentials = false
                            }
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                    ) {
                        Text(
                            text = "Guardar credenciales",
                            style = SiataText.MicroLabel,
                            color = colors.flightDeparture,
                        )
                    }
                }
            }
        }

        if (animationsEnabled) {
            AnimatedVisibility(
                visible = showCredentials,
                enter = fadeIn(tween(150)) + expandVertically(tween(180)),
                exit = fadeOut(tween(120)) + shrinkVertically(tween(160)),
            ) {
                credsBody()
            }
        } else if (showCredentials) {
            credsBody()
        }
    }
}

@Composable
private fun ProveoInlineField(
    label: String,
    value: String,
    placeholder: String,
    onValueChange: (String) -> Unit,
    isPassword: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = SiataTheme.colors
    val metrics = SiataTheme.metrics
    val shape = RoundedCornerShape(metrics.smallRadius)
    Column(modifier = modifier) {
        Text(
            text = label,
            style = SiataText.MicroLabel,
            color = colors.textMuted,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(34.dp)
                .clip(shape)
                .background(colors.surfaceSubtle)
                .border(1.dp, colors.border, shape)
                .padding(horizontal = 8.dp),
            contentAlignment = Alignment.CenterStart,
        ) {
            if (value.isEmpty()) {
                Text(
                    text = placeholder,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textMuted,
                    maxLines = 1,
                )
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                visualTransformation = if (isPassword) {
                    PasswordVisualTransformation()
                } else {
                    androidx.compose.ui.text.input.VisualTransformation.None
                },
                textStyle = MaterialTheme.typography.bodySmall.copy(color = colors.textPrimary),
                cursorBrush = SolidColor(colors.accent),
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun ColorSwatchPill(
    label: String,
    color: androidx.compose.ui.graphics.Color,
) {
    val colors = SiataTheme.colors
    val metrics = SiataTheme.metrics
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(metrics.smallRadius))
            .background(colors.surfaceSubtle)
            .border(0.75.dp, colors.border, RoundedCornerShape(metrics.smallRadius))
            .padding(horizontal = 6.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color),
        )
        Text(
            text = label,
            style = SiataText.MicroLabel,
            color = colors.textSecondary,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AutoRefreshIntervalRow(
    selectedSeconds: Int,
    onSelectRefreshInterval: (Int) -> Unit,
) {
    val colors = SiataTheme.colors
    Column(modifier = Modifier.fillMaxWidth()) {
        Spacer(modifier = Modifier.height(8.dp))
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterVertically),
        ) {
            Text(
                text = "Intervalo",
                style = MaterialTheme.typography.labelMedium,
                color = colors.textSecondary,
                modifier = Modifier.align(Alignment.CenterVertically),
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                listOf(15, 30, 60, 120).forEach { seconds ->
                    SiataQuickFilterChip(
                        label = "${seconds}s",
                        selected = selectedSeconds == seconds,
                        onClick = { onSelectRefreshInterval(seconds) },
                    )
                }
            }
        }
    }
}

@Composable
private fun ThemePreviewTile(
    mode: SiataThemeMode,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val activeColors = SiataTheme.colors
    val metrics = SiataTheme.metrics
    val preview = paletteFor(mode)
    val shape = RoundedCornerShape(metrics.cornerRadius)

    val tileBg = if (preview.hasMetallicSheen) {
        Brush.verticalGradient(listOf(preview.surfaceMetalHighlight, preview.surface))
    } else {
        Brush.verticalGradient(listOf(preview.surface, preview.background))
    }

    Column(
        modifier = modifier
            .clip(shape)
            .background(activeColors.surface)
            .border(
                width = if (selected) 1.5.dp else 1.dp,
                color = if (selected) activeColors.accent else activeColors.border,
                shape = shape,
            )
            .clickable(onClick = onClick)
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .clip(RoundedCornerShape(metrics.smallRadius))
                .background(preview.background)
                .border(1.dp, preview.border, RoundedCornerShape(metrics.smallRadius))
                .padding(5.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(14.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(tileBg)
                        .border(0.75.dp, preview.borderStrong, RoundedCornerShape(3.dp)),
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(width = 24.dp, height = 6.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(preview.accent),
                    )
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(preview.secondaryAccent),
                    )
                }
            }
            if (selected) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = "Seleccionado",
                    tint = activeColors.accent,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(14.dp),
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = mode.label,
            style = SiataText.TabularSmall,
            color = if (selected) activeColors.accent else activeColors.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    val colors = SiataTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = colors.textPrimary,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = colors.textSecondary,
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = colors.onAccent,
                checkedTrackColor = colors.accent,
                uncheckedThumbColor = colors.textMuted,
                uncheckedTrackColor = colors.surfaceSubtle,
                uncheckedBorderColor = colors.border,
            ),
        )
    }
}
