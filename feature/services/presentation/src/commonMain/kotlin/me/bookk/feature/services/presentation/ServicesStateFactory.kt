package me.bookk.feature.services.presentation

import me.bookk.feature.services.presentation.group.list.ServiceGroupListState
import me.bookk.feature.services.presentation.service.add.AddServiceState
import me.bookk.feature.services.presentation.service.edit.EditServiceState
import me.bookk.feature.services.presentation.service.list.ServiceListState
import me.bookk.feature.services.presentation.service.select.SelectServicesState

interface ServicesStateFactory {
    fun createServiceListState(): ServiceListState
    fun createServiceState(): AddServiceState
    fun createServiceGroupListState(): ServiceGroupListState
    fun createEditServiceState(): EditServiceState
    fun createSelectServicesState(): SelectServicesState
}
