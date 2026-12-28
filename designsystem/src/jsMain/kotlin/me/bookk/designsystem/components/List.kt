package me.bookk.designsystem.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.rememberUpdatedState
import com.varabyte.kobweb.compose.css.BoxSizing
import com.varabyte.kobweb.compose.foundation.layout.Box
import com.varabyte.kobweb.compose.foundation.layout.Column
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.boxSizing
import com.varabyte.kobweb.compose.ui.modifiers.display
import com.varabyte.kobweb.compose.ui.modifiers.fillMaxWidth
import com.varabyte.kobweb.compose.ui.modifiers.gap
import com.varabyte.kobweb.compose.ui.modifiers.padding
import com.varabyte.kobweb.compose.ui.styleModifier
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.base
import com.varabyte.kobweb.silk.style.toModifier
import me.bookk.designsystem.dom.IntersectionObserver
import me.bookk.designsystem.dom.IntersectionObserverInit
import me.bookk.designsystem.uistate.ListState
import org.jetbrains.compose.web.css.DisplayStyle
import org.jetbrains.compose.web.css.cssRem
import org.jetbrains.compose.web.css.px
import org.jetbrains.compose.web.dom.Div

private const val CARD_GRID_MIN_COLUMN_REM = 8
private const val LOAD_MORE_AHEAD_MARGIN = "0px 0px 400px 0px"

val CardGridStyle = CssStyle.base {
    Modifier
        .fillMaxWidth()
        .display(DisplayStyle.Grid)
        .gap(0.75.cssRem)
        .styleModifier {
            property(
                "grid-template-columns",
                "repeat(auto-fill, minmax(${CARD_GRID_MIN_COLUMN_REM}rem, 1fr))",
            )
        }
}

@Composable
fun <T> List(
    state: ListState<T>,
    key: (T) -> Any,
    modifier: Modifier = Modifier,
    item: @Composable (T) -> Unit,
) {
    ListStates(state, modifier) { appearance ->
        state.items.forEach {
            AppearingItem(appearance, key(it)) { item(it) }
        }
    }
}

@Composable
fun <T> CardList(
    state: ListState<T>,
    key: (T) -> Any,
    modifier: Modifier = Modifier,
    dividerModifier: Modifier = Modifier,
    item: @Composable (T) -> Unit,
) {
    ListStates(state, modifier) { appearance ->
        if (state.items.isEmpty()) return@ListStates
        AppCard(
            Modifier
                .fillMaxWidth()
                .padding(0.px)
                .gap(0.px),
        ) {
            state.items.forEachIndexed { index, row ->
                AppearingItem(appearance, key(row)) {
                    if (index > 0) RowDivider(dividerModifier)
                    item(row)
                }
            }
        }
    }
}

@Composable
private fun RowDivider(modifier: Modifier) {
    Box(
        Modifier
            .fillMaxWidth()
            .boxSizing(BoxSizing.BorderBox)
            .then(modifier),
    ) {
        HorizontalDivider()
    }
}

@Composable
fun <T> CardGrid(
    state: ListState<T>,
    key: (T) -> Any,
    modifier: Modifier = Modifier,
    item: @Composable (T) -> Unit,
) {
    ListStates(state, modifier) { appearance ->
        if (state.items.isEmpty()) return@ListStates
        Div(CardGridStyle.toModifier().toAttrs()) {
            state.items.forEach {
                AppearingItem(appearance, key(it)) { item(it) }
            }
        }
    }
}

@Composable
private fun <T> ListStates(
    state: ListState<T>,
    modifier: Modifier,
    content: @Composable (ItemAppearance) -> Unit,
) {
    if (state.isVisible) {
        val appearance = rememberItemAppearance(
            isShown =
            !state.isInitialLoading || state.errorState != null,
        )
        Column(
            Modifier
                .fillMaxWidth()
                .gap(0.5.cssRem)
                .then(modifier),
        ) {
            val errorState = state.errorState
            val emptyState = state.emptyState
            when {
                errorState != null -> ErrorStateView(errorState)
                state.isInitialLoading -> InitialLoadingView()
                state.items.isEmpty() && emptyState != null -> EmptyStateView(emptyState)
                else -> ListContent(state, appearance, content)
            }
        }
    }
}

@Composable
private fun <T> ListContent(
    state: ListState<T>,
    appearance: ItemAppearance,
    content: @Composable (ItemAppearance) -> Unit,
) {
    state.bannerError?.let { BannerErrorView(it) }
    content(appearance)
    val loadMore = state.loadMore
    if (loadMore != null) {
        key(state.items.size) { LoadMoreTrigger(loadMore) }
    }
}

@Composable
private fun LoadMoreTrigger(loadMore: () -> Unit) {
    val currentLoadMore by rememberUpdatedState(loadMore)
    Div({
        ref { element ->
            val options = js("{}").unsafeCast<IntersectionObserverInit>()
            options.rootMargin = LOAD_MORE_AHEAD_MARGIN
            val observer = IntersectionObserver(
                { entries, _ -> if (entries.any { it.isIntersecting }) currentLoadMore() },
                options,
            )
            observer.observe(element)
            onDispose { observer.disconnect() }
        }
    })
}
