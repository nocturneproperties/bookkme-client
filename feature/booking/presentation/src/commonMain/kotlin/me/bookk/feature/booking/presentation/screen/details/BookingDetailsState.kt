package me.bookk.feature.booking.presentation.screen.details

import dev.icerock.moko.resources.desc.StringDesc
import me.bookk.designsystem.resources.color.ColorToken
import me.bookk.designsystem.uistate.AppBarState
import me.bookk.designsystem.uistate.ButtonState
import me.bookk.designsystem.uistate.NavigationState
import me.bookk.designsystem.uistate.PresentationNotificationState
import me.bookk.designsystem.uistate.simple.InfoLine
import me.bookk.feature.booking.presentation.screen.BookingBusinessItem

interface BookingDetailsState {
    val appBar: AppBarState
    var business: BookingBusinessItem?
    var booking: BookingDetailsItem?
    val actionButton: ButtonState
    val notifications: PresentationNotificationState
    val navigation: NavigationState<BookingDetailsDestinations>
}

data class BookingDetailsItem(
    val status: StringDesc,
    val statusColor: ColorToken,
    val reference: StringDesc?,
    val rows: List<InfoLine>,
    val services: List<InfoLine>,
    val total: StringDesc,
    val statusExplanation: StringDesc,
)
