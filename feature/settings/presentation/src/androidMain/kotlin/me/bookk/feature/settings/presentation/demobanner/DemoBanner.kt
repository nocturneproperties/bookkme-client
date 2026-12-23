package me.bookk.feature.settings.presentation.demobanner

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.runtime.Composable
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import me.bookk.designsystem.components.AlertStrip
import me.bookk.designsystem.components.AlertStripTone
import me.bookk.designsystem.components.ObserveNavigation
import org.koin.androidx.compose.koinViewModel

@Composable
fun DemoBanner(isHomeShown: Boolean, onKeepDemo: () -> Unit) {
    val viewModel: DemoBannerViewModel = koinViewModel()
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.onAppResumed() }
    AnimatedVisibility(
        visible = viewModel.uiState.isVisible && isHomeShown,
        enter = expandVertically(),
        exit = shrinkVertically(),
    ) {
        AlertStrip(
            text = viewModel.uiState.message,
            action = viewModel.uiState.keepButton,
            icon = viewModel.uiState.icon,
            tone = AlertStripTone.WARNING,
        )
    }
    ObserveNavigation(viewModel.uiState.navigation) {
        when (it) {
            DemoBannerDestinations.KeepDemo -> onKeepDemo()
        }
    }
}
