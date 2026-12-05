package me.bookk.feature.services.presentation

import androidx.navigation3.runtime.EntryProviderScope
import me.bookk.feature.services.presentation.group.list.serviceGroupListScreen
import me.bookk.feature.services.presentation.service.add.addServiceScreen
import me.bookk.feature.services.presentation.service.edit.editServiceScreen
import me.bookk.feature.services.presentation.service.list.serviceListScreen

fun EntryProviderScope<Any>.servicesEntries(navigation: ServicesNavigation) {
    serviceListScreen(navigation)
    addServiceScreen(navigation)
    editServiceScreen(navigation)
    serviceGroupListScreen(navigation)
}
