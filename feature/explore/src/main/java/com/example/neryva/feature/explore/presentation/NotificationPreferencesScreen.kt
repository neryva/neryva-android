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
import com.example.neryva.core.designsystem.component.NeryvaButton
import com.example.neryva.core.designsystem.component.NeryvaInternalHeader
import com.example.neryva.core.designsystem.component.NeryvaPreferenceItem
import com.example.neryva.core.designsystem.theme.ActionBlue
import com.example.neryva.feature.explore.R

@Composable
fun NotificationPreferencesScreen(
    onBackClick: () -> Unit,
    onBackToSettingsClick: () -> Unit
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
                title = "Preferências de notificações",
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
            Text("SUAS ATUALIZAÇÕES", color = ActionBlue, style = MaterialTheme.typography.labelSmall)
            Text(
                text = "Preferências de notificações",
                color = Color(0xFFF5FBFF),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 4.dp)
            )
            Text(
                text = "Escolha quais avisos deseja receber no aplicativo.",
                color = Color(0xFFA9C3D8),
                style = MaterialTheme.typography.bodyMedium
            )
        }
        item {
            NeryvaPreferenceItem(
                title = "Novos registros",
                description = "Atualizações de localização publicadas.",
                active = true
            )
        }
        item {
            NeryvaPreferenceItem(
                title = "Animais favoritos",
                description = "Novidades sobre os animais que você salvou.",
                active = true
            )
        }
        item {
            NeryvaPreferenceItem(
                title = "Descobertas científicas",
                description = "Novos artigos de educação marinha.",
                active = false
            )
        }
        item {
            NeryvaButton(
                label = "Voltar às configurações",
                onClick = onBackToSettingsClick,
                secondary = true,
                modifier = Modifier.padding(top = 4.dp),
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
