package com.siata.app.core.designsystem

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.siata.app.core.datastore.FlightViewMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SiataPaletteTest {

    @Test
    fun `siataRowColors produces high-contrast foregrounds for web STYLEROW tints`() {
        val sampleStyleRows = listOf(
            Color(0xFF8FB3D3),
            Color(0xFFA5DE81),
            Color(0xFFFFCCCC),
            Color(0xFF9DCEFF),
            Color(0xFFC9C9C9),
        )
        listOf(DarkMetalPalette, DarkTotalPalette, LightWhitePalette).forEach { palette ->
            sampleStyleRows.forEach { rowColor ->
                val tint = siataRowColors(
                    styleRow = rowColor,
                    colors = palette,
                    useSiataWebColors = true,
                )
                assertEquals(rowColor, tint.stripeColor)
                val bgLum = tint.containerColor.luminance()
                val fgLum = tint.primaryText.luminance()
                val contrast = (maxOf(bgLum, fgLum) + 0.05f) / (minOf(bgLum, fgLum) + 0.05f)
                assertTrue("Low contrast ($contrast) for $rowColor on $palette", contrast >= 4.5f)
            }
        }
    }

    @Test
    fun `siataRowColors handles null styleRow with alternating SIATA web row tint`() {
        val even = siataRowColors(null, LightWhitePalette, useSiataWebColors = true, alternateRow = false)
        val odd = siataRowColors(null, LightWhitePalette, useSiataWebColors = true, alternateRow = true)
        assertEquals(LightWhitePalette.surface, even.containerColor)
        assertEquals(LightWhitePalette.siataGridAltRow, odd.containerColor)
    }

    @Test
    fun `FlightViewMode fromKey resolves defaults cleanly`() {
        assertEquals(FlightViewMode.HORIZONTAL_TABLE, FlightViewMode.fromKey(null))
        assertEquals(FlightViewMode.HORIZONTAL_TABLE, FlightViewMode.fromKey("unknown_mode"))
        assertEquals(FlightViewMode.HORIZONTAL_TABLE, FlightViewMode.fromKey("horizontal_table"))
        assertEquals(FlightViewMode.RESPONSIVE_TABLE, FlightViewMode.fromKey("responsive_table"))
        assertEquals(FlightViewMode.CARDS, FlightViewMode.fromKey("cards"))
    }
}
