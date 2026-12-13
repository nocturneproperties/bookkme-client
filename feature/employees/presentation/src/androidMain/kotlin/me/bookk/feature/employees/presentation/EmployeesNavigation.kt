package me.bookk.feature.employees.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import kotlin.uuid.Uuid

class EmployeesNavigation(
    val toInviteEmployee: (Uuid) -> Unit,
    val toEditEmployee: (Uuid, String) -> Unit,
    val onBack: () -> Unit,
    val servicesPicker: ServicesPicker,
)

typealias ServicesPicker = @Composable (
    selectedIds: List<Uuid>,
    onServicesPicked: (List<Uuid>) -> Unit,
    onDismiss: () -> Unit,
) -> Unit

internal val LocalNavigation = compositionLocalOf {
    EmployeesNavigation(
        toInviteEmployee = {},
        toEditEmployee = { _, _ -> },
        onBack = {},
        servicesPicker = { _, _, _ -> },
    )
}
