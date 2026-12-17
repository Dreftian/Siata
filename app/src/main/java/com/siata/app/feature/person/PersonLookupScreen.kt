package com.siata.app.feature.person

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Business
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.PersonSearch
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.siata.app.SiataApplication
import com.siata.app.core.designsystem.SiataCompactFilterBox
import com.siata.app.core.designsystem.SiataCompactFilterOption
import com.siata.app.core.designsystem.SiataQuickFilterChip
import com.siata.app.core.designsystem.SiataSearchField
import com.siata.app.core.designsystem.SiataSectionHeader
import com.siata.app.core.designsystem.SiataSkeletonCard
import com.siata.app.core.designsystem.SiataSurfaceCard
import com.siata.app.core.designsystem.SiataText
import com.siata.app.core.designsystem.SiataTheme
import com.siata.app.core.model.PersonSearchMode
import kotlinx.coroutines.delay

private enum class ActiveRosterPicker {
    ATA_AREA,
    ATA_TURNO,
    ATA_SITUACION,
    CONTROL_AREA,
    CONTROL_ESTADO,
}

private val QUICK_ATA_CODES = listOf("RDIA", "RTAR", "RNOC", "RCAB", "RPAT")

@Composable
fun PersonLookupScreen(
    uiState: PersonLookupUiState,
    onQueryChange: (String) -> Unit,
    onModeSelected: (PersonSearchMode) -> Unit,
    onSubmitSearch: () -> Unit,
    onRecentQueryClick: (String) -> Unit,
    onToggleExpand: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = SiataTheme.colors
    val metrics = SiataTheme.metrics
    val animationsEnabled = SiataTheme.animationsEnabled
    val context = LocalContext.current
    @Suppress("DEPRECATION")
    val clipboard = LocalClipboardManager.current

    var copiedDni by remember { mutableStateOf<String?>(null) }
    var copiedSerial by remember { mutableIntStateOf(0) }

    LaunchedEffect(copiedSerial) {
        if (copiedSerial > 0) {
            delay(1800L)
            copiedDni = null
        }
    }

    val handleCopyDni: (String) -> Unit = { dni ->
        if (dni.isNotBlank()) {
            clipboard.setText(AnnotatedString(dni))
            copiedDni = dni
            copiedSerial++
            if (uiState.tabMode == PersonTabMode.BUSCADOR && uiState.query.trim().length >= 2) {
                uiState.dispatch(PersonAction.RecordRecentQuery(uiState.query))
            }
        }
    }

    val handleOpenSchedule: (String) -> Unit = { dni ->
        if (dni.isNotBlank()) {
            (context.applicationContext as? SiataApplication)
                ?.container
                ?.requestOpenSchedule(dni)
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = metrics.screenPadding),
        ) {
            Spacer(modifier = Modifier.height(if (SiataTheme.compactFilterBox) 6.dp else metrics.sectionGap))

            PersonSegmentedModeBar(
                selected = uiState.tabMode,
                onSelect = { uiState.dispatch(PersonAction.SelectTabMode(it)) },
            )

            Spacer(modifier = Modifier.height(if (SiataTheme.compactFilterBox) 6.dp else metrics.sectionGap))

            if (animationsEnabled) {
                AnimatedContent(
                    targetState = uiState.tabMode,
                    transitionSpec = {
                        fadeIn(tween(170)) togetherWith fadeOut(tween(130))
                    },
                    label = "personModeSwitch",
                    modifier = Modifier.weight(1f),
                ) { mode ->
                    when (mode) {
                        PersonTabMode.BUSCADOR -> BuscadorContent(
                            uiState = uiState,
                            copiedDni = copiedDni,
                            onQueryChange = onQueryChange,
                            onModeSelected = onModeSelected,
                            onSubmitSearch = onSubmitSearch,
                            onRecentQueryClick = onRecentQueryClick,
                            onToggleExpand = onToggleExpand,
                            onCopyDni = handleCopyDni,
                            onOpenSchedule = handleOpenSchedule,
                        )
                        PersonTabMode.AREA_TURNO -> RosterContent(
                            uiState = uiState,
                            copiedDni = copiedDni,
                            onToggleExpand = onToggleExpand,
                            onCopyDni = handleCopyDni,
                            onOpenSchedule = handleOpenSchedule,
                        )
                    }
                }
            } else {
                Box(modifier = Modifier.weight(1f)) {
                    when (uiState.tabMode) {
                        PersonTabMode.BUSCADOR -> BuscadorContent(
                            uiState = uiState,
                            copiedDni = copiedDni,
                            onQueryChange = onQueryChange,
                            onModeSelected = onModeSelected,
                            onSubmitSearch = onSubmitSearch,
                            onRecentQueryClick = onRecentQueryClick,
                            onToggleExpand = onToggleExpand,
                            onCopyDni = handleCopyDni,
                            onOpenSchedule = handleOpenSchedule,
                        )
                        PersonTabMode.AREA_TURNO -> RosterContent(
                            uiState = uiState,
                            copiedDni = copiedDni,
                            onToggleExpand = onToggleExpand,
                            onCopyDni = handleCopyDni,
                            onOpenSchedule = handleOpenSchedule,
                        )
                    }
                }
            }
        }

        // Floating DNI copied feedback pill
        val toastContent: @Composable () -> Unit = {
            val shape = RoundedCornerShape(metrics.cornerRadius)
            Row(
                modifier = Modifier
                    .clip(shape)
                    .background(colors.statusPositiveBg)
                    .border(1.dp, colors.statusPositive.copy(alpha = 0.6f), shape)
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = colors.statusPositive,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = "DNI ${copiedDni.orEmpty()} copiado",
                    style = SiataText.TabularSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.statusPositive,
                )
            }
        }

        if (animationsEnabled) {
            AnimatedVisibility(
                visible = copiedDni != null,
                enter = fadeIn(tween(140)) + slideInVertically { it / 2 },
                exit = fadeOut(tween(160)) + slideOutVertically { it / 2 },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 14.dp),
            ) {
                toastContent()
            }
        } else if (copiedDni != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 14.dp),
            ) {
                toastContent()
            }
        }
    }
}

@Composable
private fun PersonSegmentedModeBar(
    selected: PersonTabMode,
    onSelect: (PersonTabMode) -> Unit,
) {
    val colors = SiataTheme.colors
    val metrics = SiataTheme.metrics
    val animationsEnabled = SiataTheme.animationsEnabled
    val trackShape = RoundedCornerShape(metrics.cornerRadius)
    val thumbShape = RoundedCornerShape(metrics.smallRadius)
    val barHeight = if (metrics.isCompact) 36.dp else 40.dp

    val activeAccent = if (selected == PersonTabMode.BUSCADOR) colors.groupColor else colors.aircraftColor
    val activeBg = if (selected == PersonTabMode.BUSCADOR) colors.groupBg else colors.aircraftBg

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
        val targetOffset = if (selected == PersonTabMode.BUSCADOR) 0.dp else segmentWidth
        val thumbOffset by if (animationsEnabled) {
            animateDpAsState(targetValue = targetOffset, animationSpec = tween(200), label = "segOffset")
        } else {
            rememberUpdatedState(targetOffset)
        }

        Box(
            modifier = Modifier
                .offset(x = thumbOffset)
                .width(segmentWidth)
                .height(barHeight - 6.dp)
                .clip(thumbShape)
                .background(activeBg)
                .border(1.dp, activeAccent.copy(alpha = 0.6f), thumbShape),
        )

        Row(modifier = Modifier.fillMaxSize()) {
            PersonTabMode.entries.forEach { mode ->
                val isSelected = mode == selected
                val segColor = if (mode == PersonTabMode.BUSCADOR) colors.groupColor else colors.aircraftColor
                val textColor by if (animationsEnabled) {
                    animateColorAsState(
                        targetValue = if (isSelected) segColor else colors.textSecondary,
                        animationSpec = tween(160),
                        label = "segText_${mode.name}",
                    )
                } else {
                    rememberUpdatedState(if (isSelected) segColor else colors.textSecondary)
                }
                val icon = if (mode == PersonTabMode.BUSCADOR) {
                    Icons.Rounded.PersonSearch
                } else {
                    Icons.Rounded.Groups
                }

                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                        .clip(thumbShape)
                        .clickable { onSelect(mode) },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = textColor,
                        modifier = Modifier.size(15.dp),
                    )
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BuscadorContent(
    uiState: PersonLookupUiState,
    copiedDni: String?,
    onQueryChange: (String) -> Unit,
    onModeSelected: (PersonSearchMode) -> Unit,
    onSubmitSearch: () -> Unit,
    onRecentQueryClick: (String) -> Unit,
    onToggleExpand: (String) -> Unit,
    onCopyDni: (String) -> Unit,
    onOpenSchedule: (String) -> Unit,
) {
    val colors = SiataTheme.colors
    val metrics = SiataTheme.metrics
    val compactFilterBox = SiataTheme.compactFilterBox
    val gridColumns = SiataTheme.windowInfo.recommendedGridColumns

    val searchModeOptions = remember {
        PersonSearchMode.entries.map { mode ->
            SiataCompactFilterOption(
                value = mode,
                label = mode.label,
                icon = when (mode) {
                    PersonSearchMode.ALL -> Icons.Rounded.PersonSearch
                    PersonSearchMode.DNI -> Icons.Rounded.Badge
                    PersonSearchMode.NAME -> Icons.Rounded.Groups
                },
            )
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        if (compactFilterBox) {
            // Ultra-compact single header card with search + dropdown filter boxes
            SiataSurfaceCard(
                contentPaddingVertical = if (metrics.isCompact) 7.dp else 9.dp,
            ) {
                SiataSearchField(
                    value = uiState.query,
                    onValueChange = onQueryChange,
                    placeholder = when (uiState.searchMode) {
                        PersonSearchMode.DNI -> "Ingresá dígitos de DNI..."
                        PersonSearchMode.NAME -> "Ingresá apellido o nombre..."
                        PersonSearchMode.ALL -> "Buscar por DNI o apellidos y nombres..."
                    },
                    leadingIcon = if (uiState.searchMode == PersonSearchMode.DNI) {
                        Icons.Rounded.Badge
                    } else {
                        Icons.Rounded.PersonSearch
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = if (uiState.searchMode == PersonSearchMode.DNI) {
                            KeyboardType.Number
                        } else {
                            KeyboardType.Text
                        },
                        imeAction = ImeAction.Search,
                    ),
                    onSearch = onSubmitSearch,
                )

                Spacer(modifier = Modifier.height(6.dp))

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(metrics.itemGap),
                    verticalArrangement = Arrangement.spacedBy(metrics.itemGap),
                ) {
                    SiataCompactFilterBox(
                        options = searchModeOptions,
                        selectedValue = uiState.searchMode,
                        onSelect = onModeSelected,
                        labelPrefix = "Buscar en",
                        leadingIcon = Icons.Rounded.Tune,
                        activeHighlight = uiState.searchMode != PersonSearchMode.ALL,
                        accentColor = colors.groupColor,
                        accentBg = colors.groupBg,
                    )

                    if (uiState.recentQueries.isNotEmpty()) {
                        val recentOptions = uiState.recentQueries.map { q ->
                            SiataCompactFilterOption(
                                value = q,
                                label = q,
                                icon = Icons.Rounded.History,
                            )
                        }
                        SiataCompactFilterBox(
                            options = recentOptions,
                            selectedValue = uiState.query.trim().takeIf { q ->
                                uiState.recentQueries.any { it.equals(q, ignoreCase = true) }
                            } ?: uiState.recentQueries.first(),
                            onSelect = onRecentQueryClick,
                            labelPrefix = "Recientes",
                            leadingIcon = Icons.Rounded.History,
                            activeHighlight = false,
                            accentColor = colors.accent,
                            accentBg = colors.accentMuted,
                        )
                        Text(
                            text = "Limpiar",
                            style = SiataText.MicroLabel,
                            color = colors.textMuted,
                            modifier = Modifier
                                .align(Alignment.CenterVertically)
                                .clip(RoundedCornerShape(metrics.smallRadius))
                                .clickable { uiState.dispatch(PersonAction.ClearRecentQueries) }
                                .padding(horizontal = 6.dp, vertical = 6.dp),
                        )
                    }
                }
            }
        } else {
            SiataSurfaceCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PersonSearch,
                            contentDescription = null,
                            tint = colors.groupColor,
                            modifier = Modifier.size(15.dp),
                        )
                        Text(
                            text = "BUSCADOR GLOBAL",
                            style = SiataText.MicroLabel,
                            color = colors.textSecondary,
                        )
                    }
                    Text(
                        text = when (uiState.searchMode) {
                            PersonSearchMode.DNI -> "SOLO DNI"
                            PersonSearchMode.NAME -> "APELLIDO / NOMBRE"
                            PersonSearchMode.ALL -> "DNI · NOMBRES"
                        },
                        style = SiataText.MicroLabel,
                        color = colors.groupColor,
                    )
                }

                Spacer(modifier = Modifier.height(metrics.itemGap))

                SiataSearchField(
                    value = uiState.query,
                    onValueChange = onQueryChange,
                    placeholder = when (uiState.searchMode) {
                        PersonSearchMode.DNI -> "Ingresá dígitos de DNI..."
                        PersonSearchMode.NAME -> "Ingresá apellido o nombre..."
                        PersonSearchMode.ALL -> "Buscar por DNI o apellidos y nombres..."
                    },
                    leadingIcon = if (uiState.searchMode == PersonSearchMode.DNI) {
                        Icons.Rounded.Badge
                    } else {
                        Icons.Rounded.PersonSearch
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = if (uiState.searchMode == PersonSearchMode.DNI) {
                            KeyboardType.Number
                        } else {
                            KeyboardType.Text
                        },
                        imeAction = ImeAction.Search,
                    ),
                    onSearch = onSubmitSearch,
                )

                Spacer(modifier = Modifier.height(metrics.itemGap))

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(metrics.itemGap),
                    verticalArrangement = Arrangement.spacedBy(metrics.itemGap),
                ) {
                    PersonSearchMode.entries.forEach { mode ->
                        val (chipAccent, chipBg) = when (mode) {
                            PersonSearchMode.ALL -> colors.groupColor to colors.groupBg
                            PersonSearchMode.DNI -> colors.accent to colors.accentMuted
                            PersonSearchMode.NAME -> colors.flightDeparture to colors.flightDepartureBg
                        }
                        SiataQuickFilterChip(
                            label = mode.label,
                            selected = uiState.searchMode == mode,
                            onClick = { onModeSelected(mode) },
                            selectedAccent = chipAccent,
                            selectedBg = chipBg,
                        )
                    }
                }
            }

            if (uiState.recentQueries.isNotEmpty()) {
                Spacer(modifier = Modifier.height(metrics.itemGap))
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(metrics.itemGap),
                    verticalArrangement = Arrangement.spacedBy(metrics.itemGap),
                ) {
                    Text(
                        text = "REC:",
                        style = SiataText.MicroLabel,
                        color = colors.textMuted,
                        modifier = Modifier.align(Alignment.CenterVertically),
                    )
                    uiState.recentQueries.forEach { recent ->
                        Text(
                            text = recent,
                            style = SiataText.TabularSmall,
                            color = colors.textSecondary,
                            modifier = Modifier
                                .clip(RoundedCornerShape(metrics.smallRadius))
                                .background(colors.surfaceSubtle)
                                .border(
                                    0.75.dp,
                                    colors.border,
                                    RoundedCornerShape(metrics.smallRadius),
                                )
                                .clickable { onRecentQueryClick(recent) }
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }
                    Text(
                        text = "Limpiar",
                        style = SiataText.MicroLabel,
                        color = colors.textMuted,
                        modifier = Modifier
                            .clip(RoundedCornerShape(metrics.smallRadius))
                            .clickable { uiState.dispatch(PersonAction.ClearRecentQueries) }
                            .padding(horizontal = 6.dp, vertical = 4.dp),
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(if (compactFilterBox) 8.dp else metrics.sectionGap))

        SiataSectionHeader(
            title = "Resultados",
            countText = if (uiState.hasSearched) "${uiState.searchResults.size}" else null,
            trailing = {
                Text(
                    text = if (uiState.isLiveMode) "CONTROL PERSONAL" else "DEMO",
                    style = SiataText.MicroLabel,
                    color = if (uiState.isLiveMode) colors.statusPositive else colors.secondaryAccent,
                )
            },
        )

        Spacer(modifier = Modifier.height(metrics.itemGap))

        when {
            uiState.isSearchLoading -> {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(gridColumns),
                    horizontalArrangement = Arrangement.spacedBy(metrics.itemGap),
                    verticalArrangement = Arrangement.spacedBy(metrics.itemGap),
                    contentPadding = PaddingValues(bottom = 16.dp),
                ) {
                    items(
                        count = 4 * gridColumns,
                        key = { "search_skel_$it" },
                    ) { SiataSkeletonCard() }
                }
            }
            uiState.searchErrorMessage != null -> {
                PersonStateCard(
                    icon = Icons.Rounded.ErrorOutline,
                    title = "No se pudo consultar personal",
                    message = uiState.searchErrorMessage,
                    actionLabel = "Reintentar",
                    onAction = { uiState.dispatch(PersonAction.RetrySearch) },
                    isError = true,
                )
            }
            !uiState.hasSearched && uiState.query.trim().isEmpty() -> {
                PersonStateCard(
                    icon = Icons.Rounded.PersonSearch,
                    title = "Consulta rápida de personal",
                    message = "Escribí al menos 2 caracteres (DNI o apellido/nombre) para buscar en toda la base de Talma SIATA.",
                )
            }
            !uiState.hasSearched && uiState.query.trim().isNotEmpty() -> {
                PersonStateCard(
                    icon = Icons.Rounded.PersonSearch,
                    title = "Presioná Buscar",
                    message = "Escribí un carácter más o presioná Buscar en el teclado para consultar \"${uiState.query.trim()}\".",
                    actionLabel = "Buscar ahora",
                    onAction = onSubmitSearch,
                )
            }
            uiState.searchResults.isEmpty() -> {
                PersonStateCard(
                    icon = Icons.Rounded.SearchOff,
                    title = "Sin coincidencias",
                    message = if (uiState.searchMode != PersonSearchMode.ALL && uiState.rawSearchResults.isNotEmpty()) {
                        "Hay ${uiState.rawSearchResults.size} registros en el servidor, pero ninguno coincide con el filtro ${uiState.searchMode.label}."
                    } else {
                        "Verificá el DNI ingresado o probá con parte del apellido."
                    },
                    actionLabel = if (uiState.searchMode != PersonSearchMode.ALL && uiState.rawSearchResults.isNotEmpty()) {
                        "Mostrar Todo"
                    } else {
                        null
                    },
                    onAction = if (uiState.searchMode != PersonSearchMode.ALL && uiState.rawSearchResults.isNotEmpty()) {
                        { onModeSelected(PersonSearchMode.ALL) }
                    } else {
                        null
                    },
                )
            }
            else -> {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(gridColumns),
                    horizontalArrangement = Arrangement.spacedBy(metrics.itemGap),
                    verticalArrangement = Arrangement.spacedBy(metrics.itemGap),
                    contentPadding = PaddingValues(bottom = 24.dp),
                ) {
                    itemsIndexed(
                        items = uiState.searchResults,
                        key = { index, item -> "${item.uid}_$index" },
                    ) { index, person ->
                        PersonalSearchCard(
                            item = person,
                            expanded = uiState.expandedPersonId == person.uid,
                            isDniCopied = copiedDni != null && copiedDni == person.dni,
                            onCopyDni = onCopyDni,
                            onOpenSchedule = onOpenSchedule,
                            onClick = { onToggleExpand(person.uid) },
                            alternateRow = index % 2 == 1,
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RosterContent(
    uiState: PersonLookupUiState,
    copiedDni: String?,
    onToggleExpand: (String) -> Unit,
    onCopyDni: (String) -> Unit,
    onOpenSchedule: (String) -> Unit,
) {
    val colors = SiataTheme.colors
    val metrics = SiataTheme.metrics
    val animationsEnabled = SiataTheme.animationsEnabled
    val compactFilterBox = SiataTheme.compactFilterBox
    val showKpiStrip = SiataTheme.showKpiStrip
    val windowInfo = SiataTheme.windowInfo
    val gridColumns = windowInfo.recommendedGridColumns
    var activePicker by remember { mutableStateOf<ActiveRosterPicker?>(null) }

    val quickAtaAreas = remember(uiState.ataAreas) {
        val byCode = uiState.ataAreas.associateBy { it.deArea?.trim()?.uppercase().orEmpty() }
        QUICK_ATA_CODES.mapNotNull { byCode[it] }
    }

    val sourceOptions = remember {
        RosterSourceMode.entries.map { src ->
            SiataCompactFilterOption(
                value = src,
                label = src.label,
                icon = if (src == RosterSourceMode.ROLES_ATA) Icons.Rounded.Groups else Icons.Rounded.Business,
            )
        }
    }
    val turnoOptions = remember(uiState.turnoOptions) {
        uiState.turnoOptions.map { opt ->
            SiataCompactFilterOption(
                value = opt.code,
                label = opt.label,
                icon = Icons.Rounded.Schedule,
            )
        }
    }
    val situacionOptions = remember(uiState.situacionOptions) {
        uiState.situacionOptions.map { opt ->
            SiataCompactFilterOption(
                value = opt.code,
                label = opt.shortLabel,
                icon = Icons.Rounded.Tune,
            )
        }
    }
    val estadoTurnoOptions = remember(uiState.estadosTurno) {
        uiState.estadosTurno.map { est ->
            SiataCompactFilterOption(
                value = est.idEst,
                label = est.deEst?.trim().orEmpty().ifBlank { "Est. ${est.idEst}" },
                icon = Icons.Rounded.Tune,
            )
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Filter Header Card
        SiataSurfaceCard(
            contentPaddingVertical = if (compactFilterBox && metrics.isCompact) 7.dp else metrics.cardPaddingV,
        ) {
            if (compactFilterBox) {
                // Ultra-compact dropdown filter bar (maximizes list height)
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(metrics.itemGap),
                    verticalArrangement = Arrangement.spacedBy(metrics.itemGap),
                ) {
                    SiataCompactFilterBox(
                        options = sourceOptions,
                        selectedValue = uiState.rosterSource,
                        onSelect = { uiState.dispatch(PersonAction.SelectRosterSource(it)) },
                        labelPrefix = "Fuente",
                        leadingIcon = Icons.Rounded.Groups,
                        activeHighlight = true,
                        accentColor = if (uiState.rosterSource == RosterSourceMode.ROLES_ATA) {
                            colors.flightArrival
                        } else {
                            colors.groupColor
                        },
                        accentBg = if (uiState.rosterSource == RosterSourceMode.ROLES_ATA) {
                            colors.flightArrivalBg
                        } else {
                            colors.groupBg
                        },
                    )

                    when (uiState.rosterSource) {
                        RosterSourceMode.ROLES_ATA -> {
                            CompactSheetTriggerBox(
                                labelPrefix = "Área",
                                value = uiState.selectedAtaArea?.deArea?.trim().orEmpty().ifBlank { "Elegir" },
                                icon = Icons.Rounded.Business,
                                accentColor = colors.aircraftColor,
                                accentBg = colors.aircraftBg,
                                onClick = { activePicker = ActiveRosterPicker.ATA_AREA },
                            )
                            SiataCompactFilterBox(
                                options = turnoOptions,
                                selectedValue = uiState.selectedTurnoCode,
                                onSelect = { uiState.dispatch(PersonAction.SelectTurno(it)) },
                                labelPrefix = "Turno",
                                leadingIcon = Icons.Rounded.Schedule,
                                activeHighlight = uiState.selectedTurnoCode != "0",
                                accentColor = colors.flightArrival,
                                accentBg = colors.flightArrivalBg,
                            )
                            SiataCompactFilterBox(
                                options = situacionOptions,
                                selectedValue = uiState.selectedSituacionCode,
                                onSelect = { uiState.dispatch(PersonAction.SelectSituacion(it)) },
                                labelPrefix = "Sit",
                                leadingIcon = Icons.Rounded.Tune,
                                activeHighlight = uiState.selectedSituacionCode != 0,
                                accentColor = colors.leaderColor,
                                accentBg = colors.leaderBg,
                            )
                        }
                        RosterSourceMode.CONTROL_V2 -> {
                            CompactSheetTriggerBox(
                                labelPrefix = "Área",
                                value = uiState.selectedControlArea?.deArea?.trim().orEmpty().ifBlank { "Elegir" },
                                icon = Icons.Rounded.Business,
                                accentColor = colors.aircraftColor,
                                accentBg = colors.aircraftBg,
                                onClick = { activePicker = ActiveRosterPicker.CONTROL_AREA },
                            )
                            if (estadoTurnoOptions.isNotEmpty()) {
                                SiataCompactFilterBox(
                                    options = estadoTurnoOptions,
                                    selectedValue = uiState.selectedEstadoTurnoId,
                                    onSelect = { uiState.dispatch(PersonAction.SelectEstadoTurno(it)) },
                                    labelPrefix = "Estado",
                                    leadingIcon = Icons.Rounded.Tune,
                                    activeHighlight = uiState.selectedEstadoTurnoId != 0,
                                    accentColor = colors.groupColor,
                                    accentBg = colors.groupBg,
                                )
                            }
                        }
                    }

                    RefreshIconButton(
                        isLoading = uiState.isRosterLoading,
                        animationsEnabled = animationsEnabled,
                        onClick = { uiState.dispatch(PersonAction.RefreshRoster) },
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))
            } else {
                // Expanded chip/pill layout when compactFilterBox == false
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(metrics.itemGap),
                ) {
                    RosterSourceMode.entries.forEach { source ->
                        val (srcAccent, srcBg) = when (source) {
                            RosterSourceMode.ROLES_ATA -> colors.flightArrival to colors.flightArrivalBg
                            RosterSourceMode.CONTROL_V2 -> colors.groupColor to colors.groupBg
                        }
                        SiataQuickFilterChip(
                            label = source.label,
                            selected = uiState.rosterSource == source,
                            onClick = { uiState.dispatch(PersonAction.SelectRosterSource(source)) },
                            selectedAccent = srcAccent,
                            selectedBg = srcBg,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    RefreshIconButton(
                        isLoading = uiState.isRosterLoading,
                        animationsEnabled = animationsEnabled,
                        onClick = { uiState.dispatch(PersonAction.RefreshRoster) },
                    )
                }

                Spacer(modifier = Modifier.height(metrics.itemGap))

                when (uiState.rosterSource) {
                    RosterSourceMode.ROLES_ATA -> {
                        if (windowInfo.isNarrow) {
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(metrics.itemGap),
                                verticalArrangement = Arrangement.spacedBy(metrics.itemGap),
                            ) {
                                SelectorPill(
                                    label = "ÁREA",
                                    value = uiState.selectedAtaArea?.deArea?.trim().orEmpty().ifBlank { "Elegir..." },
                                    accentColor = colors.aircraftColor,
                                    onClick = { activePicker = ActiveRosterPicker.ATA_AREA },
                                )
                                SelectorPill(
                                    label = "TURNO",
                                    value = uiState.selectedTurnoLabel,
                                    accentColor = colors.flightArrival,
                                    onClick = { activePicker = ActiveRosterPicker.ATA_TURNO },
                                )
                                SelectorPill(
                                    label = "SITUACIÓN",
                                    value = uiState.selectedSituacionLabel,
                                    accentColor = colors.leaderColor,
                                    onClick = { activePicker = ActiveRosterPicker.ATA_SITUACION },
                                )
                            }
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(metrics.itemGap),
                            ) {
                                SelectorPill(
                                    label = "ÁREA",
                                    value = uiState.selectedAtaArea?.deArea?.trim().orEmpty().ifBlank { "Elegir..." },
                                    accentColor = colors.aircraftColor,
                                    onClick = { activePicker = ActiveRosterPicker.ATA_AREA },
                                    modifier = Modifier.weight(1.1f),
                                )
                                SelectorPill(
                                    label = "TURNO",
                                    value = uiState.selectedTurnoLabel,
                                    accentColor = colors.flightArrival,
                                    onClick = { activePicker = ActiveRosterPicker.ATA_TURNO },
                                    modifier = Modifier.weight(0.95f),
                                )
                                SelectorPill(
                                    label = "SITUACIÓN",
                                    value = uiState.selectedSituacionLabel,
                                    accentColor = colors.leaderColor,
                                    onClick = { activePicker = ActiveRosterPicker.ATA_SITUACION },
                                    modifier = Modifier.weight(0.95f),
                                )
                            }
                        }

                        if (quickAtaAreas.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(metrics.itemGap))
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(metrics.itemGap),
                                verticalArrangement = Arrangement.spacedBy(metrics.itemGap),
                            ) {
                                quickAtaAreas.forEach { area ->
                                    SiataQuickFilterChip(
                                        label = area.deArea?.trim().orEmpty(),
                                        selected = uiState.selectedAtaArea?.idRolTurn == area.idRolTurn,
                                        onClick = { uiState.dispatch(PersonAction.SelectAtaArea(area)) },
                                        selectedAccent = colors.aircraftColor,
                                        selectedBg = colors.aircraftBg,
                                    )
                                }
                            }
                        }
                    }
                    RosterSourceMode.CONTROL_V2 -> {
                        if (windowInfo.isNarrow) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(metrics.itemGap),
                            ) {
                                SelectorPill(
                                    label = "ÁREA CONTROL",
                                    value = uiState.selectedControlArea?.deArea?.trim().orEmpty().ifBlank { "Elegir..." },
                                    accentColor = colors.aircraftColor,
                                    onClick = { activePicker = ActiveRosterPicker.CONTROL_AREA },
                                    modifier = Modifier.fillMaxWidth(),
                                )
                                SelectorPill(
                                    label = "ESTADO TURNO",
                                    value = uiState.selectedEstadoTurnoLabel,
                                    accentColor = colors.groupColor,
                                    onClick = { activePicker = ActiveRosterPicker.CONTROL_ESTADO },
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(metrics.itemGap),
                            ) {
                                SelectorPill(
                                    label = "ÁREA CONTROL",
                                    value = uiState.selectedControlArea?.deArea?.trim().orEmpty().ifBlank { "Elegir..." },
                                    accentColor = colors.aircraftColor,
                                    onClick = { activePicker = ActiveRosterPicker.CONTROL_AREA },
                                    modifier = Modifier.weight(1.15f),
                                )
                                SelectorPill(
                                    label = "ESTADO TURNO",
                                    value = uiState.selectedEstadoTurnoLabel,
                                    accentColor = colors.groupColor,
                                    onClick = { activePicker = ActiveRosterPicker.CONTROL_ESTADO },
                                    modifier = Modifier.weight(0.85f),
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(metrics.itemGap))
            }

            SiataSearchField(
                value = uiState.rosterFilterQuery,
                onValueChange = { uiState.dispatch(PersonAction.RosterFilterQueryChange(it)) },
                placeholder = "Filtrar nómina por DNI, nombre, grupo o líder...",
            )
        }

        Spacer(modifier = Modifier.height(if (showKpiStrip) metrics.itemGap else 6.dp))

        if (showKpiStrip) {
            PersonKpiStrip(kpis = uiState.rosterKpis)
            Spacer(modifier = Modifier.height(metrics.sectionGap))
        } else {
            PersonInlineKpiBar(kpis = uiState.rosterKpis)
            Spacer(modifier = Modifier.height(6.dp))
        }

        val totalCount = when (uiState.rosterSource) {
            RosterSourceMode.ROLES_ATA -> uiState.ataRosterAll.size
            RosterSourceMode.CONTROL_V2 -> uiState.controlRosterAll.size
        }
        val visibleCount = when (uiState.rosterSource) {
            RosterSourceMode.ROLES_ATA -> uiState.ataRosterFiltered.size
            RosterSourceMode.CONTROL_V2 -> uiState.controlRosterFiltered.size
        }

        SiataSectionHeader(
            title = if (uiState.rosterSource == RosterSourceMode.ROLES_ATA) "Nómina ATA" else "Control Personal",
            countText = if (visibleCount == totalCount) "$totalCount" else "$visibleCount / $totalCount",
            trailing = {
                val areaTag = when (uiState.rosterSource) {
                    RosterSourceMode.ROLES_ATA -> uiState.selectedAtaArea?.deArea?.trim().orEmpty()
                    RosterSourceMode.CONTROL_V2 -> uiState.selectedControlArea?.deArea?.trim().orEmpty()
                }
                if (areaTag.isNotEmpty()) {
                    Text(
                        text = areaTag.uppercase(),
                        style = SiataText.MicroLabel,
                        color = colors.aircraftColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            },
        )

        Spacer(modifier = Modifier.height(metrics.itemGap))

        when {
            uiState.isRosterLoading -> {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(gridColumns),
                    horizontalArrangement = Arrangement.spacedBy(metrics.itemGap),
                    verticalArrangement = Arrangement.spacedBy(metrics.itemGap),
                    contentPadding = PaddingValues(bottom = 16.dp),
                ) {
                    items(
                        count = 4 * gridColumns,
                        key = { "roster_skel_$it" },
                    ) { SiataSkeletonCard() }
                }
            }
            uiState.rosterErrorMessage != null -> {
                PersonStateCard(
                    icon = Icons.Rounded.ErrorOutline,
                    title = "Error al cargar nómina",
                    message = uiState.rosterErrorMessage,
                    actionLabel = "Reintentar",
                    onAction = { uiState.dispatch(PersonAction.RefreshRoster) },
                    isError = true,
                )
            }
            visibleCount == 0 -> {
                val hasLocalFilter = uiState.rosterFilterQuery.isNotBlank() && totalCount > 0
                PersonStateCard(
                    icon = Icons.Rounded.SearchOff,
                    title = if (hasLocalFilter) "Sin coincidencias en nómina" else "Sin personal registrado",
                    message = if (hasLocalFilter) {
                        "Ninguno de los $totalCount registros coincide con \"${uiState.rosterFilterQuery.trim()}\"."
                    } else {
                        "No hay personal para los filtros seleccionados en esta área."
                    },
                    actionLabel = if (hasLocalFilter) "Limpiar filtro" else "Actualizar",
                    onAction = {
                        if (hasLocalFilter) {
                            uiState.dispatch(PersonAction.RosterFilterQueryChange(""))
                        } else {
                            uiState.dispatch(PersonAction.RefreshRoster)
                        }
                    },
                )
            }
            uiState.rosterSource == RosterSourceMode.ROLES_ATA -> {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(gridColumns),
                    horizontalArrangement = Arrangement.spacedBy(metrics.itemGap),
                    verticalArrangement = Arrangement.spacedBy(metrics.itemGap),
                    contentPadding = PaddingValues(bottom = 24.dp),
                ) {
                    itemsIndexed(
                        items = uiState.ataRosterFiltered,
                        key = { index, person -> "${person.uid}_$index" },
                    ) { index, person ->
                        AtaPersonCard(
                            item = person,
                            expanded = uiState.expandedPersonId == person.uid,
                            isDniCopied = copiedDni != null && copiedDni == person.dni,
                            onCopyDni = onCopyDni,
                            onOpenSchedule = onOpenSchedule,
                            onClick = { onToggleExpand(person.uid) },
                            alternateRow = index % 2 == 1,
                        )
                    }
                }
            }
            else -> {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(gridColumns),
                    horizontalArrangement = Arrangement.spacedBy(metrics.itemGap),
                    verticalArrangement = Arrangement.spacedBy(metrics.itemGap),
                    contentPadding = PaddingValues(bottom = 24.dp),
                ) {
                    itemsIndexed(
                        items = uiState.controlRosterFiltered,
                        key = { index, person -> "${person.uid}_$index" },
                    ) { index, person ->
                        ControlPersonCard(
                            item = person,
                            expanded = uiState.expandedPersonId == person.uid,
                            isDniCopied = copiedDni != null && copiedDni == person.dni,
                            onCopyDni = onCopyDni,
                            onOpenSchedule = onOpenSchedule,
                            onClick = { onToggleExpand(person.uid) },
                            alternateRow = index % 2 == 1,
                        )
                    }
                }
            }
        }
    }

    // Bottom sheet pickers for Area / Turno / Situación / Estado
    when (activePicker) {
        ActiveRosterPicker.ATA_AREA -> {
            PersonPickerSheet(
                title = "Seleccionar Área ATA",
                items = uiState.ataAreas.mapIndexed { idx, area ->
                    PickerItem(
                        id = "ata_area_${area.idRolTurn}_$idx",
                        title = area.deArea?.trim().orEmpty().ifBlank { "Área ${area.idRolTurn}" },
                        subtitle = "Rol Turno #${area.idRolTurn}",
                        selected = uiState.selectedAtaArea?.idRolTurn == area.idRolTurn,
                        value = area,
                    )
                },
                onSelect = { uiState.dispatch(PersonAction.SelectAtaArea(it)) },
                onDismiss = { activePicker = null },
            )
        }
        ActiveRosterPicker.ATA_TURNO -> {
            PersonPickerSheet(
                title = "Seleccionar Turno",
                items = uiState.turnoOptions.map { option ->
                    PickerItem(
                        id = "turno_${option.code}",
                        title = option.label,
                        selected = uiState.selectedTurnoCode == option.code,
                        value = option.code,
                    )
                },
                onSelect = { uiState.dispatch(PersonAction.SelectTurno(it)) },
                onDismiss = { activePicker = null },
            )
        }
        ActiveRosterPicker.ATA_SITUACION -> {
            PersonPickerSheet(
                title = "Seleccionar Situación",
                items = uiState.situacionOptions.map { option ->
                    PickerItem(
                        id = "sit_${option.code}",
                        title = option.label,
                        selected = uiState.selectedSituacionCode == option.code,
                        value = option.code,
                    )
                },
                onSelect = { uiState.dispatch(PersonAction.SelectSituacion(it)) },
                onDismiss = { activePicker = null },
            )
        }
        ActiveRosterPicker.CONTROL_AREA -> {
            PersonPickerSheet(
                title = "Seleccionar Área de Control",
                items = uiState.controlAreas.mapIndexed { idx, area ->
                    PickerItem(
                        id = "ctrl_area_${area.idEmaeArat}_$idx",
                        title = area.deArea?.trim().orEmpty().ifBlank { "Área ${area.idEmaeArat}" },
                        subtitle = "ID Área #${area.idEmaeArat}",
                        selected = uiState.selectedControlArea?.idEmaeArat == area.idEmaeArat,
                        value = area,
                    )
                },
                onSelect = { uiState.dispatch(PersonAction.SelectControlArea(it)) },
                onDismiss = { activePicker = null },
            )
        }
        ActiveRosterPicker.CONTROL_ESTADO -> {
            PersonPickerSheet(
                title = "Seleccionar Estado de Turno",
                items = uiState.estadosTurno.mapIndexed { idx, est ->
                    PickerItem(
                        id = "est_${est.idEst}_$idx",
                        title = est.deEst?.trim().orEmpty().ifBlank { "Estado ${est.idEst}" },
                        selected = uiState.selectedEstadoTurnoId == est.idEst,
                        value = est.idEst,
                    )
                },
                onSelect = { uiState.dispatch(PersonAction.SelectEstadoTurno(it)) },
                onDismiss = { activePicker = null },
            )
        }
        null -> Unit
    }
}

@Composable
private fun CompactSheetTriggerBox(
    labelPrefix: String,
    value: String,
    icon: ImageVector,
    accentColor: Color,
    accentBg: Color,
    onClick: () -> Unit,
) {
    val metrics = SiataTheme.metrics
    val shape = RoundedCornerShape(metrics.smallRadius)
    Row(
        modifier = Modifier
            .height(metrics.chipHeight + 2.dp)
            .clip(shape)
            .background(accentBg)
            .border(1.dp, accentColor, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = accentColor,
            modifier = Modifier.size(14.dp),
        )
        Text(
            text = "$labelPrefix:",
            style = SiataText.MicroLabel,
            color = accentColor.copy(alpha = 0.85f),
            maxLines = 1,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium,
            color = accentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Icon(
            imageVector = Icons.Rounded.ArrowDropDown,
            contentDescription = "Abrir lista",
            tint = accentColor,
            modifier = Modifier.size(16.dp),
        )
    }
}

@Composable
private fun SelectorPill(
    label: String,
    value: String,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = SiataTheme.colors
    val metrics = SiataTheme.metrics
    val shape = RoundedCornerShape(metrics.smallRadius)

    Row(
        modifier = modifier
            .clip(shape)
            .background(colors.surfaceSubtle)
            .border(0.75.dp, accentColor.copy(alpha = 0.4f), shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = if (metrics.isCompact) 5.dp else 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f, fill = false)) {
            Text(
                text = label,
                style = SiataText.MicroLabel,
                color = accentColor,
                maxLines = 1,
            )
            Text(
                text = value,
                style = MaterialTheme.typography.labelMedium,
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(modifier = Modifier.width(4.dp))
        Icon(
            imageVector = Icons.Rounded.KeyboardArrowDown,
            contentDescription = null,
            tint = accentColor,
            modifier = Modifier.size(16.dp),
        )
    }
}

@Composable
private fun RefreshIconButton(
    isLoading: Boolean,
    animationsEnabled: Boolean,
    onClick: () -> Unit,
) {
    val colors = SiataTheme.colors
    val metrics = SiataTheme.metrics
    val shape = RoundedCornerShape(metrics.smallRadius)

    val rotation = if (isLoading && animationsEnabled) {
        val transition = rememberInfiniteTransition(label = "rosterRefresh")
        transition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(750, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "rosterSpin",
        ).value
    } else {
        0f
    }

    Box(
        modifier = Modifier
            .size(metrics.chipHeight + 2.dp)
            .clip(shape)
            .background(colors.surfaceSubtle)
            .border(1.dp, if (isLoading) colors.accent else colors.border, shape)
            .clickable(enabled = !isLoading, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.Rounded.Refresh,
            contentDescription = "Actualizar nómina",
            tint = if (isLoading) colors.accent else colors.textSecondary,
            modifier = Modifier
                .size(16.dp)
                .rotate(rotation),
        )
    }
}

@Composable
private fun PersonStateCard(
    icon: ImageVector,
    title: String,
    message: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    isError: Boolean = false,
) {
    val colors = SiataTheme.colors
    val metrics = SiataTheme.metrics
    val accentColor = if (isError) colors.statusDanger else colors.groupColor
    val accentBg = if (isError) colors.statusDangerBg else colors.groupBg

    SiataSurfaceCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(metrics.smallRadius))
                    .background(accentBg),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(18.dp),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.textPrimary,
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary,
                )
                if (actionLabel != null && onAction != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    val btnShape = RoundedCornerShape(metrics.smallRadius)
                    Text(
                        text = actionLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = accentColor,
                        modifier = Modifier
                            .clip(btnShape)
                            .background(accentBg)
                            .border(1.dp, accentColor.copy(alpha = 0.45f), btnShape)
                            .clickable(onClick = onAction)
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                    )
                }
            }
        }
    }
}
