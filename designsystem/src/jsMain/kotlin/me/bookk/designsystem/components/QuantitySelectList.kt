package me.bookk.designsystem.components

import androidx.compose.runtime.Composable
import com.varabyte.kobweb.compose.css.BoxSizing
import com.varabyte.kobweb.compose.foundation.layout.Box
import com.varabyte.kobweb.compose.foundation.layout.Column
import com.varabyte.kobweb.compose.foundation.layout.Row
import com.varabyte.kobweb.compose.ui.Alignment
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.backgroundColor
import com.varabyte.kobweb.compose.ui.modifiers.borderRadius
import com.varabyte.kobweb.compose.ui.modifiers.boxSizing
import com.varabyte.kobweb.compose.ui.modifiers.fillMaxWidth
import com.varabyte.kobweb.compose.ui.modifiers.flexGrow
import com.varabyte.kobweb.compose.ui.modifiers.gap
import com.varabyte.kobweb.compose.ui.modifiers.minHeight
import com.varabyte.kobweb.compose.ui.modifiers.minWidth
import com.varabyte.kobweb.compose.ui.modifiers.padding
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.base
import com.varabyte.kobweb.silk.style.toModifier
import dev.icerock.moko.resources.desc.StringDesc
import me.bookk.designsystem.theme.BodyLargeTextStyle
import me.bookk.designsystem.theme.secondary
import me.bookk.designsystem.theme.webColors
import me.bookk.designsystem.uistate.PickerPresentation
import me.bookk.designsystem.uistate.QuantitySelectPickerState
import me.bookk.designsystem.uistate.quantityOf
import org.jetbrains.compose.web.css.cssRem
import org.jetbrains.compose.web.css.px

val OptionsQuantityRowStyle = CssStyle.base {
    Modifier
        .fillMaxWidth()
        .boxSizing(BoxSizing.BorderBox)
        .backgroundColor(colorMode.webColors().elevated)
        .borderRadius(CardCornerRadius)
        .minHeight(4.5.cssRem)
        .gap(0.75.cssRem)
        .padding(top = 0.75.cssRem, right = 0.75.cssRem, bottom = 0.75.cssRem, left = 1.cssRem)
}

@Composable
fun <T : PickerPresentation> QuantitySelectList(
    state: QuantitySelectPickerState<T>,
    modifier: Modifier = Modifier,
    itemContent: @Composable (T) -> Unit,
) {
    QuantitySelectList(state, state.pickerTitle, state.options, modifier, itemContent)
}

@Composable
fun <T : PickerPresentation> QuantitySelectList(
    state: QuantitySelectPickerState<T>,
    title: StringDesc,
    options: List<T>,
    modifier: Modifier = Modifier,
    itemContent: @Composable (T) -> Unit,
) {
    if (state.isVisible) {
        Column(
            Modifier
                .fillMaxWidth()
                .gap(0.5.cssRem)
                .then(modifier),
        ) {
            Header(title)
            OptionsQuantityPlaceholder(state.placeholder, options)
            val appearance = rememberItemAppearance()
            options.forEach { option ->
                AppearingItem(appearance, option.pickerItemId) {
                    OptionsQuantityRow(state, option, itemContent)
                }
            }
        }
    }
}

@Composable
private fun OptionsQuantityPlaceholder(placeholder: StringDesc?, options: List<*>) {
    if (placeholder != null && options.isEmpty()) {
        AppCard(
            Modifier
                .fillMaxWidth()
                .padding(1.cssRem),
        ) {
            TextBlock(
                placeholder,
                BodyLargeTextStyle
                    .toModifier()
                    .secondary(),
            )
        }
    }
}

@Composable
private fun <T : PickerPresentation> OptionsQuantityRow(
    state: QuantitySelectPickerState<T>,
    option: T,
    itemContent: @Composable (T) -> Unit,
) {
    Row(
        OptionsQuantityRowStyle.toModifier(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .flexGrow(1)
                .minWidth(0.px),
        ) {
            itemContent(option)
        }
        if (state.isEditable && state.isQuantityEditable) {
            OptionQuantityControl(state, option)
        }
    }
}

@Composable
private fun <T : PickerPresentation> OptionQuantityControl(
    state: QuantitySelectPickerState<T>,
    option: T,
) {
    QuantityControl(
        quantity = state.quantityOf(option),
        onIncrease = { state.onQuantityIncreaseRequested(option) },
        onDecrease = { state.onQuantityDecreaseRequested(option) },
    )
}
