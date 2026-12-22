package me.bookk.feature.authorization.presentation.screen.demo

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import me.bookk.designsystem.components.ActionButton
import me.bookk.designsystem.components.AppTopBar
import me.bookk.designsystem.components.SingleSelectField
import me.bookk.designsystem.theme.AppTheme
import me.bookk.designsystem.theme.ThemeMode
import me.bookk.feature.authorization.presentation.sign_up.LegalAcceptance

@Composable
internal fun DemoScreen(state: DemoState) {
    Scaffold(
        modifier = Modifier.systemBarsPadding(),
        topBar = { AppTopBar(state = state.appBar) },
        content = { paddings ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(paddings)
                    .padding(all = 16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(24.dp),
            ) {
                SingleSelectField(
                    state = state.businessKind,
                    modifier = Modifier.fillMaxWidth(),
                )
                LegalAcceptance(state)
            }
        },
        bottomBar = {
            ActionButton(
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth(),
                state = state.startButton,
            )
        },
    )
}

@Preview
@Composable
private fun PreviewDark() {
    AppTheme(themeMode = ThemeMode.DARK) {
        DemoScreen(state = AndroidDemoState())
    }
}

@Preview
@Composable
private fun PreviewLight() {
    AppTheme(themeMode = ThemeMode.LIGHT) {
        DemoScreen(state = AndroidDemoState())
    }
}
