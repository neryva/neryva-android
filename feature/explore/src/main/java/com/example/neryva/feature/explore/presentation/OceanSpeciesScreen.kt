package com.example.neryva.feature.explore.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import com.example.neryva.core.designsystem.component.NeryvaIconButton
import com.example.neryva.core.designsystem.component.NeryvaSearchField
import com.example.neryva.core.designsystem.theme.Abyss
import com.example.neryva.core.designsystem.theme.Coral
import com.example.neryva.core.designsystem.theme.PrimaryText
import com.example.neryva.core.designsystem.theme.SecondaryText
import com.example.neryva.feature.explore.R
import com.example.neryva.feature.explore.data.OceanSpecies
import java.text.NumberFormat
import java.util.Locale

@Composable
internal fun OceanSpeciesScreen(
    group: OceanGroup,
    state: OceanListState,
    onQueryChange: (String) -> Unit,
    onLoadMore: () -> Unit,
    onSpeciesClick: (OceanSpecies) -> Unit,
    onBackClick: () -> Unit
) {
    Column(Modifier.fillMaxSize().background(Abyss).statusBarsPadding().navigationBarsPadding().imePadding()) {
        Row(
            Modifier.fillMaxWidth().padding(start = 16.dp, end = 20.dp, top = 8.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            NeryvaIconButton("Voltar", onBackClick, size = 48.dp) {
                Icon(painterResource(R.drawable.ic_arrow_back), null, tint = PrimaryText, modifier = Modifier.size(24.dp))
            }
            NeryvaSearchField(
                value = state.query,
                onValueChange = onQueryChange,
                placeholder = "Nome comum ou científico",
                modifier = Modifier.padding(start = 12.dp),
                leadingContent = {
                    Icon(painterResource(R.drawable.ic_search), null, tint = SecondaryText, modifier = Modifier.size(20.dp))
                }
            )
        }
        LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(bottom = 24.dp)) {
            if (state.query.isBlank()) {
                item {
                    ScreenTitle(
                        group.label,
                        "Do animal mais registrado ao mais raro.",
                        Modifier.padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 12.dp)
                    )
                }
            }
            items(state.items, key = { it.id }) { item ->
                OceanSpeciesRow(item) { onSpeciesClick(item) }
                SettingsDivider()
            }
            item(key = "end") {
                when {
                    state.failed -> RetryMessage(
                        "Não foi possível carregar a lista. Confira sua internet.",
                        onRetry = { if (state.query.isBlank()) onLoadMore() else onQueryChange(state.query) },
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)
                    )
                    state.query.isNotBlank() && !state.loading && state.items.isEmpty() -> SettingsParagraph(
                        "Nenhum animal encontrado. Tente o nome científico, como Orcinus orca.",
                        Modifier.padding(top = 16.dp)
                    )
                    !state.finished -> {
                        // This item enters the screen at the end of the list, which triggers the next page.
                        LaunchedEffect(state.items.size, state.query) { onLoadMore() }
                        Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(Modifier.size(28.dp), color = Coral, strokeWidth = 3.dp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun OceanSpeciesRow(species: OceanSpecies, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick)
            .heightIn(min = 64.dp)
            .padding(horizontal = 20.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AnimalPhoto(
            species.id,
            species.scientificName,
            SmallPhoto,
            Modifier.padding(end = 14.dp).size(56.dp).clip(RoundedCornerShape(topEnd = 18.dp))
        )
        Column(Modifier.weight(1f).padding(end = 12.dp)) {
            if (species.name != null) {
                Text(species.name, color = PrimaryText, style = MaterialTheme.typography.bodyLarge)
            }
            Text(
                species.scientificName,
                color = if (species.name != null) SecondaryText else PrimaryText,
                style = if (species.name != null) MaterialTheme.typography.bodyMedium else MaterialTheme.typography.bodyLarge,
                fontStyle = FontStyle.Italic
            )
        }
        if (species.records != null) {
            Column(horizontalAlignment = Alignment.End) {
                Text(formatCount(species.records), color = PrimaryText, style = MaterialTheme.typography.labelLarge)
                Text(
                    if (species.records == 1L) "registro" else "registros",
                    color = SecondaryText,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

@Composable
internal fun RetryMessage(message: String, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier) {
        Text(message, color = PrimaryText, style = MaterialTheme.typography.bodyMedium)
        Box(
            Modifier.heightIn(min = 48.dp).clickable(role = Role.Button, onClick = onRetry),
            contentAlignment = Alignment.CenterStart
        ) { Text("Tentar de novo", color = Coral, style = MaterialTheme.typography.labelLarge) }
    }
}

internal fun formatCount(value: Number): String = NumberFormat.getIntegerInstance(Locale("pt", "BR")).format(value)
