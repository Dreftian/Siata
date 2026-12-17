package com.siata.app.feature.flights

import com.siata.app.core.model.ItinerarioListadoGenericoBe
import org.junit.Assert.assertEquals
import org.junit.Test

class FlightArrivalPhaseTest {

    @Test
    fun `flight with ATA recorded maps to LANDED`() {
        val item = ItinerarioListadoGenericoBe(
            idItin = 2989110,
            tiAten = "T",
            vueloLl = "CPM       8838",
            vueloSl = "CPM       8837",
            eta = "1600",
            etaText = "<u>1600</u>",
            ata = "1618",
            etd = "1645",
            estadoText = "0",
            styleRow = "#8FB3D3",
        )

        val ui = item.toFlightItemUi(0)

        assertEquals(FlightArrivalPhase.LANDED, ui.arrivalPhase)
    }

    @Test
    fun `flight with arrival ESTADO 3 and 9DCEFF without ATA maps to INCOMING_SOON`() {
        val item = ItinerarioListadoGenericoBe(
            idItin = 2989111,
            tiAten = "T",
            vueloLl = "LA        2045",
            vueloSl = "LA        2046",
            eta = "1730",
            etaText = "1730",
            ata = null,
            etd = "1825",
            estadoText = "3",
            styleRow = "#9DCEFF",
        )

        val ui = item.toFlightItemUi(1)

        assertEquals(FlightArrivalPhase.INCOMING_SOON, ui.arrivalPhase)
    }

    @Test
    fun `flight with ESTADO 4 or C9C9C9 or F0F0F0 without ATA maps to PENDING_ARRIVAL`() {
        val pendingEstado4 = ItinerarioListadoGenericoBe(
            idItin = 2989112,
            tiAten = "T",
            vueloLl = "LP        2210",
            eta = "2145",
            ata = "",
            estadoText = "4",
            styleRow = "#C9C9C9",
        )
        val pendingF0F0F0 = ItinerarioListadoGenericoBe(
            idItin = 2989113,
            tiAten = "T",
            vueloLl = "H8        5120",
            eta = "2215",
            ata = null,
            estadoText = "0",
            styleRow = "#f0f0f0",
        )

        assertEquals(FlightArrivalPhase.PENDING_ARRIVAL, pendingEstado4.toFlightItemUi(0).arrivalPhase)
        assertEquals(FlightArrivalPhase.PENDING_ARRIVAL, pendingF0F0F0.toFlightItemUi(1).arrivalPhase)
    }

    @Test
    fun `origin departure flight without VUELOLL and ETA maps to DEPARTURE_ONLY`() {
        val departureOnly = ItinerarioListadoGenericoBe(
            idItin = 2989114,
            tiAten = "O",
            vueloLl = null,
            vueloSl = "LP        2021",
            eta = null,
            etaText = "--",
            ata = null,
            etd = "1600",
            etdText = "1600",
            estadoText = "3",
            styleRow = "#A5DE81",
        )

        val ui = departureOnly.toFlightItemUi(0)

        assertEquals(FlightArrivalPhase.DEPARTURE_ONLY, ui.arrivalPhase)
    }
}
