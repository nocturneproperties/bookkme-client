package me.bookk.feature.analytics.presentation.screen.figures

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight

@Composable
internal fun NumericText(
    text: String,
    style: TextStyle,
    modifier: Modifier = Modifier,
    fontWeight: FontWeight? = null,
) {
    Row(
        modifier = modifier
            .clipToBounds()
            .clearAndSetSemantics { contentDescription = text },
    ) {
        text.forEachIndexed { index, char ->
            key(text.length - index) {
                AnimatedContent(
                    targetState = char,
                    transitionSpec = {
                        (
                            slideInVertically(analyticsMotion()) {
                                it
                            } + fadeIn(analyticsMotion())
                            ) togetherWith
                            (
                                slideOutVertically(analyticsMotion()) { -it } +
                                    fadeOut(analyticsMotion())
                                ) using
                            SizeTransform(clip = true)
                    },
                    label = "numeric text",
                ) {
                    Text(text = it.toString(), style = style, fontWeight = fontWeight)
                }
            }
        }
    }
}
