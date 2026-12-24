package me.bookk.feature.authorization.presentation.sign_up.state

import me.bookk.designsystem.uistate.BooleanState
import me.bookk.designsystem.uistate.ButtonState

interface LegalAcceptanceState {
    val legalAcceptance: BooleanState
    var legalDocuments: SignUpLegalDocumentsState?
    val reloadLegalDocuments: ButtonState
}
