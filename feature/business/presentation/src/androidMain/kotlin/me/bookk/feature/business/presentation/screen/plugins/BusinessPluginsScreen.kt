package me.bookk.feature.business.presentation.screen.plugins

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.icerock.moko.resources.compose.localized
import dev.icerock.moko.resources.desc.StringDesc
import dev.icerock.moko.resources.desc.desc
import dev.icerock.moko.resources.desc.image.ImageDesc
import me.bookk.android.designsystem.resources.DesignSystem
import me.bookk.android.feature.business.resources.BusinessRes
import me.bookk.designsystem.components.ActionButton
import me.bookk.designsystem.components.AnimatedBannerError
import me.bookk.designsystem.components.AppCard
import me.bookk.designsystem.components.AppTopBar
import me.bookk.designsystem.painter
import me.bookk.designsystem.resources.icon.history
import me.bookk.designsystem.resources.icon.link
import me.bookk.designsystem.theme.AppTheme
import me.bookk.designsystem.theme.ThemeMode
import me.bookk.designsystem.theme.color.LocalColors
import me.bookk.designsystem.theme.typography.primary
import me.bookk.designsystem.theme.typography.secondary

@Composable
internal fun BusinessPluginsScreen(state: BusinessPluginListState) {
    Scaffold(
        modifier = Modifier.systemBarsPadding().imePadding(),
        topBar = { AppTopBar(state = state.appBar) },
        content = { pv ->
            Column(Modifier.fillMaxSize().padding(pv)) {
                AnimatedBannerError(state.bannerError)
                Column(
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .padding(vertical = 24.dp, horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    BusinessPlugin(state.appointmentPlugin)
                }
            }
        },
    )
}

@Composable
internal fun BusinessPlugin(state: BusinessPluginState) {
    AppCard(onClick = { state.onClick?.invoke() }) {
        Column(Modifier.padding(16.dp)) {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    modifier = Modifier.background(
                        LocalColors.current.actionText.copy(alpha = 0.1f),
                        MaterialTheme.shapes.small,
                    )
                        .size(54.dp)
                        .padding(8.dp),
                    imageVector = Icons.Filled.CalendarMonth,
                    contentDescription = null,
                    tint = LocalColors.current.actionText,
                )
                Column(
                    Modifier.weight(1f).padding(start = 16.dp),
                ) {
                    Text(
                        state.title.localized(),
                        style = MaterialTheme.typography.titleLarge.primary(),
                        fontWeight = FontWeight.Medium,
                    )
                    Text(
                        state.subtitle.localized(),
                        style = MaterialTheme.typography.bodySmall.secondary(),
                    )
                }
                Text(
                    modifier = Modifier.background(
                        color = if (state.isEnabled) {
                            LocalColors.current.actionText
                        } else {
                            LocalColors.current.primaryText.copy(alpha = 0.1f)
                        },
                        shape = MaterialTheme.shapes.small,
                    )
                        .padding(horizontal = 8.dp, vertical = 2.dp),
                    text = if (state.isEnabled) {
                        BusinessRes.strings.business_plugin_enabled.desc().localized()
                    } else {
                        BusinessRes.strings.business_plugin_disabled.desc().localized()
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = if (state.isEnabled) {
                        LocalColors.current.onAction
                    } else {
                        LocalColors.current.primaryText
                    },
                    maxLines = 1,
                )
            }
            HorizontalDivider(
                modifier = Modifier.padding(top = 16.dp),
                color = LocalColors.current.divider,
            )
            AnimatedVisibility(state.isEnabled) {
                WhatsIncludedRow(state.whatsIncluded, state.isExpanded)
            }
            AnimatedVisibility(state.isExpanded) {
                FeatureList(state.features.items)
            }
            AnimatedVisibility(state.isEnableSectionVisible) {
                EnableSection(state)
            }
        }
    }
}

@Composable
private fun WhatsIncludedRow(text: StringDesc, isExpanded: Boolean) {
    val rotation by animateFloatAsState(if (isExpanded) 180f else 0f)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            modifier = Modifier.weight(1f),
            text = text.localized(),
            style = MaterialTheme.typography.bodyLarge.primary(),
            fontWeight = FontWeight.Medium,
        )
        Icon(
            modifier = Modifier.rotate(rotation),
            imageVector = Icons.Outlined.KeyboardArrowDown,
            contentDescription = null,
            tint = LocalColors.current.secondaryText,
        )
    }
}

@Composable
private fun FeatureList(features: List<PluginFeature>) {
    Column(Modifier.padding(top = 8.dp)) {
        features.forEach { FeatureRow(it) }
    }
}

@Composable
private fun FeatureRow(feature: PluginFeature) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(
            modifier = Modifier.size(20.dp),
            painter = feature.icon.painter(),
            contentDescription = null,
            tint = LocalColors.current.actionText,
        )
        Column {
            Text(
                text = feature.title.localized(),
                style = MaterialTheme.typography.bodyMedium.primary(),
                fontWeight = FontWeight.Medium,
            )
            Text(
                text = feature.summary.localized(),
                style = MaterialTheme.typography.bodySmall.secondary(),
            )
        }
    }
}

@Composable
private fun EnableSection(state: BusinessPluginState) {
    Column(Modifier.padding(top = 12.dp)) {
        if (state.canEnable) {
            ActionButton(
                modifier = Modifier.fillMaxWidth(),
                state = state.enable,
            )
        }
        state.permissionHint?.let {
            Text(
                text = it.localized(),
                style = MaterialTheme.typography.bodyMedium.secondary(),
            )
        }
    }
}

@Preview
@Composable
private fun PreviewDark() {
    AppTheme(themeMode = ThemeMode.DARK) {
        BusinessPluginsScreen(state = previewState(isEnabled = false))
    }
}

@Preview
@Composable
private fun PreviewLight() {
    AppTheme(themeMode = ThemeMode.LIGHT) {
        BusinessPluginsScreen(state = previewState(isEnabled = true))
    }
}

private fun previewState(isEnabled: Boolean): BusinessPluginListState {
    return AndroidBusinessPluginListState().apply {
        appBar.title = BusinessRes.strings.business_plugins_title.desc()
        appBar.onBackClick = {}
        with(appointmentPlugin) {
            title = BusinessRes.strings.business_plugins_booking_title.desc()
            subtitle = BusinessRes.strings.business_plugins_booking_subtitle_off.desc()
            this.isEnabled = isEnabled
            canEnable = true
            isExpanded = !isEnabled
            features.replace(
                listOf(
                    PluginFeature(
                        ImageDesc.link,
                        BusinessRes.strings.business_plugins_feature_link_title.desc(),
                        BusinessRes.strings.business_plugins_feature_link_description.desc(),
                    ),
                    PluginFeature(
                        ImageDesc.history,
                        BusinessRes.strings.business_plugins_feature_history_title.desc(),
                        BusinessRes.strings.business_plugins_feature_history_description.desc(),
                    ),
                ),
            )
            whatsIncluded = BusinessRes.strings.business_plugins_whats_included.desc()
            enable.text = DesignSystem.strings.action_enable.desc()
        }
    }
}
