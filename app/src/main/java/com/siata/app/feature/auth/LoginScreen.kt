package com.siata.app.feature.auth

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.FlightTakeoff
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.siata.app.core.designsystem.SiataStatusBadge
import com.siata.app.core.designsystem.SiataSurfaceCard
import com.siata.app.core.designsystem.SiataText
import com.siata.app.core.designsystem.SiataTheme
import com.siata.app.core.designsystem.SiataThemeMode

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LoginScreen(
    uiState: LoginUiState,
    themeMode: SiataThemeMode,
    onCycleTheme: () -> Unit,
    onAuthModeSelected: (LoginAuthMode) -> Unit,
    onUserIdChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onEmpresaIdChange: (String) -> Unit,
    onAeroIdChange: (String) -> Unit,
    onToggleStationParams: () -> Unit,
    onSubmitLogin: () -> Unit,
    onRecoverPassword: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = SiataTheme.colors
    val metrics = SiataTheme.metrics
    val animationsEnabled = SiataTheme.animationsEnabled
    val maxFormWidth = SiataTheme.windowInfo.maxFormWidth
    var passwordVisible by remember { mutableStateOf(false) }
    val isDniMode = uiState.authMode == LoginAuthMode.TALMITA_DNI

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding(),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .then(if (maxFormWidth != Dp.Unspecified) Modifier.widthIn(max = maxFormWidth) else Modifier)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = metrics.screenPadding, vertical = 12.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterVertically),
            ) {
                SiataStatusBadge(
                    label = if (isDniMode) "TALMITA · DNI" else "TALMA · SIATA V2",
                    foreground = colors.accent,
                    background = colors.accentMuted,
                )
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(metrics.smallRadius))
                        .background(colors.surface)
                        .border(1.dp, colors.border, RoundedCornerShape(metrics.smallRadius))
                        .clickable(onClick = onCycleTheme)
                        .padding(horizontal = 8.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Palette,
                        contentDescription = "Cambiar tema",
                        tint = colors.accent,
                        modifier = Modifier.size(14.dp),
                    )
                    Text(
                        text = themeMode.label,
                        style = SiataText.MicroLabel,
                        color = colors.textSecondary,
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            SiataSurfaceCard(highlighted = true) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(metrics.smallRadius))
                            .background(colors.accentMuted)
                            .border(1.dp, colors.accent.copy(alpha = 0.55f), RoundedCornerShape(metrics.smallRadius)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.FlightTakeoff,
                            contentDescription = null,
                            tint = colors.accent,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "SIATA OPERACIONES",
                            style = SiataText.TabularCode.copy(fontWeight = FontWeight.ExtraBold),
                            color = colors.textPrimary,
                        )
                        Text(
                            text = "Pizarra ATA, personal y horarios Talmita",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // 2-mode segmented auth toggle
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(metrics.smallRadius))
                        .background(colors.surfaceSubtle)
                        .border(1.dp, colors.border, RoundedCornerShape(metrics.smallRadius))
                        .padding(3.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    LoginAuthMode.entries.forEach { mode ->
                        val selected = uiState.authMode == mode
                        val modeAccent = if (mode == LoginAuthMode.TALMITA_DNI) {
                            colors.leaderColor
                        } else {
                            colors.accent
                        }
                        val modeBg = if (mode == LoginAuthMode.TALMITA_DNI) {
                            colors.leaderBg
                        } else {
                            colors.accentMuted
                        }
                        val bg by if (animationsEnabled) {
                            animateColorAsState(
                                targetValue = if (selected) modeBg else colors.surfaceSubtle,
                                animationSpec = tween(160),
                                label = "authModeBg",
                            )
                        } else {
                            rememberUpdatedState(if (selected) modeBg else colors.surfaceSubtle)
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(36.dp)
                                .clip(RoundedCornerShape(metrics.smallRadius))
                                .background(bg)
                                .then(
                                    if (selected) {
                                        Modifier.border(
                                            1.dp,
                                            modeAccent.copy(alpha = 0.65f),
                                            RoundedCornerShape(metrics.smallRadius),
                                        )
                                    } else {
                                        Modifier
                                    },
                                )
                                .clickable { onAuthModeSelected(mode) }
                                .padding(horizontal = 6.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = mode.label,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) modeAccent else colors.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = if (isDniMode) "DNI DE OPERADOR" else "USUARIO / DNI",
                    style = SiataText.MicroLabel,
                    color = colors.textMuted,
                )
                Spacer(modifier = Modifier.height(4.dp))
                CompactInputField(
                    value = uiState.userId,
                    onValueChange = onUserIdChange,
                    placeholder = if (isDniMode) "Ingresá tu DNI (solo números)" else "Ej: 12345678 o usuario",
                    leadingIcon = Icons.Rounded.Badge,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = if (isDniMode) KeyboardType.Number else KeyboardType.Text,
                        imeAction = if (isDniMode) ImeAction.Done else ImeAction.Next,
                    ),
                    onDone = if (isDniMode) onSubmitLogin else null,
                )

                val showPasswordSection = !isDniMode
                if (animationsEnabled) {
                    AnimatedVisibility(
                        visible = showPasswordSection,
                        enter = fadeIn(tween(150)) + expandVertically(tween(180)),
                        exit = fadeOut(tween(120)) + shrinkVertically(tween(160)),
                    ) {
                        PasswordSection(
                            password = uiState.password,
                            passwordVisible = passwordVisible,
                            onToggleVisible = { passwordVisible = !passwordVisible },
                            onPasswordChange = onPasswordChange,
                            onSubmitLogin = onSubmitLogin,
                        )
                    }
                } else if (showPasswordSection) {
                    PasswordSection(
                        password = uiState.password,
                        passwordVisible = passwordVisible,
                        onToggleVisible = { passwordVisible = !passwordVisible },
                        onPasswordChange = onPasswordChange,
                        onSubmitLogin = onSubmitLogin,
                    )
                }

                if (isDniMode) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Acceso rápido sin clave vía Talmita. Verifica DNI autorizado y habilita consultas de horarios, pizarra y personal.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textMuted,
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(metrics.smallRadius))
                        .clickable(onClick = onToggleStationParams)
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "ESTACIÓN: EMPR ${uiState.empresaId} · AERO ${uiState.aeroIdText}",
                        style = SiataText.MicroLabel,
                        color = colors.textMuted,
                    )
                    Icon(
                        imageVector = Icons.Rounded.ExpandMore,
                        contentDescription = null,
                        tint = colors.textMuted,
                        modifier = Modifier
                            .size(16.dp)
                            .rotate(if (uiState.showStationParams) 180f else 0f),
                    )
                }

                val showParams = uiState.showStationParams
                if (animationsEnabled) {
                    AnimatedVisibility(
                        visible = showParams,
                        enter = fadeIn(tween(150)) + expandVertically(tween(180)),
                        exit = fadeOut(tween(120)) + shrinkVertically(tween(160)),
                    ) {
                        StationParamsRow(
                            empresaId = uiState.empresaId,
                            aeroIdText = uiState.aeroIdText,
                            onEmpresaIdChange = onEmpresaIdChange,
                            onAeroIdChange = onAeroIdChange,
                        )
                    }
                } else if (showParams) {
                    StationParamsRow(
                        empresaId = uiState.empresaId,
                        aeroIdText = uiState.aeroIdText,
                        onEmpresaIdChange = onEmpresaIdChange,
                        onAeroIdChange = onAeroIdChange,
                    )
                }

                if (!uiState.errorMessage.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(metrics.smallRadius))
                            .background(colors.statusDangerBg)
                            .border(1.dp, colors.statusDanger.copy(alpha = 0.4f), RoundedCornerShape(metrics.smallRadius))
                            .padding(horizontal = 10.dp, vertical = 7.dp),
                    ) {
                        Text(
                            text = uiState.errorMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.statusDanger,
                        )
                    }
                }

                if (!uiState.infoMessage.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(metrics.smallRadius))
                            .background(colors.statusInfoBg)
                            .border(1.dp, colors.statusInfo.copy(alpha = 0.4f), RoundedCornerShape(metrics.smallRadius))
                            .padding(horizontal = 10.dp, vertical = 7.dp),
                    ) {
                        Text(
                            text = uiState.infoMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.statusInfo,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Button(
                    onClick = onSubmitLogin,
                    enabled = !uiState.isLoading,
                    shape = RoundedCornerShape(metrics.cornerRadius),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.accent,
                        contentColor = colors.onAccent,
                        disabledContainerColor = colors.accentMuted,
                        disabledContentColor = colors.textMuted,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp),
                ) {
                    if (uiState.isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = colors.onAccent,
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "VALIDANDO...",
                            style = SiataText.TabularCode,
                        )
                    } else {
                        Text(
                            text = if (isDniMode) "INGRESAR CON DNI" else "INGRESAR A SIATA",
                            style = SiataText.TabularCode,
                        )
                    }
                }

                if (!isDniMode) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        Text(
                            text = if (uiState.isRecovering) "Consultando..." else "¿Olvidaste tu contraseña?",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.accent,
                            modifier = Modifier
                                .clip(RoundedCornerShape(metrics.smallRadius))
                                .clickable(enabled = !uiState.isRecovering, onClick = onRecoverPassword)
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PasswordSection(
    password: String,
    passwordVisible: Boolean,
    onToggleVisible: () -> Unit,
    onPasswordChange: (String) -> Unit,
    onSubmitLogin: () -> Unit,
) {
    val colors = SiataTheme.colors
    Column(modifier = Modifier.fillMaxWidth()) {
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = "CONTRASEÑA",
            style = SiataText.MicroLabel,
            color = colors.textMuted,
        )
        Spacer(modifier = Modifier.height(4.dp))
        CompactInputField(
            value = password,
            onValueChange = onPasswordChange,
            placeholder = "Ingresá tu clave",
            leadingIcon = Icons.Rounded.Lock,
            visualTransformation = if (passwordVisible) {
                VisualTransformation.None
            } else {
                PasswordVisualTransformation()
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Done,
            ),
            onDone = onSubmitLogin,
            trailing = {
                IconButton(
                    onClick = onToggleVisible,
                    modifier = Modifier.size(28.dp),
                ) {
                    Icon(
                        imageVector = if (passwordVisible) {
                            Icons.Rounded.VisibilityOff
                        } else {
                            Icons.Rounded.Visibility
                        },
                        contentDescription = "Mostrar contraseña",
                        tint = colors.textMuted,
                        modifier = Modifier.size(16.dp),
                    )
                }
            },
        )
    }
}

@Composable
private fun StationParamsRow(
    empresaId: String,
    aeroIdText: String,
    onEmpresaIdChange: (String) -> Unit,
    onAeroIdChange: (String) -> Unit,
) {
    val colors = SiataTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "EMPRESA (pID_EMPR)",
                style = SiataText.MicroLabel,
                color = colors.textMuted,
            )
            Spacer(modifier = Modifier.height(3.dp))
            CompactInputField(
                value = empresaId,
                onValueChange = onEmpresaIdChange,
                placeholder = "02",
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "AEROPUERTO (AERO)",
                style = SiataText.MicroLabel,
                color = colors.textMuted,
            )
            Spacer(modifier = Modifier.height(3.dp))
            CompactInputField(
                value = aeroIdText,
                onValueChange = onAeroIdChange,
                placeholder = "1",
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Done,
                ),
            )
        }
    }
}

@Composable
private fun CompactInputField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    onDone: (() -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    val colors = SiataTheme.colors
    val metrics = SiataTheme.metrics
    val shape = RoundedCornerShape(metrics.smallRadius)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(metrics.inputHeight)
            .clip(shape)
            .background(colors.surfaceSubtle)
            .border(
                width = 1.dp,
                color = if (value.isNotEmpty()) colors.accent.copy(alpha = 0.65f) else colors.border,
                shape = shape,
            )
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = if (value.isNotEmpty()) colors.accent else colors.textMuted,
                modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
        }
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.CenterStart,
        ) {
            if (value.isEmpty()) {
                Text(
                    text = placeholder,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textMuted,
                    maxLines = 1,
                )
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                visualTransformation = visualTransformation,
                textStyle = MaterialTheme.typography.bodyMedium.copy(
                    color = colors.textPrimary,
                    fontFeatureSettings = "tnum",
                ),
                cursorBrush = SolidColor(colors.accent),
                keyboardOptions = keyboardOptions,
                keyboardActions = KeyboardActions(onDone = { onDone?.invoke() }),
                modifier = Modifier.fillMaxWidth(),
            )
        }
        trailing?.invoke()
    }
}
