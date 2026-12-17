package com.siata.app.feature.proveo

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.siata.app.core.datastore.ProveoMapMode
import com.siata.app.core.designsystem.SiataQuickFilterChip
import com.siata.app.core.designsystem.SiataSearchField
import com.siata.app.core.designsystem.SiataSectionHeader
import com.siata.app.core.designsystem.SiataSurfaceCard
import com.siata.app.core.designsystem.SiataText
import com.siata.app.core.designsystem.SiataTheme
import com.siata.app.core.model.ProveoArea

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProveoExtrasSheet(
    uiState: ProveoUiState,
    onDismiss: () -> Unit,
    onSelectTab: (ProveoExtrasTab) -> Unit,
    onToggleType: (Int) -> Unit,
    onToggleStandardGroup: (Int) -> Unit,
    onSelectStateFilter: (Int, Int) -> Unit,
    onClearFilters: () -> Unit,
    onJumpToArea: (ProveoArea) -> Unit,
    onSelectNotificationUnit: (Int) -> Unit,
    onSwitchToLiveMap: () -> Unit,
    onSaveCredentials: (String, String) -> Unit,
    onReconnectSession: () -> Unit,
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
                .fillMaxHeight(0.84f)
                .navigationBarsPadding()
                .padding(horizontal = metrics.screenPadding),
        ) {
            // Sheet header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = "Herramientas Proveo",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.textPrimary,
                        )
                        if (uiState.activeFilterCount > 0) {
                            Text(
                                text = "${uiState.activeFilterCount} filtros",
                                style = SiataText.MicroLabel,
                                color = colors.accent,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(colors.accentMuted)
                                    .padding(horizontal = 6.dp, vertical = 2.dp),
                            )
                        }
                    }
                    Text(
                        text = "${uiState.filteredUnits.size} de ${uiState.units.size} equipos · ${uiState.mapMode.label}",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textMuted,
                    )
                }
                if (uiState.activeFilterCount > 0) {
                    TextButton(onClick = onClearFilters) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteSweep,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Limpiar")
                    }
                }
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Cerrar",
                        tint = colors.textSecondary,
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Horizontal compact tabs
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                ProveoExtrasTab.entries.forEach { tab ->
                    val count = when (tab) {
                        ProveoExtrasTab.TYPES_GROUPS -> uiState.selectedTypeIds.size + uiState.selectedStandardGroupIds.size
                        ProveoExtrasTab.STATES -> if (uiState.selectedStateFilter != null) 1 else 0
                        ProveoExtrasTab.AREAS -> uiState.areas.size
                        ProveoExtrasTab.NOTIFICATIONS -> uiState.notifications.size
                        ProveoExtrasTab.ACCOUNT -> 0
                    }
                    SiataQuickFilterChip(
                        label = tab.label,
                        selected = uiState.activeExtrasTab == tab,
                        count = count.takeIf { it > 0 },
                        onClick = { onSelectTab(tab) },
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(color = colors.border, thickness = 1.dp)
            Spacer(modifier = Modifier.height(10.dp))

            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                when (uiState.activeExtrasTab) {
                    ProveoExtrasTab.TYPES_GROUPS -> TypesAndGroupsTab(
                        uiState = uiState,
                        onToggleType = onToggleType,
                        onToggleStandardGroup = onToggleStandardGroup,
                    )
                    ProveoExtrasTab.STATES -> StatesFilterTab(
                        uiState = uiState,
                        onSelectStateFilter = onSelectStateFilter,
                        onSwitchToLiveMap = onSwitchToLiveMap,
                    )
                    ProveoExtrasTab.AREAS -> AreasLimTab(
                        uiState = uiState,
                        onJumpToArea = onJumpToArea,
                        onSwitchToLiveMap = onSwitchToLiveMap,
                    )
                    ProveoExtrasTab.NOTIFICATIONS -> NotificationsFeedTab(
                        uiState = uiState,
                        onSelectUnit = { unitId ->
                            onSelectNotificationUnit(unitId)
                            onDismiss()
                        },
                    )
                    ProveoExtrasTab.ACCOUNT -> AccountProveoTab(
                        uiState = uiState,
                        onSaveCredentials = onSaveCredentials,
                        onReconnectSession = onReconnectSession,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TypesAndGroupsTab(
    uiState: ProveoUiState,
    onToggleType: (Int) -> Unit,
    onToggleStandardGroup: (Int) -> Unit,
) {
    val colors = SiataTheme.colors
    val metrics = SiataTheme.metrics

    // Derive type counts from loaded units so Standard Map also gets rich type chips
    val derivedTypes = remember(uiState.units, uiState.unitTypesTree) {
        if (uiState.unitTypesTree.isNotEmpty()) {
            uiState.unitTypesTree.map { node ->
                Triple(node.id, node.name.ifBlank { "Tipo #${node.id}" }, node.units.size)
            }
        } else {
            uiState.units
                .groupBy { it.unitTypeId to it.unitTypeName.ifBlank { "Tipo #${it.unitTypeId}" } }
                .entries
                .sortedByDescending { it.value.size }
                .map { (key, list) -> Triple(key.first, key.second, list.size) }
        }
    }

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(metrics.itemGap),
    ) {
        item {
            SiataSectionHeader(
                title = "Tipos de equipo",
                countText = derivedTypes.size.toString(),
            )
            Spacer(modifier = Modifier.height(6.dp))
            if (derivedTypes.isEmpty()) {
                Text(
                    text = "Sin tipos de equipo disponibles todavía.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textMuted,
                )
            } else {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    derivedTypes.forEach { (typeId, name, count) ->
                        SiataQuickFilterChip(
                            label = name,
                            count = count,
                            selected = typeId in uiState.selectedTypeIds,
                            onClick = { onToggleType(typeId) },
                        )
                    }
                }
            }
        }

        if (uiState.mapMode == ProveoMapMode.STANDARD_MAP && uiState.standardUnitGroups.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(6.dp))
                SiataSectionHeader(
                    title = "Grupos Standard Map (polling)",
                    countText = uiState.standardUnitGroups.size.toString(),
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Seleccioná grupos o equipos para focalizar las consultas cada 60s.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textMuted,
                )
            }
            items(uiState.standardUnitGroups, key = { it.unitId }) { grp ->
                val selected = grp.unitId in uiState.selectedStandardGroupIds
                val shape = RoundedCornerShape(metrics.smallRadius)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(shape)
                        .background(if (selected) colors.accentMuted else colors.surfaceSubtle)
                        .border(1.dp, if (selected) colors.accent else colors.border, shape)
                        .clickable { onToggleStandardGroup(grp.unitId) }
                        .padding(horizontal = 10.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Category,
                            contentDescription = null,
                            tint = if (selected) colors.accent else colors.textMuted,
                            modifier = Modifier.size(16.dp),
                        )
                        Column {
                            Text(
                                text = grp.unitName.ifBlank { "Grupo #${grp.unitId}" },
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = if (selected) colors.accent else colors.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            val sub = listOfNotNull(
                                grp.unitTypeName?.takeIf { it.isNotBlank() },
                                grp.department?.takeIf { it.isNotBlank() },
                            ).joinToString(" · ")
                            if (sub.isNotBlank()) {
                                Text(
                                    text = sub,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.textMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                    if (selected) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = "Activo",
                            tint = colors.accent,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StatesFilterTab(
    uiState: ProveoUiState,
    onSelectStateFilter: (Int, Int) -> Unit,
    onSwitchToLiveMap: () -> Unit,
) {
    val colors = SiataTheme.colors
    val metrics = SiataTheme.metrics

    if (uiState.stateModels.isEmpty()) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = "Los modelos de estado (stateModels) se cargan desde Live Map.",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary,
            )
            if (uiState.mapMode != ProveoMapMode.LIVE_MAP) {
                OutlinedButton(onClick = onSwitchToLiveMap) {
                    Text("Cambiar a Live Map")
                }
            }
        }
        return
    }

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(metrics.sectionGap),
    ) {
        items(uiState.stateModels, key = { it.id }) { model ->
            SiataSurfaceCard {
                Text(
                    text = model.remark?.takeIf { it.isNotBlank() } ?: "Modelo #${model.id}",
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.textPrimary,
                )
                Spacer(modifier = Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    model.states.sortedBy { it.order }.forEach { st ->
                        val selected = uiState.selectedStateFilter == (model.id to st.stateId)
                        val stColor = parseProveoColor(st.color) ?: colors.accent
                        val count = uiState.units.count { u ->
                            u.states.any { it.modelId == model.id && it.stateId == st.stateId }
                        }
                        val shape = RoundedCornerShape(metrics.smallRadius)
                        Row(
                            modifier = Modifier
                                .height(metrics.chipHeight)
                                .clip(shape)
                                .background(if (selected) stColor.copy(alpha = 0.22f) else colors.surfaceSubtle)
                                .border(1.dp, if (selected) stColor else colors.border, shape)
                                .clickable { onSelectStateFilter(model.id, st.stateId) }
                                .padding(horizontal = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(stColor),
                            )
                            Text(
                                text = st.remark?.takeIf { it.isNotBlank() } ?: "Estado ${st.stateId}",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) stColor else colors.textPrimary,
                                maxLines = 1,
                            )
                            Text(
                                text = count.toString(),
                                style = SiataText.TabularSmall,
                                color = colors.textMuted,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AreasLimTab(
    uiState: ProveoUiState,
    onJumpToArea: (ProveoArea) -> Unit,
    onSwitchToLiveMap: () -> Unit,
) {
    val colors = SiataTheme.colors
    val metrics = SiataTheme.metrics
    var areaQuery by rememberSaveable { mutableStateOf("") }

    if (uiState.areas.isEmpty()) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = "Las geocercas y áreas LIM se obtienen al iniciar Live Map.",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary,
            )
            if (uiState.mapMode != ProveoMapMode.LIVE_MAP) {
                OutlinedButton(onClick = onSwitchToLiveMap) {
                    Text("Cargar Live Map y Áreas LIM")
                }
            }
        }
        return
    }

    val filteredAreas = remember(uiState.areas, areaQuery) {
        val q = areaQuery.trim()
        if (q.isEmpty()) {
            uiState.areas
        } else {
            uiState.areas.filter {
                it.areaName.contains(q, ignoreCase = true) ||
                    (it.zone?.contains(q, ignoreCase = true) == true) ||
                    (it.category?.contains(q, ignoreCase = true) == true)
            }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SiataSearchField(
            value = areaQuery,
            onValueChange = { areaQuery = it },
            placeholder = "Filtrar área, zona o puesto LIM…",
        )
        LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            items(filteredAreas, key = { it.areaId }) { area ->
                val shape = RoundedCornerShape(metrics.smallRadius)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(shape)
                        .background(colors.surfaceSubtle)
                        .border(1.dp, colors.border, shape)
                        .clickable { onJumpToArea(area) }
                        .padding(horizontal = 10.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocationOn,
                            contentDescription = null,
                            tint = colors.accent,
                            modifier = Modifier.size(18.dp),
                        )
                        Column {
                            Text(
                                text = area.areaName,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            val meta = listOfNotNull(
                                area.zone?.takeIf { it.isNotBlank() },
                                area.category?.takeIf { it.isNotBlank() },
                                area.description?.takeIf { it.isNotBlank() },
                            ).joinToString(" · ")
                            if (meta.isNotBlank()) {
                                Text(
                                    text = meta,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.textMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                    Text(
                        text = "IR",
                        style = SiataText.MicroLabel,
                        color = colors.accent,
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(colors.accentMuted)
                            .padding(horizontal = 6.dp, vertical = 3.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun NotificationsFeedTab(
    uiState: ProveoUiState,
    onSelectUnit: (Int) -> Unit,
) {
    val colors = SiataTheme.colors
    val metrics = SiataTheme.metrics

    if (uiState.notifications.isEmpty()) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Notifications,
                    contentDescription = null,
                    tint = colors.textMuted,
                )
                Text(
                    text = "Sin notificaciones en vivo recibidas aún.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary,
                )
            }
            if (uiState.notificationDefs.isNotEmpty()) {
                Text(
                    text = "${uiState.notificationDefs.size} reglas de alerta configuradas en Proveo.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textMuted,
                )
            }
        }
        return
    }

    LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        items(uiState.notifications, key = { it.id }) { item ->
            val accent = parseProveoColor(item.colorHex) ?: colors.statusWarning
            val shape = RoundedCornerShape(metrics.smallRadius)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(shape)
                    .background(colors.surfaceSubtle)
                    .border(1.dp, accent.copy(alpha = 0.45f), shape)
                    .then(
                        if (item.unitId != null) {
                            Modifier.clickable { onSelectUnit(item.unitId) }
                        } else {
                            Modifier
                        },
                    )
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(accent),
                )
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "${item.unitName} · ${item.title}",
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        Text(
                            text = formatProveoTime(item.timestampMillis),
                            style = SiataText.TabularSmall,
                            color = colors.textMuted,
                        )
                    }
                    Text(
                        text = item.detail,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun AccountProveoTab(
    uiState: ProveoUiState,
    onSaveCredentials: (String, String) -> Unit,
    onReconnectSession: () -> Unit,
) {
    val colors = SiataTheme.colors
    var username by rememberSaveable(uiState.proveoUsername) { mutableStateOf(uiState.proveoUsername) }
    var password by rememberSaveable(uiState.proveoPassword) { mutableStateOf(uiState.proveoPassword) }
    var showPassword by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        SiataSurfaceCard {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Key,
                    contentDescription = null,
                    tint = colors.accent,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = "Sesión Talma Proveo (SSO + Live JWT)",
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.textPrimary,
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Estado: ${if (uiState.wsConnected) "WebSocket LIVE conectado" else uiState.wsStatusDetail}",
                style = MaterialTheme.typography.bodySmall,
                color = if (uiState.wsConnected) colors.statusPositive else colors.textSecondary,
            )
            uiState.authStatusMessage?.let { msg ->
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = msg,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (msg.startsWith("Error")) colors.statusDanger else colors.statusPositive,
                )
            }
        }

        OutlinedTextField(
            value = username,
            onValueChange = { username = it },
            label = { Text("Usuario Proveo") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Contraseña Proveo") },
            singleLine = true,
            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                IconButton(onClick = { showPassword = !showPassword }) {
                    Icon(
                        imageVector = if (showPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                        contentDescription = if (showPassword) "Ocultar" else "Mostrar",
                    )
                }
            },
            modifier = Modifier.fillMaxWidth(),
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Button(
                onClick = { onSaveCredentials(username, password) },
                enabled = !uiState.isAuthenticating,
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.accent,
                    contentColor = colors.onAccent,
                ),
                modifier = Modifier.weight(1f),
            ) {
                if (uiState.isAuthenticating) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = colors.onAccent,
                    )
                } else {
                    Text("Guardar y reconectar")
                }
            }
            OutlinedButton(
                onClick = onReconnectSession,
                enabled = !uiState.isAuthenticating && !uiState.requiresCredentials,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("Refrescar")
            }
        }
    }
}
