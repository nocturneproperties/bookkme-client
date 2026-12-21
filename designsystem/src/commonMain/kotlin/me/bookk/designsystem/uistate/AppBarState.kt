package me.bookk.designsystem.uistate

import dev.icerock.moko.resources.desc.StringDesc
import dev.icerock.moko.resources.desc.image.ImageDesc
import me.bookk.core.presentation.error.ActionType

enum class TopBarSize {
    SMALL,
    LARGE,
}

interface AppBarState : ViewState {
    var title: StringDesc
    var subtitle: StringDesc?
    var onBackClick: (() -> Unit)?
    var size: TopBarSize
    val actions: ListState<AppBarActionState>

    fun createAction(): AppBarActionState
}

interface AppBarActionState : ViewState {
    var icon: ImageDesc?
    var contentDescription: StringDesc
    var type: ActionType
    var isEnabled: Boolean
    var isLoading: Boolean
    var onClick: () -> Unit
}

fun AppBarActionState.startLoading() {
    isLoading = true
    isEnabled = false
}

fun AppBarActionState.stopLoading(enable: Boolean = true) {
    isLoading = false
    isEnabled = enable
}

fun AppBarState.action(
    contentDescription: StringDesc,
    icon: ImageDesc? = null,
    type: ActionType = ActionType.POSITIVE,
    onClick: () -> Unit,
): AppBarActionState {
    return createAction().apply {
        this.contentDescription = contentDescription
        this.icon = icon
        this.type = type
        this.onClick = onClick
    }
}

fun AppBarState.addAction(
    contentDescription: StringDesc,
    icon: ImageDesc? = null,
    type: ActionType = ActionType.POSITIVE,
    isEnabled: Boolean = true,
    isVisible: Boolean = true,
    onClick: () -> Unit,
): AppBarActionState {
    return action(contentDescription, icon, type, onClick).also {
        it.isEnabled = isEnabled
        it.isVisible = isVisible
        actions.append(listOf(it))
    }
}
