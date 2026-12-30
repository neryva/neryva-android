package com.example.neryva.feature.explore.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.neryva.core.designsystem.component.NeryvaButton
import com.example.neryva.core.designsystem.component.NeryvaIconButton
import com.example.neryva.core.designsystem.theme.Abyss
import com.example.neryva.core.designsystem.theme.Coral
import com.example.neryva.core.designsystem.theme.PrimaryText
import com.example.neryva.feature.explore.R
import com.example.neryva.feature.explore.data.Animal
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

/** Something the diver passes on the way down: an animal, or the start of a zone when [animal] is null. */
private class Passage(val depth: Int, val animal: Animal?, val title: String, val text: String)

private val Zones = listOf(
    Passage(200, null, "Zona de penumbra", "A luz que chega já não basta para as algas crescerem."),
    Passage(1000, null, "Zona da meia-noite", "A luz do Sol não chega mais. Daqui para baixo, só brilha quem faz a própria luz.")
)

private val WaterColors = listOf(
    0f to Color(0xFF0E7490),
    60f to Color(0xFF0A5273),
    200f to Color(0xFF08304D),
    1000f to Color(0xFF04101D),
    2300f to Color(0xFF010307)
)

private val PhotoSize = 124.dp

/** A dive past the animals of the app, each one at the greatest depth where it is known to go. */
@Composable
internal fun DescentScreen(animals: List<Animal>, onAnimalClick: (Animal) -> Unit, onBackClick: () -> Unit) {
    val passages = remember(animals) {
        (Zones + animals.mapNotNull { animal ->
            animal.depth?.let { Passage(it, animal, animal.name, "até ${formatCount(it.toLong())} m") }
        }).sortedWith(compareBy({ it.depth }, { it.animal != null }))
    }
    val list = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val depth by remember(passages) { derivedStateOf { list.depth(passages) } }

    Box(Modifier.fillMaxSize().drawBehind { drawRect(Brush.verticalGradient(listOf(waterAt(depth * 0.8f), waterAt(depth * 1.2f + 25f)))) }) {
        BubbleLayer(Modifier.fillMaxSize())
        LazyColumn(Modifier.fillMaxSize(), list, contentPadding = PaddingValues(horizontal = 20.dp)) {
            item {
                Column(Modifier.statusBarsPadding().padding(top = 150.dp, bottom = 40.dp)) {
                    Text(
                        "Até onde\neles descem?",
                        color = PrimaryText,
                        style = MaterialTheme.typography.headlineLarge,
                        modifier = Modifier.semantics { heading() }
                    )
                    Text(
                        "Deslize para afundar. Cada animal espera na maior profundidade em que costuma ser citado.",
                        color = PrimaryText.copy(alpha = 0.88f),
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(top = 10.dp)
                    )
                }
            }
            itemsIndexed(passages) { index, passage ->
                val above = passages.getOrNull(index - 1)?.depth ?: 0
                Column {
                    Spacer(Modifier.height(28.dp + (passage.depth - above).dp * 0.9f))
                    if (passage.animal == null) ZoneMark(passage)
                    else AnimalPassage(passage, passage.animal, photoFirst = index % 2 == 0) { onAnimalClick(passage.animal) }
                }
            }
            item {
                Column(Modifier.fillMaxWidth().padding(top = 72.dp, bottom = 32.dp).navigationBarsPadding()) {
                    Text(
                        "O fundo ainda está longe.",
                        color = PrimaryText,
                        style = MaterialTheme.typography.headlineMedium
                    )
                    Text(
                        "O ponto mais fundo do oceano, na Fossa das Marianas, passa dos 10 mil metros. " +
                            "As profundidades desta descida vêm da Wikipédia em inglês.",
                        color = PrimaryText.copy(alpha = 0.84f),
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(top = 8.dp, bottom = 20.dp)
                    )
                    NeryvaButton("Voltar à superfície", {
                        scope.launch {
                            // Rising past every photo would take too long.
                            if (list.firstVisibleItemIndex > 4) list.scrollToItem(4)
                            list.animateScrollToItem(0)
                        }
                    })
                }
            }
        }
        Row(
            Modifier.fillMaxWidth().statusBarsPadding().padding(start = 16.dp, end = 20.dp, top = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            NeryvaIconButton("Voltar", onBackClick, Modifier.background(Abyss.copy(alpha = 0.6f), CircleShape), size = 48.dp) {
                Icon(painterResource(R.drawable.ic_arrow_back), null, tint = PrimaryText, modifier = Modifier.size(24.dp))
            }
            Spacer(Modifier.weight(1f))
            // Each animal already says its depth, so a screen reader does not need this moving number.
            Text(
                "${formatCount(depth.roundToInt().toLong())} m",
                color = PrimaryText,
                style = MaterialTheme.typography.headlineLarge,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Abyss.copy(alpha = 0.6f))
                    .padding(horizontal = 18.dp, vertical = 4.dp)
                    .clearAndSetSemantics {}
            )
        }
    }
}

@Composable
private fun ZoneMark(zone: Passage) {
    Column(Modifier.fillMaxWidth()) {
        Box(Modifier.fillMaxWidth().height(2.dp).background(Coral))
        Text(
            "${formatCount(zone.depth.toLong())} m",
            color = Coral,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(top = 10.dp)
        )
        Text(
            zone.title,
            color = PrimaryText,
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.semantics { heading() }
        )
        Text(zone.text, color = PrimaryText.copy(alpha = 0.84f), style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
private fun AnimalPassage(passage: Passage, animal: Animal, photoFirst: Boolean, onClick: () -> Unit) {
    val photo: @Composable () -> Unit = {
        AnimalPhoto(
            animal.id,
            animal.scientificName,
            LargePhoto,
            Modifier.size(PhotoSize).clip(CircleShape).border(2.dp, PrimaryText.copy(alpha = 0.7f), CircleShape)
        )
    }
    Row(
        Modifier.fillMaxWidth().clip(CircleShape).clickable(role = Role.Button, onClick = onClick),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (photoFirst) photo()
        Column(Modifier.weight(1f).padding(horizontal = 16.dp)) {
            val align = if (photoFirst) TextAlign.Start else TextAlign.End
            Text(
                passage.title.breakable(),
                color = PrimaryText,
                style = MaterialTheme.typography.titleLarge,
                textAlign = align,
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                passage.text,
                color = PrimaryText.copy(alpha = 0.84f),
                style = MaterialTheme.typography.bodyLarge,
                textAlign = align,
                modifier = Modifier.fillMaxWidth()
            )
        }
        if (!photoFirst) photo()
    }
}

/** Depth at the middle of the screen, measured between the ends of the items around it. */
private fun LazyListState.depth(passages: List<Passage>): Float {
    val info = layoutInfo
    // Half a photo below the middle, so the number matches an animal when its photo is centered.
    val middle = (info.viewportStartOffset + info.viewportEndOffset) / 2f + info.viewportSize.width * 0.15f
    val item = info.visibleItemsInfo.lastOrNull { it.offset <= middle } ?: return 0f
    val index = item.index - 1
    if (index < 0) return 0f
    val target = passages.getOrNull(index)?.depth ?: return passages.last().depth.toFloat()
    val above = passages.getOrNull(index - 1)?.depth ?: 0
    return above + (target - above) * ((middle - item.offset) / item.size).coerceIn(0f, 1f)
}

private fun waterAt(depth: Float): Color {
    val next = WaterColors.indexOfFirst { it.first >= depth }
    if (next < 0) return WaterColors.last().second
    if (next == 0) return WaterColors.first().second
    val (from, start) = WaterColors[next - 1]
    val (to, end) = WaterColors[next]
    return lerp(start, end, (depth - from) / (to - from))
}
