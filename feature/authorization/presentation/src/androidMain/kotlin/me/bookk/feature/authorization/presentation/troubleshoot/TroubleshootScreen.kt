package me.bookk.feature.authorization.presentation.troubleshoot

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.icerock.moko.resources.compose.localized
import dev.icerock.moko.resources.desc.desc
import dev.icerock.moko.resources.desc.image.ImageDesc
import me.bookk.android.feature.authorization.resources.AuthRes
import me.bookk.designsystem.components.ActionButton
import me.bookk.designsystem.components.AppTopBar
import me.bookk.designsystem.modifier.drawShadow
import me.bookk.designsystem.painter
import me.bookk.designsystem.resources.icon.key
import me.bookk.designsystem.resources.icon.smartphone
import me.bookk.designsystem.theme.AppTheme
import me.bookk.designsystem.theme.ThemeMode
import me.bookk.designsystem.theme.color.LocalColors
import me.bookk.feature.authorization.presentation.navigation.LocalNavigation
import me.bookk.feature.authorization.presentation.troubleshoot.state.TroubleshootReason
import me.bookk.feature.authorization.presentation.troubleshoot.state.TroubleshootState

@Composable
internal fun TroubleshootScreen(state: TroubleshootState) {
    Scaffold(
        modifier = Modifier.systemBarsPadding(),
        topBar = {
            AppTopBar(
                state = state.appBar,
                onNavigationIconClick = LocalNavigation.current.navigateBack,
            )
        },
        content = { paddings ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(paddings)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    modifier = Modifier.padding(bottom = 4.dp),
                    text = state.subtitle.localized(),
                    style = MaterialTheme.typography.bodyLarge,
                    color = LocalColors.current.primaryText,
                )
                state.reasons.forEach { ReasonCard(it) }
            }
        },
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = state.supportPrompt.localized(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = LocalColors.current.secondaryText,
                )
                ActionButton(
                    modifier = Modifier.fillMaxWidth(),
                    state = state.contactSupportButton,
                )
            }
        },
    )
}

@Composable
private fun ReasonCard(reason: TroubleshootReason) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .drawShadow(borderRadius = 16.dp)
            .clip(MaterialTheme.shapes.large)
            .background(LocalColors.current.elevated)
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        ReasonIcon(reason.icon)
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = reason.title.localized(),
                style = MaterialTheme.typography.titleMedium,
                color = LocalColors.current.primaryText,
            )
            Text(
                text = reason.explanation.localized(),
                style = MaterialTheme.typography.bodyMedium,
                color = LocalColors.current.secondaryText,
            )
        }
    }
}

@Composable
private fun ReasonIcon(icon: ImageDesc) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(LocalColors.current.actionText.copy(alpha = ICON_TINT_ALPHA)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            modifier = Modifier.size(22.dp),
            painter = icon.painter(),
            contentDescription = null,
            tint = LocalColors.current.actionText,
        )
    }
}

private const val ICON_TINT_ALPHA = 0.14f

@Preview
@Composable
private fun PreviewDark() {
    AppTheme(themeMode = ThemeMode.DARK) {
        TroubleshootScreen(state = previewState())
    }
}

@Preview
@Composable
private fun PreviewLight() {
    AppTheme(themeMode = ThemeMode.LIGHT) {
        TroubleshootScreen(state = previewState())
    }
}

private fun previewState(): TroubleshootState {
    return AndroidTroubleshootState().apply {
        appBar.title = AuthRes.strings.troubleshoot_title.desc()
        subtitle = AuthRes.strings.troubleshoot_passkey_troubleshoot.desc()
        reasons = listOf(
            TroubleshootReason(
                id = 0,
                icon = ImageDesc.smartphone,
                title = AuthRes.strings.troubleshoot_passkey_lost.desc(),
                explanation = AuthRes.strings.troubleshoot_passkey_lost_description.desc(),
            ),
            TroubleshootReason(
                id = 1,
                icon = ImageDesc.key,
                title = AuthRes.strings.troubleshoot_passkey_missing.desc(),
                explanation = AuthRes.strings.troubleshoot_passkey_missing_description.desc(),
            ),
        )
        supportPrompt = AuthRes.strings.troubleshoot_still_stuck.desc()
        contactSupportButton.text = AuthRes.strings.troubleshoot_contact_support_button.desc()
    }
}
