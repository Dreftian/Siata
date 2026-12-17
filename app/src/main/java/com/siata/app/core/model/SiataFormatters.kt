package com.siata.app.core.model

import androidx.compose.ui.graphics.Color
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private val HTML_TAG_REGEX = Regex("<[^>]*>")
private val MULTI_SPACE_REGEX = Regex("\\s+")
private val HEX_COLOR_REGEX = Regex("#([0-9a-fA-F]{6}|[0-9a-fA-F]{3})")
private val BG_COLOR_CSS_REGEX = Regex("""['"]?background-color['"]?\s*:\s*['"]?([^'";}\s]+)['"]?""", RegexOption.IGNORE_CASE)
private val FG_COLOR_CSS_REGEX = Regex("""(?:^|[{;\s,])['"]?color['"]?\s*:\s*['"]?([^'";}\s]+)['"]?""", RegexOption.IGNORE_CASE)
private val MS_DATE_REGEX = Regex("""/Date\((-?\d+)(?:[+-]\d{4})?\)/""")

/**
 * Strips inline HTML tags (`<b>`, `<u>`, `<span ...>`, `<a ...>`) and collapses extra spaces
 * emitted by Siata ASMX display fields such as `FUSELAJE`, `ETA_TEXT`, `LIDER_TEXT`, and `VUELOLL`.
 */
fun String?.stripSiataHtml(): String {
    if (this.isNullOrBlank()) return ""
    return this
        .replace(HTML_TAG_REGEX, " ")
        .replace("&nbsp;", " ", ignoreCase = true)
        .replace("&amp;", "&", ignoreCase = true)
        .replace("&lt;", "<", ignoreCase = true)
        .replace("&gt;", ">", ignoreCase = true)
        .replace(MULTI_SPACE_REGEX, " ")
        .trim()
}

/**
 * Parses Siata color values which may arrive as bare hex (`#8FB3D3`, `#CC0000`)
 * or inline CSS snippets (`{ 'color': '#CC0000', 'cursor':'pointer' }`,
 * `{ "background-color":"green", "color":"green" }`).
 */
fun String?.parseSiataCssColor(preferBackground: Boolean = false): Color? {
    val raw = this?.trim()?.takeIf { it.isNotEmpty() } ?: return null
    if (!raw.contains('{') && !raw.contains(':')) {
        parseColorToken(raw)?.let { return it }
    }
    if (preferBackground) {
        BG_COLOR_CSS_REGEX.find(raw)?.groupValues?.getOrNull(1)?.let { token ->
            parseColorToken(token)?.let { return it }
        }
    }
    FG_COLOR_CSS_REGEX.find(raw)?.groupValues?.getOrNull(1)?.let { token ->
        parseColorToken(token)?.let { return it }
    }
    BG_COLOR_CSS_REGEX.find(raw)?.groupValues?.getOrNull(1)?.let { token ->
        parseColorToken(token)?.let { return it }
    }
    HEX_COLOR_REGEX.find(raw)?.value?.let { hex ->
        return parseColorToken(hex)
    }
    return null
}

private fun parseColorToken(token: String): Color? {
    val clean = token.trim().lowercase()
    if (clean.startsWith("#")) {
        val hex = clean.removePrefix("#")
        return when (hex.length) {
            6 -> hex.toLongOrNull(16)?.let { Color(0xFF000000L or it) }
            3 -> {
                val expanded = buildString {
                    hex.forEach { ch -> append(ch).append(ch) }
                }
                expanded.toLongOrNull(16)?.let { Color(0xFF000000L or it) }
            }
            else -> null
        }
    }
    return when (clean) {
        "green" -> Color(0xFF16A34A)
        "limegreen" -> Color(0xFF32CD32)
        "red" -> Color(0xFFDC2626)
        "crimson" -> Color(0xFFDC143C)
        "yellow" -> Color(0xFFEAB308)
        "gold" -> Color(0xFFFFD700)
        "orange" -> Color(0xFFF97316)
        "blue" -> Color(0xFF2563EB)
        "dodgerblue" -> Color(0xFF1E90FF)
        "gray", "grey" -> Color(0xFF64748B)
        "white" -> Color(0xFFFFFFFF)
        "black" -> Color(0xFF000000)
        else -> null
    }
}

/**
 * Parses ASP.NET Microsoft JSON date format `"/Date(1797296400000)/"` into epoch milliseconds.
 */
fun String?.parseMsJsonDateMillis(): Long? {
    val raw = this?.trim()?.takeIf { it.isNotEmpty() } ?: return null
    return MS_DATE_REGEX.find(raw)?.groupValues?.getOrNull(1)?.toLongOrNull()
}

fun String?.formatMsJsonDate(pattern: String = "dd/MM/yyyy HH:mm"): String {
    val millis = parseMsJsonDateMillis() ?: return this?.trim().orEmpty()
    return runCatching {
        Instant.ofEpochMilli(millis)
            .atZone(ZoneId.systemDefault())
            .format(DateTimeFormatter.ofPattern(pattern))
    }.getOrDefault("")
}
