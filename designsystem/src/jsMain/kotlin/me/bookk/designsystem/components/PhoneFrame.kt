package me.bookk.designsystem.components

import androidx.compose.runtime.Composable
import com.varabyte.kobweb.compose.css.Overflow
import com.varabyte.kobweb.compose.foundation.layout.Box
import com.varabyte.kobweb.compose.foundation.layout.BoxScope
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.backgroundColor
import com.varabyte.kobweb.compose.ui.modifiers.borderRadius
import com.varabyte.kobweb.compose.ui.modifiers.fillMaxWidth
import com.varabyte.kobweb.compose.ui.modifiers.overflow
import com.varabyte.kobweb.compose.ui.modifiers.padding
import com.varabyte.kobweb.compose.ui.modifiers.position
import com.varabyte.kobweb.compose.ui.modifiers.width
import com.varabyte.kobweb.compose.ui.styleModifier
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.base
import com.varabyte.kobweb.silk.style.toModifier
import me.bookk.designsystem.resources.color.ColorToken
import me.bookk.designsystem.theme.resolve
import me.bookk.designsystem.theme.webColors
import org.jetbrains.compose.web.css.Position
import org.jetbrains.compose.web.css.cssRem

private const val PHONE_SCREEN_ASPECT_RATIO = "402 / 874"

val PhoneFrameStyle = CssStyle.base {
    Modifier
        .width(15.cssRem)
        .padding(0.55.cssRem)
        .borderRadius(2.75.cssRem)
        .backgroundColor(ColorToken.Divider.resolve(colorMode.webColors()))
}

val PhoneScreenStyle = CssStyle.base {
    Modifier
        .fillMaxWidth()
        .position(Position.Relative)
        .overflow(Overflow.Hidden)
        .styleModifier { property("aspect-ratio", PHONE_SCREEN_ASPECT_RATIO) }
        .borderRadius(2.2.cssRem)
        .backgroundColor(ColorToken.Background.resolve(colorMode.webColors()))
}

@Composable
fun PhoneFrame(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    Box(
        PhoneFrameStyle
            .toModifier()
            .then(modifier),
    ) {
        Box(PhoneScreenStyle.toModifier()) {
            content()
        }
    }
}
