package me.bookk.site.landing.business

import androidx.compose.runtime.Composable
import com.varabyte.kobweb.compose.css.AlignItems
import com.varabyte.kobweb.compose.css.FontWeight
import com.varabyte.kobweb.compose.css.ListStyleType
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.alignItems
import com.varabyte.kobweb.compose.ui.modifiers.display
import com.varabyte.kobweb.compose.ui.modifiers.flexDirection
import com.varabyte.kobweb.compose.ui.modifiers.fontWeight
import com.varabyte.kobweb.compose.ui.modifiers.gap
import com.varabyte.kobweb.compose.ui.modifiers.listStyle
import com.varabyte.kobweb.compose.ui.modifiers.margin
import com.varabyte.kobweb.compose.ui.modifiers.padding
import com.varabyte.kobweb.compose.ui.styleModifier
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.base
import com.varabyte.kobweb.silk.style.breakpoint.Breakpoint
import com.varabyte.kobweb.silk.style.breakpoint.displayIfAtLeast
import com.varabyte.kobweb.silk.style.toModifier
import me.bookk.designsystem.components.StepNumber
import me.bookk.designsystem.components.TextBlock
import me.bookk.designsystem.theme.BodyLargeTextStyle
import me.bookk.designsystem.theme.HeadlineSmallTextStyle
import me.bookk.designsystem.theme.secondary
import org.jetbrains.compose.web.css.DisplayStyle
import org.jetbrains.compose.web.css.FlexDirection
import org.jetbrains.compose.web.css.cssRem
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.Li
import org.jetbrains.compose.web.dom.Ol

val BookingStepListStyle = CssStyle.base {
    Modifier
        .display(DisplayStyle.Flex)
        .flexDirection(FlexDirection.Column)
        .gap(2.cssRem)
        .margin(top = 1.5.cssRem, bottom = 0.cssRem, leftRight = 0.cssRem)
        .padding(0.cssRem)
        .listStyle(ListStyleType.None)
}

val BookingStepStyle = CssStyle.base {
    Modifier
        .display(DisplayStyle.Grid)
        .alignItems(AlignItems.Start)
        .gap(0.5.cssRem, 1.cssRem)
        .styleModifier { property("grid-template-columns", "auto minmax(0, 1fr)") }
}

val BookingStepDescriptionStyle = CssStyle.base {
    Modifier.styleModifier { property("grid-column", "2") }
}

@Composable
fun BookingSteps(steps: List<Step>) {
    Div(Modifier.displayIfAtLeast(Breakpoint.MD).toAttrs()) {
        Ol(BookingStepListStyle.toModifier().toAttrs()) {
            steps.forEachIndexed { index, step ->
                BookingStep(index, step)
            }
        }
    }
}

@Composable
private fun BookingStep(index: Int, step: Step) {
    Li(
        BookingStepStyle
            .toModifier()
            .toAttrs(),
    ) {
        StepNumber(index + 1)
        TextBlock(
            step.title,
            HeadlineSmallTextStyle
                .toModifier()
                .fontWeight(FontWeight.SemiBold),
        )
        TextBlock(
            step.description,
            BodyLargeTextStyle
                .toModifier()
                .then(BookingStepDescriptionStyle.toModifier())
                .secondary(),
        )
    }
}
