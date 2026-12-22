package me.bookk.site.guides

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.varabyte.kobweb.compose.css.AlignItems
import com.varabyte.kobweb.compose.css.AnimationIterationCount
import com.varabyte.kobweb.compose.css.FontWeight
import com.varabyte.kobweb.compose.css.JustifyContent
import com.varabyte.kobweb.compose.css.JustifySelf
import com.varabyte.kobweb.compose.css.Overflow
import com.varabyte.kobweb.compose.css.TextAlign
import com.varabyte.kobweb.compose.css.TextOverflow
import com.varabyte.kobweb.compose.css.WhiteSpace
import com.varabyte.kobweb.compose.foundation.layout.Box
import com.varabyte.kobweb.compose.foundation.layout.Column
import com.varabyte.kobweb.compose.foundation.layout.Row
import com.varabyte.kobweb.compose.ui.Alignment
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.attrsModifier
import com.varabyte.kobweb.compose.ui.modifiers.alignItems
import com.varabyte.kobweb.compose.ui.modifiers.animation
import com.varabyte.kobweb.compose.ui.modifiers.backgroundColor
import com.varabyte.kobweb.compose.ui.modifiers.border
import com.varabyte.kobweb.compose.ui.modifiers.borderRadius
import com.varabyte.kobweb.compose.ui.modifiers.color
import com.varabyte.kobweb.compose.ui.modifiers.display
import com.varabyte.kobweb.compose.ui.modifiers.fillMaxWidth
import com.varabyte.kobweb.compose.ui.modifiers.flex
import com.varabyte.kobweb.compose.ui.modifiers.fontSize
import com.varabyte.kobweb.compose.ui.modifiers.fontWeight
import com.varabyte.kobweb.compose.ui.modifiers.gap
import com.varabyte.kobweb.compose.ui.modifiers.justifyContent
import com.varabyte.kobweb.compose.ui.modifiers.justifySelf
import com.varabyte.kobweb.compose.ui.modifiers.maxWidth
import com.varabyte.kobweb.compose.ui.modifiers.minHeight
import com.varabyte.kobweb.compose.ui.modifiers.minWidth
import com.varabyte.kobweb.compose.ui.modifiers.opacity
import com.varabyte.kobweb.compose.ui.modifiers.outline
import com.varabyte.kobweb.compose.ui.modifiers.outlineOffset
import com.varabyte.kobweb.compose.ui.modifiers.overflow
import com.varabyte.kobweb.compose.ui.modifiers.padding
import com.varabyte.kobweb.compose.ui.modifiers.size
import com.varabyte.kobweb.compose.ui.modifiers.textAlign
import com.varabyte.kobweb.compose.ui.modifiers.textOverflow
import com.varabyte.kobweb.compose.ui.modifiers.whiteSpace
import com.varabyte.kobweb.compose.ui.styleModifier
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.animation.Keyframes
import com.varabyte.kobweb.silk.style.base
import com.varabyte.kobweb.silk.style.toModifier
import com.varabyte.kobweb.silk.theme.colors.ColorMode
import me.bookk.android.designsystem.resources.DesignSystem
import me.bookk.designsystem.components.MotionAllowed
import me.bookk.designsystem.components.TintedIcon
import me.bookk.designsystem.resources.WebLocalization
import me.bookk.designsystem.resources.color.ColorToken
import me.bookk.designsystem.resources.localized
import me.bookk.designsystem.theme.BodyLargeTextStyle
import me.bookk.designsystem.theme.SurfaceInsetColor
import me.bookk.designsystem.theme.resolve
import me.bookk.designsystem.theme.themed
import me.bookk.designsystem.theme.webColors
import me.bookk.site.config.SiteBuildConfig
import org.jetbrains.compose.web.css.AnimationDirection
import org.jetbrains.compose.web.css.AnimationTimingFunction
import org.jetbrains.compose.web.css.DisplayStyle
import org.jetbrains.compose.web.css.LineStyle
import org.jetbrains.compose.web.css.cssRem
import org.jetbrains.compose.web.css.ms
import org.jetbrains.compose.web.css.percent
import org.jetbrains.compose.web.css.px
import org.jetbrains.compose.web.dom.Img
import org.jetbrains.compose.web.dom.Span
import org.jetbrains.compose.web.dom.Text

private const val SCREENSHOT_PULSE_MS = 900
private const val SCREENSHOT_PULSE_OPACITY = 0.45

val ScreenPictureStyle = CssStyle.base {
    Modifier
        .alignItems(AlignItems.Stretch)
        .minWidth(0.px)
        .padding(0.875.cssRem)
        .borderRadius(0.75.cssRem)
        .backgroundColor(SurfaceInsetColor.value())
}

val AppBarSketchStyle = CssStyle.base {
    val colors = colorMode.webColors()
    Modifier
        .alignItems(AlignItems.Center)
        .minHeight(4.cssRem)
        .padding(leftRight = 0.5.cssRem)
        .borderRadius(0.625.cssRem)
        .border(1.px, LineStyle.Solid, ColorToken.Divider.resolve(colors))
        .backgroundColor(ColorToken.Background.resolve(colors))
}

val TopBarSketchStyle = CssStyle.base {
    Modifier
        .display(DisplayStyle.Grid)
        .styleModifier {
            property(
                "grid-template-columns",
                "minmax(max-content, 1fr) minmax(0, auto) minmax(max-content, 1fr)",
            )
        }
}

val TopBarTitleSketchStyle = CssStyle.base {
    Modifier
        .minWidth(0.px)
        .overflow(Overflow.Hidden)
        .textOverflow(TextOverflow.Ellipsis)
        .whiteSpace(WhiteSpace.NoWrap)
        .textAlign(TextAlign.Center)
        .fontSize(1.125.cssRem)
}

val StartTopBarSketchStyle = CssStyle.base {
    Modifier.gap(0.5.cssRem)
}

val StartTopBarTitleSketchStyle = CssStyle.base {
    Modifier
        .flex("1 1 auto")
        .minWidth(0.px)
        .padding(left = 0.5.cssRem)
        .overflow(Overflow.Hidden)
        .textOverflow(TextOverflow.Ellipsis)
        .whiteSpace(WhiteSpace.NoWrap)
        .fontSize(1.25.cssRem)
        .fontWeight(FontWeight.Bold)
}

val ContentControlsSketchStyle = CssStyle.base {
    Modifier.padding(top = 0.5.cssRem, leftRight = 0.5.cssRem)
}

val BottomControlsSketchStyle = CssStyle.base {
    Modifier
        .alignItems(AlignItems.Stretch)
        .gap(0.25.cssRem)
        .padding(top = 0.75.cssRem, leftRight = 0.5.cssRem)
}

val ButtonControlSketchStyle = CssStyle.base {
    val colors = colorMode.webColors()
    Modifier
        .flex("1 1 auto")
        .display(DisplayStyle.Flex)
        .alignItems(AlignItems.Center)
        .justifyContent(JustifyContent.Center)
        .minHeight(2.5.cssRem)
        .borderRadius(1.25.cssRem)
        .outlineOffset(2.px)
        .fontWeight(FontWeight.Medium)
        .whiteSpace(WhiteSpace.NoWrap)
        .backgroundColor(ColorToken.ButtonActive.resolve(colors))
        .color(ColorToken.OnAction.resolve(colors))
}

val SectionSketchStyle = CssStyle.base {
    Modifier
        .gap(0.25.cssRem)
        .padding(top = 0.75.cssRem, leftRight = 0.5.cssRem)
}

val SectionTitleSketchStyle = CssStyle.base {
    Modifier
        .padding(leftRight = 0.75.cssRem)
        .fontSize(0.875.cssRem)
        .fontWeight(FontWeight.SemiBold)
}

val RowSketchStyle = CssStyle.base {
    Modifier
        .fillMaxWidth()
        .alignItems(AlignItems.Center)
        .gap(0.75.cssRem)
        .minHeight(2.75.cssRem)
        .padding(leftRight = 0.75.cssRem)
        .borderRadius(0.625.cssRem)
}

val RowTextSketchStyle = CssStyle.base {
    Modifier.flex("1 1 auto")
}

val ControlSketchStyle = CssStyle.base {
    Modifier
        .size(2.5.cssRem)
        .borderRadius(50.percent)
}

val LabelControlSketchStyle = CssStyle.base {
    val colors = colorMode.webColors()
    Modifier
        .display(DisplayStyle.Flex)
        .alignItems(AlignItems.Center)
        .justifyContent(JustifyContent.Center)
        .minHeight(2.5.cssRem)
        .padding(leftRight = 0.75.cssRem)
        .borderRadius(1.25.cssRem)
        .fontWeight(FontWeight.Medium)
        .whiteSpace(WhiteSpace.NoWrap)
        .color(ColorToken.ActionText.resolve(colors))
}

val ScreenshotStyle = CssStyle.base {
    Modifier
        .display(DisplayStyle.Block)
        .fillMaxWidth()
        .maxWidth(25.125.cssRem)
        .borderRadius(0.625.cssRem)
        .styleModifier {
            property("height", "auto")
            property("margin-inline", "auto")
        }
}

val ScreenshotPulseKeyframes = Keyframes {
    from { Modifier.opacity(1) }
    to { Modifier.opacity(SCREENSHOT_PULSE_OPACITY) }
}

val ScreenshotLoadingStyle = CssStyle {
    base {
        Modifier.backgroundColor(ColorToken.Divider.resolve(colorMode.webColors()))
    }
    cssRule(MotionAllowed) {
        Modifier.animation(
            ScreenshotPulseKeyframes.toAnimation(
                duration = SCREENSHOT_PULSE_MS.ms,
                timingFunction = AnimationTimingFunction.EaseInOut,
                iterationCount = AnimationIterationCount.Infinite,
                direction = AnimationDirection.Alternate,
            ),
        )
    }
}

val TappedSketchStyle = CssStyle.base {
    val colors = colorMode.webColors()
    Modifier.outline(2.px, LineStyle.Solid, ColorToken.ActionText.resolve(colors))
}

@Composable
fun GuideScreenPicture(
    audience: GuideAudience,
    screen: GuideScreen,
    modifier: Modifier = Modifier,
) {
    Column(
        ScreenPictureStyle
            .toModifier()
            .then(modifier)
            .attrsModifier { attr("aria-hidden", "true") },
    ) {
        when (screen) {
            is GuideScreen.Sketch -> ScreenSketch(screen)
            is GuideScreen.Screenshot -> Screenshot(audience, screen.name)
        }
    }
}

@Composable
private fun Screenshot(audience: GuideAudience, name: String) {
    val path = GuideScreenshots.path(audience, name, WebLocalization.language, ColorMode.current)
    val size = SiteBuildConfig.screenshotSizes[path]
    var isLoaded by remember(path) { mutableStateOf(false) }
    val loading = if (isLoaded) Modifier else ScreenshotLoadingStyle.toModifier()
    Img(
        src = path,
        alt = "",
        attrs = ScreenshotStyle
            .toModifier()
            .then(loading)
            .attrsModifier {
                attr("loading", "lazy")
                attr("decoding", "async")
                size?.let { (width, height) ->
                    attr("width", width.toString())
                    attr("height", height.toString())
                }
            }
            .toAttrs { addEventListener("load") { isLoaded = true } },
    )
}

@Composable
private fun ScreenSketch(screen: GuideScreen.Sketch) {
    TopBarSketch(screen)
    if (screen.contentControls.isNotEmpty()) {
        Row(
            ContentControlsSketchStyle
                .toModifier()
                .justifyContent(screen.contentAlignment.justifyContent()),
        ) {
            screen.contentControls.forEach { ControlSketch(it) }
        }
    }
    screen.section?.let { SectionSketch(it) }
    if (screen.bottomControls.isNotEmpty()) {
        Column(BottomControlsSketchStyle.toModifier()) {
            screen.bottomControls.forEach { ControlSketch(it) }
        }
    }
}

@Composable
private fun SectionSketch(section: ScreenSection) {
    Column(SectionSketchStyle.toModifier()) {
        section.title?.let { title ->
            Span(
                SectionTitleSketchStyle
                    .toModifier()
                    .color(ColorToken.Header.themed)
                    .toAttrs(),
            ) { Text(title.localized()) }
        }
        section.rows.forEach { RowSketch(it) }
    }
}

@Composable
private fun RowSketch(row: ScreenRow) {
    val tapped = if (row.isTapped) TappedSketchStyle.toModifier() else Modifier
    Row(
        RowSketchStyle
            .toModifier()
            .then(tapped),
    ) {
        TintedIcon(row.icon, ColorToken.SecondaryText)
        Span(
            BodyLargeTextStyle
                .toModifier()
                .then(RowTextSketchStyle.toModifier())
                .toAttrs(),
        ) { Text(row.text.localized()) }
        TintedIcon(DesignSystem.images.material_chevron_right, ColorToken.SecondaryText)
    }
}

@Composable
private fun TopBarSketch(screen: GuideScreen.Sketch) {
    if (screen.titleAlignment == SketchAlignment.START) {
        StartTopBarSketch(screen)
    } else {
        CenteredTopBarSketch(screen)
    }
}

@Composable
private fun StartTopBarSketch(screen: GuideScreen.Sketch) {
    Row(
        AppBarSketchStyle
            .toModifier()
            .then(StartTopBarSketchStyle.toModifier()),
    ) {
        Span(StartTopBarTitleSketchStyle.toModifier().toAttrs()) {
            Text(screen.title.localized())
        }
        screen.endControls.forEach { ControlSketch(it) }
    }
}

@Composable
private fun CenteredTopBarSketch(screen: GuideScreen.Sketch) {
    Row(
        AppBarSketchStyle
            .toModifier()
            .then(TopBarSketchStyle.toModifier()),
    ) {
        Row(Modifier.justifySelf(JustifySelf.Start)) {
            screen.startControls.forEach { ControlSketch(it) }
        }
        Span(
            BodyLargeTextStyle
                .toModifier()
                .then(TopBarTitleSketchStyle.toModifier())
                .toAttrs(),
        ) { Text(screen.title.localized()) }
        Row(Modifier.justifySelf(JustifySelf.End)) {
            screen.endControls.forEach { ControlSketch(it) }
        }
    }
}

@Composable
private fun ControlSketch(control: ScreenControl) {
    when (control) {
        is ScreenControl.Icon -> IconControlSketch(control)
        is ScreenControl.Label -> LabelControlSketch(control)
        is ScreenControl.Button -> ButtonControlSketch(control)
    }
}

@Composable
private fun IconControlSketch(control: ScreenControl.Icon) {
    Box(
        ControlSketchStyle
            .toModifier()
            .then(control.tappedModifier()),
        contentAlignment = Alignment.Center,
    ) {
        TintedIcon(control.image, ColorToken.PrimaryText)
    }
}

@Composable
private fun LabelControlSketch(control: ScreenControl.Label) {
    Span(
        LabelControlSketchStyle
            .toModifier()
            .then(control.tappedModifier())
            .toAttrs(),
    ) {
        Text(control.text.localized())
    }
}

@Composable
private fun ButtonControlSketch(control: ScreenControl.Button) {
    Span(
        ButtonControlSketchStyle
            .toModifier()
            .then(control.tappedModifier())
            .toAttrs(),
    ) {
        Text(control.text.localized())
    }
}

@Composable
private fun ScreenControl.tappedModifier(): Modifier {
    return if (isTapped) TappedSketchStyle.toModifier() else Modifier
}

private fun SketchAlignment.justifyContent(): JustifyContent {
    return when (this) {
        SketchAlignment.START -> JustifyContent.Start
        SketchAlignment.CENTER -> JustifyContent.Center
        SketchAlignment.END -> JustifyContent.End
    }
}
