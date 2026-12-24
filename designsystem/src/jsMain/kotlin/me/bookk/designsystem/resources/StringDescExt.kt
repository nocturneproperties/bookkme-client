package me.bookk.designsystem.resources

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import dev.icerock.moko.resources.desc.StringDesc

@Composable
fun StringDesc.localized(): String {
    WebLocalization.language
    return WebLocalization.resolve(this)
}

@Composable
fun LocalizedContent(strings: WebStrings, content: @Composable () -> Unit) {
    remember(strings) { WebLocalization.use(strings) }
    content()
}
