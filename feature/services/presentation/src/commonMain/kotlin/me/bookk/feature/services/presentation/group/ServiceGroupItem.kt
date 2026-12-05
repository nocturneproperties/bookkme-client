package me.bookk.feature.services.presentation.group

import me.bookk.feature.services.domain.api.group.entity.ServiceGroup

data class ServiceGroupItem(
    val id: String,
    val name: String,
    val onItemClick: () -> Unit,
    val onDeleteClick: (() -> Unit)?,
)

internal fun ServiceGroup.item(
    onItemClick: () -> Unit,
    onDeleteClick: (() -> Unit)?,
): ServiceGroupItem {
    return ServiceGroupItem(
        id = id.toString(),
        name = name,
        onItemClick = onItemClick,
        onDeleteClick = onDeleteClick,
    )
}
