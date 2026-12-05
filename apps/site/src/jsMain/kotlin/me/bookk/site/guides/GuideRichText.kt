package me.bookk.site.guides

import androidx.compose.runtime.Composable
import com.varabyte.kobweb.compose.css.FontWeight
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.fontWeight
import com.varabyte.kobweb.compose.ui.toAttrs
import dev.icerock.moko.resources.desc.StringDesc
import me.bookk.designsystem.resources.localized
import org.jetbrains.compose.web.dom.P
import org.jetbrains.compose.web.dom.Span
import org.jetbrains.compose.web.dom.Text

@Composable
fun GuideRichText(text: StringDesc, modifier: Modifier = Modifier) {
    P(modifier.toAttrs()) {
        GuideRichSpans(text)
    }
}

@Composable
fun GuideRichSpans(text: StringDesc) {
    GuideText.spans(text.localized()).forEach { span ->
        if (span.isControl) {
            Span(Modifier.fontWeight(FontWeight.SemiBold).toAttrs()) { Text(span.text) }
        } else {
            Text(span.text)
        }
    }
}
