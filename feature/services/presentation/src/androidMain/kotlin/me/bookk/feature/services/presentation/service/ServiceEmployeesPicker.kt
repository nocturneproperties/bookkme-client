package me.bookk.feature.services.presentation.service

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.icerock.moko.resources.compose.localized
import library.picker.standardOptionsScreenPicker
import me.bookk.designsystem.components.CircleSymbol
import me.bookk.designsystem.components.CircleSymbolButton
import me.bookk.designsystem.components.QuantitySelectPicker
import me.bookk.designsystem.theme.typography.primary
import me.bookk.designsystem.theme.typography.secondary
import me.bookk.designsystem.uistate.QuantitySelectPickerState

@Composable
internal fun ServiceEmployeesPicker(state: QuantitySelectPickerState<ServiceEmployeeOption>) {
    if (state.isVisible) {
        QuantitySelectPicker(state, screenPicker = standardOptionsScreenPicker()) {
                employee,
                onRemove,
            ->
            ServiceEmployeeRow(employee, onRemove.takeIf { state.isEditable })
        }
    }
}

@Composable
private fun ServiceEmployeeRow(employee: ServiceEmployeeOption, onRemove: (() -> Unit)?) {
    Row(
        modifier = Modifier
            .padding(vertical = 16.dp)
            .fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            Modifier
                .padding(start = 16.dp)
                .weight(1f),
        ) {
            Text(
                employee.displayName.localized(),
                style = MaterialTheme.typography.titleMedium.primary(),
            )
            employee.label?.let {
                Text(
                    it.localized(),
                    style = MaterialTheme.typography.labelMedium.secondary(),
                )
            }
        }
        if (onRemove != null) {
            CircleSymbolButton(
                symbol = CircleSymbol.MINUS,
                onClick = onRemove,
                modifier = Modifier.padding(horizontal = 8.dp),
            )
        } else {
            Spacer(Modifier.size(16.dp))
        }
    }
}
