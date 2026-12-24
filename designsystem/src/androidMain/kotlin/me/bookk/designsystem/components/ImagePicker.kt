package me.bookk.designsystem.components

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState

@Composable
fun ImagePicker(isVisible: Boolean, onShown: () -> Unit, onPicked: (imageUri: String) -> Unit) {
    val currentOnPicked by rememberUpdatedState(onPicked)
    val launcher = rememberLauncherForActivityResult(PickVisualMedia()) { uri ->
        uri?.let { currentOnPicked(it.toString()) }
    }
    LaunchedEffect(isVisible) {
        if (isVisible) {
            launcher.launch(PickVisualMediaRequest(PickVisualMedia.ImageOnly))
            onShown()
        }
    }
}
