package me.bookk.site.landing

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.withFrameNanos
import com.varabyte.kobweb.compose.foundation.layout.Box
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.height
import com.varabyte.kobweb.core.AppGlobals
import com.varabyte.kobweb.core.isExporting
import org.jetbrains.compose.web.css.vh

private const val SECTIONS_ON_FIRST_FRAME = 2

@Composable
fun StagedSections(vararg sections: @Composable () -> Unit) {
    val shown by produceState(initialShown(sections.size)) {
        while (value < sections.size) {
            withFrameNanos { }
            value++
        }
    }
    sections.take(shown).forEach { it() }
    if (shown < sections.size) {
        Box(Modifier.height(100.vh))
    }
}

private fun initialShown(count: Int): Int {
    if (AppGlobals.isExporting) return count

    return minOf(SECTIONS_ON_FIRST_FRAME, count)
}
