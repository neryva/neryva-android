package com.example.neryva.feature.explore.presentation

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.neryva.core.designsystem.component.NeryvaButton
import com.example.neryva.core.designsystem.component.NeryvaIconButton
import com.example.neryva.core.designsystem.theme.Abyss
import com.example.neryva.core.designsystem.theme.Coral
import com.example.neryva.core.designsystem.theme.PrimaryText
import com.example.neryva.core.model.MarineSpecies
import com.example.neryva.feature.explore.R
import com.example.neryva.feature.explore.data.Animal
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

internal class DiveStop(
    val depth: Int,
    val title: String,
    val text: String,
    val action: String,
    val image: Int,
    val video: Int? = null
)

internal val DiveStops = listOf(
    DiveStop(0, "Respire fundo.\nVamos descer.", "Deslize para cima e mergulhe. Toque na água para soltar bolhas.", "Ver todas as espécies", R.drawable.dive_whale),
    DiveStop(12, "Uma sombra\npassa por cima.", "O maior peixe do mundo se alimenta de alguns dos menores seres do mar.", "Conhecer o tubarão-baleia", R.drawable.poster_shark, R.raw.video_2),
    DiveStop(40, "Mil peixes,\num só corpo.", "No cardume, cada um reage ao vizinho, e o grupo inteiro muda de direção.", "Ver os animais no mapa", R.drawable.poster_shoal, R.raw.video_3),
    DiveStop(90, "O fundo\ntambém caminha.", "Entre pedras e areia, as antenas da lagosta chegam antes dela.", "Ler as descobertas", R.drawable.poster_lobster, R.raw.video_1),
    DiveStop(200, "Aqui a luz\nquase acaba.", "Por volta dos 200 metros começa a zona de penumbra do oceano.", "Voltar à superfície", R.drawable.poster_jelly, R.raw.video_4)
)

@Composable
internal fun ExploreScreen(
    uiState: ExploreUiState,
    animalOfDay: Animal,
    onAnimalOfDayClick: () -> Unit,
    onSpeciesClick: (MarineSpecies) -> Unit,
    onTabSelected: (Int) -> Unit,
    onDiscoveriesClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    onDepthReached: (Int) -> Unit
) {
    if (uiState.isLoading || uiState.errorMessage != null) {
        Box(Modifier.fillMaxSize().background(Abyss), contentAlignment = Alignment.Center) {
            if (uiState.errorMessage != null) {
                Text(uiState.errorMessage, color = PrimaryText)
            } else {
                CircularProgressIndicator(color = Coral)
            }
        }
        return
    }

    val pager = rememberPagerState { DiveStops.size }
    val scope = rememberCoroutineScope()

    LaunchedEffect(pager.settledPage) { onDepthReached(DiveStops[pager.settledPage].depth) }

    Column(Modifier.fillMaxSize().background(Abyss)) {
        Box(Modifier.weight(1f).fillMaxWidth()) {
            VerticalPager(
                state = pager,
                modifier = Modifier.fillMaxSize(),
                beyondViewportPageCount = 1,
                flingBehavior = PagerDefaults.flingBehavior(pager, snapPositionalThreshold = 0.2f)
            ) { page ->
                DivePage(
                    stop = DiveStops[page],
                    playing = pager.currentPage == page,
                    onAction = {
                        when (page) {
                            0 -> onTabSelected(1)
                            1 -> uiState.species.find { it.id == "whale-shark" }?.let(onSpeciesClick)
                            2 -> onTabSelected(2)
                            3 -> onDiscoveriesClick()
                            else -> scope.launch { pager.animateScrollToPage(0) }
                        }
                    }
                )
            }

            Row(
                Modifier.fillMaxWidth().statusBarsPadding().padding(start = 20.dp, end = 16.dp, top = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(painterResource(R.drawable.logo), null, Modifier.size(38.dp), contentScale = ContentScale.Fit)
                Text(
                    "NERYVA",
                    color = PrimaryText,
                    style = MaterialTheme.typography.titleLarge,
                    letterSpacing = 2.sp,
                    modifier = Modifier.padding(start = 8.dp)
                )
                Spacer(Modifier.weight(1f))
                NeryvaIconButton(contentDescription = "Notificações", onClick = onNotificationsClick, size = 48.dp) {
                    Icon(painterResource(R.drawable.ic_notifications), null, tint = PrimaryText, modifier = Modifier.size(22.dp))
                }
            }

            androidx.compose.animation.AnimatedVisibility(
                visible = pager.targetPage == 0,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier.statusBarsPadding().padding(start = 16.dp, top = 76.dp)
            ) { DailyEncounterEntry(animalOfDay, onAnimalOfDayClick) }

            DepthGauge(
                pager = pager,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .statusBarsPadding()
                    .padding(top = 84.dp)
                    .fillMaxHeight(0.5f)
            )
        }
        ExploreTabBar(selectedIndex = 0, onTabSelected = onTabSelected)
    }
}

@Composable
private fun DivePage(stop: DiveStop, playing: Boolean, onAction: () -> Unit) {
    Box(Modifier.fillMaxSize()) {
        if (stop.video != null) {
            LoopingVideo(stop.video, stop.image, Modifier.fillMaxSize(), playing)
        } else {
            Image(painterResource(stop.image), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        }
        DepthScrim()
        BubbleLayer(Modifier.fillMaxSize())
        Column(Modifier.align(Alignment.BottomStart).padding(start = 20.dp, end = 20.dp, bottom = 24.dp)) {
            Text(stop.title, color = PrimaryText, style = MaterialTheme.typography.headlineLarge)
            Text(
                stop.text,
                color = PrimaryText.copy(alpha = 0.84f),
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(top = 10.dp, end = 36.dp)
            )
            NeryvaButton(label = stop.action, onClick = onAction, modifier = Modifier.padding(top = 18.dp))
        }
    }
}

@Composable
private fun DepthGauge(pager: PagerState, modifier: Modifier = Modifier) {
    val scope = rememberCoroutineScope()
    val last = DiveStops.lastIndex
    val position = (pager.currentPage + pager.currentPageOffsetFraction).coerceIn(0f, last.toFloat())
    val lower = position.toInt().coerceAtMost(last - 1)
    val depth = DiveStops[lower].depth +
        (DiveStops[lower + 1].depth - DiveStops[lower].depth) * (position - lower)

    Row(
        modifier.semantics(mergeDescendants = true) {
            contentDescription = "Profundidade"
            stateDescription = "${depth.roundToInt()} metros"
            progressBarRangeInfo = ProgressBarRangeInfo(position, 0f..last.toFloat(), last - 1)
            setProgress { target ->
                scope.launch { pager.scrollToPage(target.roundToInt().coerceIn(0, last)) }
                true
            }
        }
    ) {
        Text(
            "${depth.roundToInt()} m",
            color = PrimaryText,
            style = MaterialTheme.typography.headlineLarge.copy(shadow = Shadow(Abyss, blurRadius = 24f)),
            modifier = Modifier.padding(end = 4.dp)
        )
        Canvas(
            Modifier
                .width(48.dp)
                .fillMaxHeight()
                .pointerInput(Unit) {
                    detectTapGestures { tap ->
                        val page = (tap.y / size.height * last).roundToInt().coerceIn(0, last)
                        scope.launch { pager.animateScrollToPage(page) }
                    }
                }
                .pointerInput(Unit) {
                    detectVerticalDragGestures(
                        onDragEnd = { scope.launch { pager.animateScrollToPage(pager.currentPage) } }
                    ) { change, _ ->
                        change.consume()
                        val target = (change.position.y / size.height * last).coerceIn(0f, last.toFloat())
                        val page = target.roundToInt()
                        scope.launch { pager.scrollToPage(page, (target - page).coerceIn(-0.5f, 0.5f)) }
                    }
                }
        ) {
            val steps = last * 8
            repeat(steps + 1) { tick ->
                val y = size.height * tick / steps
                val major = tick % 8 == 0
                drawLine(
                    PrimaryText.copy(alpha = if (major) 0.95f else 0.45f),
                    Offset(size.width - (if (major) 22.dp else 11.dp).toPx(), y),
                    Offset(size.width, y),
                    (if (major) 2.dp else 1.dp).toPx()
                )
            }
            val y = size.height * position / last
            drawLine(Coral, Offset(size.width - 28.dp.toPx(), y), Offset(size.width, y), 3.dp.toPx())
            drawPath(
                Path().apply {
                    moveTo(size.width - 27.dp.toPx(), y)
                    lineTo(size.width - 38.dp.toPx(), y - 7.dp.toPx())
                    lineTo(size.width - 38.dp.toPx(), y + 7.dp.toPx())
                    close()
                },
                Coral
            )
        }
    }
}
