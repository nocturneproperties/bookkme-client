package me.bookk.feature.appointments.presentation.navigation

import androidx.compose.runtime.Composable
import kotlin.uuid.Uuid

class AppointmentNavigation(
    val createAppointment: (Uuid) -> Unit,
    val appointmentSettings: (Uuid) -> Unit,
    val details: (AppointmentsDestination.Details) -> Unit,
    val editAppointment: (Uuid) -> Unit,
    val requests: () -> Unit,
    val editRequest: (Uuid) -> Unit,
    val clientDetails: (Uuid, String) -> Unit,
    val employeeDetails: (Uuid, String) -> Unit,
    val onBack: () -> Unit,
    val clientPicker: ClientPicker,
    val servicesPicker: ServicesPicker,
)

typealias ClientPicker = @Composable (onClientPicked: (Uuid) -> Unit, onDismiss: () -> Unit) -> Unit

typealias ServicesPicker = @Composable (
    selectedIds: List<Uuid>,
    onServicesPicked: (List<Uuid>) -> Unit,
    onDismiss: () -> Unit,
) -> Unit
