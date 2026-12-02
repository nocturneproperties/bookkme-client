package me.bookk.designsystem.uistate.simple

import dev.icerock.moko.resources.StringResource
import dev.icerock.moko.resources.desc.StringDesc
import dev.icerock.moko.resources.desc.desc

data class InfoLine(
    val id: String,
    val title: StringDesc,
    val value: StringDesc,
    val onClick: (() -> Unit)? = null,
    val showsChevron: Boolean = false,
    val isSingleLine: Boolean = false,
) {
    constructor(
        title: StringResource,
        value: String,
        onClick: (() -> Unit)? = null,
        id: String = title.toString() + value,
        showsChevron: Boolean = false,
        isSingleLine: Boolean = false,
    ) : this(
        id = id,
        title = title.desc(),
        value = value.desc(),
        onClick = onClick,
        showsChevron = showsChevron,
        isSingleLine = isSingleLine,
    )
}
