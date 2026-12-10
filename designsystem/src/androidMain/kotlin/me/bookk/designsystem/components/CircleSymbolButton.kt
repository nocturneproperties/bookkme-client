package me.bookk.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import dev.icerock.moko.resources.compose.localized
import dev.icerock.moko.resources.desc.StringDesc
import me.bookk.designsystem.theme.color.LocalColors

enum class CircleSymbol(
    val icon: ImageVector,
) {
    MINUS(Icons.Rounded.Remove),
    PLUS(Icons.Rounded.Add),
}

@Composable
fun CircleSymbolButton(
    symbol: CircleSymbol,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentDescription: StringDesc? = null,
) {
    val colors = LocalColors.current
    Box(
        modifier = modifier
            .size(44.dp)
            .clip(CircleShape)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .background(colors.primaryText.copy(alpha = 0.1f), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = symbol.icon,
                contentDescription = contentDescription?.localized(),
                modifier = Modifier.size(20.dp),
                tint = colors.secondaryText,
            )
        }
    }
}
