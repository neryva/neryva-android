package com.example.neryva.feature.explore.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.neryva.core.designsystem.component.NeryvaButton
import com.example.neryva.core.designsystem.component.NeryvaFilterChip
import com.example.neryva.core.designsystem.component.NeryvaInternalHeader
import com.example.neryva.core.designsystem.theme.ActionBlue
import com.example.neryva.feature.explore.R

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FiltersScreen(
    onBackClick: () -> Unit,
    onApplyClick: () -> Unit,
    onClearClick: () -> Unit
) {
    var speciesFilter by remember { mutableStateOf("Todos") }
    var regionFilter by remember { mutableStateOf("Todos") }
    var statusFilter by remember { mutableStateOf("Todos") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 20.dp)
    ) {
        NeryvaInternalHeader(
            title = "Filtros",
            subtitle = "Defina critérios para sua pesquisa",
            backDescription = "Voltar",
            onBack = onBackClick,
            backIcon = {
                Icon(painterResource(R.drawable.ic_chevron_right), null, tint = Color(0xFFF5FBFF))
            }
        )

        FilterGroup("ESPÉCIE", listOf("Todos", "Tubarões", "Baleias", "Tartarugas"), speciesFilter) { speciesFilter = it }
        FilterGroup("HÁBITAT", listOf("Todos", "Atlântico", "Pacífico", "Indopacífico"), regionFilter) { regionFilter = it }
        FilterGroup("STATUS DE CONSERVAÇÃO", listOf("Todos", "Em perigo", "Vulnerável", "Indeterminado"), statusFilter) { statusFilter = it }

        androidx.compose.foundation.layout.Spacer(Modifier.weight(1f))
        NeryvaButton(
            label = "Aplicar filtros",
            onClick = onApplyClick,
            modifier = Modifier.fillMaxWidth()
        )
        androidx.compose.foundation.layout.Spacer(Modifier.padding(6.dp))
        NeryvaButton(
            label = "Limpar filtros",
            onClick = {
                speciesFilter = "Todos"
                regionFilter = "Todos"
                statusFilter = "Todos"
                onClearClick()
            },
            modifier = Modifier.fillMaxWidth(),
            secondary = true
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FilterGroup(
    title: String,
    options: List<String>,
    selected: String,
    onSelected: (String) -> Unit
) {
    Text(
        text = title,
        color = ActionBlue,
        style = MaterialTheme.typography.labelSmall,
        modifier = Modifier.padding(top = 18.dp, bottom = 8.dp)
    )
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        options.forEach { option ->
            NeryvaFilterChip(
                label = option,
                selected = selected == option,
                onClick = { onSelected(option) }
            )
        }
    }
}
