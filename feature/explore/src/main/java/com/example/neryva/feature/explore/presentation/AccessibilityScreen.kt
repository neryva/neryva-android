package com.example.neryva.feature.explore.presentation

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.neryva.core.designsystem.theme.Coral
import com.example.neryva.core.designsystem.theme.NeryvaShape
import com.example.neryva.core.designsystem.theme.Panel
import com.example.neryva.core.designsystem.theme.PrimaryText
import com.example.neryva.core.designsystem.theme.SubtleBorder

@Composable
internal fun AccessibilityScreen(settings: AppSettings, onSettingsChange: (AppSettings) -> Unit, onBackClick: () -> Unit) {
    val context = LocalContext.current
    val systemReducedMotion = rememberSystemReducedMotion()
    val reducedMotion = settings.reduceMotion || systemReducedMotion

    SettingsPage("Acessibilidade", "Deixe o app mais confortável de ler e de ver.", onBackClick) {
        item { LivePreview(Modifier.padding(start = 20.dp, end = 20.dp, top = 24.dp)) }
        item {
            SettingsSection("Tamanho do texto")
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 6.dp).selectableGroup(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                TextSize.entries.forEach { size ->
                    TextSizeOption(size, size == settings.textSize, Modifier.weight(1f)) {
                        onSettingsChange(settings.copy(textSize = size))
                    }
                }
            }
        }
        item {
            SettingsSection("Movimento")
            SettingsSwitch(
                "Reduzir movimento",
                if (systemReducedMotion) {
                    "Já ativado pelas configurações do aparelho."
                } else {
                    "Para o balanço dos animais e troca vídeos por fotos."
                },
                checked = reducedMotion,
                onCheckedChange = { onSettingsChange(settings.copy(reduceMotion = it)) },
                enabled = !systemReducedMotion
            )
            SettingsDivider()
            SettingsSwitch(
                "Reproduzir vídeos",
                if (reducedMotion) {
                    "Indisponível com o movimento reduzido."
                } else {
                    "Desligue para ver fotos no lugar dos vídeos."
                },
                checked = settings.playVideos && !reducedMotion,
                onCheckedChange = { onSettingsChange(settings.copy(playVideos = it)) },
                enabled = !reducedMotion
            )
        }
        item {
            SettingsSection("No aparelho")
            SettingsLink(
                "Acessibilidade do Android",
                "Leitor de tela, contraste e ampliação",
                onClick = {
                    context.openOrExplain(
                        Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS),
                        "Não foi possível abrir as configurações do aparelho."
                    )
                }
            )
        }
    }
}

@Composable
private fun LivePreview(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxWidth().heightIn(min = 220.dp).clip(NeryvaShape.large)) {
        SpeciesVisual("oceanic-manta-ray", null, Modifier.matchParentSize())
        DepthScrim(Modifier.matchParentSize())
        Column(Modifier.align(Alignment.BottomStart).padding(horizontal = 18.dp, vertical = 16.dp)) {
            Text("Jamanta-oceânica", color = PrimaryText, style = MaterialTheme.typography.headlineMedium)
            Text("Os textos do app ficam assim.", color = PrimaryText, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun TextSizeOption(size: TextSize, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Column(
        modifier
            .clip(NeryvaShape.small)
            .background(Panel)
            .border(if (selected) 2.dp else 1.dp, if (selected) Coral else SubtleBorder, NeryvaShape.small)
            .selectable(selected, role = Role.RadioButton, onClick = onClick)
            .padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text("Aa", color = PrimaryText, fontSize = (20 * size.scale).sp, lineHeight = 34.sp)
        Text(size.label, color = PrimaryText, style = MaterialTheme.typography.bodyMedium)
    }
}
