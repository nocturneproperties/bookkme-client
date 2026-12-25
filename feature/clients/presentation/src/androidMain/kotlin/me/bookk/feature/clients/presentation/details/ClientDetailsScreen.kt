package me.bookk.feature.clients.presentation.details

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.icerock.moko.resources.compose.localized
import dev.icerock.moko.resources.desc.desc
import me.bookk.android.feature.clients.resources.ClientsRes
import me.bookk.designsystem.components.AppTopBar
import me.bookk.designsystem.components.CheckBox
import me.bookk.designsystem.components.Header
import me.bookk.designsystem.components.InfoSectionCardLine
import me.bookk.designsystem.components.List
import me.bookk.designsystem.components.PullToRefresh
import me.bookk.designsystem.components.SectionItem
import me.bookk.designsystem.theme.color.LocalColors
import me.bookk.designsystem.uistate.BooleanState
import me.bookk.designsystem.uistate.simple.Action

@Composable
internal fun ClientDetailsScreen(state: ClientDetailsState) {
    Scaffold(
        modifier = Modifier
            .systemBarsPadding()
            .imePadding(),
        topBar = {
            Column {
                AppTopBar(state = state.appBar)
                HorizontalDivider(
                    Modifier.padding(top = 8.dp),
                    color = LocalColors.current.divider,
                )
            }
        },
        content = { pv ->
            PullToRefresh(
                state = state.refresh,
                modifier = Modifier
                    .padding(pv)
                    .fillMaxSize(),
            ) {
                val lines = state.infoSections.items
                List(
                    state = state.infoSections,
                    contentPadding = PaddingValues(top = 16.dp),
                    footer = {
                        Column(Modifier.padding(bottom = 16.dp)) {
                            SuspensionSection(state.suspension)
                            ActivitySection(state.activity)
                        }
                    },
                ) {
                    InfoSectionCardLine(
                        line = it,
                        isFirst = it.id == lines.first().id,
                        isLast = it.id == lines.last().id,
                        modifier = Modifier.padding(horizontal = 16.dp),
                    )
                }
            }
        },
    )
}

@Composable
private fun SuspensionSection(suspension: BooleanState) {
    if (suspension.isVisible) {
        CheckBox(
            state = suspension,
            modifier = Modifier
                .padding(start = 16.dp, top = 24.dp, end = 16.dp)
                .background(
                    LocalColors.current.elevated,
                    shape = MaterialTheme.shapes.large,
                )
                .padding(bottom = 12.dp),
        )
    }
}

@Composable
private fun ActivitySection(activity: List<Action>) {
    if (activity.isNotEmpty()) {
        Column(Modifier.padding(top = 24.dp)) {
            Header(ClientsRes.strings.clients_details_activity.desc().localized())
            Column(
                Modifier
                    .padding(horizontal = 16.dp)
                    .background(
                        LocalColors.current.elevated,
                        shape = MaterialTheme.shapes.large,
                    ),
            ) {
                activity.forEach { action ->
                    SectionItem(
                        text = action.title.localized(),
                        onClick = action.onClick,
                    )
                }
            }
        }
    }
}
