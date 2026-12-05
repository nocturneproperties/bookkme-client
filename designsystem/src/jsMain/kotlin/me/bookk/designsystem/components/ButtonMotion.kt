package me.bookk.designsystem.components

import com.varabyte.kobweb.compose.css.Transition
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.transition
import org.jetbrains.compose.web.css.ms

internal const val BUTTON_TRANSITION_MS = 150
internal const val BUTTON_HOVER_BRIGHTNESS = 1.12
internal const val BUTTON_PRESSED_SCALE = 0.97

fun Modifier.hoverTransition(vararg properties: String): Modifier {
    return transition(Transition.group(properties.toList(), BUTTON_TRANSITION_MS.ms))
}
