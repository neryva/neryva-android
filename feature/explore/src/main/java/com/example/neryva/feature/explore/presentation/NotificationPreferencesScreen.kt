package com.example.neryva.feature.explore.presentation

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
internal fun NotificationPreferencesScreen(
    settings: AppSettings,
    onSettingsChange: (AppSettings) -> Unit,
    onNotificationsClick: () -> Unit,
    onBackClick: () -> Unit
) {
    SettingsPage("Notificações", "Escolha o que aparece na sua lista de avisos.", onBackClick) {
        item {
            SettingsSection("Quero saber sobre")
            SettingsSwitch(
                "Novos registros",
                "Quando um animal ganha uma nova posição.",
                settings.notifyRecords,
                { onSettingsChange(settings.copy(notifyRecords = it)) }
            )
            SettingsDivider()
            SettingsSwitch(
                "Animais favoritos",
                "Novidades dos animais que você salvou.",
                settings.notifyFavorites,
                { onSettingsChange(settings.copy(notifyFavorites = it)) }
            )
            SettingsDivider()
            SettingsSwitch(
                "Descobertas",
                "Novas histórias sobre a vida marinha.",
                settings.notifyDiscoveries,
                { onSettingsChange(settings.copy(notifyDiscoveries = it)) }
            )
        }
        item {
            SettingsSection("Seus avisos")
            SettingsLink("Ver lista de avisos", null, onNotificationsClick)
            SettingsParagraph(
                "Os avisos aparecem só dentro do app. O Neryva não envia alertas para o celular.",
                Modifier.padding(top = 12.dp)
            )
        }
    }
}
