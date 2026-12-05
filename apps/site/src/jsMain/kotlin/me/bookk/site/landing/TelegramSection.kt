package me.bookk.site.landing

import androidx.compose.runtime.Composable
import com.varabyte.kobweb.compose.css.FontWeight
import com.varabyte.kobweb.compose.css.OverflowWrap
import com.varabyte.kobweb.compose.foundation.layout.Column
import com.varabyte.kobweb.compose.foundation.layout.Row
import com.varabyte.kobweb.compose.ui.Alignment
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.attrsModifier
import com.varabyte.kobweb.compose.ui.modifiers.backgroundColor
import com.varabyte.kobweb.compose.ui.modifiers.borderRadius
import com.varabyte.kobweb.compose.ui.modifiers.fontWeight
import com.varabyte.kobweb.compose.ui.modifiers.gap
import com.varabyte.kobweb.compose.ui.modifiers.margin
import com.varabyte.kobweb.compose.ui.modifiers.maxWidth
import com.varabyte.kobweb.compose.ui.modifiers.overflowWrap
import com.varabyte.kobweb.compose.ui.modifiers.padding
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.base
import com.varabyte.kobweb.silk.style.breakpoint.Breakpoint
import com.varabyte.kobweb.silk.style.toModifier
import dev.icerock.moko.resources.desc.StringDesc
import me.bookk.android.designsystem.resources.DesignSystem
import me.bookk.designsystem.components.IconTile
import me.bookk.designsystem.components.IconTileSize
import me.bookk.designsystem.components.TextBlock
import me.bookk.designsystem.theme.BandTone
import me.bookk.designsystem.theme.BodyLargeTextStyle
import me.bookk.designsystem.theme.BodyMediumTextStyle
import me.bookk.designsystem.theme.LabelSmallTextStyle
import me.bookk.designsystem.theme.SurfaceCardColor
import me.bookk.designsystem.theme.SurfaceInsetColor
import me.bookk.designsystem.theme.active
import me.bookk.designsystem.theme.secondary
import org.jetbrains.compose.web.css.cssRem
import org.jetbrains.compose.web.css.percent

class ChatMessage(
    val text: StringDesc,
    val link: StringDesc? = null,
)

class ChatSample(
    val title: StringDesc,
    val subtitle: StringDesc,
    val messages: List<ChatMessage>,
)

val ChatSnippetStyle = CssStyle {
    base {
        Modifier
            .maxWidth(30.cssRem)
            .gap(0.75.cssRem)
            .padding(1.25.cssRem)
            .borderRadius(1.5.cssRem)
            .backgroundColor(SurfaceCardColor.value())
    }
    Breakpoint.MD { Modifier.padding(2.cssRem) }
}

val ChatHeaderStyle = CssStyle.base {
    Modifier
        .gap(0.75.cssRem)
        .margin(bottom = 0.5.cssRem)
}

val ChatBubbleStyle = CssStyle.base {
    Modifier
        .maxWidth(85.percent)
        .gap(0.25.cssRem)
        .padding(topBottom = 0.625.cssRem, leftRight = 0.875.cssRem)
        .borderRadius(1.cssRem, 1.cssRem, 1.cssRem, 0.25.cssRem)
        .backgroundColor(SurfaceInsetColor.value())
        .overflowWrap(OverflowWrap.Anywhere)
}

@Composable
fun TelegramSection(
    title: StringDesc,
    subtitle: StringDesc,
    points: List<Feature>,
    chat: ChatSample,
    tone: BandTone = BandTone.PLAIN,
) {
    SplitBand(
        LandingSection.TELEGRAM,
        tone,
        text = {
            SplitIntro(title, subtitle)
            LandingPoints(points)
        },
        visual = { ChatSnippet(chat, it) },
    )
}

@Composable
private fun ChatSnippet(chat: ChatSample, modifier: Modifier) {
    Column(
        ChatSnippetStyle
            .toModifier()
            .then(modifier)
            .attrsModifier { attr("aria-hidden", "true") },
    ) {
        ChatHeader(chat)
        chat.messages.forEach { ChatBubble(it) }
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
    Column(ChatBubbleStyle.toModifier()) {
        TextBlock(message.text, BodyMediumTextStyle.toModifier())
        message.link?.let {
            TextBlock(
                it,
                BodyMediumTextStyle
                    .toModifier()
                    .fontWeight(FontWeight.SemiBold)
                    .active(),
            )
        }
    }
}
