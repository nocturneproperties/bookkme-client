package me.bookk.android.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.AnimatedContentTransitionScope.SlideDirection
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.rememberDecoratedNavEntries
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.scene.Scene
import androidx.navigation3.ui.NavDisplay
import me.bookk.core.presentation.navigation.BackStack

private const val TRANSITION_MILLIS = 400
private const val PARALLAX_FRACTION = 0.2
private const val TAB_SCALE = 0.92f

@Composable
internal fun rememberStackEntries(
    backStack: BackStack,
    entryProvider: (Any) -> NavEntry<Any>,
): List<NavEntry<Any>> {
    val keys = backStack.keys
    val entries = remember(keys, entryProvider) { backStack.entries(entryProvider) }
    return rememberDecoratedNavEntries(
        entries = entries,
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator(),
        ),
    )
}

@Composable
internal fun RootStackDisplay(backStack: BackStack, entries: List<NavEntry<Any>>) {
    NavDisplay(
        entries = entries,
        modifier = Modifier.fillMaxSize(),
        onBack = backStack::pop,
        transitionSpec = { rootPush() },
        popTransitionSpec = { rootPop() },
        predictivePopTransitionSpec = { rootPop() },
    )
}

@Composable
internal fun TabStackDisplay(backStack: BackStack, entries: List<NavEntry<Any>>) {
    NavDisplay(
        entries = entries,
        modifier = Modifier.fillMaxSize(),
        onBack = backStack::pop,
        transitionSpec = { tabPush() },
        popTransitionSpec = { tabPop() },
        predictivePopTransitionSpec = { tabPop() },
    )
}

private fun AnimatedContentTransitionScope<Scene<Any>>.rootPush(): ContentTransform {
    return slideIntoContainer(SlideDirection.Start, tween(TRANSITION_MILLIS)) togetherWith
        slideOutOfContainer(
            SlideDirection.Start,
            tween(TRANSITION_MILLIS),
            targetOffset = { (it * PARALLAX_FRACTION).toInt() },
        )
}

private fun AnimatedContentTransitionScope<Scene<Any>>.rootPop(): ContentTransform {
    return slideIntoContainer(
        SlideDirection.End,
        tween(TRANSITION_MILLIS),
        initialOffset = { (it * PARALLAX_FRACTION).toInt() },
    ) togetherWith slideOutOfContainer(SlideDirection.End, tween(TRANSITION_MILLIS))
}

private fun AnimatedContentTransitionScope<Scene<Any>>.tabPush(): ContentTransform {
    return slideIntoContainer(SlideDirection.Start, tween(TRANSITION_MILLIS)) togetherWith
        scaleOut(targetScale = TAB_SCALE)
}

private fun AnimatedContentTransitionScope<Scene<Any>>.tabPop(): ContentTransform {
    return scaleIn(initialScale = TAB_SCALE) togetherWith
        slideOutOfContainer(SlideDirection.End, tween(TRANSITION_MILLIS))
}
