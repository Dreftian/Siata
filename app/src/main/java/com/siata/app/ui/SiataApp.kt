package com.siata.app.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PersonSearch
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.siata.app.AppContainer
import com.siata.app.core.datastore.UserPreferences
import com.siata.app.core.designsystem.SiataColors
import com.siata.app.core.designsystem.SiataText
import com.siata.app.core.designsystem.SiataTheme
import com.siata.app.core.designsystem.SiataThemeMode
import com.siata.app.core.designsystem.windowInfoFromDp
import com.siata.app.feature.auth.LoginScreen
import com.siata.app.feature.auth.LoginViewModel
import com.siata.app.feature.flights.FlightsScreen
import com.siata.app.feature.flights.FlightsViewModel
import com.siata.app.feature.person.PersonLookupScreen
import com.siata.app.feature.person.PersonLookupViewModel
import com.siata.app.feature.proveo.ProveoScreen
import com.siata.app.feature.schedules.SchedulesScreen
import com.siata.app.feature.settings.SettingsScreen
import com.siata.app.feature.settings.SettingsViewModel

enum class SiataTab(
    val label: String,
    val title: String,
    val icon: ImageVector,
) {
    FLIGHTS("Vuelos", "Pizarra de Vuelos", Icons.Rounded.Flight),
    PERSON("Personas", "Consulta Persona", Icons.Rounded.PersonSearch),
    PROVEO("Proveo", "Proveo GSE", Icons.Rounded.Map),
    SCHEDULES("Horarios", "Horarios Talmita", Icons.Rounded.CalendarMonth),
    SETTINGS("Ajustes", "Configuración", Icons.Rounded.Tune),
    ;

    fun activeColor(colors: SiataColors): Color = when (this) {
        FLIGHTS -> colors.flightArrival
        PERSON -> colors.groupColor
        PROVEO -> colors.flightDeparture
        SCHEDULES -> colors.leaderColor
        SETTINGS -> colors.accent
    }

    fun activeBg(colors: SiataColors): Color = when (this) {
        FLIGHTS -> colors.flightArrivalBg
        PERSON -> colors.groupBg
        PROVEO -> colors.flightDepartureBg
        SCHEDULES -> colors.leaderBg
        SETTINGS -> colors.accentMuted
    }
}

@Composable
fun SiataApp(container: AppContainer) {
    val prefsOrNull by container.settingsRepository.preferencesFlow
        .collectAsStateWithLifecycle(initialValue = null)

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val windowInfo = windowInfoFromDp(widthDp = maxWidth, heightDp = maxHeight)

        val preferences = prefsOrNull
        if (preferences == null) {
            SiataTheme(themeMode = SiataThemeMode.DARK_METAL, windowInfo = windowInfo) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(SiataTheme.colors.background),
                )
            }
            return@BoxWithConstraints
        }

        val settingsViewModel: SettingsViewModel = viewModel(
            factory = SettingsViewModel.factory(
                settingsRepository = container.settingsRepository,
                siataRepository = container.siataRepository,
            ),
        )

        val cycleTheme: () -> Unit = {
            val entries = SiataThemeMode.entries
            val next = entries[(entries.indexOf(preferences.themeMode) + 1) % entries.size]
            settingsViewModel.setThemeMode(next)
        }

        SiataTheme(
            themeMode = preferences.themeMode,
            compactMode = preferences.compactMode,
            animationsEnabled = preferences.animationsEnabled,
            windowInfo = windowInfo,
            preferences = preferences,
        ) {
            val colors = SiataTheme.colors
            val animationsEnabled = SiataTheme.animationsEnabled
            val isLoggedIn = preferences.authSession.isLoggedIn

            if (animationsEnabled) {
                AnimatedContent(
                    targetState = isLoggedIn,
                    transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(160)) },
                    label = "authGate",
                ) { authenticated ->
                    if (!authenticated) {
                        LoginGate(
                            container = container,
                            themeMode = preferences.themeMode,
                            onCycleTheme = cycleTheme,
                        )
                    } else {
                        MainShell(
                            container = container,
                            preferences = preferences,
                            settingsViewModel = settingsViewModel,
                            onCycleTheme = cycleTheme,
                            backgroundColor = colors.background,
                        )
                    }
                }
            } else {
                if (!isLoggedIn) {
                    LoginGate(
                        container = container,
                        themeMode = preferences.themeMode,
                        onCycleTheme = cycleTheme,
                    )
                } else {
                    MainShell(
                        container = container,
                        preferences = preferences,
                        settingsViewModel = settingsViewModel,
                        onCycleTheme = cycleTheme,
                        backgroundColor = colors.background,
                    )
                }
            }
        }
    }
}

@Composable
private fun LoginGate(
    container: AppContainer,
    themeMode: SiataThemeMode,
    onCycleTheme: () -> Unit,
) {
    val loginViewModel: LoginViewModel = viewModel(
        factory = LoginViewModel.factory(
            siataRepository = container.siataRepository,
            settingsRepository = container.settingsRepository,
        ),
    )
    val loginState by loginViewModel.uiState.collectAsStateWithLifecycle()

    LoginScreen(
        uiState = loginState,
        themeMode = themeMode,
        onCycleTheme = onCycleTheme,
        onAuthModeSelected = loginViewModel::onAuthModeSelected,
        onUserIdChange = loginViewModel::onUserIdChange,
        onPasswordChange = loginViewModel::onPasswordChange,
        onEmpresaIdChange = loginViewModel::onEmpresaIdChange,
        onAeroIdChange = loginViewModel::onAeroIdChange,
        onToggleStationParams = loginViewModel::toggleStationParams,
        onSubmitLogin = loginViewModel::submitLogin,
        onRecoverPassword = loginViewModel::recoverPassword,
    )
}

@Composable
private fun MainShell(
    container: AppContainer,
    preferences: UserPreferences,
    settingsViewModel: SettingsViewModel,
    onCycleTheme: () -> Unit,
    backgroundColor: Color,
) {
    val flightsViewModel: FlightsViewModel = viewModel(
        factory = FlightsViewModel.factory(
            repository = container.siataRepository,
            settingsRepository = container.settingsRepository,
        ),
    )
    val personViewModel: PersonLookupViewModel = viewModel(
        factory = PersonLookupViewModel.factory(
            repository = container.siataRepository,
        ),
    )

    val flightsState by flightsViewModel.uiState.collectAsStateWithLifecycle()
    val personState by personViewModel.uiState.collectAsStateWithLifecycle()
    val requestedScheduleDni by container.requestedScheduleDni.collectAsStateWithLifecycle()
    var currentTab by rememberSaveable { mutableStateOf(SiataTab.FLIGHTS) }
    val animationsEnabled = SiataTheme.animationsEnabled
    val isWideLayout = SiataTheme.windowInfo.isWideLayout

    LaunchedEffect(requestedScheduleDni) {
        if (!requestedScheduleDni.isNullOrBlank()) {
            currentTab = SiataTab.SCHEDULES
        }
    }

    Row(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundColor),
    ) {
        if (isWideLayout) {
            SiataNavigationRail(
                currentTab = currentTab,
                onSelectTab = { currentTab = it },
            )
        }

        Scaffold(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
            containerColor = backgroundColor,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                SiataTopBar(
                    currentTab = currentTab,
                    themeMode = preferences.themeMode,
                    onCycleTheme = onCycleTheme,
                    showBrandBadge = !isWideLayout,
                )
            },
            bottomBar = {
                if (!isWideLayout) {
                    SiataBottomBar(
                        currentTab = currentTab,
                        onSelectTab = { currentTab = it },
                    )
                }
            },
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .consumeWindowInsets(innerPadding)
                    .imePadding(),
            ) {
                if (animationsEnabled) {
                    AnimatedContent(
                        targetState = currentTab,
                        transitionSpec = {
                            fadeIn(tween(170)) togetherWith fadeOut(tween(130))
                        },
                        label = "tabContent",
                    ) { tab ->
                        SiataTabContent(
                            tab = tab,
                            flightsState = flightsState,
                            flightsViewModel = flightsViewModel,
                            personState = personState,
                            personViewModel = personViewModel,
                            requestedScheduleDni = requestedScheduleDni,
                            onConsumeScheduleDni = container::consumeRequestedScheduleDni,
                            preferences = preferences,
                            settingsViewModel = settingsViewModel,
                        )
                    }
                } else {
                    SiataTabContent(
                        tab = currentTab,
                        flightsState = flightsState,
                        flightsViewModel = flightsViewModel,
                        personState = personState,
                        personViewModel = personViewModel,
                        requestedScheduleDni = requestedScheduleDni,
                        onConsumeScheduleDni = container::consumeRequestedScheduleDni,
                        preferences = preferences,
                        settingsViewModel = settingsViewModel,
                    )
                }
            }
        }
    }
}

@Composable
private fun SiataTabContent(
    tab: SiataTab,
    flightsState: com.siata.app.feature.flights.FlightsUiState,
    flightsViewModel: FlightsViewModel,
    personState: com.siata.app.feature.person.PersonLookupUiState,
    personViewModel: PersonLookupViewModel,
    requestedScheduleDni: String?,
    onConsumeScheduleDni: () -> Unit,
    preferences: UserPreferences,
    settingsViewModel: SettingsViewModel,
) {
    when (tab) {
        SiataTab.FLIGHTS -> FlightsScreen(
            uiState = flightsState,
            onSearchQueryChange = flightsViewModel::onSearchQueryChange,
            onFilterSelected = flightsViewModel::onFilterSelected,
            onFlightToggleExpand = flightsViewModel::onFlightToggleExpand,
            onRefresh = flightsViewModel::refresh,
        )
        SiataTab.PERSON -> PersonLookupScreen(
            uiState = personState,
            onQueryChange = personViewModel::onQueryChange,
            onModeSelected = personViewModel::onModeSelected,
            onSubmitSearch = personViewModel::onSubmitSearch,
            onRecentQueryClick = personViewModel::onRecentQueryClick,
            onToggleExpand = personViewModel::onToggleExpand,
        )
        SiataTab.PROVEO -> ProveoScreen()
        SiataTab.SCHEDULES -> SchedulesScreen(
            initialDni = requestedScheduleDni,
            onConsumeInitialDni = onConsumeScheduleDni,
        )
        SiataTab.SETTINGS -> SettingsScreen(
            preferences = preferences,
            isLiveMode = settingsViewModel.isLiveMode,
            endpointSummary = settingsViewModel.endpointSummary,
            onSelectTheme = settingsViewModel::setThemeMode,
            onToggleCompact = settingsViewModel::setCompactMode,
            onToggleAnimations = settingsViewModel::setAnimationsEnabled,
            onToggleAutoRefresh = settingsViewModel::setAutoRefreshEnabled,
            onSelectRefreshInterval = settingsViewModel::setRefreshIntervalSeconds,
            onSelectFlightViewMode = settingsViewModel::setFlightViewMode,
            onToggleSiataWebColors = settingsViewModel::setUseSiataWebColors,
            onToggleCompactFilterBox = settingsViewModel::setCompactFilterBox,
            onToggleShowKpiStrip = settingsViewModel::setShowKpiStrip,
            onToggleHideLandedFlights = settingsViewModel::setHideLandedFlights,
            onToggleHideIncomingSoonFlights = settingsViewModel::setHideIncomingSoonFlights,
            onToggleHidePendingArrivalFlights = settingsViewModel::setHidePendingArrivalFlights,
            onToggleFlightColumn = settingsViewModel::setFlightColumnVisible,
            onSelectFlightColumnsPreset = settingsViewModel::setVisibleFlightColumns,
            onSelectProveoMapMode = settingsViewModel::setProveoMapMode,
            onSelectProveoTileLayer = settingsViewModel::setProveoTileLayer,
            onSaveProveoCredentials = settingsViewModel::setProveoCredentials,
            onLogout = settingsViewModel::logout,
        )
    }
}

@Composable
private fun SiataTopBar(
    currentTab: SiataTab,
    themeMode: SiataThemeMode,
    onCycleTheme: () -> Unit,
    showBrandBadge: Boolean = true,
) {
    val colors = SiataTheme.colors
    val metrics = SiataTheme.metrics
    val isNarrow = SiataTheme.windowInfo.isNarrow
    val tabAccent = currentTab.activeColor(colors)
    val tabBg = currentTab.activeBg(colors)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.surface)
            .statusBarsPadding(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(if (metrics.isCompact) 46.dp else 52.dp)
                .padding(horizontal = metrics.screenPadding),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f).padding(end = 8.dp),
            ) {
                if (showBrandBadge) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(metrics.smallRadius))
                            .background(tabBg)
                            .border(1.dp, tabAccent.copy(alpha = 0.55f), RoundedCornerShape(metrics.smallRadius))
                            .padding(horizontal = 7.dp, vertical = 3.dp),
                    ) {
                        Text(
                            text = "SIATA",
                            style = SiataText.TabularCode.copy(fontWeight = FontWeight.ExtraBold),
                            color = tabAccent,
                        )
                    }
                }
                Text(
                    text = currentTab.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(metrics.smallRadius))
                    .background(colors.surfaceSubtle)
                    .border(1.dp, colors.border, RoundedCornerShape(metrics.smallRadius))
                    .clickable(onClick = onCycleTheme)
                    .padding(horizontal = if (isNarrow) 6.dp else 8.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Palette,
                    contentDescription = "Cambiar tema",
                    tint = tabAccent,
                    modifier = Modifier.size(14.dp),
                )
                if (!isNarrow) {
                    Text(
                        text = themeMode.label,
                        style = SiataText.MicroLabel,
                        color = colors.textSecondary,
                        maxLines = 1,
                    )
                }
            }
        }
        HorizontalDivider(color = colors.border, thickness = 1.dp)
    }
}

@Composable
private fun SiataNavigationRail(
    currentTab: SiataTab,
    onSelectTab: (SiataTab) -> Unit,
) {
    val colors = SiataTheme.colors
    val metrics = SiataTheme.metrics

    Row(
        modifier = Modifier
            .fillMaxHeight()
            .background(colors.surface),
    ) {
        Column(
            modifier = Modifier
                .width(86.dp)
                .fillMaxHeight()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(metrics.smallRadius))
                    .background(colors.accentMuted)
                    .border(1.dp, colors.accent.copy(alpha = 0.55f), RoundedCornerShape(metrics.smallRadius))
                    .padding(vertical = 6.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "SIATA",
                    style = SiataText.TabularCode.copy(fontWeight = FontWeight.ExtraBold),
                    color = colors.accent,
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            SiataTab.entries.forEach { tab ->
                val selected = tab == currentTab
                val tabColor = tab.activeColor(colors)
                val tabBg = tab.activeBg(colors)
                val shape = RoundedCornerShape(metrics.smallRadius)

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .clip(shape)
                        .background(if (selected) tabBg else colors.surface)
                        .then(
                            if (selected) {
                                Modifier.border(1.dp, tabColor.copy(alpha = 0.55f), shape)
                            } else {
                                Modifier
                            },
                        )
                        .clickable { onSelectTab(tab) },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterVertically),
                ) {
                    Icon(
                        imageVector = tab.icon,
                        contentDescription = tab.label,
                        tint = if (selected) tabColor else colors.textMuted,
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        text = tab.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (selected) tabColor else colors.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
        VerticalDivider(color = colors.border, thickness = 1.dp)
    }
}

@Composable
private fun SiataBottomBar(
    currentTab: SiataTab,
    onSelectTab: (SiataTab) -> Unit,
) {
    val colors = SiataTheme.colors
    val metrics = SiataTheme.metrics

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.surface)
            .navigationBarsPadding(),
    ) {
        HorizontalDivider(color = colors.border, thickness = 1.dp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(if (metrics.isCompact) 54.dp else 60.dp)
                .padding(horizontal = 6.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(3.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SiataTab.entries.forEach { tab ->
                val selected = tab == currentTab
                val tabColor = tab.activeColor(colors)
                val tabBg = tab.activeBg(colors)
                val shape = RoundedCornerShape(metrics.smallRadius)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .height(if (metrics.isCompact) 44.dp else 48.dp)
                        .clip(shape)
                        .background(if (selected) tabBg else colors.surface)
                        .then(
                            if (selected) {
                                Modifier.border(1.dp, tabColor.copy(alpha = 0.55f), shape)
                            } else {
                                Modifier
                            },
                        )
                        .clickable { onSelectTab(tab) },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically),
                ) {
                    Icon(
                        imageVector = tab.icon,
                        contentDescription = tab.label,
                        tint = if (selected) tabColor else colors.textMuted,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = tab.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (selected) tabColor else colors.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}
