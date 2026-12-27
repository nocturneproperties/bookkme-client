package me.bookk.feature.booking.presentation.screen.sent

import androidx.compose.runtime.Composable
import com.varabyte.kobweb.compose.css.BoxSizing
import com.varabyte.kobweb.compose.css.FontWeight
import com.varabyte.kobweb.compose.foundation.layout.Arrangement
import com.varabyte.kobweb.compose.foundation.layout.Column
import com.varabyte.kobweb.compose.foundation.layout.Row
import com.varabyte.kobweb.compose.ui.Alignment
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.boxSizing
import com.varabyte.kobweb.compose.ui.modifiers.fillMaxWidth
import com.varabyte.kobweb.compose.ui.modifiers.flexGrow
import com.varabyte.kobweb.compose.ui.modifiers.flexShrink
import com.varabyte.kobweb.compose.ui.modifiers.fontSize
import com.varabyte.kobweb.compose.ui.modifiers.fontWeight
import com.varabyte.kobweb.compose.ui.modifiers.gap
import com.varabyte.kobweb.compose.ui.modifiers.margin
import com.varabyte.kobweb.compose.ui.modifiers.maxWidth
import com.varabyte.kobweb.compose.ui.modifiers.minWidth
import com.varabyte.kobweb.compose.ui.modifiers.padding
import com.varabyte.kobweb.compose.ui.modifiers.size
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.GeneralKind
import com.varabyte.kobweb.silk.style.toModifier
import dev.icerock.moko.resources.desc.desc
import library.telegram.TelegramAppTopBar
import library.telegram.TelegramMainButton
import library.telegram.TelegramWebApp
import me.bookk.android.designsystem.resources.DesignSystem
import me.bookk.android.feature.booking.resources.BookingRes
import me.bookk.designsystem.components.CardButton
import me.bookk.designsystem.components.Heading
import me.bookk.designsystem.components.HeadingLevel
import me.bookk.designsystem.components.StatusPill
import me.bookk.designsystem.components.SuccessMark
import me.bookk.designsystem.components.TextBlock
import me.bookk.designsystem.components.TextButton
import me.bookk.designsystem.components.TintedIcon
import me.bookk.designsystem.resources.color.ColorToken
import me.bookk.designsystem.theme.BodyLargeTextStyle
import me.bookk.designsystem.theme.BodyMediumTextStyle
import me.bookk.designsystem.theme.HeadlineLargeTextStyle
import me.bookk.designsystem.theme.HeadlineSmallTextStyle
import me.bookk.designsystem.theme.secondary
import me.bookk.feature.booking.presentation.screen.BookingBusinessCard
import org.jetbrains.compose.web.css.cssRem
import org.jetbrains.compose.web.css.px

private val BookingSentModifier = Modifier
    .fillMaxWidth()
    .flexGrow(1)
    .maxWidth(40.cssRem)
    .boxSizing(BoxSizing.BorderBox)
    .padding(top = 1.cssRem, bottom = 1.5.cssRem, leftRight = 1.cssRem)
    .gap(1.cssRem)

@Composable
internal fun BookingSentScreen(state: BookingSentState, webApp: TelegramWebApp) {
    TelegramAppTopBar(webApp, state.appBar)
    TelegramMainButton(webApp, state.doneButton)
    Column(BookingSentModifier, horizontalAlignment = Alignment.CenterHorizontally) {
        SuccessHeader()
        state.booking?.let { SentBookingCard(it) }
        state.business?.let { BookingBusinessCard(it, HeadingLevel.H2) }
        TextButton(state.bookAgainButton)
    }
}

@Composable
private fun SuccessHeader() {
    Row(
        Modifier.fillMaxWidth().gap(0.875.cssRem),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SuccessMark()
        Column(
            Modifier
                .flexGrow(1)
                .minWidth(0.px)
                .gap(0.125.cssRem),
        ) {
            Heading(
                BookingRes.strings.booking_sent_title.desc(),
                HeadingLevel.H1,
                textModifier(HeadlineLargeTextStyle)
                    .fontSize(1.75.cssRem)
                    .fontWeight(FontWeight.ExtraBold),
            )
            TextBlock(
                BookingRes.strings.booking_sent_message.desc(),
                textModifier(BodyLargeTextStyle).secondary(),
            )
        }
    }
}

@Composable
private fun SentBookingCard(booking: SentBookingItem) {
    CardButton(
        onClick = booking.onClick,
        modifier = Modifier.padding(1.cssRem),
    ) {
        Column(
            Modifier
                .flexGrow(1)
                .minWidth(0.px)
                .gap(0.75.cssRem),
        ) {
            StatusRow(booking)
            Column(Modifier.gap(0.125.cssRem)) {
                TextBlock(
                    booking.day,
                    textModifier(HeadlineSmallTextStyle).fontWeight(FontWeight.Bold),
                )
                TextBlock(booking.details, textModifier(BodyLargeTextStyle).secondary())
            }
            BookedServices(booking)
        }
    }
}

@Composable
private fun BookedServices(booking: SentBookingItem) {
    Column(Modifier.gap(0.125.cssRem)) {
        TextBlock(
            booking.total,
            textModifier(BodyMediumTextStyle).fontWeight(FontWeight.SemiBold),
        )
        booking.serviceGroups.forEach {
            TextBlock(it, textModifier(BodyMediumTextStyle).secondary())
        }
    }
}

@Composable
private fun StatusRow(booking: SentBookingItem) {
    Row(
        Modifier.fillMaxWidth().gap(1.cssRem),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        StatusPill(booking.status, booking.statusColor)
        TintedIcon(
            DesignSystem.images.material_chevron_right,
            ColorToken.SecondaryText,
            Modifier.size(1.25.cssRem).flexShrink(0),
        )
    }
}

@Composable
private fun textModifier(style: CssStyle<GeneralKind>): Modifier {
    return style
        .toModifier()
        .margin(0.px)
}
