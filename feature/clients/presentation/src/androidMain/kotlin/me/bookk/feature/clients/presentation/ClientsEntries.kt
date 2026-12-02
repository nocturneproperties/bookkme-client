package me.bookk.feature.clients.presentation

import androidx.navigation3.runtime.EntryProviderScope
import me.bookk.feature.clients.presentation.create.createClientScreen
import me.bookk.feature.clients.presentation.details.clientDetailsScreen
import me.bookk.feature.clients.presentation.edit.editClientScreen
import me.bookk.feature.clients.presentation.list.clientsListScreen

fun EntryProviderScope<Any>.clientsEntries(navigation: ClientsNavigation) {
    clientsListScreen(navigation)
    createClientScreen(navigation)
    clientDetailsScreen(navigation)
    editClientScreen(navigation)
}
