package me.bookk.designsystem.uistate

import dev.icerock.moko.resources.desc.StringDesc
import dev.icerock.moko.resources.desc.image.ImageDesc

interface ButtonState : ViewState {
    var icon: ImageDesc?
    var endIcon: ImageDesc?
    var text: StringDesc
    var isLoading: Boolean
    var isEnabled: Boolean
    var onClick: (() -> Unit)?
}

fun ButtonState.startLoading() {
    isLoading = true
    isEnabled = false
}

fun ButtonState.stopLoading(enable: Boolean = true) {
    isLoading = false
    isEnabled = enable
}
