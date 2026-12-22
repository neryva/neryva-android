package com.example.neryva.feature.explore.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.neryva.core.designsystem.component.NeryvaButton
import com.example.neryva.core.designsystem.component.NeryvaInternalHeader
import com.example.neryva.core.designsystem.component.NeryvaMenuItem
import com.example.neryva.core.designsystem.component.NeryvaProfileIndicator
import com.example.neryva.core.designsystem.theme.ActionBlue
import com.example.neryva.feature.explore.R

@Composable
fun ProfileScreen(
    onBackClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onContinueExploringClick: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF07111E))
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            NeryvaInternalHeader(
                title = "Minha exploração",
                backDescription = "Voltar",
                onBack = onBackClick,
                backIcon = {
                    Icon(
                        painter = painterResource(R.drawable.ic_arrow_back),
                        contentDescription = null,
                        tint = Color(0xFFF5FBFF)
                    )
                }
            )
        }
        item {
            Text(
                text = "SEU DIÁRIO OCEÂNICO",
                color = ActionBlue,
                style = MaterialTheme.typography.labelSmall
            )
            Text(
                text = "Minha exploração",
                color = Color(0xFFF5FBFF),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 4.dp)
            )
            Text(
                text = "Retorne aos animais e espécies que você conhece.",
                color = Color(0xFFA9C3D8),
                style = MaterialTheme.typography.bodyMedium
            )
        }
        item {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                NeryvaProfileIndicator("03", "Espécies conhecidas", Modifier.weight(1f))
                NeryvaProfileIndicator("05", "Visitas a perfis", Modifier.weight(1f))
            }
        }
        item {
            Text(
                text = "Vistos recentemente",
                color = Color(0xFFF5FBFF),
                style = MaterialTheme.typography.titleLarge
            )
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                RecentSpeciesItem("Atlas", "Tubarão-baleia")
                RecentSpeciesItem("Íris", "Baleia-azul")
                RecentSpeciesItem("Maré", "Tartaruga-verde")
            }
        }
        item {
            NeryvaMenuItem(
                title = "Configurações",
                description = "Preferências de navegação",
                onClick = onSettingsClick,
                trailingContent = {
                    Icon(
                        painter = painterResource(R.drawable.ic_chevron_right),
                        contentDescription = null,
                        tint = Color(0xFFA9C3D8),
                        modifier = Modifier.size(20.dp)
                    )
                }
            )
        }
        item {
            NeryvaButton(
                label = "Continuar explorando",
                onClick = onContinueExploringClick,
                secondary = true,
                modifier = Modifier.fillMaxWidth(),
                trailingContent = {
                    Icon(
                        painter = painterResource(R.drawable.ic_chevron_right),
                        contentDescription = null,
                        tint = ActionBlue,
                        modifier = Modifier.size(18.dp)
                    )
                }
            )
        }
    }
}

@Composable
private fun RecentSpeciesItem(name: String, subtitle: String) {
    NeryvaMenuItem(
        title = name,
        description = subtitle,
        onClick = {},
        leadingContent = {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF12384C)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = name.first().uppercase(),
                    color = ActionBlue,
                    style = MaterialTheme.typography.labelLarge
                )
            }
        },
        trailingContent = {
            Icon(
                painter = painterResource(R.drawable.ic_chevron_right),
                contentDescription = null,
                tint = Color(0xFFA9C3D8),
                modifier = Modifier.size(20.dp)
            )
        }
    )
}
