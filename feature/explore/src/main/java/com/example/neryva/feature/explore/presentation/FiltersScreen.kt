package com.example.neryva.feature.explore.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.neryva.core.designsystem.component.NeryvaButton
import com.example.neryva.core.designsystem.component.NeryvaFilterChip
import com.example.neryva.core.designsystem.component.NeryvaIconButton
import com.example.neryva.core.designsystem.theme.Abyss
import com.example.neryva.core.designsystem.theme.PrimaryText
import com.example.neryva.core.designsystem.theme.SecondaryText
import com.example.neryva.feature.explore.R
import com.example.neryva.feature.explore.data.Animal

/** The photos above the button are the animals that match, updated at each choice. */
@Composable
internal fun FiltersScreen(
    animals: List<Animal>,
    applied: AnimalFilter,
    onApply: (AnimalFilter) -> Unit,
    onBackClick: () -> Unit
) {
    var filter by rememberSaveable(stateSaver = AnimalFilter.Saver) { mutableStateOf(applied) }
    val matches = remember(filter) { animals.filter(filter::matches) }

    Column(Modifier.fillMaxSize().background(Abyss).statusBarsPadding().navigationBarsPadding()) {
        Row(Modifier.fillMaxWidth().padding(start = 16.dp, end = 20.dp, top = 8.dp, bottom = 8.dp)) {
            NeryvaIconButton("Voltar", onBackClick, size = 48.dp) {
                Icon(painterResource(R.drawable.ic_arrow_back), null, tint = PrimaryText, modifier = Modifier.size(24.dp))
            }
            Spacer(Modifier.weight(1f))
            if (filter.isActive) NeryvaButton("Limpar", { filter = AnimalFilter() }, secondary = true)
        }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(bottom = 24.dp)) {
            ScreenTitle("Quem você quer ver?", "Escolha e veja na hora quem aparece.", Modifier.padding(horizontal = 20.dp, vertical = 8.dp))
            FilterSection("Oceano") {
                NeryvaFilterChip("Todos", filter.ocean == null, { filter = filter.copy(ocean = null) })
                Ocean.entries.forEach { NeryvaFilterChip(it.label, filter.ocean == it, { filter = filter.copy(ocean = it) }) }
            }
            FilterSection("Risco de extinção") {
                NeryvaFilterChip("Todos", filter.threat == null, { filter = filter.copy(threat = null) })
                Threat.entries.forEach { NeryvaFilterChip(it.label, filter.threat == it, { filter = filter.copy(threat = it) }) }
            }
            FilterSection("Tipo de animal") {
                OceanGroup.entries.forEach { group ->
                    NeryvaFilterChip(
                        if (group == OceanGroup.All) "Todos" else group.label,
                        filter.group == group,
                        { filter = filter.copy(group = group) }
                    )
                }
            }
            SettingsParagraph("O oceano vem dos registros do OBIS: o animal já foi visto ali várias vezes.", Modifier.padding(top = 24.dp))
        }
        SettingsDivider()
        Box(Modifier.fillMaxWidth().height(72.dp), contentAlignment = Alignment.CenterStart) {
            if (matches.isEmpty()) {
                Text("Ninguém combina com essas escolhas.", color = SecondaryText, modifier = Modifier.padding(horizontal = 20.dp))
            } else {
                LazyRow(contentPadding = PaddingValues(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(matches, key = { it.id }) {
                        AnimalPhoto(it.id, it.scientificName, SmallPhoto, Modifier.animateItem().size(48.dp).clip(CircleShape))
                    }
                }
            }
        }
        NeryvaButton(
            if (matches.isEmpty()) "Nenhum animal" else "Ver ${countAnimals(matches.size)}",
            { onApply(filter) },
            Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, bottom = 16.dp).alpha(if (matches.isEmpty()) 0.45f else 1f),
            enabled = matches.isNotEmpty()
        )
    }
}

@Composable
private fun FilterSection(title: String, chips: @Composable () -> Unit) {
    SettingsSection(title)
    FlowRow(
        Modifier.padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) { chips() }
}
