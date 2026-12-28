package com.example.neryva.feature.explore.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.neryva.core.designsystem.component.NeryvaIconButton
import com.example.neryva.core.designsystem.component.NeryvaSearchField
import com.example.neryva.core.designsystem.theme.Abyss
import com.example.neryva.core.designsystem.theme.Coral
import com.example.neryva.core.designsystem.theme.PrimaryText
import com.example.neryva.core.designsystem.theme.SecondaryText
import com.example.neryva.feature.explore.R
import com.example.neryva.feature.explore.data.Animal
import com.example.neryva.feature.explore.data.OceanSpecies

@Composable
internal fun SearchScreen(
    animals: List<Animal>,
    filter: AnimalFilter,
    onFilterClear: () -> Unit,
    state: OceanListState,
    onQueryChange: (String) -> Unit,
    onSpeciesClick: (OceanSpecies) -> Unit,
    onFiltersClick: () -> Unit,
    onBackClick: () -> Unit
) {
    val suggestions = remember(animals) { animals.map { it.toSpecies() } }

    Column(Modifier.fillMaxSize().background(Abyss).statusBarsPadding().navigationBarsPadding().imePadding()) {
        Row(
            Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            NeryvaIconButton("Voltar", onBackClick, size = 48.dp) {
                Icon(painterResource(R.drawable.ic_arrow_back), null, tint = PrimaryText, modifier = Modifier.size(24.dp))
            }
            NeryvaSearchField(
                value = state.query,
                onValueChange = onQueryChange,
                placeholder = "Nome do animal",
                modifier = Modifier.weight(1f).padding(start = 12.dp),
                leadingContent = {
                    Icon(painterResource(R.drawable.ic_search), null, tint = SecondaryText, modifier = Modifier.size(20.dp))
                }
            )
            // Filters only know the app's own animals, so they leave while the whole ocean is being searched.
            if (state.query.isBlank()) FiltersButton(filter, onFiltersClick, Modifier.padding(start = 12.dp))
        }
        LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(bottom = 24.dp)) {
            if (state.query.isBlank()) {
                item {
                    ScreenTitle(
                        "Quem você procura?",
                        "Comece por estes, ou digite o nome de qualquer animal marinho.",
                        Modifier.padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 12.dp)
                    )
                    if (filter.isActive) FilterSummary(animals.size, filter, onFilterClear, showGroup = true)
                }
            }
            items(if (state.query.isBlank()) suggestions else state.items, key = { it.id }) { item ->
                OceanSpeciesRow(item) { onSpeciesClick(item) }
                SettingsDivider()
            }
            if (state.query.isNotBlank()) {
                item(key = "end") {
                    when {
                        state.loading -> Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(Modifier.size(28.dp), color = Coral, strokeWidth = 3.dp)
                        }
                        state.failed -> RetryMessage(
                            "A busca completa precisa de internet. Aqui estão só os nomes guardados no app.",
                            onRetry = { onQueryChange(state.query) },
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)
                        )
                        state.items.isEmpty() -> SettingsParagraph(
                            "Nenhum animal encontrado. Tente o nome científico, como Orcinus orca.",
                            Modifier.padding(top = 16.dp)
                        )
                    }
                }
            }
        }
    }
}
