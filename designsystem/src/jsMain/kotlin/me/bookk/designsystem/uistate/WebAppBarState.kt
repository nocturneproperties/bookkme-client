package me.bookk.designsystem.uistate

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import dev.icerock.moko.resources.desc.StringDesc
import dev.icerock.moko.resources.desc.desc
import dev.icerock.moko.resources.desc.image.ImageDesc
import me.bookk.core.presentation.error.ActionType

class WebAppBarState(
    title: StringDesc = "".desc(),
    subtitle: StringDesc? = null,
    isVisible: Boolean = true,
    size: TopBarSize = TopBarSize.SMALL,
    onBackClick: (() -> Unit)? = null,
) : WebViewState(isVisible),
    AppBarState {
    override var title: StringDesc by mutableStateOf(title)
    override var subtitle: StringDesc? by mutableStateOf(subtitle)
    override var onBackClick: (() -> Unit)? by mutableStateOf(onBackClick)
    override var size: TopBarSize by mutableStateOf(size)
    override val actions = WebListState<AppBarActionState>()

    override fun createAction(): AppBarActionState {
        return WebAppBarActionState()
    }
}

class WebAppBarActionState :
    WebViewState(),
    AppBarActionState {
    override var icon: ImageDesc? by mutableStateOf(null)
    override var contentDescription: StringDesc by mutableStateOf("".desc())
    override var type: ActionType by mutableStateOf(ActionType.POSITIVE)
    override var isEnabled: Boolean by mutableStateOf(true)
    override var isLoading: Boolean by mutableStateOf(false)
    override var onClick: () -> Unit by mutableStateOf({})
}
