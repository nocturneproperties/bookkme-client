package me.bookk.designsystem.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.varabyte.kobweb.compose.css.ObjectFit
import com.varabyte.kobweb.compose.css.Overflow
import com.varabyte.kobweb.compose.css.Transition
import com.varabyte.kobweb.compose.foundation.layout.Box
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.borderRadius
import com.varabyte.kobweb.compose.ui.modifiers.fillMaxSize
import com.varabyte.kobweb.compose.ui.modifiers.flexShrink
import com.varabyte.kobweb.compose.ui.modifiers.objectFit
import com.varabyte.kobweb.compose.ui.modifiers.opacity
import com.varabyte.kobweb.compose.ui.modifiers.overflow
import com.varabyte.kobweb.compose.ui.modifiers.size
import com.varabyte.kobweb.compose.ui.modifiers.transition
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.toModifier
import org.jetbrains.compose.web.css.cssRem
import org.jetbrains.compose.web.css.ms
import org.jetbrains.compose.web.css.percent
import org.jetbrains.compose.web.css.px
import org.jetbrains.compose.web.dom.Img

private const val AVATAR_REVEAL_MS = 250

val AvatarRevealStyle = CssStyle {
    cssRule(MotionAllowed) {
        Modifier.transition(Transition.of("opacity", AVATAR_REVEAL_MS.ms))
    }
}

@Composable
fun Avatar(
    initials: String,
    photoUrl: String?,
    modifier: Modifier = Modifier,
    size: InitialsAvatarSize = InitialsAvatarSize.REGULAR,
) {
    var hasPhotoFailed by remember(photoUrl) { mutableStateOf(false) }
    if (photoUrl == null || hasPhotoFailed) {
        InitialsAvatar(initials, modifier, size)
    } else {
        PhotoAvatar(initials, photoUrl, modifier, size) { hasPhotoFailed = true }
    }
}

@Composable
private fun PhotoAvatar(
    initials: String,
    photoUrl: String,
    modifier: Modifier,
    size: InitialsAvatarSize,
    onLoadFailed: () -> Unit,
) {
    var isPhotoLoaded by remember(photoUrl) { mutableStateOf(false) }
    Box(
        Modifier
            .flexShrink(0)
            .size(size.diameterRem.cssRem)
            .borderRadius(50.percent)
            .overflow(Overflow.Hidden)
            .then(modifier),
    ) {
        InitialsAvatar(
            initials,
            AvatarRevealStyle
                .toModifier()
                .fillMaxSize()
                .borderRadius(0.px)
                .opacity(if (isPhotoLoaded) 0 else 1),
            size,
        )
        Img(
            src = photoUrl,
            alt = "",
            attrs = AvatarRevealStyle
                .toModifier()
                .fillMaxSize()
                .objectFit(ObjectFit.Cover)
                .opacity(if (isPhotoLoaded) 1 else 0)
                .toAttrs {
                    attr("aria-hidden", "true")
                    attr("referrerpolicy", "no-referrer")
                    addEventListener("load") { isPhotoLoaded = true }
                    addEventListener("error") { onLoadFailed() }
                },
        )
    }
}
