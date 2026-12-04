package me.bookk.designsystem.components

import androidx.compose.runtime.Composable
import com.varabyte.kobweb.compose.css.BoxSizing
import com.varabyte.kobweb.compose.css.FontWeight
import com.varabyte.kobweb.compose.foundation.layout.Column
import com.varabyte.kobweb.compose.foundation.layout.ColumnScope
import com.varabyte.kobweb.compose.foundation.layout.Row
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.backgroundColor
import com.varabyte.kobweb.compose.ui.modifiers.borderRadius
import com.varabyte.kobweb.compose.ui.modifiers.boxSizing
import com.varabyte.kobweb.compose.ui.modifiers.fillMaxWidth
import com.varabyte.kobweb.compose.ui.modifiers.fontWeight
import com.varabyte.kobweb.compose.ui.modifiers.gap
import com.varabyte.kobweb.compose.ui.modifiers.margin
import com.varabyte.kobweb.compose.ui.modifiers.minWidth
import com.varabyte.kobweb.compose.ui.modifiers.padding
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.base
import com.varabyte.kobweb.silk.style.toModifier
import dev.icerock.moko.resources.desc.StringDesc
import me.bookk.android.designsystem.resources.DesignSystem
import me.bookk.designsystem.resources.color.ColorToken
import me.bookk.designsystem.theme.BodyLargeTextStyle
import me.bookk.designsystem.theme.primary
import me.bookk.designsystem.theme.resolve
import me.bookk.designsystem.theme.webColors
import org.jetbrains.compose.web.css.cssRem
import org.jetbrains.compose.web.css.px

private const val INFO_NOTE_TINT_ALPHA = 0.2f

val InfoNoteStyle = CssStyle.base {
    Modifier
        .fillMaxWidth()
        .boxSizing(BoxSizing.BorderBox)
        .gap(0.75.cssRem)
        .padding(1.cssRem)
        .borderRadius(1.cssRem)
        .backgroundColor(
            ColorToken.ActionText
                .resolve(colorMode.webColors())
                .toRgb()
                .copyf(alpha = INFO_NOTE_TINT_ALPHA),
        )
}

@Composable
fun InfoNote(text: StringDesc, modifier: Modifier = Modifier, title: StringDesc? = null) {
    InfoNote(modifier) {
        title?.let {
            TextBlock(
                it,
                BodyLargeTextStyle
                    .toModifier()
                    .fontWeight(FontWeight.SemiBold)
                    .margin(0.px)
                    .primary(),
            )
        }
        TextBlock(
            text,
            BodyLargeTextStyle
                .toModifier()
                .margin(0.px)
                .primary(),
        )
    }
}

@Composable
fun InfoNote(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Row(
        InfoNoteStyle
            .toModifier()
            .then(modifier),
    ) {
        TintedIcon(DesignSystem.images.material_info, ColorToken.ActionText)
        Column(
            Modifier
                .minWidth(0.px)
                .gap(0.125.cssRem),
            content = content,
        )
    }
}
