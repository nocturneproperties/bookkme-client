package me.bookk.site.landing

import androidx.compose.runtime.Composable
import com.varabyte.kobweb.compose.css.AlignItems
import com.varabyte.kobweb.compose.css.FontWeight
import com.varabyte.kobweb.compose.css.JustifyContent
import com.varabyte.kobweb.compose.css.Overflow
import com.varabyte.kobweb.compose.css.OverflowWrap
import com.varabyte.kobweb.compose.css.TextAlign
import com.varabyte.kobweb.compose.foundation.layout.Box
import com.varabyte.kobweb.compose.foundation.layout.Column
import com.varabyte.kobweb.compose.foundation.layout.Row
import com.varabyte.kobweb.compose.ui.Alignment
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.attrsModifier
import com.varabyte.kobweb.compose.ui.modifiers.alignItems
import com.varabyte.kobweb.compose.ui.modifiers.backgroundColor
import com.varabyte.kobweb.compose.ui.modifiers.border
import com.varabyte.kobweb.compose.ui.modifiers.borderBottom
import com.varabyte.kobweb.compose.ui.modifiers.borderRadius
import com.varabyte.kobweb.compose.ui.modifiers.boxShadow
import com.varabyte.kobweb.compose.ui.modifiers.display
import com.varabyte.kobweb.compose.ui.modifiers.fillMaxWidth
import com.varabyte.kobweb.compose.ui.modifiers.flexBasis
import com.varabyte.kobweb.compose.ui.modifiers.flexDirection
import com.varabyte.kobweb.compose.ui.modifiers.flexGrow
import com.varabyte.kobweb.compose.ui.modifiers.flexShrink
import com.varabyte.kobweb.compose.ui.modifiers.fontWeight
import com.varabyte.kobweb.compose.ui.modifiers.gap
import com.varabyte.kobweb.compose.ui.modifiers.height
import com.varabyte.kobweb.compose.ui.modifiers.justifyContent
import com.varabyte.kobweb.compose.ui.modifiers.margin
import com.varabyte.kobweb.compose.ui.modifiers.maxWidth
import com.varabyte.kobweb.compose.ui.modifiers.minWidth
import com.varabyte.kobweb.compose.ui.modifiers.order
import com.varabyte.kobweb.compose.ui.modifiers.overflow
import com.varabyte.kobweb.compose.ui.modifiers.overflowWrap
import com.varabyte.kobweb.compose.ui.modifiers.padding
import com.varabyte.kobweb.compose.ui.modifiers.position
import com.varabyte.kobweb.compose.ui.modifiers.textAlign
import com.varabyte.kobweb.compose.ui.modifiers.width
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.base
import com.varabyte.kobweb.silk.style.breakpoint.Breakpoint
import com.varabyte.kobweb.silk.style.toModifier
import dev.icerock.moko.resources.desc.StringDesc
import me.bookk.android.designsystem.resources.DesignSystem
import me.bookk.designsystem.components.Heading
import me.bookk.designsystem.components.HeadingLevel
import me.bookk.designsystem.components.IconTile
import me.bookk.designsystem.components.IconTileSize
import me.bookk.designsystem.components.TextBlock
import me.bookk.designsystem.resources.color.ColorToken
import me.bookk.designsystem.theme.BandTone
import me.bookk.designsystem.theme.BodyLargeTextStyle
import me.bookk.designsystem.theme.BodyMediumTextStyle
import me.bookk.designsystem.theme.HeadlineLargeTextStyle
import me.bookk.designsystem.theme.HeadlineSmallTextStyle
import me.bookk.designsystem.theme.LabelSmallTextStyle
import me.bookk.designsystem.theme.LeadTextStyle
import me.bookk.designsystem.theme.SurfaceCardColor
import me.bookk.designsystem.theme.SurfaceInsetColor
import me.bookk.designsystem.theme.active
import me.bookk.designsystem.theme.resolve
import me.bookk.designsystem.theme.secondary
import me.bookk.designsystem.theme.webColors
import org.jetbrains.compose.web.css.DisplayStyle
import org.jetbrains.compose.web.css.FlexDirection
import org.jetbrains.compose.web.css.LineStyle
import org.jetbrains.compose.web.css.Position
import org.jetbrains.compose.web.css.cssRem
import org.jetbrains.compose.web.css.percent
import org.jetbrains.compose.web.css.px
import org.jetbrains.compose.web.css.rgba
import org.jetbrains.compose.web.dom.Div

class ChatMessage(
    val text: StringDesc,
)

class ChatSample(
    val title: StringDesc,
    val subtitle: StringDesc,
    val messages: List<ChatMessage>,
)

class MiniAppSample(
    val closeLabel: StringDesc,
    val title: StringDesc,
    val subtitle: StringDesc,
    val greeting: StringDesc,
    val screenTitle: StringDesc,
    val serviceName: StringDesc,
    val serviceDuration: StringDesc,
)

class TelegramPoints(
    val start: List<Feature>,
    val end: List<Feature>,
)

private const val MOCKUP_SHADOW_ALPHA = 0.1

val TelegramIntroStyle = CssStyle.base {
    Modifier
        .fillMaxWidth()
        .gap(0.75.cssRem)
        .margin(bottom = 3.cssRem)
        .textAlign(TextAlign.Center)
}

val TelegramStageStyle = CssStyle {
    base {
        Modifier
            .fillMaxWidth()
            .display(DisplayStyle.Flex)
            .flexDirection(FlexDirection.Column)
            .alignItems(AlignItems.Center)
            .gap(1.5.cssRem)
    }
    Breakpoint.LG { Modifier.flexDirection(FlexDirection.Row) }
}

val TelegramSideStyle = CssStyle {
    base {
        Modifier
            .fillMaxWidth()
            .maxWidth(34.cssRem)
            .gap(1.5.cssRem)
    }
    Breakpoint.LG {
        Modifier
            .flexGrow(1)
            .flexShrink(1)
            .flexBasis(0.px)
            .minWidth(0.px)
            .gap(2.5.cssRem)
    }
}

val TelegramStartPointStyle = CssStyle {
    base { Modifier.gap(1.cssRem) }
    Breakpoint.LG {
        Modifier
            .justifyContent(JustifyContent.FlexEnd)
            .textAlign(TextAlign.Right)
    }
}

val TelegramEndPointStyle = CssStyle.base {
    Modifier.gap(1.cssRem)
}

val TelegramPointTextStyle = CssStyle {
    base { Modifier.minWidth(0.px) }
    Breakpoint.LG { Modifier.maxWidth(19.cssRem) }
}

val TelegramStartPointTextStyle = CssStyle {
    Breakpoint.LG { Modifier.alignItems(AlignItems.FlexEnd) }
}

val TelegramConnectorStyle = CssStyle {
    base { Modifier.display(DisplayStyle.None) }
    Breakpoint.LG {
        Modifier
            .display(DisplayStyle.Block)
            .flexShrink(0)
            .width(3.5.cssRem)
            .height(3.px)
            .margin(top = 0.6.cssRem)
            .borderRadius(2.px)
            .backgroundColor(ColorToken.ActionText.resolve(colorMode.webColors()))
    }
}

val TelegramMockupStyle = CssStyle {
    base {
        Modifier
            .order(-1)
            .fillMaxWidth()
            .maxWidth(25.cssRem)
            .margin(bottom = 1.cssRem)
            .borderRadius(1.75.cssRem)
            .overflow(Overflow.Hidden)
            .border(1.px, LineStyle.Solid, colorMode.webColors().divider)
            .backgroundColor(SurfaceCardColor.value())
            .boxShadow(
                offsetY = 30.px,
                blurRadius = 70.px,
                color = rgba(0, 0, 0, MOCKUP_SHADOW_ALPHA),
            )
    }
    Breakpoint.LG {
        Modifier
            .order(0)
            .margin(0.px)
            .flexGrow(0)
            .flexShrink(1)
            .flexBasis(25.cssRem)
            .minWidth(0.px)
    }
}

val ChatHeaderStyle = CssStyle.base {
    Modifier
        .gap(0.75.cssRem)
        .padding(topBottom = 0.75.cssRem, leftRight = 1.cssRem)
}

val ChatAreaStyle = CssStyle.base {
    Modifier
        .fillMaxWidth()
        .gap(0.5.cssRem)
        .padding(top = 1.cssRem, leftRight = 1.cssRem, bottom = 1.75.cssRem)
        .backgroundColor(SurfaceCardColor.value())
}

val ChatBubbleStyle = CssStyle.base {
    Modifier
        .maxWidth(85.percent)
        .padding(topBottom = 0.625.cssRem, leftRight = 0.875.cssRem)
        .borderRadius(1.cssRem, 1.cssRem, 1.cssRem, 0.25.cssRem)
        .backgroundColor(SurfaceInsetColor.value())
        .overflowWrap(OverflowWrap.Anywhere)
}

val MiniAppSheetStyle = CssStyle.base {
    Modifier
        .fillMaxWidth()
        .position(Position.Relative)
        .margin(top = (-0.75).cssRem)
        .borderRadius(1.25.cssRem, 1.25.cssRem, 0.px, 0.px)
        .backgroundColor(SurfaceInsetColor.value())
        .boxShadow(
            offsetY = (-10).px,
            blurRadius = 30.px,
            color = rgba(0, 0, 0, MOCKUP_SHADOW_ALPHA),
        )
}

val MiniAppBarStyle = CssStyle.base {
    Modifier
        .fillMaxWidth()
        .padding(topBottom = 0.75.cssRem, leftRight = 1.cssRem)
        .borderBottom(1.px, LineStyle.Solid, colorMode.webColors().divider)
}

val MiniAppBarSideStyle = CssStyle.base {
    Modifier
        .flexGrow(1)
        .flexShrink(1)
        .flexBasis(0.px)
        .minWidth(0.px)
}

val MiniAppContentStyle = CssStyle.base {
    Modifier
        .fillMaxWidth()
        .gap(0.625.cssRem)
        .padding(1.25.cssRem)
}

val MiniAppServiceStyle = CssStyle.base {
    Modifier
        .fillMaxWidth()
        .margin(top = 0.25.cssRem)
        .padding(topBottom = 0.75.cssRem, leftRight = 1.cssRem)
        .borderRadius(1.cssRem)
        .backgroundColor(SurfaceCardColor.value())
}

@Composable
fun TelegramSection(
    title: StringDesc,
    subtitle: StringDesc,
    points: TelegramPoints,
    chat: ChatSample,
    miniApp: MiniAppSample,
    tone: BandTone = BandTone.PLAIN,
) {
    LandingBand(LandingSection.TELEGRAM, tone) {
        TelegramIntro(title, subtitle)
        Div(TelegramStageStyle.toModifier().toAttrs()) {
            Column(TelegramSideStyle.toModifier()) {
                points.start.forEach { StartPoint(it) }
            }
            TelegramMockup(chat, miniApp)
            Column(TelegramSideStyle.toModifier()) {
                points.end.forEach { EndPoint(it) }
            }
        }
    }
}

@Composable
private fun TelegramIntro(title: StringDesc, subtitle: StringDesc) {
    Column(TelegramIntroStyle.toModifier(), horizontalAlignment = Alignment.CenterHorizontally) {
        Heading(
            title,
            HeadingLevel.H2,
            HeadlineLargeTextStyle
                .toModifier()
                .maxWidth(45.cssRem),
        )
        TextBlock(
            subtitle,
            LeadTextStyle
                .toModifier()
                .maxWidth(36.cssRem)
                .secondary(),
        )
    }
}

@Composable
private fun StartPoint(point: Feature) {
    Row(TelegramStartPointStyle.toModifier()) {
        LandingPoint(
            point,
            TelegramPointTextStyle
                .toModifier()
                .then(TelegramStartPointTextStyle.toModifier()),
        )
        Box(TelegramConnectorStyle.toModifier())
    }
}

@Composable
private fun EndPoint(point: Feature) {
    Row(TelegramEndPointStyle.toModifier()) {
        Box(TelegramConnectorStyle.toModifier())
        LandingPoint(point, TelegramPointTextStyle.toModifier())
    }
}

@Composable
private fun TelegramMockup(chat: ChatSample, miniApp: MiniAppSample) {
    Column(
        TelegramMockupStyle
            .toModifier()
            .attrsModifier { attr("aria-hidden", "true") },
    ) {
        ChatHeader(chat)
        Column(ChatAreaStyle.toModifier()) {
            chat.messages.forEach { ChatBubble(it) }
        }
        MiniAppSheet(miniApp)
    }
}

@Composable
private fun ChatHeader(chat: ChatSample) {
    Row(ChatHeaderStyle.toModifier(), verticalAlignment = Alignment.CenterVertically) {
        IconTile(DesignSystem.images.telegram, size = IconTileSize.SMALL)
        Column {
            TextBlock(
                chat.title,
                BodyLargeTextStyle
                    .toModifier()
                    .fontWeight(FontWeight.SemiBold),
            )
            TextBlock(
                chat.subtitle,
                LabelSmallTextStyle
                    .toModifier()
                    .secondary(),
            )
        }
    }
}

@Composable
private fun ChatBubble(message: ChatMessage) {
    Box(ChatBubbleStyle.toModifier()) {
        TextBlock(message.text, BodyMediumTextStyle.toModifier())
    }
}

@Composable
private fun MiniAppSheet(miniApp: MiniAppSample) {
    Column(MiniAppSheetStyle.toModifier()) {
        MiniAppBar(miniApp)
        Column(MiniAppContentStyle.toModifier()) {
            TextBlock(
                miniApp.greeting,
                BodyMediumTextStyle
                    .toModifier()
                    .fontWeight(FontWeight.SemiBold)
                    .active(),
            )
            TextBlock(
                miniApp.screenTitle,
                HeadlineSmallTextStyle
                    .toModifier()
                    .fontWeight(FontWeight.Bold),
            )
            Column(MiniAppServiceStyle.toModifier()) {
                TextBlock(
                    miniApp.serviceName,
                    BodyLargeTextStyle
                        .toModifier()
                        .fontWeight(FontWeight.SemiBold),
                )
                TextBlock(
                    miniApp.serviceDuration,
                    BodyMediumTextStyle
                        .toModifier()
                        .secondary(),
                )
            }
        }
    }
}

@Composable
private fun MiniAppBar(miniApp: MiniAppSample) {
    Row(MiniAppBarStyle.toModifier(), verticalAlignment = Alignment.CenterVertically) {
        TextBlock(
            miniApp.closeLabel,
            BodyMediumTextStyle
                .toModifier()
                .then(MiniAppBarSideStyle.toModifier())
                .fontWeight(FontWeight.SemiBold)
                .active(),
        )
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            TextBlock(
                miniApp.title,
                BodyLargeTextStyle
                    .toModifier()
                    .fontWeight(FontWeight.SemiBold),
            )
            TextBlock(
                miniApp.subtitle,
                LabelSmallTextStyle
                    .toModifier()
                    .secondary(),
            )
        }
        Box(MiniAppBarSideStyle.toModifier())
    }
}
