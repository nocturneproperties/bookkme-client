package me.bookk.feature.business.presentation.screen.hours

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.icerock.moko.resources.compose.localized
import me.bookk.designsystem.components.ActionButton
import me.bookk.designsystem.components.AppTopBar
import me.bookk.designsystem.components.InfoNote
import me.bookk.designsystem.components.WeeklyHoursSection

@Composable
internal fun WorkHoursScreen(state: WorkHoursState) {
    Scaffold(topBar = { AppTopBar(state.appBar) }) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            InfoNote(text = state.note.localized())
            WeeklyHoursSection(state.schedule)
            ActionButton(state.save, modifier = Modifier.fillMaxWidth())
        }
    }
}
