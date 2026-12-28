package com.example.neryva.feature.explore.presentation

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.neryva.core.designsystem.component.NeryvaIconButton
import com.example.neryva.core.designsystem.theme.Abyss
import com.example.neryva.core.designsystem.theme.Coral
import com.example.neryva.core.designsystem.theme.PrimaryText
import com.example.neryva.core.designsystem.theme.SecondaryText
import com.example.neryva.feature.explore.R
import com.example.neryva.feature.explore.data.Animal
import com.example.neryva.feature.explore.data.AnimalSize
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.roundToInt

private const val DiverMeters = 1.8f

/** Below this width a photo is just a speck, so a line of dots takes its place. */
private val SmallestPhoto = 9.dp

/** "30 m de comprimento", or in centimeters for animals under one meter. */
internal fun AnimalSize.describe(): String {
    val format = NumberFormat.getNumberInstance(Locale("pt", "BR")).apply { maximumFractionDigits = 1 }
    val value = if (meters < 1f) "${(meters * 100).roundToInt()} cm" else "${format.format(meters)} m"
    return "cerca de $value de $measure"
}

/** The bigger animal fills the width; the other one is repeated, at the same scale, until it covers the same length. */
@Composable
internal fun CompareScreen(
    animals: List<Animal>,
    firstId: Int?,
    onAnimalClick: (Animal) -> Unit,
    onBackClick: () -> Unit
) {
    val initial = remember { animals.find { it.id == firstId } ?: animals.first() }
    var firstChoice by rememberSaveable { mutableIntStateOf(initial.id) }
    var secondChoice by rememberSaveable { mutableIntStateOf(suggestPartner(initial, animals).id) }
    val first = remember(firstChoice) { animals.first { it.id == firstChoice } }
    val second = remember(secondChoice) { animals.first { it.id == secondChoice } }
    val (bigger, smaller) = if (first.size.meters >= second.size.meters) first to second else second to first
    val ratio = bigger.size.meters / smaller.size.meters

    Column(Modifier.fillMaxSize().background(Abyss).statusBarsPadding()) {
        Box(Modifier.padding(start = 16.dp, top = 8.dp, bottom = 8.dp)) {
            NeryvaIconButton("Voltar", onBackClick, size = 48.dp) {
                Icon(painterResource(R.drawable.ic_arrow_back), null, tint = PrimaryText, modifier = Modifier.size(24.dp))
            }
        }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            Text(
                if (ratio < 1.15f) "Quase do\nmesmo tamanho" else "Quantos cabem\nem fila?",
                color = PrimaryText,
                style = MaterialTheme.typography.headlineLarge,
                modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 18.dp)
            )
            Box(Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
                AnimalPhoto(
                    bigger.id,
                    bigger.scientificName,
                    LargePhoto,
                    Modifier
                        .fillMaxWidth()
                        .height(190.dp)
                        .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 48.dp, bottomEnd = 6.dp, bottomStart = 6.dp))
                        .clickable(role = Role.Button) { onAnimalClick(bigger) }
                        .semantics { contentDescription = "Conhecer ${bigger.name}" }
                )
            }
            AnimalLabel(bigger)
            Ruler(bigger.size.meters)
            SmallerInLine(smaller, ratio)
            AnimalLabel(smaller)
            if (ratio >= 1.15f) {
                Row(Modifier.padding(start = 20.dp, end = 20.dp, top = 18.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(formatRatio(ratio) + "×", color = Coral, style = MaterialTheme.typography.displayMedium)
                    Text(
                        "${smaller.name.breakable()}, em fila, para chegar ao tamanho de ${bigger.name.breakable()}.",
                        color = PrimaryText,
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(start = 16.dp)
                    )
                }
            }
            Text(
                "Tamanhos aproximados de adultos grandes. Muitos são menores.",
                color = SecondaryText,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 20.dp)
            )
        }
        SettingsDivider()
        Column(Modifier.navigationBarsPadding().padding(top = 10.dp, bottom = 10.dp)) {
            Picker("Primeiro animal", animals, firstChoice) {
                if (it == secondChoice) secondChoice = firstChoice
                firstChoice = it
            }
            Picker("Segundo animal", animals, secondChoice) {
                if (it == firstChoice) firstChoice = secondChoice
                secondChoice = it
            }
        }
    }
}

/** A size different enough to be interesting, but close enough to still see each photo in the line. */
private fun suggestPartner(animal: Animal, animals: List<Animal>): Animal {
    fun ratio(other: Animal) = maxOf(animal.size.meters / other.size.meters, other.size.meters / animal.size.meters)
    return animals.filter { it.id != animal.id }.minBy { abs(ratio(it) - 5f) }
}

private fun formatRatio(ratio: Float): String =
    NumberFormat.getNumberInstance(Locale("pt", "BR")).apply { maximumFractionDigits = if (ratio < 10f) 1 else 0 }.format(ratio)

@Composable
private fun AnimalLabel(animal: Animal) {
    Column(Modifier.padding(start = 20.dp, end = 20.dp, top = 8.dp)) {
        Text(animal.name.breakable(), color = PrimaryText, style = MaterialTheme.typography.titleLarge)
        Text(animal.size.describe(), color = SecondaryText, style = MaterialTheme.typography.bodyMedium)
    }
}

/** Marks the length of the bigger animal and, in color, how much of it a diver or a hand would cover. */
@Composable
private fun Ruler(meters: Float) {
    val (reference, name) = if (meters >= DiverMeters) DiverMeters to "uma pessoa de 1,80 m" else HandMeters to "uma mão, 18 cm"
    val fraction = (reference / meters).coerceAtMost(1f)
    Column(Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 14.dp)) {
        Canvas(Modifier.fillMaxWidth().height(14.dp)) {
            val middle = size.height / 2
            drawLine(PrimaryText.copy(alpha = 0.5f), Offset(0f, middle), Offset(size.width, middle), 1.dp.toPx())
            listOf(0f, size.width).forEach { x ->
                drawLine(PrimaryText.copy(alpha = 0.7f), Offset(x, 0f), Offset(x, size.height), 2.dp.toPx())
            }
            drawRect(Coral, Offset(0f, middle - 3.dp.toPx()), Size(size.width * fraction, 6.dp.toPx()))
        }
        if (reference <= meters) {
            Text("Em laranja, $name", color = SecondaryText, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 2.dp))
        }
    }
}

private const val HandMeters = 0.18f

@Composable
private fun SmallerInLine(animal: Animal, ratio: Float) {
    BoxWithConstraints(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .clipToBounds()
            .semantics { contentDescription = "${animal.name}, ${formatRatio(ratio)} vezes em fila" }
    ) {
        val width = maxWidth
        val each = width / ratio
        if (each >= SmallestPhoto) {
            Row(Modifier.fillMaxWidth().height(each.coerceAtMost(120.dp))) {
                // The last one is cut where the bigger animal ends.
                repeat(ceil(ratio - 0.02f).toInt()) {
                    Box(Modifier.requiredWidth(minOf(each, width - each * it)).clipToBounds(), contentAlignment = Alignment.CenterStart) {
                        AnimalPhoto(
                            animal.id,
                            animal.scientificName,
                            if (each > 90.dp) LargePhoto else SmallPhoto,
                            Modifier
                                .requiredWidth(each)
                                .height(each.coerceAtMost(120.dp))
                                .padding(end = if (each > 40.dp) 3.dp else 1.dp)
                                .clip(if (each > 120.dp) RoundedCornerShape(6.dp) else CircleShape)
                        )
                    }
                }
            }
        } else {
            Canvas(Modifier.fillMaxWidth().height(16.dp)) {
                val step = size.width / ratio
                val radius = (step * 0.36f).coerceAtLeast(0.6.dp.toPx())
                repeat(ratio.toInt()) { drawCircle(PrimaryText, radius, Offset(step * (it + 0.5f), size.height / 2)) }
            }
        }
    }
}

@Composable
private fun Picker(label: String, animals: List<Animal>, selected: Int, onSelect: (Int) -> Unit) {
    Text(label, color = SecondaryText, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(horizontal = 20.dp))
    LazyRow(
        Modifier.selectableGroup(),
        state = rememberLazyListState(animals.indexOfFirst { it.id == selected }.coerceAtLeast(0)),
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        items(animals, key = { it.id }) { item ->
            Box(
                Modifier
                    .size(54.dp)
                    .clip(CircleShape)
                    .selectable(selected = item.id == selected, role = Role.RadioButton, onClick = { onSelect(item.id) })
                    .semantics { contentDescription = item.name },
                contentAlignment = Alignment.Center
            ) {
                AnimalPhoto(
                    item.id,
                    item.scientificName,
                    SmallPhoto,
                    Modifier
                        .size(if (item.id == selected) 50.dp else 42.dp)
                        .clip(CircleShape)
                        .border(if (item.id == selected) 3.dp else 0.dp, if (item.id == selected) Coral else Abyss, CircleShape)
                )
            }
        }
    }
}
