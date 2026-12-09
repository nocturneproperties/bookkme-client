package me.bookk.site.landing

import androidx.compose.runtime.Composable
import com.varabyte.kobweb.compose.css.FontWeight
import com.varabyte.kobweb.compose.css.Overflow
import com.varabyte.kobweb.compose.css.TextAlign
import com.varabyte.kobweb.compose.css.TextDecorationLine
import com.varabyte.kobweb.compose.css.WhiteSpace
import com.varabyte.kobweb.compose.foundation.layout.Arrangement
import com.varabyte.kobweb.compose.foundation.layout.Column
import com.varabyte.kobweb.compose.foundation.layout.Row
import com.varabyte.kobweb.compose.ui.Alignment
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.backgroundColor
import com.varabyte.kobweb.compose.ui.modifiers.borderRadius
import com.varabyte.kobweb.compose.ui.modifiers.borderTop
import com.varabyte.kobweb.compose.ui.modifiers.fillMaxWidth
import com.varabyte.kobweb.compose.ui.modifiers.flexGrow
import com.varabyte.kobweb.compose.ui.modifiers.flexShrink
import com.varabyte.kobweb.compose.ui.modifiers.fontFamily
import com.varabyte.kobweb.compose.ui.modifiers.fontWeight
import com.varabyte.kobweb.compose.ui.modifiers.gap
import com.varabyte.kobweb.compose.ui.modifiers.letterSpacing
import com.varabyte.kobweb.compose.ui.modifiers.margin
import com.varabyte.kobweb.compose.ui.modifiers.minWidth
import com.varabyte.kobweb.compose.ui.modifiers.overflow
import com.varabyte.kobweb.compose.ui.modifiers.padding
import com.varabyte.kobweb.compose.ui.modifiers.size
import com.varabyte.kobweb.compose.ui.modifiers.textAlign
import com.varabyte.kobweb.compose.ui.modifiers.textDecorationLine
import com.varabyte.kobweb.compose.ui.modifiers.whiteSpace
import com.varabyte.kobweb.compose.ui.styleModifier
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.base
import com.varabyte.kobweb.silk.style.breakpoint.Breakpoint
import com.varabyte.kobweb.silk.style.toModifier
import dev.icerock.moko.resources.ImageResource
import dev.icerock.moko.resources.desc.StringDesc
import dev.icerock.moko.resources.desc.desc
import me.bookk.designsystem.components.Heading
import me.bookk.designsystem.components.HeadingLevel
import me.bookk.designsystem.components.TextBlock
import me.bookk.designsystem.components.TintedIcon
import me.bookk.designsystem.resources.color.ColorToken
import me.bookk.designsystem.theme.BodyLargeTextStyle
import me.bookk.designsystem.theme.BodyMediumTextStyle
import me.bookk.designsystem.theme.BodySmallTextStyle
import me.bookk.designsystem.theme.SurfaceCardColor
import me.bookk.designsystem.theme.TitleMediumTextStyle
import me.bookk.designsystem.theme.resolve
import me.bookk.designsystem.theme.secondary
import me.bookk.designsystem.theme.webColors
import me.bookk.site.resources.SiteRes
import org.jetbrains.compose.web.css.LineStyle
import org.jetbrains.compose.web.css.cssRem
import org.jetbrains.compose.web.css.em
import org.jetbrains.compose.web.css.px

private const val KEY_VALUE_FADE = "linear-gradient(to left, #000 65%, transparent)"

class KeyField(
    val label: StringDesc,
    val ciphertext: StringDesc,
)

class KeyHolder(
    val name: StringDesc,
    val ciphertext: StringDesc,
    val isDeleted: Boolean,
)

val KeyDiagramStyle = CssStyle {
    base {
        Modifier
            .padding(1.25.cssRem)
            .borderRadius(1.5.cssRem)
            .backgroundColor(SurfaceCardColor.value())
    }
    Breakpoint.MD { Modifier.padding(2.cssRem) }
}

val KeyLineStyle = CssStyle.base {
    Modifier
        .fillMaxWidth()
        .gap(0.75.cssRem)
        .padding(topBottom = 0.75.cssRem)
        .borderTop(1.px, LineStyle.Solid, ColorToken.Divider.resolve(colorMode.webColors()))
}

val KeyLineLabelStyle = CssStyle.base {
    Modifier
        .flexShrink(1)
        .fontWeight(FontWeight.SemiBold)
}

val KeyLineValueStyle = CssStyle.base {
    Modifier
        .flexGrow(1)
        .flexShrink(0)
        .styleModifier { property("flex-basis", "4rem") }
        .minWidth(0.px)
        .gap(0.125.cssRem)
}

val FadingKeyValueStyle = CssStyle.base {
    Modifier
        .fillMaxWidth()
        .overflow(Overflow.Hidden)
        .styleModifier {
            property("-webkit-mask-image", KEY_VALUE_FADE)
            property("mask-image", KEY_VALUE_FADE)
        }
}

val CiphertextStyle = CssStyle.base {
    Modifier
        .flexShrink(0)
        .whiteSpace(WhiteSpace.NoWrap)
        .fontFamily("ui-monospace", "SFMono-Regular", "Menlo", "Consolas", "monospace")
        .letterSpacing(0.04.em)
}

val KeyCaptionStyle = CssStyle.base {
    Modifier
        .fillMaxWidth()
        .textAlign(TextAlign.End)
}

@Composable
fun TeamKeyDiagram(holders: List<KeyHolder>, modifier: Modifier = Modifier) {
    KeyDiagramFrame(
        SiteRes.strings.site_privacy_encryption_title.desc(),
        SiteRes.strings.site_privacy_encryption_description.desc(),
        modifier,
    ) {
        holders.forEach { KeyHolderLine(it) }
    }
}

@Composable
fun PersonalKeyDiagram(fields: List<KeyField>, modifier: Modifier = Modifier) {
    KeyDiagramFrame(
        SiteRes.strings.site_clients_keys_title.desc(),
        SiteRes.strings.site_clients_keys_description.desc(),
        modifier,
    ) {
        fields.forEach { KeyFieldLine(it) }
    }
}

@Composable
private fun KeyDiagramFrame(
    title: StringDesc,
    description: StringDesc,
    modifier: Modifier,
    lines: @Composable () -> Unit,
) {
    Column(
        KeyDiagramStyle
            .toModifier()
            .then(modifier),
    ) {
        Column(
            Modifier
                .gap(0.375.cssRem)
                .margin(bottom = 1.cssRem),
        ) {
            Heading(title, HeadingLevel.H3, TitleMediumTextStyle.toModifier())
            TextBlock(
                description,
                BodyLargeTextStyle
                    .toModifier()
                    .secondary(),
            )
        }
        lines()
    }
}

@Composable
private fun KeyLine(
    icon: ImageResource,
    iconColor: ColorToken,
    label: @Composable () -> Unit,
    value: @Composable () -> Unit,
) {
    Row(KeyLineStyle.toModifier(), verticalAlignment = Alignment.CenterVertically) {
        TintedIcon(
            icon,
            iconColor,
            Modifier
                .size(1.125.cssRem)
                .flexShrink(0),
        )
        label()
        Column(KeyLineValueStyle.toModifier(), horizontalAlignment = Alignment.End) {
            value()
        }
    }
}

@Composable
private fun KeyFieldLine(field: KeyField) {
    KeyLine(
        icon = SiteRes.images.material_lock,
        iconColor = ColorToken.ActionText,
        label = { KeyLineLabel(field.label) },
        value = { FadingCiphertext(field.ciphertext) },
    )
}

@Composable
private fun KeyHolderLine(holder: KeyHolder) {
    if (holder.isDeleted) DeletedKeyHolderLine(holder) else LockedKeyHolderLine(holder)
}

@Composable
private fun LockedKeyHolderLine(holder: KeyHolder) {
    KeyLine(
        icon = SiteRes.images.material_lock,
        iconColor = ColorToken.ActionText,
        label = { KeyLineLabel(holder.name) },
        value = {
            KeyHolderValue(holder.ciphertext, SiteRes.strings.site_privacy_keys_record.desc())
        },
    )
}

@Composable
private fun DeletedKeyHolderLine(holder: KeyHolder) {
    KeyLine(
        icon = SiteRes.images.material_key_off,
        iconColor = ColorToken.SecondaryText,
        label = {
            KeyLineLabel(
                holder.name,
                Modifier
                    .textDecorationLine(TextDecorationLine.LineThrough)
                    .secondary(),
            )
        },
        value = {
            KeyHolderValue(holder.ciphertext, SiteRes.strings.site_privacy_keys_erased.desc())
        },
    )
}

@Composable
private fun KeyHolderValue(ciphertext: StringDesc, caption: StringDesc) {
    FadingCiphertext(ciphertext)
    TextBlock(
        caption,
        KeyCaptionStyle
            .toModifier()
            .then(BodySmallTextStyle.toModifier())
            .secondary(),
    )
}

@Composable
private fun KeyLineLabel(text: StringDesc, modifier: Modifier = Modifier) {
    TextBlock(
        text,
        KeyLineLabelStyle
            .toModifier()
            .then(BodyMediumTextStyle.toModifier())
            .then(modifier),
    )
}

@Composable
private fun FadingCiphertext(ciphertext: StringDesc) {
    Row(FadingKeyValueStyle.toModifier(), horizontalArrangement = Arrangement.End) {
        TextBlock(
            ciphertext,
            CiphertextStyle
                .toModifier()
                .then(BodyMediumTextStyle.toModifier())
                .secondary(),
        )
    }
}
