package com.example.neryva.feature.explore.presentation

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.neryva.core.designsystem.component.NeryvaBottomNavigation
import com.example.neryva.core.designsystem.component.NeryvaNavigationItem
import com.example.neryva.core.designsystem.theme.Abyss
import com.example.neryva.core.designsystem.theme.Coral
import com.example.neryva.core.designsystem.theme.PrimaryText
import com.example.neryva.core.designsystem.theme.SecondaryText
import com.example.neryva.feature.explore.R
import kotlin.math.sin
import kotlin.random.Random

/** [outlineMeters] is the real width covered by the [outline] drawing, used to compare species at scale. */
internal data class SpeciesProfile(
    val background: Int,
    val silhouette: Int?,
    val outline: Int,
    val outlineMeters: Float,
    val group: String,
    val individual: String?,
    val sizeMeters: Float,
    val sizeLabel: String,
    val habitat: String,
    val diet: String,
    val behavior: String
)

internal fun speciesProfile(id: String): SpeciesProfile = when (id) {
    "green-turtle" -> SpeciesProfile(
        background = R.drawable.poster_shoal,
        silhouette = R.drawable.sil_turtle,
        outline = R.drawable.sil_turtle,
        outlineMeters = 2.1f,
        group = "Répteis",
        individual = "Maré",
        sizeMeters = 1.1f,
        sizeLabel = "cerca de 1,1 m de casco",
        habitat = "Águas costeiras tropicais e subtropicais, com pradarias marinhas e recifes.",
        diet = "Adultos comem principalmente algas e plantas marinhas.",
        behavior = "Migra entre as áreas de alimentação e as praias de desova."
    )
    "oceanic-manta-ray" -> SpeciesProfile(
        background = R.drawable.dive_water,
        silhouette = R.drawable.sil_manta,
        outline = R.drawable.sil_manta,
        outlineMeters = 7f,
        group = "Raias",
        individual = null,
        sizeMeters = 7f,
        sizeLabel = "até cerca de 7 m de envergadura",
        habitat = "Mar aberto em águas tropicais, subtropicais e temperadas.",
        diet = "Filtra zooplâncton enquanto nada.",
        behavior = "Faz deslocamentos longos e visita estações de limpeza em recifes."
    )
    else -> SpeciesProfile(
        background = R.drawable.dive_whale_shark,
        silhouette = null,
        outline = R.drawable.sil_whale_shark,
        outlineMeters = 12f,
        group = "Peixes",
        individual = "Atlas",
        sizeMeters = 12f,
        sizeLabel = "cerca de 12 m de comprimento",
        habitat = "Mares tropicais e temperados quentes.",
        diet = "Filtra plâncton e pequenos organismos.",
        behavior = "Percorre longas distâncias atrás de alimento."
    )
}

@Composable
internal fun SpeciesVisual(speciesId: String, description: String?, modifier: Modifier = Modifier) {
    val profile = speciesProfile(speciesId)
    Box(
        modifier
            .clipToBounds()
            .then(if (description != null) Modifier.semantics { contentDescription = description } else Modifier)
    ) {
        Image(
            painter = painterResource(profile.background),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
        if (profile.silhouette != null) {
            Box(
                Modifier.fillMaxSize().background(
                    Brush.radialGradient(listOf(Color(0xCC4FB9DB), Color(0x661B6A94), Color.Transparent))
                )
            )
            val sway = if (rememberReducedMotion()) 0f else {
                val transition = rememberInfiniteTransition(label = "swim")
                transition.animateFloat(
                    initialValue = -1f,
                    targetValue = 1f,
                    animationSpec = infiniteRepeatable(tween(3600), RepeatMode.Reverse),
                    label = "sway"
                ).value
            }
            Image(
                painter = painterResource(profile.silhouette),
                contentDescription = null,
                modifier = Modifier
                    .align(Alignment.Center)
                    .fillMaxSize(0.62f)
                    .graphicsLayer {
                        rotationZ = 14f + sway * 4f
                        translationY = sway * 7.dp.toPx()
                    },
                contentScale = ContentScale.Fit
            )
        }
    }
}

@Composable
internal fun DepthScrim(modifier: Modifier = Modifier) {
    Box(
        modifier.fillMaxSize().background(
            Brush.verticalGradient(
                0f to Color(0x8807111E),
                0.24f to Color.Transparent,
                0.5f to Color(0x2207111E),
                1f to Color(0xF507111E)
            )
        )
    )
}

/** Keeps the top buttons and the clock readable once text scrolls behind them. */
internal fun Modifier.topBarFade(scroll: ScrollState) = drawBehind {
    val alpha = ((scroll.value - 180.dp.toPx()) / 80.dp.toPx()).coerceIn(0f, 1f)
    drawRect(Brush.verticalGradient(0f to Abyss, 0.8f to Abyss.copy(alpha = 0.94f), 1f to Abyss.copy(alpha = 0f)), alpha = alpha)
}

@Composable
internal fun FavoriteButton(favorite: Boolean, name: String, onToggle: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(Abyss.copy(alpha = 0.62f))
            .toggleable(value = favorite, role = Role.Switch, onValueChange = { onToggle() })
            .semantics { contentDescription = "Salvar $name nos favoritos" },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painterResource(R.drawable.ic_favorite),
            contentDescription = null,
            tint = if (favorite) Coral else PrimaryText.copy(alpha = 0.6f),
            modifier = Modifier.size(22.dp)
        )
    }
}

@Composable
internal fun ScreenTitle(title: String, subtitle: String, modifier: Modifier = Modifier) {
    Column(modifier) {
        Text(title, color = PrimaryText, style = MaterialTheme.typography.headlineLarge)
        Text(
            subtitle,
            color = SecondaryText,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(top = 8.dp)
        )
    }
}

@Composable
internal fun FactRow(label: String, value: String) {
    Column(Modifier.fillMaxWidth()) {
        Box(Modifier.fillMaxWidth().height(1.dp).background(PrimaryText.copy(alpha = 0.12f)))
        Row(Modifier.fillMaxWidth().padding(vertical = 15.dp)) {
            Text(
                label,
                color = SecondaryText,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.weight(0.36f)
            )
            Text(
                value,
                color = PrimaryText,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.weight(0.64f)
            )
        }
    }
}

@Composable
internal fun ExploreTabBar(selectedIndex: Int, onTabSelected: (Int) -> Unit, modifier: Modifier = Modifier) {
    val tabs = listOf(
        "Início" to R.drawable.ic_home,
        "Explorar" to R.drawable.ic_explore,
        "Mapa" to R.drawable.ic_map,
        "Favoritos" to R.drawable.ic_favorite,
        "Perfil" to R.drawable.ic_person
    )
    NeryvaBottomNavigation(
        items = tabs.map { (label, icon) ->
            NeryvaNavigationItem(label) { selected ->
                Icon(
                    painterResource(icon),
                    contentDescription = null,
                    tint = if (selected) PrimaryText else SecondaryText,
                    modifier = Modifier.size(22.dp)
                )
            }
        },
        selectedIndex = selectedIndex,
        onItemSelected = { if (it != selectedIndex) onTabSelected(it) },
        modifier = modifier
    )
}

private class Bubble(val origin: Offset, val radius: Float, val drift: Float, val delay: Long, val born: Long)

/** Tapping the water releases a handful of rising bubbles. */
@Composable
internal fun BubbleLayer(modifier: Modifier = Modifier) {
    val bubbles = remember { mutableStateListOf<Bubble>() }
    var now by remember { mutableLongStateOf(0L) }
    val hasBubbles = bubbles.isNotEmpty()

    LaunchedEffect(hasBubbles) {
        while (bubbles.isNotEmpty()) {
            withFrameMillis { now = System.currentTimeMillis() }
            bubbles.removeAll { now - it.born - it.delay > BubbleLife }
        }
    }

    Canvas(
        modifier.pointerInput(Unit) {
            detectTapGestures { position ->
                now = System.currentTimeMillis()
                if (bubbles.size < 90) {
                    repeat(12) {
                        bubbles += Bubble(
                            origin = position + Offset(Random.nextInt(-34, 35).toFloat(), Random.nextInt(-20, 21).toFloat()),
                            radius = Random.nextInt(2, 9).dp.toPx(),
                            drift = Random.nextFloat() * 6.28f,
                            delay = Random.nextLong(0, 420),
                            born = now
                        )
                    }
                }
            }
        }
    ) {
        bubbles.forEach { bubble ->
            val progress = (now - bubble.born - bubble.delay) / BubbleLife.toFloat()
            if (progress in 0f..1f) {
                val center = bubble.origin + Offset(
                    sin(progress * 9f + bubble.drift) * 12.dp.toPx(),
                    -progress * size.height * 0.55f
                )
                val fade = 1f - progress
                drawCircle(Color.White.copy(alpha = 0.10f * fade), bubble.radius, center)
                drawCircle(Color.White.copy(alpha = 0.65f * fade), bubble.radius, center, style = Stroke(1.2.dp.toPx()))
            }
        }
    }
}

private const val BubbleLife = 2200L
