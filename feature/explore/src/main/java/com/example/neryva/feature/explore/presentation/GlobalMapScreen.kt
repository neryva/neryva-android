package com.example.neryva.feature.explore.presentation

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.neryva.core.designsystem.component.NeryvaFilterChip
import com.example.neryva.core.designsystem.theme.Abyss
import com.example.neryva.core.designsystem.theme.BrandCyan
import com.example.neryva.core.designsystem.theme.Coral
import com.example.neryva.core.designsystem.theme.PrimaryText
import com.example.neryva.core.designsystem.theme.SecondaryText
import com.example.neryva.core.designsystem.theme.SubtleBorder
import kotlin.math.roundToInt

@Composable
fun GlobalMapScreen(onTabSelected: (Int) -> Unit) {
    var selected by rememberSaveable { mutableIntStateOf(0) }
    var progress by rememberSaveable { mutableFloatStateOf(0.6f) }
    val track = Tracks[selected]
    val position = track.points.at(progress)

    Column(Modifier.fillMaxSize().background(Abyss)) {
        Box(Modifier.weight(1f).fillMaxWidth()) {
            Canvas(
                Modifier
                    .fillMaxSize()
                    .clipToBounds()
                    .semantics { contentDescription = "Mapa do Atlântico com a rota simulada de ${track.name}" }
                    .pointerInput(Unit) {
                        detectTapGestures { tap ->
                            val projection = atlanticProjection(Size(size.width.toFloat(), size.height.toFloat()))
                            val nearest = Tracks.indices.minBy { index ->
                                (0..40).minOf { (projection.toScreen(Tracks[index].points.at(it / 40f)) - tap).getDistance() }
                            }
                            selected = nearest
                        }
                    }
            ) {
                val projection = atlanticProjection(size)
                drawOcean(projection)
                Tracks.forEachIndexed { index, item ->
                    val active = index == selected
                    drawRoute(item.points, progress, projection, active)
                    val p = projection.toScreen(item.points.at(progress))
                    if (active) {
                        drawCircle(Coral.copy(alpha = 0.22f), 20.dp.toPx(), p)
                        drawCircle(PrimaryText, 8.dp.toPx(), p)
                        drawCircle(Coral, 5.5.dp.toPx(), p)
                    } else {
                        drawCircle(BrandCyan.copy(alpha = 0.7f), 4.dp.toPx(), p)
                    }
                }
            }
            Column(Modifier.align(Alignment.TopStart).statusBarsPadding().padding(start = 20.dp, top = 16.dp)) {
                Text("Rotas no\nAtlântico", color = PrimaryText, style = MaterialTheme.typography.headlineLarge)
            }
        }

        Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Tracks.forEachIndexed { index, item ->
                    NeryvaFilterChip(item.name, selected == index, { selected = index })
                }
            }
            Row(Modifier.fillMaxWidth().padding(top = 14.dp), verticalAlignment = Alignment.Bottom) {
                Column(Modifier.weight(1f)) {
                    Text(track.species, color = PrimaryText, style = MaterialTheme.typography.headlineMedium)
                    Text(formatPosition(position), color = SecondaryText, style = MaterialTheme.typography.bodyMedium)
                }
                Text(
                    "Dia ${1 + (progress * (SimulatedDays - 1)).roundToInt()}",
                    color = Coral,
                    style = MaterialTheme.typography.headlineMedium
                )
            }
            Slider(
                value = progress,
                onValueChange = { progress = it },
                modifier = Modifier.semantics { contentDescription = "Dia da trajetória" },
                colors = SliderDefaults.colors(
                    thumbColor = Coral,
                    activeTrackColor = Coral,
                    inactiveTrackColor = SubtleBorder
                )
            )
            Text(
                "Arraste para acompanhar o percurso. Trajetórias simuladas.",
                color = SecondaryText,
                style = MaterialTheme.typography.bodyMedium
            )
        }
        ExploreTabBar(selectedIndex = 2, onTabSelected = onTabSelected)
    }
}
