package com.example.neryva.feature.explore.presentation

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.neryva.core.designsystem.component.NeryvaButton
import com.example.neryva.core.designsystem.component.NeryvaIconButton
import com.example.neryva.core.designsystem.theme.Abyss
import com.example.neryva.core.designsystem.theme.Coral
import com.example.neryva.core.designsystem.theme.PrimaryText
import com.example.neryva.core.designsystem.theme.SecondaryText
import com.example.neryva.core.designsystem.theme.SubtleBorder
import com.example.neryva.feature.explore.R
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.GregorianCalendar
import java.util.Locale
import kotlin.math.roundToInt

private const val JourneyMillis = 9000f
private val Portuguese = Locale("pt", "BR")

@Composable
fun TrackingScreen(speciesId: String, onBackClick: () -> Unit, onHistoryClick: () -> Unit) {
    val track = remember(speciesId) { trackFor(speciesId) }
    var progress by rememberSaveable { mutableFloatStateOf(1f) }
    var playing by remember { mutableStateOf(false) }
    val day = (progress * (SimulatedDays - 1)).roundToInt()

    LaunchedEffect(playing) {
        if (!playing) return@LaunchedEffect
        if (progress >= 1f) progress = 0f
        var last = withFrameMillis { it }
        while (progress < 1f) {
            val now = withFrameMillis { it }
            progress = (progress + (now - last) / JourneyMillis).coerceAtMost(1f)
            last = now
        }
        playing = false
    }

    Column(Modifier.fillMaxSize().background(Abyss)) {
        Box(Modifier.weight(1f).fillMaxWidth()) {
            RouteMap(track, progress) {
                playing = false
                progress = it
            }
            Column(Modifier.statusBarsPadding().padding(start = 16.dp, top = 8.dp)) {
                NeryvaIconButton("Voltar", onBackClick, size = 48.dp) {
                    Icon(painterResource(R.drawable.ic_arrow_back), null, tint = PrimaryText, modifier = Modifier.size(24.dp))
                }
                Text(
                    "Na rota de\n${track.name}",
                    color = PrimaryText,
                    style = MaterialTheme.typography.headlineLarge,
                    modifier = Modifier.padding(start = 4.dp, top = 12.dp)
                )
            }
        }

        Column(Modifier.fillMaxWidth().navigationBarsPadding().padding(start = 20.dp, end = 20.dp, bottom = 16.dp)) {
            Row(Modifier.fillMaxWidth()) {
                Column(Modifier.weight(1f)) {
                    Text(formatDay(day), color = PrimaryText, style = MaterialTheme.typography.headlineMedium)
                    Text(
                        formatPosition(track.points.at(progress)),
                        color = SecondaryText,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        "${formatKilometers(track.points.kilometersUntil(progress))} km",
                        color = Coral,
                        style = MaterialTheme.typography.headlineMedium
                    )
                    Text("percorridos", color = SecondaryText, style = MaterialTheme.typography.bodyMedium)
                }
            }
            Row(Modifier.fillMaxWidth().padding(top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                PlayButton(playing) { playing = !playing }
                Slider(
                    value = progress,
                    onValueChange = {
                        playing = false
                        progress = it
                    },
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 14.dp)
                        .semantics {
                            contentDescription = "Dia da trajetória"
                            stateDescription = formatDay(day)
                        },
                    colors = SliderDefaults.colors(
                        thumbColor = Coral,
                        activeTrackColor = Coral,
                        inactiveTrackColor = SubtleBorder
                    )
                )
            }
            Text(
                "Localização simulada, de ${formatDay(0)} a ${formatDay(SimulatedDays - 1)} de 2025.",
                color = SecondaryText,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = 10.dp)
            )
            NeryvaButton(
                "Ver histórico de locais",
                onHistoryClick,
                Modifier.fillMaxWidth().padding(top = 14.dp),
                secondary = true
            )
        }
    }
}

@Composable
private fun RouteMap(track: Track, progress: Float, onSeek: (Float) -> Unit) {
    BoxWithConstraints(Modifier.fillMaxSize().clipToBounds()) {
        val density = LocalDensity.current
        val area = Size(constraints.maxWidth.toFloat(), constraints.maxHeight.toFloat())
        val projection = remember(track, area, density) {
            with(density) { fitRoute(track.points, area, top = 210.dp.toPx(), margin = 48.dp.toPx()) }
        }
        val marker = projection.toScreen(track.points.at(progress))

        Canvas(
            Modifier
                .fillMaxSize()
                .semantics { contentDescription = "Mapa com a rota simulada de ${track.name}" }
                .pointerInput(projection) {
                    detectTapGestures { onSeek(track.points.nearestProgress(it, projection)) }
                }
                .pointerInput(projection) {
                    detectDragGestures { change, _ ->
                        change.consume()
                        onSeek(track.points.nearestProgress(change.position, projection))
                    }
                }
        ) {
            drawOcean(projection, gridStep = 5)
            drawRoute(track.points, progress, projection, active = true)
            track.points.forEachIndexed { index, point ->
                val reached = index / track.points.lastIndex.toFloat() <= progress
                val p = projection.toScreen(point)
                drawCircle(Color(0xFF08202F), 5.dp.toPx(), p)
                drawCircle(if (reached) Coral else SecondaryText, 3.dp.toPx(), p)
            }
            drawCircle(Coral.copy(alpha = 0.18f), 46.dp.toPx(), marker)
        }
        Box(
            Modifier.fillMaxWidth().height(230.dp).background(
                Brush.verticalGradient(listOf(Abyss.copy(alpha = 0.9f), Color.Transparent))
            )
        )
        Box(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(48.dp)
                .background(Brush.verticalGradient(listOf(Color.Transparent, Abyss)))
        )
        SpeciesVisual(
            track.speciesId,
            null,
            Modifier
                .offset {
                    val half = 32.dp.toPx()
                    IntOffset((marker.x - half).roundToInt(), (marker.y - half).roundToInt())
                }
                .size(64.dp)
                .clip(CircleShape)
                .border(3.dp, Coral, CircleShape)
        )
    }
}

@Composable
private fun PlayButton(playing: Boolean, onClick: () -> Unit) {
    Box(
        Modifier
            .size(56.dp)
            .clip(CircleShape)
            .background(Coral)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = if (playing) "Pausar trajetória" else "Reproduzir trajetória" },
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.size(20.dp)) {
            if (playing) {
                val bar = Size(size.width * 0.3f, size.height)
                drawRect(Abyss, Offset(size.width * 0.08f, 0f), bar)
                drawRect(Abyss, Offset(size.width * 0.62f, 0f), bar)
            } else {
                drawPath(
                    Path().apply {
                        moveTo(size.width * 0.18f, 0f)
                        lineTo(size.width, size.height / 2)
                        lineTo(size.width * 0.18f, size.height)
                        close()
                    },
                    Abyss
                )
            }
        }
    }
}

private fun fitRoute(points: List<Offset>, area: Size, top: Float, margin: Float): ChartProjection {
    val west = points.minOf { it.x }
    val east = points.maxOf { it.x }
    val south = points.minOf { it.y }
    val north = points.maxOf { it.y }
    // Short screens give up part of the title area instead of collapsing the route.
    val safeTop = top.coerceAtMost(area.height * 0.45f)
    val width = (area.width - margin * 2).coerceAtLeast(1f)
    val height = (area.height - safeTop - margin * 1.5f).coerceAtLeast(1f)
    return ChartProjection(
        center = Offset((west + east) / 2, (south + north) / 2),
        anchor = Offset(area.width / 2, safeTop + height / 2),
        scale = minOf(width / (east - west), height / (north - south))
    )
}

internal fun formatDay(day: Int): String {
    val date = GregorianCalendar(2025, Calendar.MAY, 16).apply { add(Calendar.DAY_OF_YEAR, day - (SimulatedDays - 1)) }
    return SimpleDateFormat("d 'de' MMMM", Portuguese).format(date.time)
}

internal fun formatKilometers(value: Float): String =
    NumberFormat.getIntegerInstance(Portuguese).format(value.roundToInt())
