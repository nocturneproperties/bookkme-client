package me.bookk.feature.authorization.presentation.troubleshoot

import dev.icerock.moko.resources.desc.desc
import dev.icerock.moko.resources.desc.image.ImageDesc
import library.device.api.DeviceFacade
import me.bookk.android.feature.authorization.resources.AuthRes
import me.bookk.core.presentation.ViewModel
import me.bookk.core.presentation.VmArgs
import me.bookk.core.presentation.memory.weakVMClosure
import me.bookk.designsystem.resources.icon.key
import me.bookk.designsystem.resources.icon.smartphone
import me.bookk.feature.authorization.presentation.AuthConstants
import me.bookk.feature.authorization.presentation.AuthStateFactory
import me.bookk.feature.authorization.presentation.troubleshoot.state.TroubleshootReason
import me.bookk.feature.authorization.presentation.troubleshoot.state.TroubleshootState

class TroubleshootViewModel(
    private val deviceFacade: DeviceFacade,
    stateFactory: AuthStateFactory,
    vmArgs: VmArgs,
) : ViewModel(vmArgs) {

    val uiState: TroubleshootState = stateFactory.createTroubleshootState().setup()

    private fun TroubleshootState.setup() = apply {
        appBar.title = AuthRes.strings.troubleshoot_title.desc()
        subtitle = AuthRes.strings.troubleshoot_passkey_troubleshoot.desc()
        reasons = troubleshootReasons()
        contactSupportButton.text = AuthRes.strings.troubleshoot_contact_support_button.desc()
        contactSupportButton.onClick = weakVMClosure {
            it.deviceFacade.openUrlPreview(AuthConstants.CONTACT_SUPPORT_URL)
        }
        restoreAccessButton.text = AuthRes.strings.restore_access_title.desc()
        restoreAccessButton.onClick = weakVMClosure {
            it.uiState.navigation.push(TroubleshootNavigationDestination.RestoreAccess)
        }
    }

    private fun troubleshootReasons(): List<TroubleshootReason> {
        return listOf(
            TroubleshootReason(
                id = 0,
                icon = ImageDesc.smartphone,
                title = AuthRes.strings.troubleshoot_passkey_lost.desc(),
                explanation = AuthRes.strings.troubleshoot_passkey_lost_description.desc(),
            ),
            TroubleshootReason(
                id = 1,
                icon = ImageDesc.key,
                title = AuthRes.strings.troubleshoot_passkey_missing.desc(),
                explanation = AuthRes.strings.troubleshoot_passkey_missing_description.desc(),
            ),
        )
    }
}
