package me.bookk.client.pages

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.varabyte.kobweb.compose.foundation.layout.Column
import com.varabyte.kobweb.compose.ui.Alignment
import com.varabyte.kobweb.core.Page
import com.varabyte.kobweb.core.init.InitRoute
import com.varabyte.kobweb.core.init.InitRouteContext
import com.varabyte.kobweb.core.rememberPageContext
import com.varabyte.kobweb.silk.style.toModifier
import dev.icerock.moko.resources.desc.desc
import me.bookk.client.di.initClientApp
import me.bookk.client.layout.ClientPageHead
import me.bookk.client.navigation.ClientLink
import me.bookk.client.resources.ClientRes
import me.bookk.client.telegram.TelegramMessageLayout
import me.bookk.client.telegram.TelegramMessageLink
import me.bookk.core.config.SiteUrl
import me.bookk.designsystem.resources.WebLocalization
import me.bookk.feature.dashboard.presentation.screen.bookinglink.BookingLinkDestination
import org.koin.mp.KoinPlatform

private const val LINK_PARAM = "link"

@InitRoute
fun initBookingLinkPage(ctx: InitRouteContext) {
    WebLocalization.show(preferredPageLanguage())
    initClientApp()
}

@Page("{link}")
@Composable
fun BookingLinkPage() {
    val link = rememberPageContext().route.dynamicParams[LINK_PARAM].orEmpty()
    ClientPageHead(
        title = ClientRes.strings.client_link_title.desc(),
        description = ClientRes.strings.client_telegram_description.desc(),
    )
    Column(
        TelegramPageStyle.toModifier(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        TelegramMessageLayout {
            BookingLinkDestination(link)
            HowBookingWorksLink()
        }
    }
}

@Composable
private fun HowBookingWorksLink() {
    val siteUrl = remember { KoinPlatform.getKoin().get<SiteUrl>() }
    TelegramMessageLink(
        ClientLink.siteClientGuides(
            ClientRes.strings.client_telegram_outside_link.desc(),
            siteUrl,
        ),
    )
}
