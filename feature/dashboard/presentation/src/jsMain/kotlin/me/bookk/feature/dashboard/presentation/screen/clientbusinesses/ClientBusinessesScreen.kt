package me.bookk.feature.dashboard.presentation.screen.clientbusinesses

import androidx.compose.runtime.Composable
import com.varabyte.kobweb.compose.css.BoxSizing
import com.varabyte.kobweb.compose.css.FontWeight
import com.varabyte.kobweb.compose.foundation.layout.Column
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.borderRadius
import com.varabyte.kobweb.compose.ui.modifiers.boxSizing
import com.varabyte.kobweb.compose.ui.modifiers.fillMaxWidth
import com.varabyte.kobweb.compose.ui.modifiers.flexGrow
import com.varabyte.kobweb.compose.ui.modifiers.fontWeight
import com.varabyte.kobweb.compose.ui.modifiers.gap
import com.varabyte.kobweb.compose.ui.modifiers.margin
import com.varabyte.kobweb.compose.ui.modifiers.maxWidth
import com.varabyte.kobweb.compose.ui.modifiers.minWidth
import com.varabyte.kobweb.compose.ui.modifiers.padding
import com.varabyte.kobweb.compose.ui.modifiers.size
import com.varabyte.kobweb.silk.style.toModifier
import dev.icerock.moko.resources.desc.desc
import library.telegram.TelegramAppTopBar
import library.telegram.TelegramWebApp
import me.bookk.android.feature.dashboard.resources.DashboardRes
import me.bookk.designsystem.components.Avatar
import me.bookk.designsystem.components.CardList
import me.bookk.designsystem.components.Heading
import me.bookk.designsystem.components.HeadingLevel
import me.bookk.designsystem.components.ListRowButton
import me.bookk.designsystem.components.TextBlock
import me.bookk.designsystem.components.maxLines
import me.bookk.designsystem.theme.BodyLargeTextStyle
import me.bookk.designsystem.theme.BodyMediumTextStyle
import me.bookk.designsystem.theme.HeadlineLargeTextStyle
import me.bookk.designsystem.theme.secondary
import me.bookk.feature.dashboard.presentation.screen.clienthome.SavedBusinessItem
import org.jetbrains.compose.web.css.cssRem
import org.jetbrains.compose.web.css.px

private const val BUSINESS_NAME_LINES = 2
private const val BUSINESS_NAME_LINE_HEIGHT = 1.375
private const val BUSINESS_SUBTITLE_LINES = 1
private const val BUSINESS_SUBTITLE_LINE_HEIGHT = 1.43

private val ClientBusinessesModifier = Modifier
    .fillMaxWidth()
    .flexGrow(1)
    .maxWidth(40.cssRem)
    .boxSizing(BoxSizing.BorderBox)
    .padding(top = 0.75.cssRem, bottom = 1.5.cssRem, leftRight = 1.cssRem)
    .gap(1.25.cssRem)

@Composable
internal fun ClientBusinessesScreen(state: ClientBusinessesState, webApp: TelegramWebApp) {
    TelegramAppTopBar(webApp, state.appBar)
    Column(ClientBusinessesModifier) {
        Heading(
            DashboardRes.strings.dashboard_client_businesses_title.desc(),
            HeadingLevel.H1,
            HeadlineLargeTextStyle
                .toModifier()
                .fontWeight(FontWeight.ExtraBold)
                .margin(0.px),
        )
        CardList(
            state.businesses,
            key = { it.id },
            dividerModifier = Modifier.padding(left = 4.25.cssRem, right = 1.cssRem),
        ) { BusinessRow(it) }
    }
}

@Composable
private fun BusinessRow(item: SavedBusinessItem) {
    ListRowButton(item.onClick) {
        Avatar(
            item.initials,
            item.logoUrl,
            Modifier
                .size(2.5.cssRem)
                .borderRadius(0.75.cssRem),
        )
        Column(
            Modifier
                .flexGrow(1)
                .minWidth(0.px),
        ) {
            TextBlock(
                item.name.desc(),
                BodyLargeTextStyle
                    .toModifier()
                    .fontWeight(FontWeight.SemiBold)
                    .margin(0.px)
                    .maxLines(BUSINESS_NAME_LINES, BUSINESS_NAME_LINE_HEIGHT),
            )
            TextBlock(
                item.subtitle,
                BodyMediumTextStyle
                    .toModifier()
                    .margin(0.px)
                    .maxLines(BUSINESS_SUBTITLE_LINES, BUSINESS_SUBTITLE_LINE_HEIGHT)
                    .secondary(),
            )
        }
    }
}
