package me.bookk.feature.authorization.presentation.sign_in

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import me.bookk.designsystem.components.ActionButton
import me.bookk.designsystem.components.AppTopBar
import me.bookk.designsystem.components.StateTextButton
import me.bookk.designsystem.theme.AppTheme
import me.bookk.designsystem.theme.ThemeMode
import me.bookk.feature.authorization.presentation.navigation.LocalNavigation
import me.bookk.feature.authorization.presentation.sign_in.state.SignInEventListener
import me.bookk.feature.authorization.presentation.sign_in.state.SignInState

@Composable
fun SignInScreen(state: SignInState, listener: SignInEventListener) {
    Scaffold(
        modifier = Modifier
            .systemBarsPadding()
            .imePadding(),
        topBar = {
            AppTopBar(state = state.appBar)
        },
        content = {},
        bottomBar = {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ActionButton(
                    modifier = Modifier.fillMaxWidth(),
                    state = state.signInButton,
                    onClick = listener::onSignInClick,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StateTextButton(
                        modifier = Modifier.weight(1f),
                        state = state.troubleshootButton,
                        onClick = LocalNavigation.current.navigateToTroubleshoot,
                    )
                    StateTextButton(
                        modifier = Modifier.weight(1f),
                        state = state.signUpButton,
                        onClick = LocalNavigation.current.navigateToSignUp,
                    )
                }
            }
        },
    )
}

@Preview
@Composable
private fun PreviewDark() {
    AppTheme(themeMode = ThemeMode.DARK) {
        SignInScreen(
            state = AndroidSignInState(),
            listener = mockListener(),
        )
    }
}

@Preview
@Composable
private fun PreviewLight() {
    AppTheme(themeMode = ThemeMode.LIGHT) {
        SignInScreen(
            state = AndroidSignInState(),
            listener = mockListener(),
        )
    }
}

private fun mockListener() = object : SignInEventListener {
    override fun onBackClick() {
    }

    override fun onSignInClick() {
    }
}
