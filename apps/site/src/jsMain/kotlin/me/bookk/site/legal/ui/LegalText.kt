package me.bookk.site.legal.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import dev.icerock.moko.resources.desc.desc
import kotlinx.coroutines.await
import me.bookk.android.designsystem.resources.DesignSystem
import me.bookk.core.coroutine.runSuspendCatching
import me.bookk.designsystem.components.ErrorStateView
import me.bookk.designsystem.uistate.simple.ErrorState
import me.bookk.site.layout.HoldPageLoadUntil
import org.w3c.fetch.Response
import kotlin.js.Promise

private sealed interface LegalTextLoad {
    data object Loading : LegalTextLoad

    data class Loaded(
        val markdown: String,
    ) : LegalTextLoad

    data object Failed : LegalTextLoad
}

@Composable
internal fun LegalText(url: String, content: @Composable (markdown: String) -> Unit) {
    var attempt by remember(url) { mutableIntStateOf(0) }
    val load by produceState<LegalTextLoad>(LegalTextLoad.Loading, url, attempt) {
        value = LegalTextLoad.Loading
        value = fetchLegalText(url)
    }
    HoldPageLoadUntil(isReady = load != LegalTextLoad.Loading)
    when (val current = load) {
        LegalTextLoad.Loading -> Unit
        is LegalTextLoad.Loaded -> content(current.markdown)
        LegalTextLoad.Failed -> ErrorStateView(connectionError { attempt++ })
    }
}

private suspend fun fetchLegalText(url: String): LegalTextLoad {
    val markdown = runSuspendCatching { readText(url) }.getOrNull()
    return markdown?.let(LegalTextLoad::Loaded) ?: LegalTextLoad.Failed
}

private suspend fun readText(url: String): String? {
    val response = fetchUrl(url).await()
    if (!response.ok) return null

    return response.text().await()
}

private fun connectionError(onRetry: () -> Unit): ErrorState {
    return ErrorState(
        DesignSystem.strings.error_connection_title.desc(),
        DesignSystem.strings.error_connection_subtitle.desc(),
        onRetryClick = onRetry,
    )
}

@JsName("fetch")
private external fun fetchUrl(url: String): Promise<Response>
