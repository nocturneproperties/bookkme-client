package me.bookk.site.landing.business

import androidx.compose.runtime.Composable
import com.varabyte.kobweb.compose.css.Overflow
import com.varabyte.kobweb.compose.css.Transition
import com.varabyte.kobweb.compose.foundation.layout.Box
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.attrsModifier
import com.varabyte.kobweb.compose.ui.modifiers.borderRadius
import com.varabyte.kobweb.compose.ui.modifiers.display
import com.varabyte.kobweb.compose.ui.modifiers.fillMaxWidth
import com.varabyte.kobweb.compose.ui.modifiers.left
import com.varabyte.kobweb.compose.ui.modifiers.opacity
import com.varabyte.kobweb.compose.ui.modifiers.overflow
import com.varabyte.kobweb.compose.ui.modifiers.position
import com.varabyte.kobweb.compose.ui.modifiers.top
import com.varabyte.kobweb.compose.ui.modifiers.transition
import com.varabyte.kobweb.compose.ui.styleModifier
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.base
import com.varabyte.kobweb.silk.style.toModifier
import com.varabyte.kobweb.silk.theme.colors.ColorMode
import me.bookk.designsystem.components.PhoneFrame
import me.bookk.designsystem.resources.WebLocalization
import me.bookk.site.screenshots.AppScreenshots
import org.jetbrains.compose.web.css.DisplayStyle
import org.jetbrains.compose.web.css.Position
import org.jetbrains.compose.web.css.cssRem
import org.jetbrains.compose.web.css.ms
import org.jetbrains.compose.web.css.px
import org.jetbrains.compose.web.dom.Img

const val FEATURE_SCREENSHOT_FOLDER = "landing"

private const val CROPPED_SCREEN_ASPECT_RATIO = "402 / 430"
private const val STATUS_BAR_OFFSET = "-13.4%"

val FeatureScreenStyle = CssStyle.base {
    Modifier
        .display(DisplayStyle.Block)
        .fillMaxWidth()
        .styleModifier { property("height", "auto") }
}

val StackedFeatureScreenStyle = CssStyle.base {
    Modifier
        .position(Position.Absolute)
        .top(0.px)
        .left(0.px)
        .transition(Transition.of("opacity", 300.ms))
}

val CroppedFeatureScreenStyle = CssStyle.base {
    Modifier
        .fillMaxWidth()
        .overflow(Overflow.Hidden)
        .borderRadius(1.125.cssRem)
        .styleModifier { property("aspect-ratio", CROPPED_SCREEN_ASPECT_RATIO) }
}

@Composable
fun FeaturePhone(features: List<ShowcaseFeature>, activeIndex: Int, modifier: Modifier) {
    PhoneFrame(modifier.attrsModifier { attr("aria-hidden", "true") }) {
        features.forEachIndexed { index, feature ->
            FeatureScreen(
                feature,
                StackedFeatureScreenStyle
                    .toModifier()
                    .opacity(if (index == activeIndex) 1 else 0),
            )
        }
    }
}

@Composable
fun CroppedFeatureScreen(feature: ShowcaseFeature) {
    Box(
        CroppedFeatureScreenStyle
            .toModifier()
            .attrsModifier { attr("aria-hidden", "true") },
    ) {
        FeatureScreen(
            feature,
            Modifier.styleModifier { property("margin-top", STATUS_BAR_OFFSET) },
        )
    }
}

@Composable
private fun FeatureScreen(feature: ShowcaseFeature, modifier: Modifier) {
    Img(
        src = AppScreenshots.path(
            FEATURE_SCREENSHOT_FOLDER,
            feature.screenshot,
            WebLocalization.language,
            ColorMode.current,
        ),
        alt = "",
        attrs = FeatureScreenStyle
            .toModifier()
            .then(modifier)
            .attrsModifier {
                attr("loading", "lazy")
                attr("decoding", "async")
            }
            .toAttrs(),
    )
}
