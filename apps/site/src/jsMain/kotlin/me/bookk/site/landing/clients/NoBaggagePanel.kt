package me.bookk.site.landing.clients

import androidx.compose.runtime.Composable
import com.varabyte.kobweb.compose.css.FontWeight
import com.varabyte.kobweb.compose.foundation.layout.Arrangement
import com.varabyte.kobweb.compose.foundation.layout.Box
import com.varabyte.kobweb.compose.foundation.layout.Column
import com.varabyte.kobweb.compose.foundation.layout.Row
import com.varabyte.kobweb.compose.ui.Alignment
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.attrsModifier
import com.varabyte.kobweb.compose.ui.modifiers.backgroundColor
import com.varabyte.kobweb.compose.ui.modifiers.borderRadius
import com.varabyte.kobweb.compose.ui.modifiers.borderTop
import com.varabyte.kobweb.compose.ui.modifiers.color
import com.varabyte.kobweb.compose.ui.modifiers.fillMaxWidth
import com.varabyte.kobweb.compose.ui.modifiers.fontWeight
import com.varabyte.kobweb.compose.ui.modifiers.gap
import com.varabyte.kobweb.compose.ui.modifiers.maxWidth
import com.varabyte.kobweb.compose.ui.modifiers.minHeight
import com.varabyte.kobweb.compose.ui.modifiers.padding
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.base
import com.varabyte.kobweb.silk.style.toModifier
import dev.icerock.moko.resources.desc.StringDesc
import me.bookk.designsystem.components.TextBlock
import me.bookk.designsystem.resources.WebLocalization
import me.bookk.designsystem.resources.color.ColorToken
import me.bookk.designsystem.theme.BodyLargeTextStyle
import me.bookk.designsystem.theme.BodyMediumTextStyle
import me.bookk.designsystem.theme.HeadlineSmallTextStyle
import me.bookk.designsystem.theme.SurfaceCardColor
import me.bookk.designsystem.theme.SurfaceInsetColor
import me.bookk.designsystem.theme.TitleMediumTextStyle
import me.bookk.designsystem.theme.resolve
import me.bookk.designsystem.theme.secondary
import me.bookk.designsystem.theme.webColors
import org.jetbrains.compose.web.css.LineStyle
import org.jetbrains.compose.web.css.cssRem
import org.jetbrains.compose.web.css.px

class NoBaggageSample(
    val business: StringDesc,
    val details: StringDesc,
    val totalLabel: StringDesc,
    val price: ClientDemoPrice,
    val sendLabel: StringDesc,
    val caption: StringDesc,
)

val NoBaggageStyle = CssStyle.base {
    Modifier
        .fillMaxWidth()
        .gap(1.5.cssRem)
}

val NoBaggagePanelStyle = CssStyle.base {
    Modifier
        .fillMaxWidth()
        .maxWidth(23.75.cssRem)
        .padding(1.25.cssRem)
        .borderRadius(1.75.cssRem)
        .backgroundColor(SurfaceCardColor.value())
}

val SampleSummaryStyle = CssStyle.base {
    Modifier
        .fillMaxWidth()
        .gap(1.cssRem)
        .padding(1.5.cssRem)
        .borderRadius(1.25.cssRem)
        .backgroundColor(SurfaceInsetColor.value())
}

val SampleTotalStyle = CssStyle.base {
    Modifier
        .fillMaxWidth()
        .padding(top = 0.875.cssRem)
        .borderTop(1.px, LineStyle.Solid, ColorToken.Divider.resolve(colorMode.webColors()))
}

val SampleSendStyle = CssStyle.base {
    val colors = colorMode.webColors()
    Modifier
        .fillMaxWidth()
        .minHeight(3.cssRem)
        .borderRadius(1.cssRem)
        .backgroundColor(ColorToken.ButtonActive.resolve(colors))
        .color(ColorToken.OnAction.resolve(colors))
}

@Composable
fun NoBaggagePanel(sample: NoBaggageSample, modifier: Modifier) {
    Column(
        NoBaggageStyle
            .toModifier()
            .then(modifier),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            NoBaggagePanelStyle
                .toModifier()
                .attrsModifier { attr("aria-hidden", "true") },
        ) {
            SampleSummary(sample)
        }
        TextBlock(
            sample.caption,
            TitleMediumTextStyle
                .toModifier()
                .secondary(),
        )
    }
}

@Composable
private fun SampleSummary(sample: NoBaggageSample) {
    Column(SampleSummaryStyle.toModifier()) {
        Column(Modifier.gap(0.125.cssRem)) {
            TextBlock(sample.business, HeadlineSmallTextStyle.toModifier())
            TextBlock(
                sample.details,
                BodyMediumTextStyle
                    .toModifier()
                    .secondary(),
            )
        }
        Row(SampleTotalStyle.toModifier(), horizontalArrangement = Arrangement.SpaceBetween) {
            SemiBoldText(sample.totalLabel)
            SemiBoldText(sample.price.formatted(WebLocalization.language))
        }
        Box(SampleSendStyle.toModifier(), contentAlignment = Alignment.Center) {
            SemiBoldText(sample.sendLabel)
        }
    }
}

@Composable
private fun SemiBoldText(text: StringDesc) {
    TextBlock(
        text,
        BodyLargeTextStyle
            .toModifier()
            .fontWeight(FontWeight.SemiBold),
    )
}
