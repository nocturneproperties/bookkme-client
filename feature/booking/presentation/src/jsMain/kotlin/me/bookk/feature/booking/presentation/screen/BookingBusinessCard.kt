package me.bookk.feature.booking.presentation.screen

import androidx.compose.runtime.Composable
import com.varabyte.kobweb.compose.css.BoxSizing
import com.varabyte.kobweb.compose.css.OverflowWrap
import com.varabyte.kobweb.compose.foundation.layout.Arrangement
import com.varabyte.kobweb.compose.foundation.layout.Column
import com.varabyte.kobweb.compose.foundation.layout.Row
import com.varabyte.kobweb.compose.ui.Alignment
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.borderRadius
import com.varabyte.kobweb.compose.ui.modifiers.boxSizing
import com.varabyte.kobweb.compose.ui.modifiers.fillMaxWidth
import com.varabyte.kobweb.compose.ui.modifiers.flexGrow
import com.varabyte.kobweb.compose.ui.modifiers.gap
import com.varabyte.kobweb.compose.ui.modifiers.margin
import com.varabyte.kobweb.compose.ui.modifiers.minWidth
import com.varabyte.kobweb.compose.ui.modifiers.overflowWrap
import com.varabyte.kobweb.compose.ui.modifiers.padding
import com.varabyte.kobweb.compose.ui.modifiers.size
import com.varabyte.kobweb.silk.style.toModifier
import me.bookk.designsystem.components.AppCard
import me.bookk.designsystem.components.Avatar
import me.bookk.designsystem.components.Heading
import me.bookk.designsystem.components.HeadingLevel
import me.bookk.designsystem.components.HorizontalDivider
import me.bookk.designsystem.components.IconActionButton
import me.bookk.designsystem.components.IconLabelButton
import me.bookk.designsystem.components.TextBlock
import me.bookk.designsystem.theme.BodyMediumTextStyle
import me.bookk.designsystem.theme.TitleMediumTextStyle
import me.bookk.designsystem.theme.secondary
import org.jetbrains.compose.web.css.cssRem
import org.jetbrains.compose.web.css.px

private const val CONTACTS_SPREAD_OVER_ROW = 4

@Composable
internal fun BookingBusinessCard(business: BookingBusinessItem, nameLevel: HeadingLevel) {
    AppCard(
        Modifier
            .fillMaxWidth()
            .boxSizing(BoxSizing.BorderBox)
            .padding(1.cssRem)
            .gap(0.875.cssRem),
    ) {
        BusinessHeader(business, nameLevel)
        business.navigate?.let { IconActionButton(it.label, it.icon, it.onClick) }
        if (business.contacts.isNotEmpty()) {
            HorizontalDivider()
            ContactsRow(business.contacts)
        }
    }
}

@Composable
private fun BusinessHeader(business: BookingBusinessItem, nameLevel: HeadingLevel) {
    Row(
        Modifier.fillMaxWidth().gap(0.75.cssRem),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Avatar(
            business.initials,
            business.logoUrl,
            Modifier
                .size(3.25.cssRem)
                .borderRadius(0.875.cssRem),
        )
        BusinessTitle(business, nameLevel)
    }
}

@Composable
private fun BusinessTitle(business: BookingBusinessItem, nameLevel: HeadingLevel) {
    Column(
        Modifier
            .flexGrow(1)
            .minWidth(0.px),
    ) {
        Heading(
            business.name,
            nameLevel,
            TitleMediumTextStyle
                .toModifier()
                .overflowWrap(OverflowWrap.Anywhere),
        )
        business.description?.let {
            TextBlock(
                it,
                BodyMediumTextStyle
                    .toModifier()
                    .margin(0.px)
                    .overflowWrap(OverflowWrap.Anywhere)
                    .secondary(),
            )
        }
    }
}

@Composable
private fun ContactsRow(contacts: List<BookingBusinessAction>) {
    val isSpread = contacts.size >= CONTACTS_SPREAD_OVER_ROW
    Row(
        Modifier
            .fillMaxWidth()
            .gap(if (isSpread) 0.px else 1.25.cssRem),
        horizontalArrangement = if (isSpread) Arrangement.SpaceBetween else Arrangement.Start,
    ) {
        contacts.forEach { IconLabelButton(it.label, it.icon, it.onClick) }
    }
}
