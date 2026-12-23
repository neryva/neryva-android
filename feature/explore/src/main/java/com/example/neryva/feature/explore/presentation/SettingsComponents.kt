package com.example.neryva.feature.explore.presentation

import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.neryva.core.designsystem.component.NeryvaIconButton
import com.example.neryva.core.designsystem.theme.Abyss
import com.example.neryva.core.designsystem.theme.Coral
import com.example.neryva.core.designsystem.theme.ElevatedSurface
import com.example.neryva.core.designsystem.theme.PrimaryText
import com.example.neryva.core.designsystem.theme.SecondaryText
import com.example.neryva.core.designsystem.theme.SubtleBorder
import com.example.neryva.feature.explore.R

@Composable
internal fun SettingsPage(title: String, subtitle: String, onBackClick: () -> Unit, content: LazyListScope.() -> Unit) {
    Column(Modifier.fillMaxSize().background(Abyss).statusBarsPadding().navigationBarsPadding()) {
        Box(Modifier.padding(start = 16.dp, top = 8.dp, bottom = 8.dp)) {
            NeryvaIconButton("Voltar", onBackClick, size = 48.dp) {
                Icon(painterResource(R.drawable.ic_arrow_back), null, tint = PrimaryText, modifier = Modifier.size(24.dp))
            }
        }
        LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(top = 8.dp, bottom = 32.dp)) {
            item { ScreenTitle(title, subtitle, Modifier.padding(horizontal = 20.dp)) }
            content()
        }
    }
}

@Composable
internal fun SettingsSection(title: String) {
    Text(
        title,
        color = PrimaryText,
        style = MaterialTheme.typography.titleLarge,
        modifier = Modifier
            .padding(start = 20.dp, end = 20.dp, top = 32.dp, bottom = 8.dp)
            .semantics { heading() }
    )
}

@Composable
internal fun SettingsDivider() {
    Box(Modifier.fillMaxWidth().padding(horizontal = 20.dp).height(1.dp).background(PrimaryText.copy(alpha = 0.12f)))
}

@Composable
internal fun SettingsRow(
    title: String,
    description: String?,
    modifier: Modifier = Modifier,
    @DrawableRes icon: Int? = null,
    trailing: @Composable () -> Unit = {}
) {
    Row(
        modifier.fillMaxWidth().heightIn(min = 72.dp).padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(
                painterResource(icon),
                contentDescription = null,
                tint = SecondaryText,
                modifier = Modifier.padding(end = 18.dp).size(24.dp)
            )
        }
        Column(Modifier.weight(1f).padding(end = 16.dp)) {
            Text(title, color = PrimaryText, style = MaterialTheme.typography.bodyLarge)
            if (description != null) {
                Text(description, color = SecondaryText, style = MaterialTheme.typography.bodyMedium)
            }
        }
        trailing()
    }
}

@Composable
internal fun SettingsLink(
    title: String,
    description: String?,
    onClick: () -> Unit,
    @DrawableRes icon: Int? = null,
    modifier: Modifier = Modifier
) {
    SettingsRow(title, description, modifier.clickable(role = Role.Button, onClick = onClick), icon) {
        Icon(
            painterResource(R.drawable.ic_chevron_right),
            contentDescription = null,
            tint = SecondaryText,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
internal fun SettingsSwitch(
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    enabled: Boolean = true
) {
    SettingsRow(
        title,
        description,
        Modifier
            .toggleable(checked, enabled = enabled, role = Role.Switch, onValueChange = onCheckedChange)
            .alpha(if (enabled) 1f else 0.55f)
    ) {
        Switch(
            checked = checked,
            onCheckedChange = null,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Abyss,
                checkedTrackColor = Coral,
                uncheckedThumbColor = SecondaryText,
                uncheckedTrackColor = ElevatedSurface,
                uncheckedBorderColor = SubtleBorder
            )
        )
    }
}

@Composable
internal fun SettingsParagraph(text: String, modifier: Modifier = Modifier) {
    Text(
        text,
        color = SecondaryText,
        style = MaterialTheme.typography.bodyLarge,
        modifier = modifier.padding(horizontal = 20.dp)
    )
}

internal fun Context.openOrExplain(intent: Intent, failure: String) {
    runCatching { startActivity(intent) }.onFailure { Toast.makeText(this, failure, Toast.LENGTH_SHORT).show() }
}
