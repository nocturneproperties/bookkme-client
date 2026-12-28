package me.bookk.feature.dashboard.presentation.navigation

import kotlin.uuid.Uuid

class ClientBusinessesNavigation(
    val onBack: () -> Unit,
    val toServices: (Uuid) -> Unit,
)
