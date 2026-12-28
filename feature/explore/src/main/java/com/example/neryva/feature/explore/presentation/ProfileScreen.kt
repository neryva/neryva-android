package com.example.neryva.feature.explore.presentation

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.neryva.core.designsystem.component.NeryvaButton
import com.example.neryva.core.designsystem.theme.Abyss
import com.example.neryva.core.designsystem.theme.Coral
import com.example.neryva.core.designsystem.theme.PrimaryText
import com.example.neryva.core.designsystem.theme.SecondaryText
import com.example.neryva.feature.explore.R

@Composable
internal fun ProfileScreen(
    collection: List<SavedAnimal>,
    found: List<SavedAnimal>,
    favoriteCount: Int,
    metIds: Set<String>,
    maxDepth: Int,
    onAnimalClick: (SavedAnimal) -> Unit,
    onWhaleStoryClick: () -> Unit,
    onDiscoveriesClick: () -> Unit,
    onCollectionClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onTabSelected: (Int) -> Unit
) {
    val met = collection.count { it.key in metIds } + if (IrisId in metIds) 1 else 0
    // The order is kept while the screen is open, with the animals already met first.
    val encounters = remember(collection, found) { (found + collection).sortedByDescending { it.key in metIds } }

    Column(Modifier.fillMaxSize().background(Abyss)) {
        LazyColumn(Modifier.weight(1f).statusBarShade(), contentPadding = PaddingValues(bottom = 20.dp)) {
            item { ProfileHero(met, collection.size + 1, found.size) }
            item { DiveRecord(maxDepth, onContinueClick = { onTabSelected(0) }) }
            item {
                SectionTitle("Seus encontros")
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(encounters, key = { it.id }) { item ->
                        val profile = if (hasStory(item.id)) speciesProfile(item.key) else null
                        EncounterCard(
                            met = item.key in metIds,
                            name = profile?.individual ?: item.title,
                            species = if (profile?.individual != null) item.title else item.scientificName,
                            onClick = { onAnimalClick(item) },
                            photo = { AnimalVisual(item.id, item.scientificName, Modifier.fillMaxSize()) },
                            mystery = {
                                if (profile != null) {
                                    DarkOutline(profile.outline)
                                } else {
                                    AnimalPhoto(item.id, item.scientificName, SmallPhoto, Modifier.fillMaxSize(), MysteryTint)
                                }
                            }
                        )
                    }
                    item {
                        EncounterCard(
                            met = IrisId in metIds,
                            name = "Íris",
                            species = "Baleia-azul",
                            onClick = onWhaleStoryClick,
                            photo = { WhalePhoto() },
                            mystery = { WhalePhoto(MysteryTint) }
                        )
                    }
                }
            }
            item { NeryvaButton("Ver a coleção inteira", onCollectionClick, Modifier.padding(start = 20.dp, top = 18.dp), secondary = true) }
            item {
                Column(Modifier.padding(top = 24.dp)) {
                    SettingsLink(
                        "Favoritos",
                        when (favoriteCount) {
                            0 -> "Nenhum animal salvo"
                            1 -> "1 animal salvo"
                            else -> "$favoriteCount animais salvos"
                        },
                        { onTabSelected(3) },
                        R.drawable.ic_favorite
                    )
                    SettingsDivider()
                    SettingsLink("Descobertas", "Histórias sobre a vida marinha", onDiscoveriesClick, R.drawable.ic_book)
                    SettingsDivider()
                    SettingsLink("Configurações", "Idioma, acessibilidade e notificações", onSettingsClick, R.drawable.ic_tune)
                }
            }
        }
        ExploreTabBar(selectedIndex = 4, onTabSelected = onTabSelected)
    }
}

internal val MysteryTint = ColorFilter.tint(Color(0xB807111E), BlendMode.SrcAtop)

/** Keeps the clock readable while content scrolls behind the status bar. */
@Composable
private fun Modifier.statusBarShade(): Modifier {
    val statusBar = WindowInsets.statusBars.getTop(LocalDensity.current).toFloat()
    return drawWithContent {
        drawContent()
        val height = statusBar * 1.4f
        if (height > 0f) {
            drawRect(
                Brush.verticalGradient(0f to Abyss, 0.6f to Abyss.copy(alpha = 0.9f), 1f to Color.Transparent, endY = height),
                size = size.copy(height = height)
            )
        }
    }
}

@Composable
private fun ProfileHero(met: Int, total: Int, extra: Int) {
    Box(Modifier.fillMaxWidth().height(500.dp)) {
        Image(
            painterResource(R.drawable.dive_sea_lion),
            contentDescription = "Leão-marinho nadando de cabeça para baixo",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
            alignment = Alignment.BottomCenter
        )
        DepthScrim()
        BubbleLayer(Modifier.matchParentSize())
        ScreenTitle(
            "Até onde\nvocê já foi",
            when (met) {
                0 -> "Os animais que você abrir ficam guardados aqui."
                total -> "Você encontrou todos os $total animais."
                else -> "Você encontrou $met de $total animais."
            } + when (extra) {
                0 -> ""
                1 -> " E mais 1 fora da coleção."
                else -> " E mais $extra fora da coleção."
            },
            Modifier.align(Alignment.BottomStart).padding(horizontal = 20.dp)
        )
    }
}

@Composable
private fun SectionTitle(title: String) {
    Text(
        title,
        color = PrimaryText,
        style = MaterialTheme.typography.headlineMedium,
        modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 36.dp, bottom = 14.dp)
    )
}

/** Dive computer style chart: photos mark the stops already reached on the home dive. */
@Composable
private fun DiveRecord(maxDepth: Int, onContinueClick: () -> Unit) {
    val deepest = DiveStops.indexOfLast { it.depth <= maxDepth }.coerceAtLeast(0)
    var selected by rememberSaveable(deepest) { mutableIntStateOf(deepest) }
    val stop = DiveStops[selected]

    Column(Modifier.fillMaxWidth()) {
        SectionTitle(if (deepest == 0) "Ainda na superfície" else "Seu recorde: $maxDepth m")
        BoxWithConstraints(Modifier.fillMaxWidth().height(230.dp).padding(horizontal = 20.dp)) {
            val node = 52.dp
            val stepX = (maxWidth - node) / DiveStops.lastIndex
            val rangeY = maxHeight - node
            val bottom = DiveStops.last().depth.toFloat()

            Canvas(Modifier.fillMaxSize()) {
                val points = DiveStops.mapIndexed { index, item ->
                    Offset((node / 2 + stepX * index).toPx(), (node / 2 + rangeY * (item.depth / bottom)).toPx())
                }
                repeat(5) { line ->
                    val y = (node / 2 + rangeY * (line / 4f)).toPx()
                    drawLine(
                        PrimaryText.copy(alpha = if (line == 0) 0.3f else 0.1f),
                        Offset(0f, y),
                        Offset(size.width, y),
                        1.dp.toPx()
                    )
                }
                points.zipWithNext().forEachIndexed { index, (from, to) ->
                    val reached = index < deepest
                    val middle = (from.x + to.x) / 2
                    val dashes = floatArrayOf(5.dp.toPx(), 7.dp.toPx())
                    drawPath(
                        Path().apply {
                            moveTo(from.x, from.y)
                            cubicTo(middle, from.y, middle, to.y, to.x, to.y)
                        },
                        if (reached) Coral else SecondaryText.copy(alpha = 0.6f),
                        style = Stroke(
                            width = (if (reached) 3.dp else 2.dp).toPx(),
                            cap = StrokeCap.Round,
                            pathEffect = if (reached) null else PathEffect.dashPathEffect(dashes)
                        )
                    )
                }
            }
            DiveStops.forEachIndexed { index, item ->
                DiveNode(
                    stop = item,
                    reached = index <= deepest,
                    selected = index == selected,
                    onClick = { selected = index },
                    modifier = Modifier.offset(stepX * index, rangeY * (item.depth / bottom)).size(node)
                )
            }
        }
        Text(
            "${stop.depth} m",
            color = Coral,
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 16.dp)
        )
        Text(
            if (stop.depth == 0) "Seu mergulho começa na tela Início." else stop.text,
            color = PrimaryText,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(horizontal = 20.dp)
        )
        if (deepest < DiveStops.lastIndex) {
            NeryvaButton(
                if (deepest == 0) "Começar a descer" else "Continuar descendo",
                onContinueClick,
                Modifier.padding(start = 20.dp, top = 16.dp)
            )
        }
    }
}

@Composable
private fun DiveNode(stop: DiveStop, reached: Boolean, selected: Boolean, onClick: () -> Unit, modifier: Modifier) {
    Box(
        modifier
            .clip(CircleShape)
            .selectable(selected, enabled = reached, role = Role.RadioButton, onClick = onClick)
            .semantics { contentDescription = "${stop.depth} metros" + if (reached) "" else ", ainda não alcançado" },
        contentAlignment = Alignment.Center
    ) {
        if (reached) {
            Image(
                painterResource(stop.image),
                contentDescription = null,
                modifier = Modifier
                    .size(if (selected) 52.dp else 38.dp)
                    .clip(CircleShape)
                    .border(if (selected) 3.dp else 2.dp, if (selected) Coral else PrimaryText, CircleShape),
                contentScale = ContentScale.Crop
            )
        } else {
            Box(Modifier.size(16.dp).background(Abyss, CircleShape).border(2.dp, SecondaryText, CircleShape))
        }
    }
}

@Composable
private fun EncounterCard(
    met: Boolean,
    name: String,
    species: String,
    onClick: () -> Unit,
    photo: @Composable () -> Unit,
    mystery: @Composable () -> Unit
) {
    Box(
        Modifier
            .width(210.dp)
            .height(280.dp)
            .clip(PosterShape)
            .clickable(role = Role.Button, onClick = onClick)
    ) {
        if (met) photo() else mystery()
        DepthScrim()
        Column(Modifier.align(Alignment.BottomStart).padding(16.dp)) {
            Text(
                if (met) name.breakable() else "Quem é?",
                color = PrimaryText,
                style = MaterialTheme.typography.headlineMedium
            )
            Text(
                if (met) species else "Toque para descobrir",
                color = if (met) PrimaryText.copy(alpha = 0.8f) else Coral,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
private fun DarkOutline(outline: Int) {
    Box(Modifier.fillMaxSize().background(Color(0xFF16405A)), contentAlignment = Alignment.Center) {
        Image(
            painterResource(outline),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(0.72f),
            contentScale = ContentScale.Fit,
            colorFilter = ColorFilter.tint(Color(0xFF05101B))
        )
    }
}

@Composable
private fun WhalePhoto(colorFilter: ColorFilter? = null) {
    Image(
        painterResource(R.drawable.dive_whale),
        contentDescription = null,
        modifier = Modifier.fillMaxSize(),
        contentScale = ContentScale.Crop,
        colorFilter = colorFilter
    )
}
