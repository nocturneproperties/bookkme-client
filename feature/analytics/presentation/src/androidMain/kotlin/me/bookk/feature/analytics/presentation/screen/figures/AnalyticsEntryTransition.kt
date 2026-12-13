package me.bookk.feature.analytics.presentation.screen.figures

import androidx.compose.animation.EnterExitState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.navigation3.ui.LocalNavAnimatedContentScope

@Composable
internal fun rememberIsEntryTransitionFinished(): Boolean {
    val transition = LocalNavAnimatedContentScope.current.transition
    val isEntered = transition.currentState == EnterExitState.Visible &&
        transition.targetState == EnterExitState.Visible
    var wasEntered by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(isEntered) {
        if (isEntered) wasEntered = true
    }
    return wasEntered || isEntered
}
