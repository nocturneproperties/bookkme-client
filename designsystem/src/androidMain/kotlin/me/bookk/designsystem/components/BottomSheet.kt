package me.bookk.designsystem.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ModalBottomSheetProperties
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.icerock.moko.resources.compose.localized
import dev.icerock.moko.resources.desc.desc
import me.bookk.android.designsystem.resources.DesignSystem
import me.bookk.designsystem.theme.color.LocalColors
import me.bookk.designsystem.theme.typography.primary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DesignSystemBottomSheet(
    modifier: Modifier = Modifier,
    sheetState: SheetState,
    title: String? = null,
    onDismiss: () -> Unit = {},
    onClose: (() -> Unit)? = null,
    action: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    ModalBottomSheet(
        modifier = modifier,
        sheetState = sheetState,
        containerColor = LocalColors.current.background,
        properties = ModalBottomSheetProperties(),
        onDismissRequest = onDismiss,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 16.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            if (onClose != null || action != null) {
                SheetHeader(title, onClose, action)
            } else if (title != null) {
                SheetTitle(title, Modifier)
            }
            content()
        }
    }
}

@Composable
private fun SheetHeader(
    title: String?,
    onClose: (() -> Unit)?,
    action: (@Composable () -> Unit)?,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        if (onClose != null) {
            IconButton(onClick = onClose, modifier = Modifier.offset(x = (-12).dp)) {
                Icon(
                    Icons.Filled.Close,
                    contentDescription = DesignSystem.strings.action_cancel.desc().localized(),
                    tint = LocalColors.current.primaryText,
                )
            }
        }
        SheetTitle(title.orEmpty(), Modifier.weight(1f))
        if (action != null) {
            Row(Modifier.offset(x = 16.dp)) {
                action()
            }
        }
    }
}

@Composable
private fun SheetTitle(title: String, modifier: Modifier) {
    Text(
        text = title,
        modifier = modifier,
        style = MaterialTheme.typography.bodyLarge.primary(),
        fontWeight = FontWeight.SemiBold,
    )
}
