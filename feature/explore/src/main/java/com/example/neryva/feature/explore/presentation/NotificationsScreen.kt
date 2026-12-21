package com.example.neryva.feature.explore.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.neryva.core.designsystem.component.NeryvaInternalHeader
import com.example.neryva.core.designsystem.component.NeryvaNotificationItem
import com.example.neryva.core.designsystem.theme.ActionBlue
import com.example.neryva.feature.explore.R

@Composable
fun NotificationsScreen(onBackClick: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().background(Color(0xFF07111E)).windowInsetsPadding(WindowInsets.safeDrawing).padding(horizontal = 16.dp)
    ) {
        NeryvaInternalHeader(
            title = "Notificações",
            backDescription = "Voltar",
            onBack = onBackClick,
            backIcon = { Icon(painterResource(R.drawable.ic_arrow_back), null, tint = Color(0xFFF5FBFF)) }
        )
        Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(top = 12.dp)) {
            NeryvaNotificationItem("Nova localização", "Atlas apresentou hoje uma nova coordenada.", {}, icon = { Icon(painterResource(R.drawable.ic_map), null, tint = ActionBlue) })
            NeryvaNotificationItem("Novo registro disponível", "Chegou ao app um novo registro de local.", {}, icon = { Icon(painterResource(R.drawable.ic_notifications), null, tint = ActionBlue) })
            NeryvaNotificationItem("Descoberta científica", "Nova análise sobre baleias publicada.", {}, icon = { Icon(painterResource(R.drawable.ic_book), null, tint = ActionBlue) })
            NeryvaNotificationItem("Animal favorito", "Tartaruga verde adicionada aos favoritos.", {}, icon = { Icon(painterResource(R.drawable.ic_favorite), null, tint = ActionBlue) })
        }
    }
}
