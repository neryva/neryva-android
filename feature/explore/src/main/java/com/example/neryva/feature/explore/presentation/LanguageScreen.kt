package com.example.neryva.feature.explore.presentation

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.example.neryva.core.designsystem.theme.Coral
import com.example.neryva.feature.explore.R

@Composable
internal fun LanguageScreen(settings: AppSettings, onSettingsChange: (AppSettings) -> Unit, onBackClick: () -> Unit) {
    SettingsPage("Idioma", "Usado nos textos, nas datas e nos números.", onBackClick) {
        item { SettingsSection("Disponível agora") }
        items(AppLanguage.entries) { language ->
            val selected = language == settings.language
            SettingsRow(
                language.label,
                language.region,
                Modifier.selectable(selected, role = Role.RadioButton) {
                    onSettingsChange(settings.copy(language = language))
                }
            ) {
                if (selected) {
                    Icon(painterResource(R.drawable.ic_check), null, tint = Coral, modifier = Modifier.size(24.dp))
                }
            }
            SettingsDivider()
        }
        if (AppLanguage.entries.size == 1) {
            item {
                SettingsParagraph(
                    "Por enquanto, o Neryva só está disponível em português.",
                    Modifier.padding(top = 20.dp)
                )
            }
        }
        item {
            SettingsSection("Como aparece no app")
            SettingsRow("Data", "16 de maio de 2025")
            SettingsDivider()
            SettingsRow("Distância", "2.644 km")
        }
    }
}
