package com.example.neryva.feature.explore.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.neryva.core.designsystem.component.NeryvaInternalHeader
import com.example.neryva.core.designsystem.component.NeryvaMenuItem
import com.example.neryva.core.designsystem.theme.ActionBlue
import com.example.neryva.feature.explore.R

@Composable
fun SettingsScreen(
    onBackClick: () -> Unit,
    onAccessibilityClick: () -> Unit = {},
    onNotificationsClick: () -> Unit,
    onScientificSourcesClick: () -> Unit,
    onAboutClick: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF07111E))
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            NeryvaInternalHeader(
                title = "Configurações",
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
            Text("PREFERÊNCIAS", color = ActionBlue, style = MaterialTheme.typography.labelSmall)
            Text(
                text = "Configurações",
                color = Color(0xFFF5FBFF),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 4.dp)
            )
            Text(
                text = "Ajuste sua experiência de exploração.",
                color = Color(0xFFA9C3D8),
                style = MaterialTheme.typography.bodyMedium
            )
        }
        item { SettingsMenuItem("Idioma", "Português (Brasil)", onClick = {}) }
        item { SettingsMenuItem("Acessibilidade", "O aplicativo respeita a preferência por movimento reduzido.", onClick = onAccessibilityClick) }
        item { SettingsMenuItem("Notificações", "Escolha o que deseja acompanhar", onClick = onNotificationsClick) }
        item { SettingsMenuItem("Fontes científicas", "Origem dos dados e avisos", onClick = onScientificSourcesClick) }
        item { SettingsMenuItem("Sobre o Neryva", "Missão, tecnologia e créditos", onClick = onAboutClick) }
    }
}

@Composable
private fun SettingsMenuItem(title: String, description: String, onClick: () -> Unit) {
    NeryvaMenuItem(
        title = title,
        description = description,
        onClick = onClick,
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
