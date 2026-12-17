package com.siata.app.core.designsystem

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun SiataSurfaceCard(
    modifier: Modifier = Modifier,
    highlighted: Boolean = false,
    onClick: (() -> Unit)? = null,
    contentPaddingHorizontal: Dp = SiataTheme.metrics.cardPaddingH,
    contentPaddingVertical: Dp = SiataTheme.metrics.cardPaddingV,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = SiataTheme.colors
    val metrics = SiataTheme.metrics
    val animationsEnabled = SiataTheme.animationsEnabled
    val shape = RoundedCornerShape(metrics.cornerRadius)

    val bgBrush = if (colors.hasMetallicSheen) {
        Brush.verticalGradient(
            colors = listOf(
                if (highlighted) colors.surfaceMetalHighlight else colors.surfaceElevated,
                colors.surface,
            ),
        )
    } else {
        SolidColor(if (highlighted) colors.surfaceElevated else colors.surface)
    }

    val borderBrush = if (colors.hasMetallicSheen) {
        Brush.linearGradient(
            colors = listOf(
                if (highlighted) colors.accent.copy(alpha = 0.7f) else colors.borderStrong,
                colors.border,
            ),
        )
    } else {
        SolidColor(if (highlighted) colors.accent.copy(alpha = 0.65f) else colors.border)
    }

    val sizeModifier = if (animationsEnabled) {
        Modifier.animateContentSize(
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioNoBouncy,
                stiffness = Spring.StiffnessMediumLow,
            ),
        )
    } else {
        Modifier
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(brush = bgBrush, shape = shape)
            .border(width = metrics.borderWidth, brush = borderBrush, shape = shape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .then(sizeModifier)
            .padding(horizontal = contentPaddingHorizontal, vertical = contentPaddingVertical),
        content = content,
    )
}

/**
 * High-legibility card with a crisp colored left accent stripe (`4.5.dp`) and optional subtle
 * background tint wash so status / `STYLEROW` / shift categories stand out unmistakably.
 */
@Composable
fun SiataAccentCard(
    accentColor: Color,
    modifier: Modifier = Modifier,
    tintWash: Color? = null,
    highlighted: Boolean = false,
    onClick: (() -> Unit)? = null,
    stripeWidth: Dp = 4.5.dp,
    contentPaddingHorizontal: Dp = SiataTheme.metrics.cardPaddingH,
    contentPaddingVertical: Dp = SiataTheme.metrics.cardPaddingV,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = SiataTheme.colors
    val metrics = SiataTheme.metrics
    val animationsEnabled = SiataTheme.animationsEnabled
    val shape = RoundedCornerShape(metrics.cornerRadius)

    val baseSurface = if (highlighted) colors.surfaceElevated else colors.surface
    val resolvedSurface = if (tintWash != null) {
        tintWash.copy(alpha = if (colors.isLight) 0.14f else 0.12f).compositeOver(baseSurface)
    } else {
        baseSurface
    }

    val bgBrush = if (colors.hasMetallicSheen) {
        val topHighlight = if (tintWash != null) {
            tintWash.copy(alpha = 0.16f).compositeOver(colors.surfaceMetalHighlight)
        } else if (highlighted) {
            colors.surfaceMetalHighlight
        } else {
            colors.surfaceElevated
        }
        Brush.verticalGradient(colors = listOf(topHighlight, resolvedSurface))
    } else {
        SolidColor(resolvedSurface)
    }

    val borderBrush = if (colors.hasMetallicSheen) {
        Brush.linearGradient(
            colors = listOf(
                if (highlighted) accentColor.copy(alpha = 0.75f) else colors.borderStrong,
                colors.border,
            ),
        )
    } else {
        SolidColor(if (highlighted) accentColor.copy(alpha = 0.7f) else colors.border)
    }

    val sizeModifier = if (animationsEnabled) {
        Modifier.animateContentSize(
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioNoBouncy,
                stiffness = Spring.StiffnessMediumLow,
            ),
        )
    } else {
        Modifier
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .clip(shape)
            .background(brush = bgBrush, shape = shape)
            .border(width = metrics.borderWidth, brush = borderBrush, shape = shape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .then(sizeModifier),
    ) {
        Box(
            modifier = Modifier
                .width(stripeWidth)
                .fillMaxHeight()
                .background(accentColor),
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = contentPaddingHorizontal, vertical = contentPaddingVertical),
            content = content,
        )
    }
}

/**
 * Clearly labeled responsive data cell (e.g. `PL`, `PS`, `LÍDER`, `GRUPO`, `ÁREA`) that wraps
 * naturally instead of truncating important values with ellipsis.
 */
@Composable
fun SiataDataField(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    valueColor: Color = SiataTheme.colors.textPrimary,
    labelColor: Color = SiataTheme.colors.textMuted,
    badgeBg: Color? = null,
    borderColor: Color? = SiataTheme.colors.border,
    maxLines: Int = 2,
    emphasizeValue: Boolean = false,
) {
    val colors = SiataTheme.colors
    val metrics = SiataTheme.metrics
    val shape = RoundedCornerShape(metrics.smallRadius)
    val bgColor = badgeBg ?: colors.surfaceSubtle

    Column(
        modifier = modifier
            .clip(shape)
            .background(bgColor)
            .then(
                if (borderColor != null) {
                    Modifier.border(0.75.dp, borderColor, shape)
                } else {
                    Modifier
                },
            )
            .padding(horizontal = 8.dp, vertical = if (metrics.isCompact) 5.dp else 7.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = label.uppercase(),
            style = SiataText.MicroLabel,
            color = labelColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = value.ifBlank { "--" },
            style = if (emphasizeValue) {
                SiataText.TabularCode.copy(fontWeight = FontWeight.Bold)
            } else {
                SiataText.TabularSmall.copy(fontWeight = FontWeight.SemiBold)
            },
            color = valueColor,
            maxLines = maxLines,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun SiataStatusBadge(
    label: String,
    foreground: Color,
    background: Color,
    modifier: Modifier = Modifier,
    showDot: Boolean = true,
) {
    val metrics = SiataTheme.metrics
    val shape = RoundedCornerShape(metrics.smallRadius)
    Row(
        modifier = modifier
            .clip(shape)
            .background(background)
            .border(0.75.dp, foreground.copy(alpha = 0.28f), shape)
            .padding(horizontal = metrics.badgePaddingH, vertical = metrics.badgePaddingV),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        if (showDot) {
            Box(
                modifier = Modifier
                    .size(5.dp)
                    .clip(CircleShape)
                    .background(foreground),
            )
        }
        Text(
            text = label.uppercase(),
            style = SiataText.MicroLabel,
            color = foreground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun SiataQuickFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    count: Int? = null,
    selectedAccent: Color = SiataTheme.colors.accent,
    selectedBg: Color = SiataTheme.colors.accentMuted,
) {
    val colors = SiataTheme.colors
    val metrics = SiataTheme.metrics
    val animationsEnabled = SiataTheme.animationsEnabled
    val shape = RoundedCornerShape(metrics.smallRadius)

    val bgColor = if (selected) selectedBg else colors.surfaceSubtle
    val borderColor = if (selected) selectedAccent else colors.border
    val textColor = if (selected) selectedAccent else colors.textSecondary

    val animBg by if (animationsEnabled) {
        animateColorAsState(bgColor, tween(160), label = "chipBg")
    } else {
        rememberUpdatedState(bgColor)
    }
    val animBorder by if (animationsEnabled) {
        animateColorAsState(borderColor, tween(160), label = "chipBorder")
    } else {
        rememberUpdatedState(borderColor)
    }

    Row(
        modifier = modifier
            .height(metrics.chipHeight)
            .clip(shape)
            .background(animBg)
            .border(1.dp, animBorder, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = textColor,
            maxLines = 1,
        )
        if (count != null) {
            Text(
                text = count.toString(),
                style = SiataText.TabularSmall,
                color = if (selected) selectedAccent else colors.textMuted,
                maxLines = 1,
            )
        }
    }
}

@Composable
fun SiataSearchField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector = Icons.Rounded.Search,
    keyboardOptions: KeyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
    onSearch: (() -> Unit)? = null,
) {
    val colors = SiataTheme.colors
    val metrics = SiataTheme.metrics
    val shape = RoundedCornerShape(metrics.cornerRadius)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(metrics.inputHeight)
            .clip(shape)
            .background(colors.surfaceSubtle)
            .border(
                width = 1.dp,
                color = if (value.isNotEmpty()) colors.accent.copy(alpha = 0.7f) else colors.border,
                shape = shape,
            )
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = leadingIcon,
            contentDescription = null,
            tint = if (value.isNotEmpty()) colors.accent else colors.textMuted,
            modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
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
                    overflow = TextOverflow.Ellipsis,
                )
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyMedium.copy(
                    color = colors.textPrimary,
                    fontFeatureSettings = "tnum",
                ),
                cursorBrush = SolidColor(colors.accent),
                keyboardOptions = keyboardOptions,
                keyboardActions = KeyboardActions(onSearch = { onSearch?.invoke() }),
                modifier = Modifier.fillMaxWidth(),
            )
        }
        if (value.isNotEmpty()) {
            IconButton(
                onClick = { onValueChange("") },
                modifier = Modifier.size(28.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Limpiar",
                    tint = colors.textMuted,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}

@Composable
fun SiataSectionHeader(
    title: String,
    countText: String? = null,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null,
) {
    val colors = SiataTheme.colors
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = title.uppercase(),
                style = SiataText.MicroLabel,
                color = colors.textMuted,
            )
            if (countText != null) {
                Text(
                    text = countText,
                    style = SiataText.TabularSmall,
                    color = colors.accent,
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(colors.accentMuted)
                        .padding(horizontal = 5.dp, vertical = 1.dp),
                )
            }
        }
        trailing?.invoke()
    }
}

@Composable
fun ShimmerBox(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = SiataTheme.metrics.smallRadius,
) {
    val colors = SiataTheme.colors
    val animationsEnabled = SiataTheme.animationsEnabled
    val shape = RoundedCornerShape(cornerRadius)

    if (!animationsEnabled) {
        Box(
            modifier = modifier
                .clip(shape)
                .background(colors.surfaceElevated),
        )
        return
    }

    val transition = rememberInfiniteTransition(label = "shimmer")
    val shift by transition.animateFloat(
        initialValue = -300f,
        targetValue = 900f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1050, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "shimmerShift",
    )

    val brush = Brush.linearGradient(
        colors = listOf(
            colors.surfaceSubtle,
            colors.surfaceElevated,
            colors.surfaceSubtle,
        ),
        start = Offset(shift, 0f),
        end = Offset(shift + 300f, 120f),
    )

    Box(
        modifier = modifier
            .clip(shape)
            .background(brush),
    )
}

@Composable
fun SiataSkeletonCard(modifier: Modifier = Modifier) {
    val metrics = SiataTheme.metrics
    SiataSurfaceCard(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ShimmerBox(modifier = Modifier.width(86.dp).height(16.dp))
            ShimmerBox(modifier = Modifier.width(72.dp).height(18.dp))
        }
        Spacer(modifier = Modifier.height(metrics.itemGap))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            ShimmerBox(modifier = Modifier.weight(1f).height(14.dp))
            ShimmerBox(modifier = Modifier.width(64.dp).height(14.dp))
        }
    }
}

@Immutable
data class SiataCompactFilterOption<T>(
    val value: T,
    val label: String,
    val count: Int? = null,
    val icon: ImageVector? = null,
)

/**
 * Compact single-pill dropdown trigger ("Cuadro con lista compacta") that expands a crisp
 * Material 3 [DropdownMenu] with icons, counts, and checkmarks — keeping vertical space ultra-lean.
 */
@Composable
fun <T> SiataCompactFilterBox(
    options: List<SiataCompactFilterOption<T>>,
    selectedValue: T,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    labelPrefix: String = "Filtro",
    leadingIcon: ImageVector = Icons.Rounded.FilterList,
    activeHighlight: Boolean = false,
    accentColor: Color = SiataTheme.colors.accent,
    accentBg: Color = SiataTheme.colors.accentMuted,
) {
    val colors = SiataTheme.colors
    val metrics = SiataTheme.metrics
    var expanded by remember { mutableStateOf(false) }

    val selectedOption = options.firstOrNull { it.value == selectedValue }
    val displayValue = selectedOption?.label ?: "--"
    val shape = RoundedCornerShape(metrics.smallRadius)

    Box(modifier = modifier) {
        Row(
            modifier = Modifier
                .height(metrics.chipHeight + 2.dp)
                .clip(shape)
                .background(if (activeHighlight) accentBg else colors.surfaceSubtle)
                .border(
                    width = 1.dp,
                    color = if (activeHighlight || expanded) accentColor else colors.border,
                    shape = shape,
                )
                .clickable(enabled = options.isNotEmpty()) { expanded = true }
                .padding(horizontal = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Icon(
                imageVector = selectedOption?.icon ?: leadingIcon,
                contentDescription = null,
                tint = if (activeHighlight) accentColor else colors.textMuted,
                modifier = Modifier.size(14.dp),
            )
            if (labelPrefix.isNotBlank()) {
                Text(
                    text = "$labelPrefix:",
                    style = SiataText.MicroLabel,
                    color = if (activeHighlight) accentColor.copy(alpha = 0.85f) else colors.textMuted,
                    maxLines = 1,
                )
            }
            Text(
                text = displayValue,
                style = MaterialTheme.typography.labelMedium,
                color = if (activeHighlight) accentColor else colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            selectedOption?.count?.let { count ->
                Text(
                    text = count.toString(),
                    style = SiataText.TabularSmall,
                    color = if (activeHighlight) accentColor else colors.textMuted,
                    maxLines = 1,
                )
            }
            Icon(
                imageVector = Icons.Rounded.ArrowDropDown,
                contentDescription = "Abrir lista",
                tint = if (activeHighlight) accentColor else colors.textMuted,
                modifier = Modifier.size(16.dp),
            )
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            containerColor = colors.surfaceElevated,
        ) {
            options.forEach { option ->
                val isSelected = option.value == selectedValue
                DropdownMenuItem(
                    text = {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f, fill = false),
                            ) {
                                if (option.icon != null) {
                                    Icon(
                                        imageVector = option.icon,
                                        contentDescription = null,
                                        tint = if (isSelected) accentColor else colors.textMuted,
                                        modifier = Modifier.size(16.dp),
                                    )
                                }
                                Text(
                                    text = option.label,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (isSelected) accentColor else colors.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                option.count?.let { count ->
                                    Text(
                                        text = count.toString(),
                                        style = SiataText.TabularSmall,
                                        color = if (isSelected) accentColor else colors.textMuted,
                                    )
                                }
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = "Seleccionado",
                                        tint = accentColor,
                                        modifier = Modifier.size(15.dp),
                                    )
                                }
                            }
                        }
                    },
                    onClick = {
                        expanded = false
                        onSelect(option.value)
                    },
                )
            }
        }
    }
}
