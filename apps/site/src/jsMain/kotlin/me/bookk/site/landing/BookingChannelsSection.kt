package me.bookk.site.landing

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.varabyte.kobweb.compose.css.Cursor
import com.varabyte.kobweb.compose.css.FontWeight
import com.varabyte.kobweb.compose.css.Overflow
import com.varabyte.kobweb.compose.css.TextAlign
import com.varabyte.kobweb.compose.foundation.layout.Box
import com.varabyte.kobweb.compose.foundation.layout.Column
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.attrsModifier
import com.varabyte.kobweb.compose.ui.graphics.Colors
import com.varabyte.kobweb.compose.ui.modifiers.backgroundColor
import com.varabyte.kobweb.compose.ui.modifiers.border
import com.varabyte.kobweb.compose.ui.modifiers.borderRadius
import com.varabyte.kobweb.compose.ui.modifiers.boxShadow
import com.varabyte.kobweb.compose.ui.modifiers.color
import com.varabyte.kobweb.compose.ui.modifiers.cursor
import com.varabyte.kobweb.compose.ui.modifiers.display
import com.varabyte.kobweb.compose.ui.modifiers.fillMaxWidth
import com.varabyte.kobweb.compose.ui.modifiers.fontFamily
import com.varabyte.kobweb.compose.ui.modifiers.fontSize
import com.varabyte.kobweb.compose.ui.modifiers.fontWeight
import com.varabyte.kobweb.compose.ui.modifiers.gap
import com.varabyte.kobweb.compose.ui.modifiers.height
import com.varabyte.kobweb.compose.ui.modifiers.margin
import com.varabyte.kobweb.compose.ui.modifiers.maxWidth
import com.varabyte.kobweb.compose.ui.modifiers.minHeight
import com.varabyte.kobweb.compose.ui.modifiers.overflow
import com.varabyte.kobweb.compose.ui.modifiers.padding
import com.varabyte.kobweb.compose.ui.modifiers.textAlign
import com.varabyte.kobweb.compose.ui.modifiers.width
import com.varabyte.kobweb.compose.ui.styleModifier
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.base
import com.varabyte.kobweb.silk.style.breakpoint.Breakpoint
import com.varabyte.kobweb.silk.style.toModifier
import dev.icerock.moko.resources.desc.StringDesc
import me.bookk.designsystem.components.Heading
import me.bookk.designsystem.components.HeadingLevel
import me.bookk.designsystem.components.SegmentedControl
import me.bookk.designsystem.components.TextBlock
import me.bookk.designsystem.resources.color.ColorToken
import me.bookk.designsystem.resources.localized
import me.bookk.designsystem.theme.BandTone
import me.bookk.designsystem.theme.BodyLargeTextStyle
import me.bookk.designsystem.theme.HeadlineLargeTextStyle
import me.bookk.designsystem.theme.LeadTextStyle
import me.bookk.designsystem.theme.SurfaceInsetColor
import me.bookk.designsystem.theme.TitleMediumTextStyle
import me.bookk.designsystem.theme.resolve
import me.bookk.designsystem.theme.secondary
import me.bookk.designsystem.theme.webColors
import me.bookk.designsystem.uistate.RadioButtonState
import me.bookk.designsystem.uistate.WebRadioButtonState
import org.jetbrains.compose.web.css.DisplayStyle
import org.jetbrains.compose.web.css.LineStyle
import org.jetbrains.compose.web.css.cssRem
import org.jetbrains.compose.web.css.em
import org.jetbrains.compose.web.css.px
import org.jetbrains.compose.web.css.rgba
import org.jetbrains.compose.web.dom.Button
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.H3
import org.jetbrains.compose.web.dom.Text

class ChannelPoint(
    val feature: Feature,
    val scene: ChannelScene,
)

class ChannelContent(
    val channel: BookingChannel,
    val label: StringDesc,
    val points: List<ChannelPoint>,
)

class ChannelsIntro(
    val title: StringDesc,
    val subtitle: StringDesc,
    val switchLabel: StringDesc,
)

private const val SCENE_SHADOW_ALPHA = 0.1

val ChannelsStageStyle = CssStyle {
    base {
        Modifier
            .fillMaxWidth()
            .display(DisplayStyle.Grid)
            .gap(2.cssRem)
            .styleModifier {
                property("grid-template-columns", "minmax(0, 1fr)")
                property("grid-template-areas", "\"intro\" \"scene\" \"points\"")
            }
    }
    Breakpoint.LG {
        Modifier
            .styleModifier {
                property("gap", "1.5rem 5rem")
                property("align-items", "center")
                property("grid-template-columns", "minmax(0, 1fr) 25rem")
                property("grid-template-rows", "auto 1fr")
                property("grid-template-areas", "\"intro scene\" \"points scene\"")
            }
    }
}

val ChannelsIntroStyle = CssStyle.base {
    Modifier
        .gap(0.75.cssRem)
        .styleModifier { property("grid-area", "intro") }
}

val ChannelsSwitchStyle = CssStyle.base {
    Modifier
        .maxWidth(24.cssRem)
        .margin(top = 1.25.cssRem)
}

val ChannelPointsStyle = CssStyle.base {
    Modifier
        .styleModifier {
            property("grid-area", "points")
            property("align-self", "start")
        }
}

val ChannelPointStyle = CssStyle.base {
    Modifier.padding(topBottom = 0.5.cssRem)
}

val ChannelPointButtonStyle = CssStyle.base {
    Modifier
        .fillMaxWidth()
        .minHeight(2.75.cssRem)
        .padding(0.px)
        .border(0.px, LineStyle.None, Colors.Transparent)
        .backgroundColor(Colors.Transparent)
        .color(ColorToken.PrimaryText.resolve(colorMode.webColors()))
        .fontFamily("inherit")
        .fontSize(1.em)
        .fontWeight(FontWeight.Inherit)
        .styleModifier { property("line-height", "inherit") }
        .textAlign(TextAlign.Start)
        .cursor(Cursor.Pointer)
}

val ChannelPointRuleStyle = CssStyle.base {
    Modifier
        .width(2.5.cssRem)
        .height(3.px)
        .margin(bottom = 0.375.cssRem)
        .borderRadius(2.px)
        .backgroundColor(ColorToken.Divider.resolve(colorMode.webColors()))
}

val ActiveChannelPointRuleStyle = CssStyle.base {
    Modifier.backgroundColor(ColorToken.ActionText.resolve(colorMode.webColors()))
}

val ChannelSceneFrameStyle = CssStyle.base {
    Modifier
        .fillMaxWidth()
        .maxWidth(25.cssRem)
        .height(27.cssRem)
        .borderRadius(1.75.cssRem)
        .overflow(Overflow.Hidden)
        .border(1.px, LineStyle.Solid, colorMode.webColors().divider)
        .backgroundColor(SurfaceInsetColor.value())
        .boxShadow(
            offsetY = 30.px,
            blurRadius = 70.px,
            color = rgba(0, 0, 0, SCENE_SHADOW_ALPHA),
        )
        .styleModifier {
            property("grid-area", "scene")
            property("justify-self", "center")
        }
}

@Composable
fun BookingChannelsSection(
    intro: ChannelsIntro,
    channels: List<ChannelContent>,
    firstChannel: BookingChannel,
    samples: ChannelSamples,
    tone: BandTone = BandTone.PLAIN,
) {
    var selection by remember(firstChannel) {
        mutableStateOf(ChannelSelection.startingWith(firstChannel))
    }
    val ordered = BookingChannel.startingWith(firstChannel).map { channel ->
        channels.first {
            it.channel ==
                channel
        }
    }
    val current = ordered.first { it.channel == selection.channel }
    LandingBand(LandingSection.CHANNELS, tone) {
        Div(ChannelsStageStyle.toModifier().toAttrs()) {
            Column(ChannelsIntroStyle.toModifier()) {
                ChannelsHeading(intro)
                SegmentedControl(
                    intro.switchLabel,
                    channelSegments(ordered, selection) { selection = selection.withChannel(it) },
                    ChannelsSwitchStyle.toModifier(),
                )
            }
            ChannelSceneFrame(current.points[selection.point].scene, samples)
            Column(ChannelPointsStyle.toModifier()) {
                current.points.forEachIndexed { index, point ->
                    key(current.channel, index) {
                        ChannelPoint(point.feature, isOpen = index == selection.point) {
                            selection = selection.withPoint(index)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChannelsHeading(intro: ChannelsIntro) {
    Heading(intro.title, HeadingLevel.H2, HeadlineLargeTextStyle.toModifier())
    TextBlock(
        intro.subtitle,
        LeadTextStyle
            .toModifier()
            .maxWidth(36.cssRem)
            .secondary(),
    )
}

private fun channelSegments(
    channels: List<ChannelContent>,
    selection: ChannelSelection,
    onSelect: (BookingChannel) -> Unit,
): List<RadioButtonState> {
    return channels.map { content ->
        WebRadioButtonState(
            text = content.label,
            isSelected = content.channel == selection.channel,
            onClick = { onSelect(content.channel) },
        )
    }
}

@Composable
private fun ChannelSceneFrame(scene: ChannelScene, samples: ChannelSamples) {
    Column(
        ChannelSceneFrameStyle
            .toModifier()
            .attrsModifier { attr("aria-hidden", "true") },
    ) {
        ChannelSceneContent(scene, samples)
    }
}

@Composable
private fun ChannelPoint(feature: Feature, isOpen: Boolean, onClick: () -> Unit) {
    val rule = if (isOpen) ActiveChannelPointRuleStyle.toModifier() else Modifier
    val title = if (isOpen) Modifier else Modifier.secondary()
    Column(ChannelPointStyle.toModifier()) {
        Box(
            ChannelPointRuleStyle
                .toModifier()
                .then(rule),
        )
        H3(
            TitleMediumTextStyle
                .toModifier()
                .margin(0.px)
                .toAttrs(),
        ) {
            Button(
                ChannelPointButtonStyle
                    .toModifier()
                    .then(title)
                    .attrsModifier { attr("aria-expanded", isOpen.toString()) }
                    .toAttrs { onClick { onClick() } },
            ) {
                Text(feature.title.localized())
            }
        }
        if (isOpen) {
            TextBlock(
                feature.description,
                BodyLargeTextStyle
                    .toModifier()
                    .secondary(),
            )
        }
    }
}
