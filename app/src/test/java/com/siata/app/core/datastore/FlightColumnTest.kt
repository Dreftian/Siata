package com.siata.app.core.datastore

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FlightColumnTest {

    @Test
    fun `FlightColumn has all 16 unique storage keys`() {
        assertEquals(16, FlightColumn.entries.size)
        assertEquals(16, FlightColumn.ALL.size)
        assertEquals(16, FlightColumn.entries.map { it.storageKey }.toSet().size)
    }

    @Test
    fun `decodeSet defaults to all 16 when null blank or invalid`() {
        assertEquals(FlightColumn.ALL, FlightColumn.decodeSet(null))
        assertEquals(FlightColumn.ALL, FlightColumn.decodeSet(""))
        assertEquals(FlightColumn.ALL, FlightColumn.decodeSet("   "))
        assertEquals(FlightColumn.ALL, FlightColumn.decodeSet("invalid_col|nope"))
    }

    @Test
    fun `encodeSet and decodeSet roundtrip presets cleanly`() {
        val essentialEncoded = FlightColumn.encodeSet(FlightColumn.ESSENTIAL_PRESET)
        assertEquals(FlightColumn.ESSENTIAL_PRESET, FlightColumn.decodeSet(essentialEncoded))
        assertEquals(9, FlightColumn.ESSENTIAL_PRESET.size)

        val equipmentEncoded = FlightColumn.encodeSet(FlightColumn.EQUIPMENT_PRESET)
        assertEquals(FlightColumn.EQUIPMENT_PRESET, FlightColumn.decodeSet(equipmentEncoded))

        assertEquals(FlightColumn.encodeSet(FlightColumn.ALL), FlightColumn.encodeSet(emptySet()))
    }

    @Test
    fun `toggleColumn enforces at least one column stays selected`() {
        val single = setOf(FlightColumn.VL)
        val afterUncheckLast = FlightColumn.toggleColumn(single, FlightColumn.VL, visible = false)
        assertEquals(single, afterUncheckLast)
        assertTrue(afterUncheckLast.isNotEmpty())

        val added = FlightColumn.toggleColumn(single, FlightColumn.VS, visible = true)
        assertEquals(setOf(FlightColumn.VL, FlightColumn.VS), added)

        val removed = FlightColumn.toggleColumn(added, FlightColumn.VL, visible = false)
        assertEquals(setOf(FlightColumn.VS), removed)
    }
}
