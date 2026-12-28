package com.example.neryva.feature.explore.presentation

import android.graphics.Bitmap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.toSize
import com.example.neryva.core.designsystem.theme.Coral
import com.example.neryva.core.designsystem.theme.PrimaryText
import com.example.neryva.feature.explore.R
import com.example.neryva.feature.explore.data.RecordGrid
import kotlin.math.ln
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private const val MaxZoom = 14f

/** Pan and zoom of the world map. [center] is (longitude, latitude). */
internal class WorldCamera(center: Offset = Offset(-34f, 0f), zoom: Float = 1f) {
    var center by mutableStateOf(center)
        private set
    var zoom by mutableFloatStateOf(zoom)
        private set
    var size by mutableStateOf(Size.Zero)
        private set

    /** Pixels at the top covered by the title. The map can be dragged down past them. */
    var topInset = 0f

    /** Tallest height so far, so that opening a panel over the map does not change its scale. */
    private var fullHeight = 0f

    val projection
        get() = ChartProjection(center, Offset(size.width / 2, size.height / 2), scale)

    /** Pixels per degree without zoom. */
    val baseScale
        get() = maxOf(size.width / 360f, fullHeight / 165f).coerceAtLeast(0.01f)

    private val scale
        get() = baseScale * zoom

    fun resize(newSize: Size) {
        fullHeight = if (newSize.width == size.width) maxOf(fullHeight, newSize.height) else newSize.height
        size = newSize
        center = limit(center)
    }

    /** Brings [point] into view when it is outside the map or too close to its edges. */
    fun reveal(point: Offset) {
        if (size != Size.Zero && !isVisible(point)) center = limit(point)
    }

    /** Moves to the first of [points] when none of them is in view. */
    fun revealAny(points: List<Offset>) {
        if (points.none(::isVisible)) reveal(points.first())
    }

    private fun isVisible(point: Offset): Boolean {
        val screen = projection.toScreen(point)
        return screen.x in size.width * 0.1f..size.width * 0.9f && screen.y in size.height * 0.4f..size.height * 0.9f
    }

    fun move(pan: Offset, focus: Offset, factor: Float) {
        val before = projection.toWorld(focus)
        zoom = (zoom * factor).coerceIn(1f, MaxZoom)
        val after = projection.toWorld(focus)
        center = limit(center + before - after + Offset(-pan.x / scale, pan.y / scale))
    }

    fun zoomBy(factor: Float) = move(Offset.Zero, Offset(size.width / 2, size.height / 2), factor)

    private fun limit(point: Offset): Offset {
        val x = (180f - size.width / 2 / scale).coerceAtLeast(0f)
        val y = (90f - size.height / 2 / scale).coerceAtLeast(0f)
        return Offset(point.x.coerceIn(-x, x), point.y.coerceIn(-y, y + topInset / scale))
    }

    companion object {
        val Saver: Saver<WorldCamera, Any> = listSaver(
            save = { listOf(it.center.x, it.center.y, it.zoom) },
            restore = { WorldCamera(Offset(it[0], it[1]), it[2]) }
        )
    }
}

@Composable
internal fun rememberWorldCamera(): WorldCamera = rememberSaveable(saver = WorldCamera.Saver) { WorldCamera() }

@Composable
internal fun WorldMap(
    camera: WorldCamera,
    heat: ImageBitmap?,
    marker: Offset?,
    photos: List<MapPhoto>,
    onPhotoClick: (id: Int) -> Unit,
    onPlaceClick: (longitude: Int, latitude: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val currentPhotos by rememberUpdatedState(photos)
    val currentOnPhotoClick by rememberUpdatedState(onPhotoClick)
    val currentOnPlaceClick by rememberUpdatedState(onPlaceClick)
    val land = rememberLand()

    LaunchedEffect(marker, camera.size) { marker?.let(camera::reveal) }

    Canvas(
        modifier
            .clipToBounds()
            .onSizeChanged { camera.resize(it.toSize()) }
            .pointerInput(camera) {
                detectTransformGestures { focus, pan, zoom, _ -> camera.move(pan, focus, zoom) }
            }
            .pointerInput(camera) {
                detectTapGestures { tap ->
                    val projection = camera.projection
                    val photo = currentPhotos.minByOrNull { (projection.toScreen(it.point) - tap).getDistance() }
                        ?.takeIf {
                            val center = projection.toScreen(it.point)
                            center.y > camera.topInset && (center - tap).getDistance() <= MapPhotoSize.toPx() / 2
                        }
                    if (photo != null) return@detectTapGestures currentOnPhotoClick(photo.id)
                    val point = projection.toWorld(tap)
                    if (point.x in -180f..180f && point.y in -90f..90f) {
                        currentOnPlaceClick(point.x.roundToInt(), point.y.roundToInt())
                    }
                }
            }
    ) {
        val projection = camera.projection
        drawWorld(projection, land, heat)
        if (marker != null) {
            val point = projection.toScreen(marker)
            drawCircle(PrimaryText.copy(alpha = 0.16f), 26.dp.toPx(), point)
            drawCircle(PrimaryText, 26.dp.toPx(), point, style = Stroke(2.dp.toPx()))
            drawCircle(Coral, 4.dp.toPx(), point)
        }
        val radius = MapPhotoSize.toPx() / 2
        val inner = radius - 2.5.dp.toPx()
        photos.forEach { photo ->
            val point = projection.toScreen(photo.point)
            if (point.x !in -radius..size.width + radius || point.y !in -radius..size.height + radius) return@forEach
            // Photos leave the screen under the title instead of competing with it.
            val alpha = ((point.y - camera.topInset) / radius).coerceIn(0f, 1f)
            if (alpha == 0f) return@forEach
            drawCircle(Color.Black.copy(alpha = 0.35f * alpha), radius + 2.dp.toPx(), point + Offset(0f, 2.dp.toPx()))
            drawCircle(PrimaryText.copy(alpha = alpha), radius, point)
            drawImage(
                photo.image,
                dstOffset = IntOffset((point.x - inner).roundToInt(), (point.y - inner).roundToInt()),
                dstSize = IntSize((inner * 2).roundToInt(), (inner * 2).roundToInt()),
                alpha = alpha,
                filterQuality = FilterQuality.Medium
            )
        }
    }
}

@Composable
internal fun rememberLand(): Path? {
    val context = LocalContext.current
    val land by produceState<Path?>(null) {
        value = withContext(Dispatchers.IO) {
            context.resources.openRawResource(R.raw.world_land).bufferedReader().useLines(::parseLand)
        }
    }
    return land
}

internal fun DrawScope.drawWorld(projection: ChartProjection, land: Path?, heat: ImageBitmap?) {
    val scale = projection.scale
    val corner = projection.toScreen(Offset(-180f, 90f))

    drawRect(Color(0xFF08202F))
    for (degrees in -180..180 step 15) {
        val point = projection.toScreen(Offset(degrees.toFloat(), degrees.toFloat()))
        val alpha = if (degrees == 0) 0.22f else 0.07f
        if (degrees in -90..90) {
            drawLine(PrimaryText.copy(alpha = alpha), Offset(0f, point.y), Offset(size.width, point.y), 1.dp.toPx())
        }
        drawLine(PrimaryText.copy(alpha = 0.07f), Offset(point.x, 0f), Offset(point.x, size.height), 1.dp.toPx())
    }
    if (heat != null) {
        drawImage(
            heat,
            dstOffset = IntOffset(corner.x.roundToInt(), corner.y.roundToInt()),
            dstSize = IntSize((360f * scale).roundToInt(), (180f * scale).roundToInt()),
            filterQuality = FilterQuality.Low
        )
    }
    // Land goes on top because grid cells on the coast also cover part of it.
    land?.let { path ->
        withTransform({
            translate(corner.x + 180f * scale, corner.y + 90f * scale)
            scale(scale, -scale, Offset.Zero)
        }) {
            listOf(12.dp to 0.10f, 5.dp to 0.18f).forEach { (width, alpha) ->
                drawPath(path, Color(0xFF2C86A0).copy(alpha = alpha), style = Stroke(width.toPx() / scale))
            }
            drawPath(path, Color(0xFF17303C))
        }
    }
}

private fun ChartProjection.toWorld(point: Offset) =
    Offset(center.x + (point.x - anchor.x) / scale, center.y - (point.y - anchor.y) / scale)

private fun parseLand(lines: Sequence<String>) = Path().apply {
    lines.filter { it.isNotBlank() }.forEach { line ->
        line.split(' ').forEachIndexed { index, pair ->
            val (x, y) = pair.split(',').map(String::toFloat)
            if (index == 0) moveTo(x, y) else lineTo(x, y)
        }
        close()
    }
}

private val HeatColors = listOf(
    0f to Color(0x401E86B4),
    0.4f to Color(0xB341CFF4),
    0.75f to Color(0xE6FF8F66),
    1f to Color(0xFFFFE6CC)
)

/** One pixel per grid cell; scaling it up on screen blends the cells into a glow. */
internal fun RecordGrid.toHeatMap(): ImageBitmap {
    val columns = RecordGrid.Columns
    val rows = RecordGrid.Rows
    val largest = ln(1.0 + (counts.maxOrNull() ?: 0)).coerceAtLeast(1.0)
    val pixels = IntArray(counts.size)
    val sparse = counts.count { it > 0 } < 1500

    counts.forEachIndexed { index, count ->
        if (count == 0) return@forEachIndexed
        val color = heatColor((ln(1.0 + count) / largest).pow(if (sparse) 1.0 else 1.6).toFloat())
        pixels[index] = color.toArgb()
        if (sparse) {
            // Rare species would be nearly invisible as single cells, so each one also lights its neighbours.
            val halo = color.copy(alpha = color.alpha * 0.4f).toArgb()
            for (row in index / columns - 1..index / columns + 1) {
                for (column in index % columns - 1..index % columns + 1) {
                    if (row !in 0 until rows || column !in 0 until columns) continue
                    val neighbour = row * columns + column
                    if (counts[neighbour] == 0 && pixels[neighbour] ushr 24 < halo ushr 24) pixels[neighbour] = halo
                }
            }
        }
    }
    return Bitmap.createBitmap(pixels, columns, rows, Bitmap.Config.ARGB_8888).asImageBitmap()
}

private fun heatColor(level: Float): Color {
    val upper = HeatColors.indexOfFirst { it.first >= level }.coerceAtLeast(1)
    val (from, start) = HeatColors[upper - 1]
    val (to, end) = HeatColors[upper]
    return lerp(start, end, ((level - from) / (to - from)).coerceIn(0f, 1f))
}
