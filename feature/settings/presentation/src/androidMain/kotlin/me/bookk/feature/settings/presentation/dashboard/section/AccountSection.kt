package me.bookk.feature.settings.presentation.dashboard.section

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.icerock.moko.resources.compose.localized
import me.bookk.designsystem.components.SectionItem
import me.bookk.designsystem.theme.color.LocalColors
import me.bookk.feature.settings.presentation.dashboard.AccountSection
import me.bookk.feature.settings.presentation.dashboard.LocalDashboardEventListener
import me.bookk.feature.settings.presentation.navigation.LocalNavigation

@Composable
internal fun AccountSection(state: AccountSection) {
    Column(
        modifier = Modifier
            .padding(horizontal = 16.dp)
            .fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            modifier = Modifier.padding(horizontal = 16.dp),
            text = state.title.localized(),
            style = MaterialTheme.typography.titleMedium,
            color = LocalColors.current.header,
        )

        Column(
            modifier = Modifier.background(
                LocalColors.current.elevated,
                shape = MaterialTheme.shapes.large,
            ),
        ) {
            if (state.keepDemo.isVisible) {
                SectionItem(
                    text = state.keepDemo.text.localized(),
                    subtitle = state.keepDemoStatus.localized(),
                    icon = state.keepDemo.icon,
                    iconColor = LocalColors.current.actionText,
                    onClick = { state.keepDemo.onClick?.invoke() },
                )
                HorizontalDivider(Modifier.padding(horizontal = 16.dp))
            }
            SectionItem(
                text = state.notifications.text.localized(),
                icon = state.notifications.icon,
                onClick = { state.notifications.onClick?.invoke() },
            )
            HorizontalDivider(Modifier.padding(horizontal = 16.dp))
            SectionItem(
                text = state.changeEmail.text.localized(),
                icon = state.changeEmail.icon,
                onClick = LocalNavigation.current.navigateToChangeEmail,
            )
            HorizontalDivider(Modifier.padding(horizontal = 16.dp))
            SectionItem(
                text = state.passkey.text.localized(),
                icon = state.passkey.icon,
                onClick = LocalNavigation.current.navigateToPasskey,
            )
            HorizontalDivider(Modifier.padding(horizontal = 16.dp))
            SectionItem(
                text = state.privacy.text.localized(),
                icon = state.privacy.icon,
                trailingText = state.privacyStatus?.localized(),
                onClick = { state.privacy.onClick?.invoke() },
            )
            HorizontalDivider(Modifier.padding(horizontal = 16.dp))
            SectionItem(
                text = state.dataExport.text.localized(),
                icon = state.dataExport.icon,
                onClick = { state.dataExport.onClick?.invoke() },
            )
            HorizontalDivider(Modifier.padding(horizontal = 16.dp))
            SectionItem(
                text = state.logout.text.localized(),
                icon = state.logout.icon,
                onClick = LocalDashboardEventListener.current.performLogout,
            )
            HorizontalDivider(Modifier.padding(horizontal = 16.dp))
            SectionItem(
                text = state.deleteAccount.text.localized(),
                icon = state.deleteAccount.icon,
                color = LocalColors.current.error,
                iconColor = LocalColors.current.error,
                onClick = { state.deleteAccount.onClick?.invoke() },
            )
        }
    }
}
