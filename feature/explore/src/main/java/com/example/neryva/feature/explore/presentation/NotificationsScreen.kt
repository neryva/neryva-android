package com.example.neryva.feature.explore.presentation

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.neryva.core.designsystem.component.NeryvaButton
import com.example.neryva.feature.explore.R

private class Notice(val title: String, val description: String, val icon: Int, val onClick: () -> Unit)

@Composable
internal fun NotificationsScreen(
    settings: AppSettings,
    onBackClick: () -> Unit,
    onTrackingClick: (String) -> Unit,
    onHistoryClick: (String) -> Unit,
    onDiscoveryClick: (String) -> Unit,
    onFavoritesClick: () -> Unit,
    onPreferencesClick: () -> Unit
) {
    val notices = buildList {
        if (settings.notifyRecords) {
            add(Notice("Atlas mudou de posição", "Veja no mapa por onde ele passou.", R.drawable.ic_map) {
                onTrackingClick("whale-shark")
            })
            add(Notice("Novo registro de Maré", "O diário dela tem mais uma parada.", R.drawable.ic_map) {
                onHistoryClick("green-turtle")
            })
        }
        if (settings.notifyDiscoveries) {
            add(Notice("Nova história", WhaleStoryTitle, R.drawable.ic_book) { onDiscoveryClick(WhaleStoryTitle) })
        }
        if (settings.notifyFavorites) {
            add(
                Notice(
                    "Novidades nos favoritos",
                    "Confira os animais que você acompanha.",
                    R.drawable.ic_favorite,
                    onFavoritesClick
                )
            )
        }
    }

    SettingsPage(
        "Avisos",
        if (notices.isEmpty()) "Todos os avisos estão desligados." else "O que aconteceu por aqui.",
        onBackClick
    ) {
        item {
            notices.forEachIndexed { index, notice ->
                if (index > 0) SettingsDivider()
                SettingsLink(
                    notice.title,
                    notice.description,
                    notice.onClick,
                    notice.icon,
                    if (index == 0) Modifier.padding(top = 20.dp) else Modifier
                )
            }
        }
        item {
            NeryvaButton(
                "Escolher avisos",
                onPreferencesClick,
                Modifier.padding(start = 20.dp, top = 24.dp),
                secondary = notices.isNotEmpty()
            )
            if (notices.isNotEmpty()) {
                SettingsParagraph("Avisos de demonstração.", Modifier.padding(top = 16.dp))
            }
        }
    }
}
