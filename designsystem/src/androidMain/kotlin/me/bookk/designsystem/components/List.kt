package me.bookk.designsystem.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.OverscrollEffect
import androidx.compose.foundation.gestures.FlingBehavior
import androidx.compose.foundation.gestures.ScrollableDefaults
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberOverscrollEffect
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import me.bookk.designsystem.uistate.ListState
import me.bookk.designsystem.uistate.simple.BannerErrorState

@Composable
fun <T> List(
    state: ListState<T>,
    modifier: Modifier = Modifier,
    idProvider: ((T) -> Any)? = null,
    contentType: (T) -> Any? = { null },
    contentPadding: PaddingValues = PaddingValues(0.dp),
    reverseLayout: Boolean = false,
    verticalArrangement: Arrangement.Vertical =
        if (!reverseLayout) Arrangement.Top else Arrangement.Bottom,
    horizontalAlignment: Alignment.Horizontal = Alignment.Start,
    flingBehavior: FlingBehavior = ScrollableDefaults.flingBehavior(),
    userScrollEnabled: Boolean = true,
    overscrollEffect: OverscrollEffect? = rememberOverscrollEffect(),
    header: (@Composable LazyItemScope.() -> Unit)? = null,
    footer: (@Composable LazyItemScope.() -> Unit)? = null,
    itemContent: @Composable LazyItemScope.(T) -> Unit,
) {
    LazyColumn(
        modifier,
        contentPadding = contentPadding,
        reverseLayout = reverseLayout,
        verticalArrangement = verticalArrangement,
        horizontalAlignment = horizontalAlignment,
        flingBehavior = flingBehavior,
        userScrollEnabled = userScrollEnabled,
        overscrollEffect = overscrollEffect,
    ) {
        item {
            BannerErrorItem(state.bannerError)
        }
        header?.let { item(content = it) }
        when {
            state.errorState != null -> {
                item {
                    ErrorStateView(state.errorState!!)
                }
            }

            state.items.isNotEmpty() -> {
                items(
                    state.items,
                    key = idProvider,
                    itemContent = itemContent,
                    contentType = contentType,
                )
                state.loadMore?.let { loadMore ->
                    item { loadMore() }
                }
            }

            state.isInitialLoading -> {
                item {
                    InitialLoadingView(fillsList = header == null && footer == null)
                }
            }

            state.emptyState != null -> {
                item {
                    EmptyStateView(state.emptyState!!)
                }
            }
        }
        footer?.let { item(content = it) }
    }
}

@Composable
private fun BannerErrorItem(bannerError: BannerErrorState?) {
    var lastBannerError by remember { mutableStateOf(bannerError) }
    if (bannerError != null) lastBannerError = bannerError
    val scrollAnchorHeight = with(LocalDensity.current) { 1.toDp() }
    Box(Modifier.heightIn(min = scrollAnchorHeight)) {
        AnimatedVisibility(
            visible = bannerError != null,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically(),
        ) {
            lastBannerError?.let { BannerErrorView(it) }
        }
    }
}

@Composable
private fun LazyItemScope.InitialLoadingView(fillsList: Boolean) {
    val modifier = if (fillsList) {
        Modifier.fillParentMaxSize()
    } else {
        Modifier
            .fillMaxWidth()
            .padding(vertical = 24.dp)
    }
    Box(modifier, contentAlignment = Alignment.Center) {
        CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
    }
}
