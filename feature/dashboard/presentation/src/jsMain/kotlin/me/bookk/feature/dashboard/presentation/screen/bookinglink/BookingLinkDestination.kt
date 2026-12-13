package me.bookk.feature.dashboard.presentation.screen.bookinglink

import androidx.compose.runtime.Composable
import me.bookk.core.presentation.rememberViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun BookingLinkDestination(link: String) {
    val viewModel = rememberViewModel<BookingLinkViewModel>(link) {
        parametersOf(link)
    }
    BookingLinkScreen(viewModel.uiState)
}
