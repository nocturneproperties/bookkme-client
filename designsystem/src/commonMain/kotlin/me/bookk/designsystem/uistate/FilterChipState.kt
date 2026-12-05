package me.bookk.designsystem.uistate

import dev.icerock.moko.resources.desc.StringDesc

interface FilterChipState : ViewState {
    var text: StringDesc
    var isApplied: Boolean
    var onClick: (() -> Unit)?
    var onClear: (() -> Unit)?
}
