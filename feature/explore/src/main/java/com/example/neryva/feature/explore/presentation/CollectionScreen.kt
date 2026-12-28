package com.example.neryva.feature.explore.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.neryva.core.designsystem.component.NeryvaIconButton
import com.example.neryva.core.designsystem.theme.Abyss
import com.example.neryva.core.designsystem.theme.Coral
import com.example.neryva.core.designsystem.theme.PrimaryText
import com.example.neryva.core.designsystem.theme.SecondaryText
import com.example.neryva.feature.explore.R
import com.example.neryva.feature.explore.data.Animal

private val TileShape = RoundedCornerShape(topStart = 6.dp, topEnd = 28.dp, bottomEnd = 6.dp, bottomStart = 6.dp)

/** Every animal of the app, in the dark until the user opens its page. */
@Composable
internal fun CollectionScreen(
    animals: List<Animal>,
    metIds: Set<String>,
    onAnimalClick: (Animal) -> Unit,
    onBackClick: () -> Unit
) {
    val groups = remember(animals) {
        OceanGroup.entries.map { group -> group to animals.filter { it.group == group.name } }.filter { it.second.isNotEmpty() }
    }
    val met = animals.count { animalKey(it.id) in metIds }

    Column(Modifier.fillMaxSize().background(Abyss).statusBarsPadding().navigationBarsPadding()) {
        Box(Modifier.padding(start = 16.dp, top = 8.dp, bottom = 8.dp)) {
            NeryvaIconButton("Voltar", onBackClick, size = 48.dp) {
                Icon(painterResource(R.drawable.ic_arrow_back), null, tint = PrimaryText, modifier = Modifier.size(24.dp))
            }
        }
        LazyVerticalGrid(
            GridCells.Adaptive(104.dp),
            Modifier.weight(1f),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 28.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Column {
                    ScreenTitle(
                        "$met de ${animals.size}",
                        when (met) {
                            0 -> "Abra a página de um animal e ele ganha cor aqui."
                            animals.size -> "Você encontrou todo mundo."
                            else -> "Cada animal que você abre ganha cor. Quem falta?"
                        }
                    )
                    Box(Modifier.padding(top = 16.dp).fillMaxWidth().height(4.dp).background(PrimaryText.copy(alpha = 0.15f))) {
                        Box(Modifier.fillMaxWidth(met / animals.size.toFloat()).height(4.dp).background(Coral))
                    }
                }
            }
            groups.forEach { (group, members) ->
                item(key = group.name, span = { GridItemSpan(maxLineSpan) }) {
                    Row(Modifier.padding(top = 22.dp), verticalAlignment = Alignment.Bottom) {
                        Text(
                            group.label,
                            color = PrimaryText,
                            style = MaterialTheme.typography.titleLarge,
                            modifier = Modifier.weight(1f).semantics { heading() }
                        )
                        Text(
                            "${members.count { animalKey(it.id) in metIds }} de ${members.size}",
                            color = SecondaryText,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
                items(members, key = { it.id }) { CollectionTile(it, animalKey(it.id) in metIds) { onAnimalClick(it) } }
            }
        }
    }
}

@Composable
private fun CollectionTile(animal: Animal, met: Boolean, onClick: () -> Unit) {
    Column(
        Modifier
            .clip(TileShape)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics(mergeDescendants = true) { if (!met) contentDescription = "Animal ainda não encontrado" }
    ) {
        Box(Modifier.fillMaxWidth().aspectRatio(0.9f).clip(TileShape), contentAlignment = Alignment.Center) {
            AnimalPhoto(animal.id, animal.scientificName, SmallPhoto, Modifier.fillMaxSize(), if (met) null else MysteryTint)
            if (!met) Text("?", color = PrimaryText.copy(alpha = 0.75f), style = MaterialTheme.typography.headlineLarge)
        }
        Text(
            if (met) animal.name.breakable() else "Quem é?",
            color = if (met) PrimaryText else SecondaryText,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(top = 6.dp, bottom = 4.dp)
        )
    }
}
