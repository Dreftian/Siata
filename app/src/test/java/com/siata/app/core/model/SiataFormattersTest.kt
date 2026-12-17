package com.siata.app.core.model

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SiataFormattersTest {

    @Test
    fun `stripSiataHtml removes tags decodes entities and collapses spaces`() {
        assertEquals("B-737-800F/ B-737-800F", "<b>B-737-800F/ B-737-800F</b>".stripSiataHtml())
        assertEquals("1600", "<u>1600</u>".stripSiataHtml())
        assertEquals(
            "O",
            """<span style="color:red"><a onclick="LLamarObs(2988868);"> O </a></span> """.stripSiataHtml(),
        )
        assertEquals("CPM 8838", "CPM       8838".stripSiataHtml())
        assertEquals("A & B", "A&nbsp;&amp;&nbsp;B".stripSiataHtml())
        assertEquals("", (null as String?).stripSiataHtml())
        assertEquals("", "   ".stripSiataHtml())
    }

    @Test
    fun `parseSiataCssColor parses bare hex short hex and css snippets`() {
        assertEquals(Color(0xFF8FB3D3), "#8FB3D3".parseSiataCssColor())
        assertEquals(Color(0xFFCC0000), "#CC0000".parseSiataCssColor())
        assertEquals(Color(0xFFAABBCC), "#abc".parseSiataCssColor())

        assertEquals(
            Color(0xFFCC0000),
            "{ 'color': '#CC0000', 'cursor':'pointer' }".parseSiataCssColor(),
        )
        assertEquals(
            Color(0xFFC72525),
            """{ "color":"#C72525", "font-weight": "bold" }""".parseSiataCssColor(),
        )
        assertEquals(
            Color(0xFF16A34A),
            """{ "background-color":"green", "color":"green" }""".parseSiataCssColor(preferBackground = true),
        )
        assertEquals(
            Color(0xFFA9BCF5),
            """{ "background-color":"#A9BCF5"  }""".parseSiataCssColor(preferBackground = true),
        )

        assertNull("".parseSiataCssColor())
        assertNull((null as String?).parseSiataCssColor())
        assertNull("invalid".parseSiataCssColor())
    }

    @Test
    fun `parseMsJsonDateMillis and formatMsJsonDate handle Microsoft JSON dates`() {
        assertEquals(1797296400000L, "/Date(1797296400000)/".parseMsJsonDateMillis())
        assertEquals(1797224400000L, "/Date(1797224400000-0500)/".parseMsJsonDateMillis())
        assertNull("15/12/2026".parseMsJsonDateMillis())
        assertNull((null as String?).parseMsJsonDateMillis())

        val formatted = "/Date(1797296400000)/".formatMsJsonDate("yyyy")
        assertTrue("Expected valid year, got '$formatted'", formatted.startsWith("202"))
        assertEquals("15/12/2026", " 15/12/2026 ".formatMsJsonDate())
    }
}
