package com.example.neryva.feature.explore.presentation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.example.neryva.core.designsystem.theme.Coral
import com.example.neryva.feature.explore.R

@Composable
internal fun SettingsScreen(
    settings: AppSettings,
    onBackClick: () -> Unit,
    onLanguageClick: () -> Unit,
    onAccessibilityClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    onScientificSourcesClick: () -> Unit,
    onAboutClick: () -> Unit,
    onRestoreClick: () -> Unit
) {
    val motion = if (rememberReducedMotion()) "movimento reduzido" else "movimento normal"
    val notifications = listOf(settings.notifyRecords, settings.notifyFavorites, settings.notifyDiscoveries).count { it }

    SettingsPage("Configurações", "O Neryva do seu jeito.", onBackClick) {
        item {
            SettingsSection("Preferências")
            SettingsLink(
                "Idioma",
                "${settings.language.label} (${settings.language.region})",
                onLanguageClick,
                R.drawable.ic_language
            )
            SettingsDivider()
            SettingsLink(
                "Acessibilidade",
                "Texto ${settings.textSize.label.lowercase()}, $motion",
                onAccessibilityClick,
                R.drawable.ic_accessibility
            )
            SettingsDivider()
            SettingsLink(
                "Notificações",
                when (notifications) {
                    0 -> "Todas desligadas"
                    1 -> "1 de 3 ligada"
                    else -> "$notifications de 3 ligadas"
                },
                onNotificationsClick,
                R.drawable.ic_notifications
            )
        }
        item {
            SettingsSection("Informações")
            SettingsLink("Fontes científicas", "Referências e limites dos dados", onScientificSourcesClick, R.drawable.ic_book)
            SettingsDivider()
            SettingsLink("Sobre o Neryva", "Missão, tecnologia e versão", onAboutClick, R.drawable.ic_info)
        }
        if (settings != AppSettings()) {
            item {
                Text(
                    "Restaurar configurações padrão",
                    color = Coral,
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier
                        .padding(top = 20.dp)
                        .clickable(role = Role.Button, onClick = onRestoreClick)
                        .heightIn(min = 48.dp)
                        .wrapContentHeight()
                        .padding(horizontal = 20.dp)
                )
            }
        }
    }
}
