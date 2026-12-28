package me.bookk.feature.business.presentation.screen.settings

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.icerock.moko.resources.compose.localized
import dev.icerock.moko.resources.desc.desc
import me.bookk.android.feature.business.resources.BusinessRes
import me.bookk.designsystem.components.AppCard
import me.bookk.designsystem.components.AppTopBar
import me.bookk.designsystem.components.Header
import me.bookk.designsystem.components.ImagePicker
import me.bookk.designsystem.components.ScheduleSection
import me.bookk.designsystem.components.SingleSelectField
import me.bookk.designsystem.components.StateTextButton
import me.bookk.designsystem.components.TextField
import me.bookk.designsystem.painter
import me.bookk.designsystem.resources.color.InitialsAvatarBackground
import me.bookk.designsystem.theme.AppTheme
import me.bookk.designsystem.theme.ThemeMode
import me.bookk.designsystem.theme.color.LocalColors
import me.bookk.feature.business.presentation.screen.settings.state.BusinessSettingsState

@Composable
internal fun BusinessSettingsScreen(state: BusinessSettingsState) {
    Scaffold(
        containerColor = LocalColors.current.background,
        topBar = { AppTopBar(state = state.appBar) },
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            LogoSection(state)
            TextField(state = state.name, singleLine = true)
            TextField(state = state.description, minLines = 3)
            AddressSection(state)
            ContactsSection(state)
            ScheduleSection(
                state = state.schedule,
                dayOffsNote = BusinessRes.strings.business_settings_day_offs_supporting
                    .desc()
                    .localized(),
            )
            MoneyAndDataSection(state)
        }
    }
    ImagePicker(
        isVisible = state.isLogoPickerVisible,
        onShown = { state.isLogoPickerVisible = false },
        onPicked = { imageUri -> state.onLogoPicked(imageUri) },
    )
}

@Composable
private fun LogoSection(state: BusinessSettingsState) {
    FieldSection(BusinessRes.strings.business_settings_business_title.desc().localized()) {
        AppCard {
            Row(
                modifier = Modifier
                    .clickable(enabled = state.changeLogo.isEnabled) {
                        state.changeLogo.onClick?.invoke()
                    }
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Logo(state)
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = BusinessRes.strings.business_settings_logo_title.desc().localized(),
                        style = MaterialTheme.typography.titleMedium,
                        color = LocalColors.current.primaryText,
                    )
                    Text(
                        text = state.logoHint.localized(),
                        style = MaterialTheme.typography.bodySmall,
                        color = LocalColors.current.secondaryText,
                    )
                }
                StateTextButton(state = state.changeLogo)
            }
        }
    }
}

@Composable
private fun Logo(state: BusinessSettingsState) {
    Crossfade(
        targetState = state.logo,
        modifier = Modifier
            .size(LOGO_SIZE)
            .clip(MaterialTheme.shapes.small)
            .background(
                LocalColors.current.primaryText.copy(alpha = InitialsAvatarBackground.ALPHA),
            ),
        label = "logo",
    ) { logo ->
        Box(
            modifier = Modifier.size(LOGO_SIZE),
            contentAlignment = Alignment.Center,
        ) {
            if (logo != null) {
                Image(
                    painter = logo.painter(),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(LOGO_SIZE),
                )
            } else {
                Text(
                    text = state.logoInitials,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = LocalColors.current.background,
                )
            }
        }
    }
}

@Composable
private fun AddressSection(state: BusinessSettingsState) {
    FieldSection(BusinessRes.strings.business_settings_address_title.desc().localized()) {
        TextField(state = state.address, singleLine = true)
        TextField(
            state = state.location,
            singleLine = true,
            trailingIcon = { StateTextButton(state = state.testLocation) },
        )
    }
}

@Composable
private fun ContactsSection(state: BusinessSettingsState) {
    FieldSection(BusinessRes.strings.business_settings_contacts_title.desc().localized()) {
        TextField(state = state.phone, singleLine = true)
        TextField(state = state.telegram, singleLine = true)
        TextField(state = state.instagram, singleLine = true)
        TextField(state = state.viber, singleLine = true)
        Text(
            text = BusinessRes.strings.business_settings_contacts_supporting.desc().localized(),
            style = MaterialTheme.typography.bodySmall,
            color = LocalColors.current.secondaryText,
            modifier = Modifier.padding(horizontal = 16.dp),
        )
    }
}

@Composable
private fun MoneyAndDataSection(state: BusinessSettingsState) {
    FieldSection(BusinessRes.strings.business_settings_money_data_title.desc().localized()) {
        SingleSelectField(state = state.currency)
        TextField(state = state.clientDataRetentionMonths, singleLine = true)
    }
}

@Composable
private fun FieldSection(title: String, fields: @Composable ColumnScope.() -> Unit) {
    Column {
        Header(title)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp), content = fields)
    }
}

private val LOGO_SIZE = 56.dp

@Preview
@Composable
private fun PreviewDark() {
    AppTheme(themeMode = ThemeMode.DARK) {
        BusinessSettingsScreen(state = AndroidBusinessSettingsState())
    }
}

@Preview
@Composable
private fun PreviewLight() {
    AppTheme(themeMode = ThemeMode.LIGHT) {
        BusinessSettingsScreen(state = AndroidBusinessSettingsState())
    }
}
