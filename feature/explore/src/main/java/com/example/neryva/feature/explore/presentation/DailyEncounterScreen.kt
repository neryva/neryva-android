package com.example.neryva.feature.explore.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.neryva.core.designsystem.component.NeryvaButton
import com.example.neryva.core.designsystem.component.NeryvaIconButton
import com.example.neryva.core.designsystem.theme.Abyss
import com.example.neryva.core.designsystem.theme.Coral
import com.example.neryva.core.designsystem.theme.PrimaryText
import com.example.neryva.feature.explore.R
import com.example.neryva.feature.explore.data.Animal
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

private const val DayMillis = 86_400_000L

/** Days since 1970 in the phone's time zone. */
internal fun localDay(now: Long = System.currentTimeMillis(), zone: TimeZone = TimeZone.getDefault()): Long =
    Math.floorDiv(now + zone.getOffset(now), DayMillis)

/** Everyone sees the same animal on the same day, and none repeats before all the others have appeared. */
internal fun <T> List<T>.ofDay(day: Long): T {
    // A step that shares no divisor with the size visits every position once, away from its neighbors.
    val step = generateSequence(size / 3 + 1) { it + 1 }.first { gcd(it, size) == 1 }
    return this[Math.floorMod(day * step, size.toLong()).toInt()]
}

private tailrec fun gcd(a: Int, b: Int): Int = if (b == 0) a else gcd(b, a % b)

@Composable
internal fun DailyEncounterScreen(
    animal: Animal,
    favorite: Boolean,
    onFavoriteToggle: () -> Unit,
    onMapClick: () -> Unit,
    onAnimalClick: () -> Unit,
    onBackClick: () -> Unit
) {
    val today = remember(animal) { SimpleDateFormat("d 'de' MMMM", Locale("pt", "BR")).format(Date()) }

    Box(Modifier.fillMaxSize().background(Abyss)) {
        AnimalBackdrop(animal.id, animal.scientificName, Modifier.fillMaxSize())
        DepthScrim()
        BubbleLayer(Modifier.fillMaxSize())
        Column(
            Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(top = 64.dp)
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(start = 20.dp, end = 20.dp, bottom = 24.dp)
        ) {
            Text("Encontro de $today", color = Coral, style = MaterialTheme.typography.titleMedium)
            Text(animal.name.breakable(), color = PrimaryText, style = MaterialTheme.typography.headlineLarge)
            Text(
                animal.fact,
                color = PrimaryText,
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(top = 12.dp)
            )
            FlowRow(
                Modifier.padding(top = 22.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                NeryvaButton("Ver onde vive", onMapClick)
                NeryvaButton("Conhecer", onAnimalClick, secondary = true)
            }
            Text(
                "Amanhã, outro animal aparece aqui.",
                color = PrimaryText.copy(alpha = 0.8f),
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = 16.dp)
            )
        }
        Row(Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 16.dp, vertical = 8.dp)) {
            NeryvaIconButton("Voltar", onBackClick, size = 48.dp) {
                Icon(painterResource(R.drawable.ic_arrow_back), null, tint = PrimaryText, modifier = Modifier.size(24.dp))
            }
            Spacer(Modifier.weight(1f))
            FavoriteButton(favorite, animal.name, onFavoriteToggle)
        }
    }
}

/** Way into the daily encounter from the home screen. */
@Composable
internal fun DailyEncounterEntry(animal: Animal, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier
            .clip(CircleShape)
            .background(Abyss.copy(alpha = 0.62f))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AnimalPhoto(
            animal.id,
            animal.scientificName,
            SmallPhoto,
            Modifier.size(52.dp).clip(CircleShape).border(2.dp, Coral, CircleShape)
        )
        Column(Modifier.padding(start = 12.dp, end = 18.dp).widthIn(max = 170.dp)) {
            Text("Encontro do dia", color = PrimaryText, style = MaterialTheme.typography.bodyMedium)
            Text(
                animal.name,
                color = PrimaryText,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
