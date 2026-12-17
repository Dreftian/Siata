package com.siata.app.core.designsystem

import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Immutable
data class SiataMetrics(
    val isCompact: Boolean,
    val screenPadding: Dp,
    val cardPaddingH: Dp,
    val cardPaddingV: Dp,
    val itemGap: Dp,
    val sectionGap: Dp,
    val chipHeight: Dp,
    val inputHeight: Dp,
    val badgePaddingH: Dp,
    val badgePaddingV: Dp,
    val cornerRadius: Dp,
    val smallRadius: Dp,
    val borderWidth: Dp,
)

val CompactMetrics = SiataMetrics(
    isCompact = true,
    screenPadding = 10.dp,
    cardPaddingH = 10.dp,
    cardPaddingV = 8.dp,
    itemGap = 6.dp,
    sectionGap = 8.dp,
    chipHeight = 28.dp,
    inputHeight = 40.dp,
    badgePaddingH = 7.dp,
    badgePaddingV = 2.dp,
    cornerRadius = 10.dp,
    smallRadius = 6.dp,
    borderWidth = 1.dp,
)

val StandardMetrics = SiataMetrics(
    isCompact = false,
    screenPadding = 14.dp,
    cardPaddingH = 14.dp,
    cardPaddingV = 12.dp,
    itemGap = 10.dp,
    sectionGap = 12.dp,
    chipHeight = 32.dp,
    inputHeight = 44.dp,
    badgePaddingH = 8.dp,
    badgePaddingV = 3.dp,
    cornerRadius = 12.dp,
    smallRadius = 8.dp,
    borderWidth = 1.dp,
)
