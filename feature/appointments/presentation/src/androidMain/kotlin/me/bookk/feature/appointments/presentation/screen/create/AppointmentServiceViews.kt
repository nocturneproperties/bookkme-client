package me.bookk.feature.appointments.presentation.screen.create

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.icerock.moko.resources.compose.localized
import dev.icerock.moko.resources.desc.StringDesc
import me.bookk.designsystem.components.CircleSymbol
import me.bookk.designsystem.components.CircleSymbolButton
import me.bookk.designsystem.components.DatePickerField
import me.bookk.designsystem.components.TimePickerField
import me.bookk.designsystem.theme.typography.primary
import me.bookk.designsystem.theme.typography.secondary
import me.bookk.designsystem.uistate.DatePickerFieldState
import me.bookk.designsystem.uistate.TimePickerFieldState

@Composable
internal fun SubtotalRow(label: StringDesc, price: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            label.localized(),
            style = MaterialTheme.typography.bodyMedium.secondary(),
        )
        Text(
            price,
            style = MaterialTheme.typography.titleMedium.primary(),
        )
    }
}

@Composable
internal fun DateTimeRow(datePicker: DatePickerFieldState, timePicker: TimePickerFieldState) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        DatePickerField(datePicker, Modifier.weight(1f))
        TimePickerField(timePicker, Modifier.weight(1f))
    }
}

@Composable
internal fun ServiceItem(service: ServicePickerPresentation, onItemRemove: (() -> Unit)?) {
    Row(
        modifier = Modifier
            .padding(vertical = 16.dp)
            .fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.padding(start = 16.dp)) {
            Text(
                service.displayName.localized(),
                style = MaterialTheme.typography.titleMedium.primary(),
            )
            Text(
                service.duration.localized(),
                style = MaterialTheme.typography.labelMedium.secondary(),
            )
        }
        Spacer(Modifier.weight(1f))
        Text(
            service.price,
            modifier = Modifier.padding(end = if (onItemRemove == null) 16.dp else 0.dp),
            style = MaterialTheme.typography.titleMedium.primary(),
        )
        if (onItemRemove != null) {
            CircleSymbolButton(
                symbol = CircleSymbol.MINUS,
                onClick = onItemRemove,
                modifier = Modifier.padding(horizontal = 8.dp),
            )
        }
    }
}
