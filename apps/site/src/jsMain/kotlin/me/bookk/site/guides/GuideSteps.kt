package me.bookk.site.guides

import androidx.compose.runtime.Composable
import com.varabyte.kobweb.compose.css.AlignItems
import com.varabyte.kobweb.compose.css.ListStyleType
import com.varabyte.kobweb.compose.foundation.layout.Row
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.alignItems
import com.varabyte.kobweb.compose.ui.modifiers.backgroundColor
import com.varabyte.kobweb.compose.ui.modifiers.borderRadius
import com.varabyte.kobweb.compose.ui.modifiers.display
import com.varabyte.kobweb.compose.ui.modifiers.flex
import com.varabyte.kobweb.compose.ui.modifiers.flexDirection
import com.varabyte.kobweb.compose.ui.modifiers.gap
import com.varabyte.kobweb.compose.ui.modifiers.listStyle
import com.varabyte.kobweb.compose.ui.modifiers.margin
import com.varabyte.kobweb.compose.ui.modifiers.minWidth
import com.varabyte.kobweb.compose.ui.modifiers.padding
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.base
import com.varabyte.kobweb.silk.style.breakpoint.Breakpoint
import com.varabyte.kobweb.silk.style.toModifier
import dev.icerock.moko.resources.desc.StringDesc
import me.bookk.designsystem.components.CardCornerRadius
import me.bookk.designsystem.components.InfoNote
import me.bookk.designsystem.components.StepNumber
import me.bookk.designsystem.theme.BodyLargeTextStyle
import me.bookk.designsystem.theme.primary
import me.bookk.designsystem.theme.webColors
import org.jetbrains.compose.web.css.DisplayStyle
import org.jetbrains.compose.web.css.FlexDirection
import org.jetbrains.compose.web.css.cssRem
import org.jetbrains.compose.web.css.px
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.Li
import org.jetbrains.compose.web.dom.Ol

val GuideStepsStyle = CssStyle.base {
    Modifier
        .display(DisplayStyle.Flex)
        .flexDirection(FlexDirection.Column)
        .gap(0.75.cssRem)
        .margin(0.px)
        .padding(0.px)
        .listStyle(ListStyleType.None)
}

val GuideStepStyle = CssStyle {
    base {
        Modifier
            .display(DisplayStyle.Flex)
            .flexDirection(FlexDirection.Column)
            .alignItems(AlignItems.Stretch)
            .gap(1.cssRem)
            .padding(1.cssRem)
            .borderRadius(CardCornerRadius)
            .backgroundColor(colorMode.webColors().elevated)
    }
    Breakpoint.MD {
        Modifier.padding(top = 1.cssRem, bottom = 1.cssRem, left = 1.375.cssRem, right = 1.cssRem)
    }
}

val GuideStepContentStyle = CssStyle {
    base {
        Modifier
            .display(DisplayStyle.Flex)
            .flexDirection(FlexDirection.ColumnReverse)
            .alignItems(AlignItems.Stretch)
            .gap(1.cssRem)
    }
    Breakpoint.MD {
        Modifier
            .flexDirection(FlexDirection.Row)
            .alignItems(AlignItems.Center)
            .gap(1.5.cssRem)
    }
}

val GuideStepTextStyle = CssStyle {
    base {
        Modifier
            .flex("1 1 auto")
            .alignItems(AlignItems.FlexStart)
            .gap(0.875.cssRem)
            .minWidth(0.px)
    }
    Breakpoint.MD { Modifier.flex("1 1 0") }
}

val GuideStepBodyStyle = CssStyle.base {
    Modifier
        .flex("1 1 auto")
        .minWidth(0.px)
}

val GuideStepPictureStyle = CssStyle {
    base { Modifier.flex("0 0 auto") }
    Breakpoint.MD {
        Modifier
            .flex("1 1 0")
            .minWidth(0.px)
    }
}

@Composable
fun GuideSteps(audience: GuideAudience, steps: List<GuideStep>) {
    Ol(GuideStepsStyle.toModifier().toAttrs()) {
        steps.forEachIndexed { index, step ->
            Li(GuideStepStyle.toModifier().toAttrs()) {
                Div(GuideStepContentStyle.toModifier().toAttrs()) {
                    StepText(index + 1, step)
                    step.screen?.let {
                        GuideScreenPicture(audience, it, GuideStepPictureStyle.toModifier())
                    }
                }
                step.note?.let { StepNote(it) }
            }
        }
    }
}

@Composable
private fun StepText(number: Int, step: GuideStep) {
    Row(GuideStepTextStyle.toModifier()) {
        StepNumber(number)
        GuideRichText(
            step.text,
            BodyLargeTextStyle
                .toModifier()
                .then(GuideStepBodyStyle.toModifier())
                .margin(0.px),
        )
    }
}

@Composable
private fun StepNote(note: StringDesc) {
    InfoNote {
        GuideRichText(
            note,
            BodyLargeTextStyle
                .toModifier()
                .margin(0.px)
                .primary(),
        )
    }
}
