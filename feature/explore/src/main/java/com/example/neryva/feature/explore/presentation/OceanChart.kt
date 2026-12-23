package com.example.neryva.feature.explore.presentation

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.neryva.core.designsystem.theme.BrandCyan
import com.example.neryva.core.designsystem.theme.Coral
import com.example.neryva.core.designsystem.theme.PrimaryText
import kotlin.math.abs
import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

/** [position] is (longitude, latitude). */
internal class TrackStop(val place: String, val position: Offset)

/** Coastlines are simplified and routes are simulated. Stops are evenly spaced in time. */
internal class Track(val speciesId: String, val name: String, val species: String, val stops: List<TrackStop>) {
    val points = stops.map { it.position }
}

private fun stop(place: String, longitude: Float, latitude: Float) = TrackStop(place, Offset(longitude, latitude))
private fun coordinates(vararg values: Float) =
    values.toList().chunked(2) { Offset(it[0], it[1]) }

internal const val SimulatedDays = 90

internal val Tracks = listOf(
    Track(
        "whale-shark", "Atlas", "Tubarão-baleia",
        listOf(
            stop("Canal de Yucatán", -86f, 22f),
            stop("Golfo do México", -83.5f, 23.8f),
            stop("Estreito da Flórida", -80.2f, 24.3f),
            stop("Norte das Bahamas", -79f, 28f),
            stop("Mar dos Sargaços", -68f, 27f),
            stop("Atlântico tropical", -52f, 17f),
            stop("Atlântico equatorial", -36f, 5f),
            stop("São Pedro e São Paulo", -29f, 1f)
        )
    ),
    Track(
        "green-turtle", "Maré", "Tartaruga-verde",
        listOf(
            stop("Costa do Ceará", -37f, -4f),
            stop("Fernando de Noronha", -32f, -3f),
            stop("Atlântico equatorial", -27f, -5f),
            stop("Mar aberto", -21f, -8f),
            stop("Ilha de Ascensão", -14.4f, -7.9f)
        )
    ),
    Track(
        "oceanic-manta-ray", "Manta", "Jamanta-oceânica",
        listOf(
            stop("Litoral de São Paulo", -46f, -25.5f),
            stop("Litoral do Rio de Janeiro", -43f, -25f),
            stop("Bacia de Campos", -39f, -22f),
            stop("Leste de Abrolhos", -36.5f, -17f),
            stop("Litoral da Bahia", -36.5f, -12f),
            stop("Litoral de Pernambuco", -33f, -8f),
            stop("Fernando de Noronha", -32f, -4f)
        )
    )
)

internal fun trackFor(speciesId: String): Track = Tracks.find { it.speciesId == speciesId } ?: Tracks.first()
private val Land = listOf(
    coordinates(-100f, 62f, -65f, 60f, -61f, 56f, -56f, 52f, -60f, 50f, -66f, 50f, -64f, 47f, -61f, 46f, -66f, 43.5f, -70f, 43f, -70f, 41.5f, -74f, 40.5f, -76f, 37f, -75.5f, 35f, -81f, 31.5f, -80f, 26f, -81f, 25f, -83f, 29f, -89f, 30f, -97f, 28f, -97f, 22f, -91f, 18.5f, -87f, 21.5f, -88f, 16f, -83f, 15f, -83f, 10f, -79f, 9.3f, -100f, 9f),
    coordinates(-79f, 9f, -75f, 11f, -72f, 12f, -62f, 10.5f, -57f, 6f, -51f, 4.5f, -50f, 0f, -44f, -2.5f, -39f, -3f, -35f, -5.5f, -35f, -9f, -39f, -13f, -39f, -18f, -41f, -22f, -48f, -26f, -49f, -29f, -53f, -34f, -58f, -34.5f, -57f, -38f, -62f, -39f, -65f, -43f, -66f, -47f, -69f, -51f, -66f, -55f, -74f, -53f, -75f, -46f, -73f, -37f, -70f, -20f, -76f, -14f, -81f, -5f, -80f, 1f, -77f, 5f),
    coordinates(-6f, 35.8f, 10f, 37f, 20f, 32f, 40f, 30f, 40f, -30f, 20f, -35f, 18f, -34f, 15f, -27f, 12f, -17f, 13f, -9f, 9f, -1f, 9.5f, 4f, 4f, 6.3f, -8f, 4.5f, -13f, 8.5f, -17f, 14.5f, -16f, 20f, -17f, 21f, -13f, 27.7f, -9.8f, 31.5f),
    coordinates(-9.3f, 43f, -1.5f, 43.5f, -1f, 46f, -4.7f, 48.4f, 1.5f, 50.5f, 4f, 52f, 8f, 54f, 8f, 57f, 40f, 60f, 40f, 40f, 16f, 38f, 12f, 42f, 8f, 44f, 3f, 43f, 0f, 39f, -5f, 36f, -9f, 37f, -9f, 41f),
    coordinates(-5f, 50f, 1f, 51f, 1.5f, 53f, -2f, 56f, -2f, 58f, -5f, 58.5f, -5f, 55f, -3f, 53.5f, -5f, 52f),
    coordinates(-10f, 52f, -6f, 52f, -6f, 55f, -10f, 54f),
    coordinates(-85f, 22f, -80f, 23f, -74.5f, 20f, -78f, 20f)
)

/** Places [center] (longitude, latitude) at [anchor] on screen, with [scale] pixels per degree. */
internal class ChartProjection(val center: Offset, val anchor: Offset, val scale: Float) {
    fun toScreen(point: Offset) =
        Offset(anchor.x + (point.x - center.x) * scale, anchor.y - (point.y - center.y) * scale)
}

internal fun atlanticProjection(size: Size) = ChartProjection(
    center = Offset(-41f, 6f),
    anchor = Offset(size.width / 2, size.height / 2),
    scale = maxOf(size.width / 88f, size.height / 105f)
)

/** Smooth position along the route (Catmull-Rom), with [progress] from 0 to 1. */
internal fun List<Offset>.at(progress: Float): Offset {
    val position = progress.coerceIn(0f, 1f) * lastIndex
    val index = position.toInt().coerceAtMost(lastIndex - 1)
    val t = position - index
    val before = this[(index - 1).coerceAtLeast(0)]
    val from = this[index]
    val to = this[index + 1]
    val after = this[(index + 2).coerceAtMost(lastIndex)]
    return (from * 2f + (to - before) * t +
        (before * 2f - from * 5f + to * 4f - after) * (t * t) +
        (from * 3f - before - to * 3f + after) * (t * t * t)) * 0.5f
}

internal fun List<Offset>.nearestProgress(target: Offset, projection: ChartProjection): Float =
    (0..200).minBy { (projection.toScreen(at(it / 200f)) - target).getDistance() } / 200f

internal fun List<Offset>.kilometersUntil(progress: Float): Float =
    (0 until 100).sumOf { haversine(at(progress * it / 100f), at(progress * (it + 1) / 100f)).toDouble() }.toFloat()

private fun haversine(a: Offset, b: Offset): Float {
    fun radians(degrees: Float) = Math.toRadians(degrees.toDouble())
    val h = sin(radians(b.y - a.y) / 2).pow(2) +
        cos(radians(a.y)) * cos(radians(b.y)) * sin(radians(b.x - a.x) / 2).pow(2)
    return (2 * 6371 * asin(sqrt(h))).toFloat()
}

internal fun formatPosition(point: Offset): String {
    val latitude = "${abs(point.y).roundToInt()}° ${if (point.y >= 0) "N" else "S"}"
    val longitude = "${abs(point.x).roundToInt()}° ${if (point.x >= 0) "L" else "O"}"
    return "$latitude, $longitude"
}

internal fun DrawScope.drawOcean(projection: ChartProjection, gridStep: Int = 15) {
    drawRect(Color(0xFF08202F))
    for (degrees in -120..90 step gridStep) {
        val point = projection.toScreen(Offset(degrees.toFloat(), degrees.toFloat()))
        val equator = PrimaryText.copy(alpha = if (degrees == 0) 0.22f else 0.07f)
        drawLine(equator, Offset(0f, point.y), Offset(size.width, point.y), 1.dp.toPx())
        drawLine(PrimaryText.copy(alpha = 0.07f), Offset(point.x, 0f), Offset(point.x, size.height), 1.dp.toPx())
    }
    Land.forEach { coast ->
        val path = Path().apply {
            coast.forEachIndexed { index, point ->
                val p = projection.toScreen(point)
                if (index == 0) moveTo(p.x, p.y) else lineTo(p.x, p.y)
            }
            close()
        }
        // Widening strokes around the coast read as shallow-water contours.
        listOf(26.dp to 0.10f, 14.dp to 0.14f, 5.dp to 0.25f).forEach { (width, alpha) ->
            drawPath(path, Color(0xFF2C86A0).copy(alpha = alpha), style = Stroke(width.toPx()))
        }
        drawPath(path, Color(0xFF17303C))
    }
}

internal fun DrawScope.drawRoute(points: List<Offset>, progress: Float, projection: ChartProjection, active: Boolean) {
    fun pathUntil(end: Float) = Path().apply {
        repeat(101) { step ->
            val p = projection.toScreen(points.at(end * step / 100f))
            if (step == 0) moveTo(p.x, p.y) else lineTo(p.x, p.y)
        }
    }
    drawPath(
        pathUntil(1f),
        BrandCyan.copy(alpha = if (active) 0.75f else 0.35f),
        style = Stroke(
            1.5.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(5.dp.toPx(), 6.dp.toPx()))
        )
    )
    if (active && progress > 0f) {
        drawPath(pathUntil(progress), Coral, style = Stroke(3.dp.toPx(), cap = StrokeCap.Round))
    }
}
