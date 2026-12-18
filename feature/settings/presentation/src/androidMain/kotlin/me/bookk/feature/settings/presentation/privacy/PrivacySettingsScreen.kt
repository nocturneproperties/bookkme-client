package me.bookk.feature.settings.presentation.privacy

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import dev.icerock.moko.resources.compose.localized
import me.bookk.designsystem.components.AppTopBar
import me.bookk.designsystem.components.StateSwitch
import me.bookk.designsystem.theme.color.LocalColors
import me.bookk.designsystem.uistate.ButtonState

@Composable
internal fun PrivacySettingsScreen(state: PrivacySettingsState) {
    Scaffold(topBar = { AppTopBar(state.appBar) }) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(top = 8.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            DiagnosticsSection(state)
            LegalDocumentsSection(state.legal)
            OpenSourceLicensesRow(state.openSourceLicenses)
        }
    }
}

@Composable
private fun OpenSourceLicensesRow(state: ButtonState) {
    Row(
        modifier = Modifier
            .padding(horizontal = 16.dp)
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .background(LocalColors.current.elevated)
            .clickable(role = Role.Button, onClick = { state.onClick?.invoke() })
            .heightIn(min = 56.dp)
            .padding(horizontal = 24.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            modifier = Modifier.weight(1f),
            text = state.text.localized(),
            style = MaterialTheme.typography.titleMedium,
            color = LocalColors.current.primaryText,
        )
        Icon(
            imageVector = Icons.AutoMirrored.Filled.OpenInNew,
            contentDescription = null,
            tint = LocalColors.current.secondaryText,
            modifier = Modifier.size(18.dp),
        )
    }
}

@Composable
private fun DiagnosticsSection(state: PrivacySettingsState) {
    Column(
        modifier = Modifier
            .padding(horizontal = 16.dp)
            .fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            modifier = Modifier.padding(horizontal = 16.dp),
            text = state.diagnosticsTitle.localized(),
            style = MaterialTheme.typography.titleMedium,
            color = LocalColors.current.header,
        )
        StateSwitch(state = state.crashReporting)
        Text(
            modifier = Modifier.padding(horizontal = 16.dp),
            text = state.crashReportingDescription.localized(),
            style = MaterialTheme.typography.bodySmall,
            color = LocalColors.current.secondaryText,
        )
    }
}
