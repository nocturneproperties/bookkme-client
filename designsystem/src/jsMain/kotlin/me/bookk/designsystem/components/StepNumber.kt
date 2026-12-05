package me.bookk.designsystem.components

import androidx.compose.runtime.Composable
import com.varabyte.kobweb.compose.css.FontWeight
import com.varabyte.kobweb.compose.foundation.layout.Box
import com.varabyte.kobweb.compose.ui.Alignment
import com.varabyte.kobweb.compose.ui.attrsModifier
import com.varabyte.kobweb.compose.ui.modifiers.borderRadius
import com.varabyte.kobweb.compose.ui.modifiers.flexShrink
import com.varabyte.kobweb.compose.ui.modifiers.fontSize
import com.varabyte.kobweb.compose.ui.modifiers.fontWeight
import com.varabyte.kobweb.compose.ui.modifiers.size
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.silk.style.toModifier
import org.jetbrains.compose.web.css.cssRem
import org.jetbrains.compose.web.css.percent
import org.jetbrains.compose.web.dom.Span
import org.jetbrains.compose.web.dom.Text

@Composable
fun StepNumber(number: Int) {
    Box(
        TextTileStyle
            .toModifier()
            .size(1.5.cssRem)
            .flexShrink(0)
            .borderRadius(50.percent)
            .attrsModifier { attr("aria-hidden", "true") },
        contentAlignment = Alignment.Center,
    ) {
        Span(
            TextTileAccentStyle
                .toModifier()
                .fontSize(0.8125.cssRem)
                .fontWeight(FontWeight.Bold)
                .toAttrs(),
        ) { Text(number.toString()) }
    }
}
