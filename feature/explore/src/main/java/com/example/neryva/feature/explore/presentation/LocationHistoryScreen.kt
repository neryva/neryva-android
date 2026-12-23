package com.example.neryva.feature.explore.presentation

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import com.example.neryva.core.designsystem.component.NeryvaIconButton
import com.example.neryva.core.designsystem.theme.Abyss
import com.example.neryva.core.designsystem.theme.Coral
import com.example.neryva.core.designsystem.theme.PrimaryText
import com.example.neryva.core.designsystem.theme.SecondaryText
import com.example.neryva.feature.explore.R
import kotlin.math.roundToInt

private val LaneStart = 42.dp
private val LaneWidth = 52.dp
private val NodeY = 40.dp

@Composable
fun LocationHistoryScreen(speciesId: String, onBackClick: () -> Unit) {
    val track = remember(speciesId) { trackFor(speciesId) }
    val lanes = remember(track) {
        val west = track.points.minOf { it.x }
        val east = track.points.maxOf { it.x }
        track.points.map { (it.x - west) / (east - west) }
    }
    val last = track.stops.lastIndex
    var expanded by rememberSaveable { mutableIntStateOf(last) }

    Box(Modifier.fillMaxSize().background(Abyss)) {
        LazyColumn(Modifier.fillMaxSize()) {
            item {
                Box(Modifier.fillMaxWidth().height(330.dp)) {
                    SpeciesVisual(track.speciesId, track.species, Modifier.fillMaxSize())
                    DepthScrim()
                    Column(Modifier.align(Alignment.BottomStart).padding(20.dp)) {
                        Text(
                            "Diário de\n${track.name}",
                            color = PrimaryText,
                            style = MaterialTheme.typography.headlineLarge
                        )
                        Text(
                            "${track.stops.size} paradas e ${formatKilometers(track.points.kilometersUntil(1f))} km em $SimulatedDays dias",
                            color = PrimaryText.copy(alpha = 0.84f),
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                }
            }
            itemsIndexed(track.stops.asReversed()) { row, stop ->
                val index = last - row
                StopRow(
                    track = track,
                    index = index,
                    stop = stop,
                    lane = lanes[index],
                    newerLane = lanes.getOrNull(index + 1),
                    olderLane = lanes.getOrNull(index - 1),
                    expanded = expanded == index,
                    onClick = { expanded = if (expanded == index) -1 else index }
                )
            }
            item {
                Text(
                    "Registros simulados. A linha acompanha o caminho do animal de oeste a leste.",
                    color = SecondaryText,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 24.dp).navigationBarsPadding()
                )
            }
        }
        Box(
            Modifier.fillMaxWidth().height(110.dp).background(
                Brush.verticalGradient(0f to Abyss, 0.35f to Abyss.copy(alpha = 0.8f), 1f to Color.Transparent)
            )
        )
        NeryvaIconButton(
            "Voltar",
            onBackClick,
            Modifier.statusBarsPadding().padding(start = 16.dp, top = 8.dp),
            size = 48.dp
        ) {
            Icon(painterResource(R.drawable.ic_arrow_back), null, tint = PrimaryText, modifier = Modifier.size(24.dp))
        }
    }
}

@Composable
private fun StopRow(
    track: Track,
    index: Int,
    stop: TrackStop,
    lane: Float,
    newerLane: Float?,
    olderLane: Float?,
    expanded: Boolean,
    onClick: () -> Unit
) {
    val last = track.stops.lastIndex
    val current = index == last
    val leg = remember(track, index) {
        if (index == 0) 0f
        else track.points.kilometersUntil(index / last.toFloat()) - track.points.kilometersUntil((index - 1) / last.toFloat())
    }

    Box(
        Modifier
            .fillMaxWidth()
            .clickable(
                role = Role.Button,
                onClickLabel = if (expanded) "Fechar mapa" else "Ver no mapa",
                onClick = onClick
            )
            .semantics { stateDescription = if (expanded) "Mapa aberto" else "Mapa fechado" }
            .drawBehind {
                fun laneX(value: Float) = (LaneStart + LaneWidth * value).toPx()
                val node = Offset(laneX(lane), NodeY.toPx())
                // Both sides of a row boundary share this distance, so the curve stays smooth across rows.
                val bend = NodeY.toPx() / 2
                val line = Path()
                if (newerLane != null) {
                    line.moveTo(laneX((newerLane + lane) / 2), 0f)
                    line.quadraticTo(node.x, bend, node.x, node.y)
                }
                if (olderLane != null) {
                    line.moveTo(node.x, node.y)
                    line.lineTo(node.x, size.height - bend * 2)
                    line.quadraticTo(node.x, size.height - bend, laneX((olderLane + lane) / 2), size.height)
                }
                drawPath(line, Coral, style = Stroke(3.dp.toPx(), cap = StrokeCap.Round))
                if (!current) {
                    drawCircle(Coral, (if (expanded) 10.dp else 8.dp).toPx(), node)
                    drawCircle(if (expanded) PrimaryText else Abyss, 5.dp.toPx(), node)
                }
            }
    ) {
        if (current) {
            SpeciesVisual(
                track.speciesId,
                null,
                Modifier
                    .offset(x = LaneStart + LaneWidth * lane - 24.dp, y = NodeY - 24.dp)
                    .size(48.dp)
                    .clip(CircleShape)
                    .border(3.dp, Coral, CircleShape)
            )
        }
        Column(
            Modifier
                .fillMaxWidth()
                .padding(start = LaneStart + LaneWidth + 36.dp, end = 20.dp, top = 14.dp, bottom = 26.dp)
        ) {
            Text(
                formatDay((index / last.toFloat() * (SimulatedDays - 1)).roundToInt()),
                color = Coral,
                style = MaterialTheme.typography.labelLarge
            )
            Text(
                stop.place,
                color = PrimaryText,
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(top = 2.dp)
            )
            Text(
                when {
                    index == 0 -> "Início do percurso"
                    current -> "Última posição, a ${formatKilometers(leg)} km da anterior"
                    else -> "${formatKilometers(leg)} km desde a anterior"
                },
                color = SecondaryText,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = 4.dp)
            )
            if (expanded) StopMap(track, index, stop)
        }
    }
}

@Composable
private fun StopMap(track: Track, index: Int, stop: TrackStop) {
    Box(Modifier.padding(top = 14.dp).fillMaxWidth().height(180.dp).clip(PosterShape)) {
        Canvas(
            Modifier.fillMaxSize().semantics { contentDescription = "Mapa de ${stop.place}, ${formatPosition(stop.position)}" }
        ) {
            val projection = ChartProjection(stop.position, center, scale = size.width / 36f)
            drawOcean(projection, gridStep = 5)
            drawRoute(track.points, index / track.stops.lastIndex.toFloat(), projection, active = true)
            drawCircle(Coral.copy(alpha = 0.22f), 22.dp.toPx(), center)
            drawCircle(PrimaryText, 8.dp.toPx(), center)
            drawCircle(Coral, 5.5.dp.toPx(), center)
        }
        Text(
            formatPosition(stop.position),
            color = PrimaryText,
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.align(Alignment.BottomStart).padding(12.dp)
        )
    }
}
