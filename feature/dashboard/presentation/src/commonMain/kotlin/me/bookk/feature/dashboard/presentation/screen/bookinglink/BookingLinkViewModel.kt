package me.bookk.feature.dashboard.presentation.screen.bookinglink

import dev.icerock.moko.resources.desc.desc
import me.bookk.core.config.TelegramBot
import me.bookk.core.coroutine.DispatcherProvider
import me.bookk.core.domain.launch.LaunchParameter
import me.bookk.core.presentation.ViewModel
import me.bookk.core.presentation.VmArgs
import me.bookk.feature.business.domain.api.entity.BusinessLink
import me.bookk.feature.business.domain.api.link.ResolveBusinessLink
import me.bookk.feature.dashboard.presentation.ClientDashboardStateFactory
import org.koin.core.annotation.InjectedParam

class BookingLinkViewModel(
    @InjectedParam private val link: String,
    private val resolveBusinessLink: ResolveBusinessLink,
    private val telegramBot: TelegramBot,
    stateFactory: ClientDashboardStateFactory,
    vmArgs: VmArgs,
) : ViewModel(vmArgs) {

    val uiState: BookingLinkState = stateFactory.createBookingLinkState()

    init {
        openLink()
    }

    private fun openLink() {
        when (val launch = LaunchParameter.parse(link)) {
            is LaunchParameter.Business -> {
                offerTelegram(launch.id.toString())
            }

            is LaunchParameter.BusinessLink -> {
                openLinkName(BusinessLink.normalizeName(launch.name))
            }

            is LaunchParameter.Confirmation,
            LaunchParameter.UnsupportedOperation,
            LaunchParameter.None,
            -> {
                uiState.phase = BookingLinkPhase.NOT_FOUND
            }
        }
    }

    private fun openLinkName(name: String) {
        if (BusinessLink.isValidName(name)) {
            lookUp(name)
        } else {
            uiState.phase = BookingLinkPhase.NOT_FOUND
        }
    }

    private fun lookUp(name: String) {
        launch(
            launchIn = DispatcherProvider.io,
            onStart = { uiState.phase = BookingLinkPhase.LOADING },
            call = { resolveBusinessLink(name) },
            onComplete = { offerTelegram(it.name, linkName = it.name) },
            onError = { handleLookupError(it, name) },
        )
    }

    private fun handleLookupError(error: Throwable, name: String) {
        if (error is ResolveBusinessLink.Error.NotFound) {
            uiState.phase = BookingLinkPhase.NOT_FOUND
        } else {
            offerTelegram(name, linkName = name)
        }
    }

    private fun offerTelegram(startParameter: String, linkName: String? = null) {
        uiState.linkName = linkName?.desc()
        uiState.telegramUrl = "https://t.me/${telegramBot.username}?startapp=$startParameter"
        uiState.phase = BookingLinkPhase.READY
    }
}
