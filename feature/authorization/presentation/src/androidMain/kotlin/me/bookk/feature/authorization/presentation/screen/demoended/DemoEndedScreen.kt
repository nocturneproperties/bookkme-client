package me.bookk.feature.authorization.presentation.screen.demoended

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.icerock.moko.resources.compose.localized
import me.bookk.designsystem.components.ActionButton
import me.bookk.designsystem.components.StateTextButton
import me.bookk.designsystem.theme.AppTheme
import me.bookk.designsystem.theme.ThemeMode
import me.bookk.designsystem.theme.color.LocalColors

@Composable
internal fun DemoEndedScreen(state: DemoEndedState) {
    Scaffold(
        modifier = Modifier.systemBarsPadding(),
        content = { paddings -> Explanation(state, Modifier.padding(paddings)) },
        bottomBar = { Choices(state) },
    )
}

@Composable
private fun Explanation(state: DemoEndedState, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
    ) {
        Text(
            text = state.headline.localized(),
            style = MaterialTheme.typography.displaySmall,
            fontWeight = FontWeight.Bold,
            color = LocalColors.current.primaryText,
        )
        Text(
            text = state.message.localized(),
            style = MaterialTheme.typography.bodyLarge,
            color = LocalColors.current.secondaryText,
        )
    }
}

@Composable
private fun Choices(state: DemoEndedState) {
    Column(
        modifier = Modifier
            .padding(16.dp)
            .fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (state.keepButton.isVisible) {
            ActionButton(modifier = Modifier.fillMaxWidth(), state = state.keepButton)
        }
        if (state.logOutButton.isVisible) {
            StateTextButton(modifier = Modifier.fillMaxWidth(), state = state.logOutButton)
        }
        if (state.signInButton.isVisible) {
            ActionButton(modifier = Modifier.fillMaxWidth(), state = state.signInButton)
        }
    }
}

@Preview
@Composable
private fun PreviewDark() {
    AppTheme(themeMode = ThemeMode.DARK) {
        DemoEndedScreen(state = AndroidDemoEndedState())
    }
}

@Preview
@Composable
private fun PreviewLight() {
    AppTheme(themeMode = ThemeMode.LIGHT) {
        DemoEndedScreen(state = AndroidDemoEndedState())
    }
}
