package me.bookk.designsystem.uistate.simple

import dev.icerock.moko.resources.ImageResource
import dev.icerock.moko.resources.desc.StringDesc
import me.bookk.designsystem.uistate.ButtonState

open class EmptyState(
    val image: ImageResource,
    val label: StringDesc,
    val refreshAction: (() -> Unit)? = null,
    val action: ButtonState? = null,
)
