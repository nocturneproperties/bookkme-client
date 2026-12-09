package me.bookk.site.landing.business

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import com.varabyte.kobweb.compose.css.AlignItems
import com.varabyte.kobweb.compose.css.JustifyContent
import com.varabyte.kobweb.compose.css.PointerEvents
import com.varabyte.kobweb.compose.css.TextAlign
import com.varabyte.kobweb.compose.css.Transition
import com.varabyte.kobweb.compose.foundation.layout.Box
import com.varabyte.kobweb.compose.foundation.layout.Column
import com.varabyte.kobweb.compose.foundation.layout.Row
import com.varabyte.kobweb.compose.ui.Alignment
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.alignItems
import com.varabyte.kobweb.compose.ui.modifiers.display
import com.varabyte.kobweb.compose.ui.modifiers.fillMaxWidth
import com.varabyte.kobweb.compose.ui.modifiers.flexBasis
import com.varabyte.kobweb.compose.ui.modifiers.flexDirection
import com.varabyte.kobweb.compose.ui.modifiers.flexGrow
import com.varabyte.kobweb.compose.ui.modifiers.flexShrink
import com.varabyte.kobweb.compose.ui.modifiers.gap
import com.varabyte.kobweb.compose.ui.modifiers.height
import com.varabyte.kobweb.compose.ui.modifiers.justifyContent
import com.varabyte.kobweb.compose.ui.modifiers.left
import com.varabyte.kobweb.compose.ui.modifiers.minWidth
import com.varabyte.kobweb.compose.ui.modifiers.opacity
import com.varabyte.kobweb.compose.ui.modifiers.padding
import com.varabyte.kobweb.compose.ui.modifiers.pointerEvents
import com.varabyte.kobweb.compose.ui.modifiers.position
import com.varabyte.kobweb.compose.ui.modifiers.textAlign
import com.varabyte.kobweb.compose.ui.modifiers.top
import com.varabyte.kobweb.compose.ui.modifiers.transition
import com.varabyte.kobweb.compose.ui.styleModifier
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.base
import com.varabyte.kobweb.silk.style.breakpoint.Breakpoint
import com.varabyte.kobweb.silk.style.breakpoint.displayIfAtLeast
import com.varabyte.kobweb.silk.style.breakpoint.displayUntil
import com.varabyte.kobweb.silk.style.toModifier
import dev.icerock.moko.resources.desc.StringDesc
import me.bookk.designsystem.components.AccentTitledBlock
import me.bookk.designsystem.components.Heading
import me.bookk.designsystem.components.HeadingLevel
import me.bookk.designsystem.components.TextBlock
import me.bookk.designsystem.dom.IntersectionObserver
import me.bookk.designsystem.dom.IntersectionObserverInit
import me.bookk.designsystem.theme.BodyMediumTextStyle
import me.bookk.designsystem.theme.HeadlineLargeTextStyle
import me.bookk.designsystem.theme.secondary
import me.bookk.site.landing.ComingSoonPhone
import org.jetbrains.compose.web.css.DisplayStyle
import org.jetbrains.compose.web.css.FlexDirection
import org.jetbrains.compose.web.css.Position
import org.jetbrains.compose.web.css.cssRem
import org.jetbrains.compose.web.css.ms
import org.jetbrains.compose.web.css.px
import org.jetbrains.compose.web.css.vh
import org.jetbrains.compose.web.dom.Div

private const val HEADER_HEIGHT_REM = 3
private const val VIEWPORT_CENTER_LINE = "-50% 0px -50% 0px"
private const val SCROLL_PER_FEATURE_VH = 40
private const val PASSIVE_FEATURE_OPACITY = 0.3
private const val STAGE_HEIGHT = "calc(100vh - ${HEADER_HEIGHT_REM}rem)"
private const val FIRST_MARKER_OFFSET = "calc(50vh - ${HEADER_HEIGHT_REM}rem)"
private const val WIDE_PHONE_WIDTH = "min(20rem, calc((100vh - 20rem) * 0.45))"
private const val SIDE_FEATURE_COUNT = 3

val ShowcaseStageStyle = CssStyle.base {
    Modifier
        .fillMaxWidth()
        .position(Position.Sticky)
        .top(HEADER_HEIGHT_REM.cssRem)
        .display(DisplayStyle.Flex)
        .flexDirection(FlexDirection.Column)
        .justifyContent(JustifyContent.Center)
        .gap(2.cssRem)
        .padding(top = 1.cssRem, bottom = 8.cssRem)
        .styleModifier { property("height", STAGE_HEIGHT) }
}

val ShowcaseMarkersStyle = CssStyle.base {
    Modifier
        .position(Position.Absolute)
        .top(0.px)
        .left(0.px)
        .fillMaxWidth()
        .pointerEvents(PointerEvents.None)
        .styleModifier { property("padding-top", FIRST_MARKER_OFFSET) }
}

val ShowcaseSideStyle = CssStyle.base {
    Modifier
        .flexGrow(1)
        .flexShrink(1)
        .flexBasis(0.px)
        .minWidth(0.px)
        .gap(2.cssRem)
}

val ShowcaseFeatureStyle = CssStyle.base {
    Modifier.transition(Transition.of("opacity", 300.ms))
}

val PassiveShowcaseFeatureStyle = CssStyle.base {
    Modifier.opacity(PASSIVE_FEATURE_OPACITY)
}

@Composable
fun FeatureShowcase(title: StringDesc, features: List<ShowcaseFeature>, samples: FeatureSamples) {
    PinnedShowcase(title, features)
    WalletShowcase(title, features, samples)
}

@Composable
private fun PinnedShowcase(title: StringDesc, features: List<ShowcaseFeature>) {
    var activeIndex by remember { mutableStateOf(0) }
    Box(
        Modifier
            .fillMaxWidth()
            .position(Position.Relative)
            .styleModifier { property("height", trackHeight(features.size)) }
            .displayIfAtLeast(Breakpoint.MD),
    ) {
        Column(ShowcaseStageStyle.toModifier()) {
            Heading(
                title,
                HeadingLevel.H2,
                HeadlineLargeTextStyle
                    .toModifier()
                    .fillMaxWidth()
                    .textAlign(TextAlign.Center),
            )
            WideStage(features, activeIndex)
        }
        Column(ShowcaseMarkersStyle.toModifier()) {
            features.indices.forEach { index ->
                CenterLineMarker(
                    Modifier
                        .fillMaxWidth()
                        .height(SCROLL_PER_FEATURE_VH.vh),
                    VIEWPORT_CENTER_LINE,
                    onReachCenter = { activeIndex = index },
                )
            }
        }
    }
}

@Composable
private fun WideStage(features: List<ShowcaseFeature>, activeIndex: Int) {
    Row(
        Modifier
            .fillMaxWidth()
            .gap(3.5.cssRem),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(ShowcaseSideStyle.toModifier(), horizontalAlignment = Alignment.End) {
            features.take(SIDE_FEATURE_COUNT).forEachIndexed { index, feature ->
                SideFeature(feature, index == activeIndex, isEndAligned = true)
            }
        }
        ComingSoonPhone(Modifier, phoneWidth(WIDE_PHONE_WIDTH))
        Column(ShowcaseSideStyle.toModifier()) {
            features.drop(SIDE_FEATURE_COUNT).forEachIndexed { index, feature ->
                SideFeature(
                    feature,
                    index + SIDE_FEATURE_COUNT == activeIndex,
                    isEndAligned = false,
                )
            }
        }
    }
}

@Composable
private fun SideFeature(feature: ShowcaseFeature, isActive: Boolean, isEndAligned: Boolean) {
    val activity = if (isActive) Modifier else PassiveShowcaseFeatureStyle.toModifier()
    val alignment = if (isEndAligned) AlignItems.FlexEnd else AlignItems.FlexStart
    val textAlign = if (isEndAligned) TextAlign.Right else TextAlign.Left
    AccentTitledBlock(
        feature.title,
        ShowcaseFeatureStyle
            .toModifier()
            .then(activity)
            .alignItems(alignment)
            .textAlign(textAlign),
    ) {
        FeatureDescription(feature, BodyMediumTextStyle.toModifier())
    }
}

@Composable
private fun WalletShowcase(
    title: StringDesc,
    features: List<ShowcaseFeature>,
    samples: FeatureSamples,
) {
    Column(
        Modifier
            .fillMaxWidth()
            .gap(2.cssRem)
            .displayUntil(Breakpoint.MD),
    ) {
        Heading(title, HeadingLevel.H2, HeadlineLargeTextStyle.toModifier())
        FeatureWallet(features, samples, Modifier)
    }
}

@Composable
private fun FeatureDescription(feature: ShowcaseFeature, textModifier: Modifier) {
    TextBlock(feature.description, textModifier.secondary())
}

@Composable
private fun CenterLineMarker(
    modifier: Modifier,
    rootMargin: String,
    onReachCenter: () -> Unit,
    content: @Composable () -> Unit = {},
) {
    val currentOnReachCenter by rememberUpdatedState(onReachCenter)
    Div(
        modifier.toAttrs {
            ref { element ->
                val observer = centerLineObserver(rootMargin) { currentOnReachCenter() }
                observer.observe(element)
                onDispose { observer.disconnect() }
            }
        },
    ) {
        content()
    }
}

private fun phoneWidth(width: String): Modifier {
    return Modifier.styleModifier { property("width", width) }
}

private fun trackHeight(featureCount: Int): String {
    return "calc($STAGE_HEIGHT + ${featureCount * SCROLL_PER_FEATURE_VH}vh)"
}

private fun centerLineObserver(
    rootMargin: String,
    onReachCenter: () -> Unit,
): IntersectionObserver {
    val options = js("{}").unsafeCast<IntersectionObserverInit>()
    options.rootMargin = rootMargin
    return IntersectionObserver({ entries, _ ->
        if (entries.any { it.isIntersecting }) onReachCenter()
    }, options)
}
