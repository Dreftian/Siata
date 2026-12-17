package com.siata.app.feature.proveo

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.siata.app.core.datastore.ProveoMapMode
import com.siata.app.core.datastore.ProveoTileLayer
import com.siata.app.core.designsystem.SiataText
import com.siata.app.core.designsystem.SiataTheme
import com.siata.app.core.model.ProveoArea
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.Collections
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.PI
import kotlin.math.atan
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.hypot
import kotlin.math.ln
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sinh

private const val MIN_MAP_ZOOM = 3.0f
private const val MAX_MAP_ZOOM = 19.0f
private const val TILE_CACHE_KB = 24 * 1024

class ProveoTileLoader(
    private val okHttpClient: OkHttpClient,
) {
    private val cache = object : LruCache<String, Bitmap>(TILE_CACHE_KB) {
        override fun sizeOf(key: String, value: Bitmap): Int =
            (value.byteCount / 1024).coerceAtLeast(1)
    }

    private val inFlight: MutableSet<String> = Collections.newSetFromMap(ConcurrentHashMap())
    private val semaphore = Semaphore(permits = 6)

    fun getCached(layer: ProveoTileLayer, z: Int, x: Int, y: Int): Bitmap? =
        cache.get(tileKey(layer, z, x, y))

    fun isInFlight(layer: ProveoTileLayer, z: Int, x: Int, y: Int): Boolean =
        inFlight.contains(tileKey(layer, z, x, y))

    suspend fun loadTile(layer: ProveoTileLayer, z: Int, x: Int, y: Int): Boolean {
        val key = tileKey(layer, z, x, y)
        if (cache.get(key) != null) return false
        if (!inFlight.add(key)) return false

        return try {
            semaphore.withPermit {
                val url = when (layer) {
                    ProveoTileLayer.STREET -> "https://tile.openstreetmap.org/$z/$x/$y.png"
                    ProveoTileLayer.SATELLITE -> "https://mt0.google.com/vt/lyrs=s&hl=en&x=$x&y=$y&z=$z"
                }
                val bitmap = withContext(Dispatchers.IO) {
                    val req = Request.Builder()
                        .url(url)
                        .header("User-Agent", "SiataApp/1.0")
                        .get()
                        .build()
                    runCatching {
                        okHttpClient.newCall(req).execute().use { resp ->
                            if (!resp.isSuccessful) return@use null
                            val bytes = resp.body?.bytes() ?: return@use null
                            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                        }
                    }.getOrNull()
                }
                if (bitmap != null) {
                    cache.put(key, bitmap)
                    true
                } else {
                    false
                }
            }
        } finally {
            inFlight.remove(key)
        }
    }

    private fun tileKey(layer: ProveoTileLayer, z: Int, x: Int, y: Int): String =
        "${layer.storageKey}/$z/$x/$y"
}

internal object WebMercator {
    private const val MAX_LAT = 85.05112878

    fun lonToNormX(lonDeg: Double): Double = ((lonDeg + 180.0) / 360.0).coerceIn(0.0, 1.0)

    fun latToNormY(latDeg: Double): Double {
        val clamped = latDeg.coerceIn(-MAX_LAT, MAX_LAT)
        val rad = Math.toRadians(clamped)
        val s = sin(rad)
        return (0.5 - ln((1.0 + s) / (1.0 - s)) / (4.0 * PI)).coerceIn(0.0, 1.0)
    }

    fun normXToLon(normX: Double): Double {
        val wrapped = ((normX % 1.0) + 1.0) % 1.0
        return wrapped * 360.0 - 180.0
    }

    fun normYToLat(normY: Double): Double {
        val clamped = normY.coerceIn(0.0001, 0.9999)
        val n = PI - 2.0 * PI * clamped
        return Math.toDegrees(atan(sinh(n))).coerceIn(-MAX_LAT, MAX_LAT)
    }
}

@Composable
fun ProveoMapCanvas(
    units: List<ProveoUnitUi>,
    areas: List<ProveoArea>,
    selectedUnitId: Int?,
    mapMode: ProveoMapMode,
    tileLayer: ProveoTileLayer,
    cameraTarget: ProveoCameraTarget,
    wsConnected: Boolean,
    wsStatusDetail: String,
    isRefreshing: Boolean,
    plottedCount: Int,
    totalCount: Int,
    okHttpClient: OkHttpClient,
    onSelectUnit: (Int) -> Unit,
    onCenterLim: () -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = SiataTheme.colors
    val animationsEnabled = SiataTheme.animationsEnabled
    val density = LocalDensity.current
    val tileSizePx = with(density) { 256.dp.toPx().toDouble() }
    val touchRadiusPx = with(density) { 28.dp.toPx() }
    val textMeasurer = rememberTextMeasurer()
    val scope = rememberCoroutineScope()

    val tileLoader = remember(okHttpClient) { ProveoTileLoader(okHttpClient) }
    var tileRevision by remember { mutableIntStateOf(0) }

    var centerLat by remember { mutableStateOf(cameraTarget.lat) }
    var centerLon by remember { mutableStateOf(cameraTarget.lon) }
    var zoom by remember { mutableStateOf(cameraTarget.zoom) }
    var canvasSize by remember { mutableStateOf(IntSize.Zero) }

    LaunchedEffect(cameraTarget.requestId) {
        if (cameraTarget.requestId == 0L) return@LaunchedEffect
        if (!animationsEnabled) {
            centerLat = cameraTarget.lat
            centerLon = cameraTarget.lon
            zoom = cameraTarget.zoom.coerceIn(MIN_MAP_ZOOM, MAX_MAP_ZOOM)
            return@LaunchedEffect
        }
        val startLat = centerLat
        val startLon = centerLon
        val startZoom = zoom
        val endZoom = cameraTarget.zoom.coerceIn(MIN_MAP_ZOOM, MAX_MAP_ZOOM)
        val anim = Animatable(0f)
        anim.animateTo(1f, tween(durationMillis = 360)) {
            val t = value.toDouble()
            centerLat = startLat + (cameraTarget.lat - startLat) * t
            centerLon = startLon + (cameraTarget.lon - startLon) * t
            zoom = startZoom + (endZoom - startZoom) * value
        }
    }

    val latestUnits by rememberUpdatedState(units)
    val latestCenterLat by rememberUpdatedState(centerLat)
    val latestCenterLon by rememberUpdatedState(centerLon)
    val latestZoom by rememberUpdatedState(zoom)
    val latestCanvasSize by rememberUpdatedState(canvasSize)
    val latestOnSelectUnit by rememberUpdatedState(onSelectUnit)

    // Pre-sort area polygons once per area list change
    val sortedAreaPolygons = remember(areas) {
        areas.mapNotNull { area ->
            val pts = area.areaPoints.sortedBy { it.point }
            if (pts.size < 3) null else area to pts
        }
    }

    // Trigger async tile loads whenever viewport or layer changes
    val tileZoom = floor(zoom).toInt().coerceIn(2, 19)
    val numTiles = 1 shl tileZoom
    val worldScale = tileSizePx * 2.0.pow(zoom.toDouble())
    val centerNormX = WebMercator.lonToNormX(centerLon)
    val centerNormY = WebMercator.latToNormY(centerLat)

    val halfW = canvasSize.width / 2.0
    val halfH = canvasSize.height / 2.0
    val minTx = floor((centerNormX - halfW / worldScale) * numTiles).toInt()
    val maxTx = floor((centerNormX + halfW / worldScale) * numTiles).toInt()
    val minTy = floor((centerNormY - halfH / worldScale) * numTiles).toInt().coerceIn(0, numTiles - 1)
    val maxTy = floor((centerNormY + halfH / worldScale) * numTiles).toInt().coerceIn(0, numTiles - 1)

    LaunchedEffect(tileLayer, tileZoom, minTx, maxTx, minTy, maxTy, canvasSize) {
        if (canvasSize.width <= 0 || canvasSize.height <= 0) return@LaunchedEffect
        for (ty in minTy..maxTy) {
            for (txRaw in minTx..maxTx) {
                val tx = ((txRaw % numTiles) + numTiles) % numTiles
                if (tileLoader.getCached(tileLayer, tileZoom, tx, ty) == null &&
                    !tileLoader.isInFlight(tileLayer, tileZoom, tx, ty)
                ) {
                    launch {
                        val loaded = tileLoader.loadTile(tileLayer, tileZoom, tx, ty)
                        if (loaded) {
                            tileRevision++
                        }
                    }
                }
            }
        }
    }

    val labelStyle = remember {
        TextStyle(
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            fontFeatureSettings = "tnum",
        )
    }
    val areaLabelStyle = remember {
        TextStyle(
            fontSize = 9.5.sp,
            fontWeight = FontWeight.SemiBold,
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .clipToBounds()
            .background(if (tileLayer == ProveoTileLayer.SATELLITE) Color(0xFF0A141D) else Color(0xFFDDE4EC)),
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .clipToBounds()
                .onSizeChanged { canvasSize = it }
                .pointerInput(Unit) {
                    detectTransformGestures { centroid, pan, zoomChange, _ ->
                        val w = latestCanvasSize.width.toDouble()
                        val h = latestCanvasSize.height.toDouble()
                        if (w <= 0.0 || h <= 0.0) return@detectTransformGestures

                        val oldZoom = latestZoom
                        val zoomDelta = if (zoomChange != 1f && zoomChange > 0f) {
                            (ln(zoomChange.toDouble()) / ln(2.0)).toFloat()
                        } else {
                            0f
                        }
                        val newZoom = (oldZoom + zoomDelta).coerceIn(MIN_MAP_ZOOM, MAX_MAP_ZOOM)

                        val oldScale = tileSizePx * 2.0.pow(oldZoom.toDouble())
                        val newScale = tileSizePx * 2.0.pow(newZoom.toDouble())

                        val curNormX = WebMercator.lonToNormX(latestCenterLon)
                        val curNormY = WebMercator.latToNormY(latestCenterLat)

                        // Anchor zoom at pinch centroid, then apply pan
                        val centroidNormX = curNormX + (centroid.x - w * 0.5) / oldScale
                        val centroidNormY = curNormY + (centroid.y - h * 0.5) / oldScale

                        val nextNormX = centroidNormX - (centroid.x - w * 0.5 + pan.x) / newScale
                        val nextNormY = centroidNormY - (centroid.y - h * 0.5 + pan.y) / newScale

                        centerLon = WebMercator.normXToLon(nextNormX)
                        centerLat = WebMercator.normYToLat(nextNormY)
                        zoom = newZoom
                    }
                }
                .pointerInput(Unit) {
                    detectTapGestures { tapOffset ->
                        val w = latestCanvasSize.width.toDouble()
                        val h = latestCanvasSize.height.toDouble()
                        if (w <= 0.0 || h <= 0.0) return@detectTapGestures

                        val scale = tileSizePx * 2.0.pow(latestZoom.toDouble())
                        val cNormX = WebMercator.lonToNormX(latestCenterLon)
                        val cNormY = WebMercator.latToNormY(latestCenterLat)

                        var bestUnit: ProveoUnitUi? = null
                        var bestDist = touchRadiusPx

                        latestUnits.forEach { unit ->
                            if (!unit.hasValidGps) return@forEach
                            val sx = (w * 0.5 + (WebMercator.lonToNormX(unit.lonDeg) - cNormX) * scale).toFloat()
                            val sy = (h * 0.5 + (WebMercator.latToNormY(unit.latDeg) - cNormY) * scale).toFloat()
                            val dist = hypot(tapOffset.x - sx, tapOffset.y - sy)
                            if (dist <= bestDist) {
                                bestDist = dist
                                bestUnit = unit
                            }
                        }

                        bestUnit?.let { latestOnSelectUnit(it.unitId) }
                    }
                },
        ) {
            // Read tileRevision so Canvas redraws as tiles decode
            @Suppress("UNUSED_VARIABLE")
            val rev = tileRevision

            val w = size.width.toDouble()
            val h = size.height.toDouble()
            if (w <= 0.0 || h <= 0.0) return@Canvas

            clipRect {
            val curScale = tileSizePx * 2.0.pow(zoom.toDouble())
            val cNormX = WebMercator.lonToNormX(centerLon)
            val cNormY = WebMercator.latToNormY(centerLat)
            val tileSpan = curScale / numTiles

            // 1. Draw XYZ Raster Tiles (with parent-tile fallback for seamless zoom/pan)
            for (ty in minTy..maxTy) {
                for (txRaw in minTx..maxTx) {
                    val tx = ((txRaw % numTiles) + numTiles) % numTiles
                    val leftD = w * 0.5 + ((txRaw.toDouble() / numTiles) - cNormX) * curScale
                    val topD = h * 0.5 + ((ty.toDouble() / numTiles) - cNormY) * curScale
                    val leftI = floor(leftD).roundToInt()
                    val topI = floor(topD).roundToInt()
                    val rightI = ceil(leftD + tileSpan).roundToInt()
                    val bottomI = ceil(topD + tileSpan).roundToInt()
                    val dstOffset = IntOffset(leftI, topI)
                    val dstSize = IntSize((rightI - leftI).coerceAtLeast(1), (bottomI - topI).coerceAtLeast(1))

                    val bmp = tileLoader.getCached(tileLayer, tileZoom, tx, ty)
                    if (bmp != null) {
                        drawImage(
                            image = bmp.asImageBitmap(),
                            dstOffset = dstOffset,
                            dstSize = dstSize,
                        )
                    } else {
                        // Try parent tile fallback (tileZoom - 1)
                        val parentZoom = tileZoom - 1
                        val parentBmp = if (parentZoom >= 2) {
                            tileLoader.getCached(tileLayer, parentZoom, tx shr 1, ty shr 1)
                        } else {
                            null
                        }
                        if (parentBmp != null) {
                            val halfWImg = parentBmp.width / 2
                            val halfHImg = parentBmp.height / 2
                            val srcX = if ((tx and 1) == 1) halfWImg else 0
                            val srcY = if ((ty and 1) == 1) halfHImg else 0
                            drawImage(
                                image = parentBmp.asImageBitmap(),
                                srcOffset = IntOffset(srcX, srcY),
                                srcSize = IntSize(halfWImg, halfHImg),
                                dstOffset = dstOffset,
                                dstSize = dstSize,
                            )
                        } else {
                            drawRect(
                                color = if (tileLayer == ProveoTileLayer.SATELLITE) {
                                    Color(0xFF101D29)
                                } else {
                                    Color(0xFFD5DEE7)
                                },
                                topLeft = Offset(leftI.toFloat(), topI.toFloat()),
                                size = Size(dstSize.width.toFloat(), dstSize.height.toFloat()),
                            )
                        }
                    }
                }
            }

            // 2. Draw LIM Geofence Polygons (Live Map only)
            if (mapMode == ProveoMapMode.LIVE_MAP && sortedAreaPolygons.isNotEmpty()) {
                val polyStrokeColor = if (tileLayer == ProveoTileLayer.SATELLITE) {
                    Color(0xFF38BDF8)
                } else {
                    Color(0xFF0284C7)
                }
                val polyFillColor = polyStrokeColor.copy(alpha = 0.12f)
                val polyStroke = polyStrokeColor.copy(alpha = 0.65f)
                val strokeWidthPx = 1.5.dp.toPx()

                sortedAreaPolygons.forEach { (area, pts) ->
                    val path = Path()
                    var minX = Float.MAX_VALUE
                    var maxX = -Float.MAX_VALUE
                    var minY = Float.MAX_VALUE
                    var maxY = -Float.MAX_VALUE
                    var sumX = 0f
                    var sumY = 0f

                    pts.forEachIndexed { idx, pt ->
                        val sx = (w * 0.5 + (WebMercator.lonToNormX(pt.lonDeg) - cNormX) * curScale).toFloat()
                        val sy = (h * 0.5 + (WebMercator.latToNormY(pt.latDeg) - cNormY) * curScale).toFloat()
                        if (idx == 0) path.moveTo(sx, sy) else path.lineTo(sx, sy)
                        if (sx < minX) minX = sx
                        if (sx > maxX) maxX = sx
                        if (sy < minY) minY = sy
                        if (sy > maxY) maxY = sy
                        sumX += sx
                        sumY += sy
                    }
                    path.close()

                    if (maxX >= -40f && minX <= size.width + 40f && maxY >= -40f && minY <= size.height + 40f) {
                        drawPath(path = path, color = polyFillColor)
                        drawPath(
                            path = path,
                            color = polyStroke,
                            style = Stroke(width = strokeWidthPx, cap = StrokeCap.Round, join = StrokeJoin.Round),
                        )

                        if (zoom >= 14.8f && (maxX - minX) >= 48f && area.areaName.isNotBlank()) {
                            val cx = sumX / pts.size
                            val cy = sumY / pts.size
                            val measured = textMeasurer.measure(
                                text = area.areaName,
                                style = areaLabelStyle,
                            )
                            val labelTopLeft = Offset(
                                x = cx - measured.size.width / 2f,
                                y = cy - measured.size.height / 2f,
                            )
                            drawRoundRect(
                                color = Color(0xAA0B1218),
                                topLeft = Offset(labelTopLeft.x - 4f, labelTopLeft.y - 2f),
                                size = Size(measured.size.width + 8f, measured.size.height + 4f),
                                cornerRadius = CornerRadius(4f, 4f),
                            )
                            drawText(
                                textLayoutResult = measured,
                                color = Color(0xFFE0F2FE),
                                topLeft = labelTopLeft,
                            )
                        }
                    }
                }
            }

            // 3. Draw LIM Airport Reference Crosshair (subtle)
            val limX = (w * 0.5 + (WebMercator.lonToNormX(LIM_LON) - cNormX) * curScale).toFloat()
            val limY = (h * 0.5 + (WebMercator.latToNormY(LIM_LAT) - cNormY) * curScale).toFloat()
            if (limX in -40f..(size.width + 40f) && limY in -40f..(size.height + 40f)) {
                val crossR = 7.dp.toPx()
                val crossColor = Color(0x99FFFFFF)
                drawLine(crossColor, Offset(limX - crossR, limY), Offset(limX + crossR, limY), strokeWidth = 1.5f)
                drawLine(crossColor, Offset(limX, limY - crossR), Offset(limX, limY + crossR), strokeWidth = 1.5f)
            }

            // 4. Draw Equipment Markers
            val markerRadius = 7.dp.toPx()
            val selectedRadius = 10.5.dp.toPx()
            val occupiedLabelRects = ArrayList<Rect>(32)
            val showAllLabels = zoom >= 15.3f || units.size <= 30

            var selectedEntry: Pair<ProveoUnitUi, Offset>? = null

            units.forEach { unit ->
                if (!unit.hasValidGps) return@forEach
                val sx = (w * 0.5 + (WebMercator.lonToNormX(unit.lonDeg) - cNormX) * curScale).toFloat()
                val sy = (h * 0.5 + (WebMercator.latToNormY(unit.latDeg) - cNormY) * curScale).toFloat()
                if (sx < -60f || sx > size.width + 60f || sy < -60f || sy > size.height + 60f) return@forEach

                if (unit.unitId == selectedUnitId) {
                    selectedEntry = unit to Offset(sx, sy)
                    return@forEach
                }

                val markerColor = parseProveoColor(unit.primaryState?.colorHex)
                    ?: if (mapMode == ProveoMapMode.LIVE_MAP) colors.flightDeparture else colors.accent

                drawCircle(
                    color = Color(0xDD0B1117),
                    radius = markerRadius + 2.dp.toPx(),
                    center = Offset(sx, sy),
                )
                drawCircle(
                    color = markerColor,
                    radius = markerRadius,
                    center = Offset(sx, sy),
                )

                if (showAllLabels && unit.unitName.isNotBlank()) {
                    val measured = textMeasurer.measure(
                        text = unit.unitName,
                        style = labelStyle,
                    )
                    val boxW = measured.size.width + 8f
                    val boxH = measured.size.height + 4f
                    val lx = sx - boxW / 2f
                    val ly = sy + markerRadius + 4.dp.toPx()
                    val candidateRect = Rect(lx, ly, lx + boxW, ly + boxH)
                    val overlaps = occupiedLabelRects.any { it.overlaps(candidateRect) }
                    if (!overlaps) {
                        occupiedLabelRects.add(candidateRect)
                        drawRoundRect(
                            color = Color(0xCC0D131A),
                            topLeft = Offset(lx, ly),
                            size = Size(boxW, boxH),
                            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
                        )
                        drawText(
                            textLayoutResult = measured,
                            color = Color.White,
                            topLeft = Offset(lx + 4f, ly + 2f),
                        )
                    }
                }
            }

            // Draw selected marker on top with accent halo & crisp label
            selectedEntry?.let { (unit, pos) ->
                val markerColor = parseProveoColor(unit.primaryState?.colorHex) ?: colors.accent
                drawCircle(
                    color = colors.accent.copy(alpha = 0.28f),
                    radius = selectedRadius + 9.dp.toPx(),
                    center = pos,
                )
                drawCircle(
                    color = Color.White,
                    radius = selectedRadius + 2.5.dp.toPx(),
                    center = pos,
                )
                drawCircle(
                    color = markerColor,
                    radius = selectedRadius,
                    center = pos,
                )

                val title = buildString {
                    append(unit.unitName)
                    if (unit.areaName.isNotBlank()) {
                        append(" · ")
                        append(unit.areaName)
                    }
                }
                val measured = textMeasurer.measure(text = title, style = labelStyle)
                val padH = 6.dp.toPx()
                val padV = 3.dp.toPx()
                val boxW = measured.size.width + padH * 2f
                val boxH = measured.size.height + padV * 2f
                val lx = (pos.x - boxW / 2f).coerceIn(4f, (size.width - boxW - 4f).coerceAtLeast(4f))
                val ly = (pos.y - selectedRadius - boxH - 6.dp.toPx()).coerceAtLeast(4f)
                drawRoundRect(
                    color = colors.accent,
                    topLeft = Offset(lx, ly),
                    size = Size(boxW, boxH),
                    cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                )
                drawText(
                    textLayoutResult = measured,
                    color = colors.onAccent,
                    topLeft = Offset(lx + padH, ly + padV),
                )
            }
            }
        }

        // Top-left status overlay (LIVE / 60s + GPS count)
        val badgeBg = colors.surface.copy(alpha = 0.90f)
        val badgeShape = RoundedCornerShape(8.dp)
        Row(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(8.dp)
                .clip(badgeShape)
                .background(badgeBg)
                .border(1.dp, colors.border, badgeShape)
                .padding(horizontal = 8.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            val dotColor = when {
                mapMode == ProveoMapMode.LIVE_MAP && wsConnected -> colors.statusPositive
                mapMode == ProveoMapMode.LIVE_MAP -> colors.statusWarning
                else -> colors.statusInfo
            }
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(dotColor),
            )
            Text(
                text = when (mapMode) {
                    ProveoMapMode.LIVE_MAP -> if (wsConnected) "LIVE" else wsStatusDetail.uppercase()
                    ProveoMapMode.STANDARD_MAP -> if (isRefreshing) "POLL…" else "60s"
                },
                style = SiataText.MicroLabel,
                color = dotColor,
            )
            Text(
                text = "· $plottedCount/$totalCount GPS",
                style = SiataText.TabularSmall,
                color = colors.textPrimary,
            )
        }

        // Top-right refresh + tile attribution
        Column(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(8.dp),
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            MapIconCircleButton(
                icon = Icons.Rounded.Refresh,
                contentDescription = "Actualizar",
                onClick = onRefresh,
            )
            Text(
                text = if (tileLayer == ProveoTileLayer.STREET) "© OSM" else "Google Sat",
                style = SiataText.MicroLabel,
                color = Color.White,
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .background(Color(0x99000000))
                    .padding(horizontal = 5.dp, vertical = 2.dp),
            )
        }

        // Bottom-right Zoom + Center LIM controls
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            MapIconCircleButton(
                icon = Icons.Rounded.Add,
                contentDescription = "Acercar",
                onClick = {
                    zoom = (zoom + 1.0f).coerceIn(MIN_MAP_ZOOM, MAX_MAP_ZOOM)
                },
            )
            MapIconCircleButton(
                icon = Icons.Rounded.Remove,
                contentDescription = "Alejar",
                onClick = {
                    zoom = (zoom - 1.0f).coerceIn(MIN_MAP_ZOOM, MAX_MAP_ZOOM)
                },
            )
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(colors.surface.copy(alpha = 0.92f))
                    .border(1.dp, colors.accent.copy(alpha = 0.65f), RoundedCornerShape(10.dp))
                    .clickable(onClick = onCenterLim)
                    .padding(horizontal = 8.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.MyLocation,
                    contentDescription = "Centrar LIM",
                    tint = colors.accent,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = "LIM",
                    style = SiataText.MicroLabel,
                    color = colors.accent,
                )
            }
        }
    }
}

@Composable
private fun MapIconCircleButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
) {
    val colors = SiataTheme.colors
    val shape = RoundedCornerShape(10.dp)
    Box(
        modifier = Modifier
            .size(36.dp)
            .clip(shape)
            .background(colors.surface.copy(alpha = 0.92f))
            .border(1.dp, colors.borderStrong, shape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = colors.textPrimary,
            modifier = Modifier.size(19.dp),
        )
    }
}
