package me.bookk.feature.settings.presentation.accdelete

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.icerock.moko.resources.compose.localized
import me.bookk.designsystem.components.ActionButton
import me.bookk.designsystem.components.AppTopBar
import me.bookk.designsystem.components.InfoNote
import me.bookk.designsystem.components.ObserveNotifications
import me.bookk.designsystem.components.StateSwitch
import me.bookk.designsystem.components.StateTextButton
import me.bookk.designsystem.theme.AppTheme
import me.bookk.designsystem.theme.ThemeMode
import me.bookk.designsystem.theme.color.LocalColors
import me.bookk.feature.settings.presentation.navigation.LocalNavigation

@Composable
internal fun DeleteAccountScreen(state: DeleteAccountState) {
    ObserveNotifications(state.notifications)
    Scaffold(
        topBar = {
            AppTopBar(
                state = state.appBar,
                onNavigationIconClick = LocalNavigation.current.navigateBack,
            )
        },
        content = { DeleteAccountContent(state, Modifier.padding(it)) },
        bottomBar = { DeleteAccountActions(state) },
    )
}

@Composable
private fun DeleteAccountContent(state: DeleteAccountState, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(top = 24.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        state.demoNotice?.let {
            InfoNote(text = it.message.localized(), title = it.title.localized())
        }
        state.pendingDeletion?.let { InfoNote(text = it.localized()) }
        if (state.confirmation.isVisible) {
            Text(
                text = state.confirmationMessage.localized(),
                style = MaterialTheme.typography.bodyLarge,
            )
            StateSwitch(state = state.confirmation)
        }
    }
}

@Composable
private fun DeleteAccountActions(state: DeleteAccountState) {
    Column(
        modifier = Modifier
            .padding(horizontal = 16.dp)
            .padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (state.logOutButton.isVisible) {
            ActionButton(
                modifier = Modifier.fillMaxWidth(),
                state = state.logOutButton,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer,
                    contentColor = LocalColors.current.error,
                ),
            )
        }
        if (state.keepDemoButton.isVisible) {
            StateTextButton(modifier = Modifier.fillMaxWidth(), state = state.keepDemoButton)
        }
        if (state.deleteButton.isVisible) {
            ActionButton(modifier = Modifier.fillMaxWidth(), state = state.deleteButton)
        }
    }
}

@Preview
@Composable
private fun PreviewDark() {
    AppTheme(themeMode = ThemeMode.DARK) {
        DeleteAccountScreen(
            state = AndroidDeleteAccountState(),
        )
    }
}

@Preview
@Composable
private fun PreviewLight() {
    AppTheme(themeMode = ThemeMode.LIGHT) {
        DeleteAccountScreen(
            state = AndroidDeleteAccountState(),
        )
    }
}
