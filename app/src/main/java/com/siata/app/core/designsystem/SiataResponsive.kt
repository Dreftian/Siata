package com.siata.app.core.designsystem

import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

enum class SiataWindowSize {
    NARROW,  // < 360dp
    PHONE,   // 360..599dp
    TABLET,  // 600..839dp
    DESKTOP, // >= 840dp
}

@Immutable
data class SiataWindowInfo(
    val sizeClass: SiataWindowSize,
    val widthDp: Dp,
    val heightDp: Dp,
) {
    val isNarrow: Boolean get() = sizeClass == SiataWindowSize.NARROW
    val isWideLayout: Boolean get() = sizeClass == SiataWindowSize.TABLET || sizeClass == SiataWindowSize.DESKTOP
    val recommendedGridColumns: Int
        get() = when (sizeClass) {
            SiataWindowSize.NARROW -> 1
            SiataWindowSize.PHONE -> 1
            SiataWindowSize.TABLET -> 2
            SiataWindowSize.DESKTOP -> 3
        }
    val maxFormWidth: Dp
        get() = when (sizeClass) {
            SiataWindowSize.NARROW, SiataWindowSize.PHONE -> Dp.Unspecified
            SiataWindowSize.TABLET, SiataWindowSize.DESKTOP -> 560.dp
        }
}

fun windowInfoFromDp(widthDp: Dp, heightDp: Dp): SiataWindowInfo {
    val sizeClass = when {
        widthDp < 360.dp -> SiataWindowSize.NARROW
        widthDp < 600.dp -> SiataWindowSize.PHONE
        widthDp < 840.dp -> SiataWindowSize.TABLET
        else -> SiataWindowSize.DESKTOP
    }
    return SiataWindowInfo(
        sizeClass = sizeClass,
        widthDp = widthDp,
        heightDp = heightDp,
    )
}
