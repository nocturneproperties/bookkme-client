package me.bookk.site.layout

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import kotlinx.browser.document
import org.w3c.dom.HTMLScriptElement
import org.w3c.dom.events.Event

private const val LOADED = "complete"
private const val EMPTY_SCRIPT = "data:text/javascript,"

private val documentLoadHold = PageLoadHold(
    isLoaded = { document.readyState.toString() == LOADED },
    delayLoad = ::delayWithEmptyScript,
)

@Composable
fun HoldPageLoadUntil(isReady: Boolean) {
    DisposableEffect(isReady) {
        if (!isReady) documentLoadHold.hold()
        onDispose {
            if (!isReady) documentLoadHold.release()
        }
    }
}

private fun delayWithEmptyScript(onDone: () -> Unit) {
    val script = document.createElement("script") as HTMLScriptElement
    val listener: (Event) -> Unit = {
        script.remove()
        onDone()
    }
    script.addEventListener("load", listener)
    script.src = EMPTY_SCRIPT
    document.head?.appendChild(script)
}
