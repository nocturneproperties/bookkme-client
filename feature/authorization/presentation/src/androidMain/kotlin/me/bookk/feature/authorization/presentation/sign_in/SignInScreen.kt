package me.bookk.feature.authorization.presentation.sign_in

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.icerock.moko.resources.compose.localized
import me.bookk.android.feature.authorization.R
import me.bookk.designsystem.components.ActionButton
import me.bookk.designsystem.components.AppCard
import me.bookk.designsystem.components.SectionItem
import me.bookk.designsystem.components.StateTextButton
import me.bookk.designsystem.theme.AppTheme
import me.bookk.designsystem.theme.ThemeMode
import me.bookk.designsystem.theme.color.LocalColors
import me.bookk.feature.authorization.presentation.navigation.LocalNavigation
import me.bookk.feature.authorization.presentation.sign_in.state.SignInEventListener
import me.bookk.feature.authorization.presentation.sign_in.state.SignInState

@Composable
fun SignInScreen(state: SignInState, listener: SignInEventListener) {
    Scaffold(
        modifier = Modifier
            .systemBarsPadding()
            .imePadding(),
        content = { paddings -> DemoOffer(state, Modifier.padding(paddings)) },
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

@Composable
private fun DemoOffer(state: SignInState, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Logo()
        Text(
            modifier = Modifier.padding(top = 24.dp, bottom = 32.dp),
            text = state.demoHeadline.localized(),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = LocalColors.current.primaryText,
            textAlign = TextAlign.Center,
        )
        AppCard {
            SectionItem(
                text = state.demoButton.text.localized(),
                onClick = { state.demoButton.onClick?.invoke() },
                trailingText = state.demoLength.localized(),
                trailingColor = LocalColors.current.secondaryText,
                icon = state.demoButton.icon,
                iconColor = LocalColors.current.actionText,
            )
        }
        Text(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 8.dp),
            text = state.demoDescription.localized(),
            style = MaterialTheme.typography.bodySmall,
            color = LocalColors.current.secondaryText,
        )
    }
}

@Composable
private fun Logo() {
    val isLight = LocalColors.current.background.luminance() > 0.5f
    Image(
        painter = painterResource(if (isLight) R.drawable.logo_light else R.drawable.logo_dark),
        contentDescription = null,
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
