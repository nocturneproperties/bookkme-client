package me.bookk.designsystem.components

import androidx.compose.runtime.Composable
import com.varabyte.kobweb.compose.css.BoxSizing
import com.varabyte.kobweb.compose.foundation.layout.Row
import com.varabyte.kobweb.compose.ui.Alignment
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.backgroundColor
import com.varabyte.kobweb.compose.ui.modifiers.borderRadius
import com.varabyte.kobweb.compose.ui.modifiers.boxSizing
import com.varabyte.kobweb.compose.ui.modifiers.fillMaxWidth
import com.varabyte.kobweb.compose.ui.modifiers.gap
import com.varabyte.kobweb.compose.ui.modifiers.minWidth
import com.varabyte.kobweb.compose.ui.modifiers.padding
import com.varabyte.kobweb.compose.ui.modifiers.size
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.base
import com.varabyte.kobweb.silk.style.toModifier
import dev.icerock.moko.resources.desc.StringDesc
import me.bookk.android.designsystem.resources.DesignSystem
import me.bookk.designsystem.resources.color.ColorToken
import me.bookk.designsystem.theme.BodyMediumTextStyle
import me.bookk.designsystem.theme.primary
import me.bookk.designsystem.theme.webColors
import org.jetbrains.compose.web.css.cssRem
import org.jetbrains.compose.web.css.px

private const val WARNING_NOTE_TINT_ALPHA = 0.16f

val WarningNoteStyle = CssStyle.base {
    Modifier
        .fillMaxWidth()
        .boxSizing(BoxSizing.BorderBox)
        .gap(0.5.cssRem)
        .padding(topBottom = 0.5.cssRem, leftRight = 0.75.cssRem)
        .borderRadius(0.75.cssRem)
        .backgroundColor(
            colorMode
                .webColors()
                .warning
                .toRgb()
                .copyf(alpha = WARNING_NOTE_TINT_ALPHA),
        )
}

@Composable
fun WarningNote(text: StringDesc, modifier: Modifier = Modifier) {
    Row(
        WarningNoteStyle
            .toModifier()
            .then(modifier),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TintedIcon(
            DesignSystem.images.material_info,
            ColorToken.Warning,
            Modifier.size(1.125.cssRem),
        )
        TextBlock(
            text,
            BodyMediumTextStyle
                .toModifier()
                .minWidth(0.px)
                .primary(),
        )
    }
}
