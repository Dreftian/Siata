package com.siata.app.feature.flights

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.siata.app.core.datastore.FlightColumn
import com.siata.app.core.datastore.FlightViewMode
import com.siata.app.core.model.ItinerarioListadoGenericoBe
import com.siata.app.core.model.ServIndiPizarraBe
import com.siata.app.core.model.formatMsJsonDate
import com.siata.app.core.model.parseSiataCssColor
import com.siata.app.core.model.stripSiataHtml

enum class FlightArrivalPhase {
    LANDED,
    INCOMING_SOON,
    PENDING_ARRIVAL,
    DEPARTURE_ONLY,
}

enum class FlightBoardFilter(val label: String) {
    ALL("Todos"),
    ACTIVE("En atención"),
    WITH_LEADER("Con Líder"),
    GPU_ACU("GPU / ACU"),
    WITH_OBS("Con Obs"),
}

@Immutable
data class ServerOption<T>(
    val value: T,
    val label: String,
)

object FlightFilterCatalog {
    val intervalos = listOf(
        ServerOption("1", "-3/+6 HRS"),
        ServerOption("2", "Por Día"),
    )
    val fuselajes = listOf(
        ServerOption(0, "Todos"),
        ServerOption(1, "Ancho"),
        ServerOption(2, "Angosto"),
    )
    val tipos = listOf(
        ServerOption(-1, "Todos"),
        ServerOption(1, "Nac"),
        ServerOption(0, "Inter"),
    )
}

sealed interface FlightsAction {
    data class SelectIntervalo(val intervalo: String) : FlightsAction
    data class SelectZona(val idZona: Int) : FlightsAction
    data class SelectFuselaje(val idFuse: Int) : FlightsAction
    data class SelectTipo(val tipo: Int) : FlightsAction
    data class SelectGrupo(val idClieGrpo: Int) : FlightsAction
    data class SelectCliente(val idClie: Int) : FlightsAction
    data object ResetServerFilters : FlightsAction
    data object OpenFiltersSheet : FlightsAction
    data object DismissFiltersSheet : FlightsAction
    data object OpenRemolquesSheet : FlightsAction
    data object DismissRemolquesSheet : FlightsAction
    data object RefreshRemolques : FlightsAction
    data class UpdateRemolquesSearch(val query: String) : FlightsAction
    data class SetFlightViewMode(val mode: FlightViewMode) : FlightsAction
    data object ToggleHideLanded : FlightsAction
    data object ToggleHideIncomingSoon : FlightsAction
    data object ToggleHidePendingArrival : FlightsAction
    data class ToggleFlightColumn(val column: FlightColumn) : FlightsAction
    data class SetVisibleFlightColumns(val columns: Set<FlightColumn>) : FlightsAction
    data object OpenColumnsSheet : FlightsAction
    data object DismissColumnsSheet : FlightsAction
    data class OpenFlightDetail(val flightKey: String) : FlightsAction
    data object DismissFlightDetail : FlightsAction
}

@Immutable
data class FlightItemUi(
    val uniqueKey: String,
    val idItin: Int,
    val vueloLl: String,
    val vueloSl: String,
    val flightDisplay: String,
    val airlineName: String,
    val origen: String,
    val destino: String,
    val origenTooltip: String,
    val destinoTooltip: String,
    val aeronave: String,
    val matricula: String,
    val matriculaTooltip: String,
    val eta: String,
    val etd: String,
    val ata: String,
    val atd: String,
    val etaTooltip: String,
    val etdTooltip: String,
    val pl: String,
    val ps: String,
    val plTooltip: String,
    val psTooltip: String,
    val lider: String,
    val liderTooltip: String,
    val gpuText: String,
    val acuText: String,
    val apuText: String,
    val gpuTooltip: String,
    val acuTooltip: String,
    val hasGpu: Boolean,
    val hasAcu: Boolean,
    val hasApu: Boolean,
    val obsBadge: String,
    val deObse: String,
    val hasObs: Boolean,
    val tiAten: String,
    val tiAtenLabel: String,
    val upd: String,
    val estado: Int,
    val estadoText: String,
    val estadoAtencion: Int,
    val tipoFuselaje: String,
    val remo: String,
    val isActive: Boolean,
    val hasAlert: Boolean,
    val rowColor: Color?,
    val etaColor: Color?,
    val etdColor: Color?,
    val liderColor: Color?,
    val gpuColor: Color?,
    val acuColor: Color?,
    val etaIsAlert: Boolean,
    val etdIsAlert: Boolean,
    val liderIsAlert: Boolean,
    val gpuIsAlert: Boolean,
    val acuIsAlert: Boolean,
    val arrivalPhase: FlightArrivalPhase,
    val searchBlob: String,
)

@Immutable
data class RemolqueItemUi(
    val uniqueKey: String,
    val idSrvIndi: Int,
    val vuelo: String,
    val matricula: String,
    val aeronave: String,
    val tipoSolicitud: String,
    val responsable: String,
    val peaOrigen: String,
    val peaDestin: String,
    val fechaProg: String,
    val etaX: String,
    val etdX: String,
    val fechaReal: String,
    val estadoLabel: String,
    val estadoActividad: String,
    val coRsir: String,
    val tiAten: String,
    val isConfirmado: Boolean,
    val isDemorado: Boolean,
    val searchBlob: String,
)

fun ItinerarioListadoGenericoBe.toFlightItemUi(index: Int): FlightItemUi {
    val cleanVueloLl = vueloLl.stripSiataHtml()
    val cleanVueloSl = vueloSl.stripSiataHtml()
    val displayFlight = when {
        cleanVueloLl.isNotEmpty() && cleanVueloSl.isNotEmpty() -> {
            if (cleanVueloLl.equals(cleanVueloSl, ignoreCase = true)) cleanVueloLl
            else "$cleanVueloLl / $cleanVueloSl"
        }
        cleanVueloLl.isNotEmpty() -> cleanVueloLl
        cleanVueloSl.isNotEmpty() -> cleanVueloSl
        else -> "ITIN-$idItin"
    }

    val cleanOrigen = (origen ?: vuelOrg).stripSiataHtml().ifEmpty { "---" }
    val cleanDestino = (destino ?: vuelDes).stripSiataHtml().ifEmpty { "---" }
    val cleanAeronave = collapseDuplicateSlashPair((fuselaje ?: aeronave).stripSiataHtml())
    val cleanMatricula = collapseDuplicateSlashPair((matricula ?: mtricula).stripSiataHtml())
    val cleanEta = (etaText ?: eta).stripSiataHtml().ifEmpty { "--" }
    val cleanEtd = (etdText ?: etd).stripSiataHtml().ifEmpty { "--" }
    val cleanAta = ata.stripSiataHtml()
    val cleanAtd = atd.stripSiataHtml()
    val cleanPl = (pl ?: peal).stripSiataHtml().ifEmpty { "--" }
    val cleanPs = (ps ?: peas).stripSiataHtml().ifEmpty { "--" }
    val cleanLider = (liderText ?: lider).stripSiataHtml()

    val cleanGpu = gpu.stripSiataHtml()
    val cleanAcu = acu.stripSiataHtml()
    val cleanApu = apu.stripSiataHtml()
    val parsedGpuColor = gpuTextStyle.parseSiataCssColor()
    val parsedAcuColor = acuTextStyle.parseSiataCssColor()

    val hasGpuFlag = isServiceActive(cleanGpu) || parsedGpuColor != null
    val hasAcuFlag = stAcu || isServiceActive(cleanAcu) || parsedAcuColor != null
    val hasApuFlag = stApu || isServiceActive(cleanApu)

    val cleanObsBadge = obs.stripSiataHtml()
    val cleanDeObse = deObse.stripSiataHtml()
    val hasObsFlag = cleanObsBadge.isNotEmpty() || cleanDeObse.isNotEmpty()

    val parsedRowColor = styleRow.parseSiataCssColor(preferBackground = true)
    val parsedEtaColor = etaTextStyle.parseSiataCssColor()
    val parsedEtdColor = etdTextStyle.parseSiataCssColor()
    val parsedLiderColor = liderTextStyle.parseSiataCssColor()

    val cleanEstadoText = estadoText.stripSiataHtml().trim()
    val normalizedStyleRow = styleRow?.trim()?.uppercase().orEmpty()
    val hasArrival = cleanVueloLl.isNotEmpty() || (cleanEta.isNotEmpty() && cleanEta != "--")
    val hasAta = cleanAta.isNotEmpty() && cleanAta != "--" && cleanAta != "-"
    val isPendingStyleRow = parsedRowColor == Color(0xFFF0F0F0) ||
        parsedRowColor == Color(0xFFC9C9C9) ||
        normalizedStyleRow == "#F0F0F0" ||
        normalizedStyleRow == "#C9C9C9"
    val arrivalPhase = when {
        !hasArrival -> FlightArrivalPhase.DEPARTURE_ONLY
        hasAta -> FlightArrivalPhase.LANDED
        cleanEstadoText == "4" || isPendingStyleRow -> FlightArrivalPhase.PENDING_ARRIVAL
        else -> FlightArrivalPhase.INCOMING_SOON
    }

    val activeFlag = estadoAtencion > 0 ||
        (cleanAta.isNotEmpty() && cleanAtd.isEmpty()) ||
        (itinPasado == 0 && cleanAtd.isEmpty() && cleanLider.isNotEmpty())

    val alertFlag = hasObsFlag ||
        parsedEtaColor != null ||
        parsedEtdColor != null ||
        parsedLiderColor != null ||
        parsedGpuColor != null ||
        parsedAcuColor != null

    val cleanAirline = deClie.stripSiataHtml()
    val cleanPeal = peal.stripSiataHtml()
    val cleanPeas = peas.stripSiataHtml()
    val cleanMatTooltip = matriculaTooltip.stripSiataHtml()
    val cleanLiderTooltip = liderTextTooltip.stripSiataHtml()
    val cleanTiAten = tiAten.stripSiataHtml()
    val spelledTiAten = formatTiAtenLabel(cleanTiAten)

    val searchTokens = listOf(
        cleanVueloLl,
        cleanVueloSl,
        cleanVueloLl.replace(" ", ""),
        cleanVueloSl.replace(" ", ""),
        cleanAeronave,
        cleanMatricula,
        cleanMatTooltip,
        cleanOrigen,
        cleanDestino,
        cleanPl,
        cleanPs,
        cleanPeal,
        cleanPeas,
        cleanLider,
        cleanLiderTooltip,
        cleanAirline,
        cleanDeObse,
        spelledTiAten,
    ).filter { it.isNotEmpty() }.joinToString(" ").lowercase()

    return FlightItemUi(
        uniqueKey = "${idItin}_${idItinVuel}_$index",
        idItin = idItin,
        vueloLl = cleanVueloLl,
        vueloSl = cleanVueloSl,
        flightDisplay = displayFlight,
        airlineName = cleanAirline,
        origen = cleanOrigen,
        destino = cleanDestino,
        origenTooltip = origenTooltip.stripSiataHtml(),
        destinoTooltip = destinoTooltip.stripSiataHtml(),
        aeronave = cleanAeronave,
        matricula = cleanMatricula,
        matriculaTooltip = cleanMatTooltip,
        eta = cleanEta,
        etd = cleanEtd,
        ata = cleanAta,
        atd = cleanAtd,
        etaTooltip = etaTextTooltip.stripSiataHtml(),
        etdTooltip = etdTextTooltip.stripSiataHtml(),
        pl = cleanPl,
        ps = cleanPs,
        plTooltip = plTooltip.stripSiataHtml(),
        psTooltip = psTooltip.stripSiataHtml(),
        lider = cleanLider,
        liderTooltip = cleanLiderTooltip,
        gpuText = cleanGpu,
        acuText = cleanAcu,
        apuText = cleanApu,
        gpuTooltip = gpuTooltip.stripSiataHtml(),
        acuTooltip = acuTooltip.stripSiataHtml(),
        hasGpu = hasGpuFlag,
        hasAcu = hasAcuFlag,
        hasApu = hasApuFlag,
        obsBadge = cleanObsBadge,
        deObse = cleanDeObse,
        hasObs = hasObsFlag,
        tiAten = cleanTiAten,
        tiAtenLabel = spelledTiAten,
        upd = (upd ?: upd1).stripSiataHtml(),
        estado = estado,
        estadoText = estadoText.stripSiataHtml(),
        estadoAtencion = estadoAtencion,
        tipoFuselaje = tipoFuselaje.stripSiataHtml(),
        remo = remo.stripSiataHtml(),
        isActive = activeFlag,
        hasAlert = alertFlag,
        rowColor = parsedRowColor,
        etaColor = parsedEtaColor,
        etdColor = parsedEtdColor,
        liderColor = parsedLiderColor,
        gpuColor = parsedGpuColor,
        acuColor = parsedAcuColor,
        etaIsAlert = isAlertRedColor(parsedEtaColor),
        etdIsAlert = isAlertRedColor(parsedEtdColor),
        liderIsAlert = isAlertRedColor(parsedLiderColor),
        gpuIsAlert = isAlertRedColor(parsedGpuColor),
        acuIsAlert = isAlertRedColor(parsedAcuColor),
        arrivalPhase = arrivalPhase,
        searchBlob = searchTokens,
    )
}

fun ServIndiPizarraBe.toRemolqueItemUi(index: Int): RemolqueItemUi {
    val cleanVuelo = vuelo.stripSiataHtml().ifEmpty { "SERV-$idSrvIndi" }
    val cleanMatri = deMatri.stripSiataHtml()
    val cleanNave = deNave.stripSiataHtml()
    val cleanTipo = (deTipoSolicitud ?: deTipoSolRpt).stripSiataHtml()
    val cleanResp = (deResponsable ?: deResponsableRpt).stripSiataHtml()
    val cleanOrigen = peaOrigen.stripSiataHtml().ifEmpty { "--" }
    val cleanDestin = peaDestin.stripSiataHtml().ifEmpty { "--" }
    val cleanFechaProg = deFecProg.stripSiataHtml().ifEmpty { fecProg.formatMsJsonDate() }
    val cleanEtaX = feEtax.stripSiataHtml()
    val cleanEtdX = feEtdx.stripSiataHtml()
    val cleanFechaReal = deFeRealRemol.stripSiataHtml()
    val cleanEstado = deStServAct.stripSiataHtml().ifEmpty { estadoActividad.stripSiataHtml() }
    val cleanCoRsir = coRsir.stripSiataHtml()

    val searchTokens = listOf(
        cleanVuelo,
        cleanVuelo.replace(" ", ""),
        cleanMatri,
        cleanNave,
        cleanTipo,
        cleanResp,
        cleanOrigen,
        cleanDestin,
        cleanCoRsir,
        cleanEstado,
    ).filter { it.isNotEmpty() }.joinToString(" ").lowercase()

    return RemolqueItemUi(
        uniqueKey = "${idSrvIndi}_${idSrvIndiPers}_$index",
        idSrvIndi = idSrvIndi,
        vuelo = cleanVuelo,
        matricula = cleanMatri,
        aeronave = cleanNave,
        tipoSolicitud = cleanTipo,
        responsable = cleanResp,
        peaOrigen = cleanOrigen,
        peaDestin = cleanDestin,
        fechaProg = cleanFechaProg,
        etaX = cleanEtaX,
        etdX = cleanEtdX,
        fechaReal = cleanFechaReal,
        estadoLabel = cleanEstado,
        estadoActividad = estadoActividad.stripSiataHtml(),
        coRsir = cleanCoRsir,
        tiAten = tiAten.stripSiataHtml(),
        isConfirmado = stConfirm == 1,
        isDemorado = stDemorado > 0,
        searchBlob = searchTokens,
    )
}

private fun isAlertRedColor(color: Color?): Boolean =
    color != null && color.red > 0.55f && color.green < 0.28f && color.blue < 0.28f

private fun formatTiAtenLabel(code: String): String = when (code.uppercase()) {
    "" -> ""
    "T" -> "T · Tránsito"
    "O" -> "O · Origen"
    "D" -> "D · Destino"
    "E" -> "E · Escala"
    "R" -> "R · Remolque"
    "P" -> "P · Pernocte"
    else -> code
}

private fun isServiceActive(value: String): Boolean {
    if (value.isEmpty()) return false
    val upper = value.uppercase()
    return upper != "NO" && upper != "0" && upper != "--" && upper != "-"
}

private fun collapseDuplicateSlashPair(value: String): String {
    if (value.isEmpty() || !value.contains('/')) return value
    val parts = value.split('/').map { it.trim() }.filter { it.isNotEmpty() }
    return when {
        parts.isEmpty() -> ""
        parts.size == 2 && parts[0].equals(parts[1], ignoreCase = true) -> parts[0]
        else -> parts.joinToString(" / ")
    }
}
