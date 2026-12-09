package me.bookk.feature.booking.demo

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.varabyte.kobweb.compose.css.AlignItems
import com.varabyte.kobweb.compose.css.BoxSizing
import com.varabyte.kobweb.compose.css.JustifyContent
import com.varabyte.kobweb.compose.css.Overflow
import com.varabyte.kobweb.compose.foundation.layout.Box
import com.varabyte.kobweb.compose.foundation.layout.Column
import com.varabyte.kobweb.compose.foundation.layout.Row
import com.varabyte.kobweb.compose.ui.Alignment
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.alignItems
import com.varabyte.kobweb.compose.ui.modifiers.backgroundColor
import com.varabyte.kobweb.compose.ui.modifiers.borderBottom
import com.varabyte.kobweb.compose.ui.modifiers.borderTop
import com.varabyte.kobweb.compose.ui.modifiers.boxSizing
import com.varabyte.kobweb.compose.ui.modifiers.display
import com.varabyte.kobweb.compose.ui.modifiers.fillMaxWidth
import com.varabyte.kobweb.compose.ui.modifiers.flexGrow
import com.varabyte.kobweb.compose.ui.modifiers.flexShrink
import com.varabyte.kobweb.compose.ui.modifiers.gap
import com.varabyte.kobweb.compose.ui.modifiers.justifyContent
import com.varabyte.kobweb.compose.ui.modifiers.minHeight
import com.varabyte.kobweb.compose.ui.modifiers.overflow
import com.varabyte.kobweb.compose.ui.modifiers.padding
import com.varabyte.kobweb.silk.components.icons.ArrowBackIcon
import dev.icerock.moko.resources.desc.StringDesc
import dev.icerock.moko.resources.desc.desc
import library.telegram.TelegramWebApp
import me.bookk.core.presentation.navigation.BackStack
import me.bookk.core.presentation.navigation.rememberBackStack
import me.bookk.designsystem.components.ActionButton
import me.bookk.designsystem.components.BackStackFrame
import me.bookk.designsystem.components.IconButton
import me.bookk.designsystem.resources.color.ColorToken
import me.bookk.designsystem.theme.themed
import me.bookk.designsystem.uistate.WebButtonState
import me.bookk.feature.booking.demo.di.bookingDemoKoin
import me.bookk.feature.booking.demo.telegram.DemoBackButton
import me.bookk.feature.booking.demo.telegram.DemoBottomButton
import me.bookk.feature.booking.demo.telegram.DemoWebApp
import me.bookk.feature.booking.presentation.navigation.BookingNavigation
import me.bookk.feature.booking.presentation.screen.datetime.BookingDateTimeDestination
import me.bookk.feature.booking.presentation.screen.review.BookingReviewDestination
import me.bookk.feature.booking.presentation.screen.sent.BookingSentDestination
import me.bookk.feature.booking.presentation.screen.services.BookingServicesDestination
import me.bookk.feature.booking.presentation.screen.specialist.BookingSpecialistDestination
import org.jetbrains.compose.web.css.DisplayStyle
import org.jetbrains.compose.web.css.LineStyle
import org.jetbrains.compose.web.css.cssRem
import org.jetbrains.compose.web.css.px
import kotlin.uuid.Uuid

private val DemoFrameModifier = Modifier
    .fillMaxWidth()
    .minHeight(20.cssRem)
    .overflow(Overflow.Hidden)

private val DemoTopBarModifier = Modifier
    .fillMaxWidth()
    .minHeight(3.5.cssRem)
    .flexShrink(0)
    .boxSizing(BoxSizing.BorderBox)
    .padding(topBottom = 0.5.cssRem, leftRight = 0.75.cssRem)
    .gap(0.5.cssRem)

private val DemoBottomBarModifier = Modifier
    .fillMaxWidth()
    .minHeight(4.5.cssRem)
    .flexShrink(0)
    .boxSizing(BoxSizing.BorderBox)
    .padding(topBottom = 0.75.cssRem, leftRight = 1.cssRem)

private val DemoMainButtonModifier = Modifier
    .fillMaxWidth()
    .display(DisplayStyle.Flex)
    .justifyContent(JustifyContent.Center)
    .alignItems(AlignItems.Center)

@Composable
fun BookingDemo(
    sample: BookingDemoSample,
    backLabel: StringDesc,
    modifier: Modifier = Modifier,
    address: @Composable () -> Unit,
) {
    val store = remember { bookingDemoKoin().get<BookingDemoStore>() }
    val stack = rememberBackStack<DemoScreen>(DemoScreen.Services)
    remember(sample) {
        stack.restartWithoutTransition()
        store.open(sample)
    }
    DemoFrame(store.businessId, stack, backLabel, modifier, address)
}

@Composable
private fun DemoFrame(
    businessId: Uuid,
    stack: BackStack<DemoScreen>,
    backLabel: StringDesc,
    modifier: Modifier,
    address: @Composable () -> Unit,
) {
    val webApp = remember { DemoWebApp() }
    val navigation = remember(stack) { demoBookingNavigation(stack) }
    Column(
        DemoFrameModifier
            .backgroundColor(ColorToken.Background.themed)
            .then(modifier),
    ) {
        DemoTopBar(webApp.backButton, stack, backLabel, address)
        BackStackFrame(
            stack,
            Modifier
                .flexGrow(1)
                .minHeight(0.px),
        ) { screen ->
            DemoScreenContent(webApp, businessId, screen, navigation)
        }
        DemoBottomBar(webApp.mainButton)
    }
}

@Composable
private fun DemoTopBar(
    backButton: DemoBackButton,
    stack: BackStack<DemoScreen>,
    backLabel: StringDesc,
    address: @Composable () -> Unit,
) {
    Row(
        DemoTopBarModifier.borderBottom(1.px, LineStyle.Solid, ColorToken.Divider.themed),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (backButton.isVisible && stack.canGoBack) {
            IconButton(onClick = backButton::press, description = backLabel) { ArrowBackIcon() }
        }
        address()
    }
}

@Composable
private fun DemoBottomBar(button: DemoBottomButton) {
    Box(
        DemoBottomBarModifier.borderTop(1.px, LineStyle.Solid, ColorToken.Divider.themed),
        contentAlignment = Alignment.Center,
    ) {
        if (button.isVisible) {
            ActionButton(
                WebButtonState(
                    text = button.text.desc(),
                    isLoading = button.isProgressVisible,
                    isEnabled = button.isActive,
                    onClick = button::press,
                ),
                DemoMainButtonModifier,
            )
        }
    }
}

@Composable
private fun DemoScreenContent(
    webApp: TelegramWebApp,
    businessId: Uuid,
    screen: DemoScreen,
    navigation: BookingNavigation,
) {
    when (screen) {
        DemoScreen.Services -> BookingServicesDestination(webApp, businessId, navigation)
        DemoScreen.Specialist -> BookingSpecialistDestination(webApp, businessId, navigation)
        DemoScreen.DateTime -> BookingDateTimeDestination(webApp, businessId, navigation)
        DemoScreen.Review -> BookingReviewDestination(webApp, businessId, navigation)
        is DemoScreen.Sent -> BookingSentDestination(webApp, screen.request, navigation)
    }
}
