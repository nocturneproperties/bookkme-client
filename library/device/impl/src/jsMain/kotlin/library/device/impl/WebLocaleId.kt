package library.device.impl

import dev.icerock.moko.resources.desc.StringDesc

internal object WebLocaleId {
    fun from(shown: StringDesc.LocaleType, browserLanguage: String): String {
        val custom = shown as? StringDesc.LocaleType.Custom
        return custom?.locale ?: browserLanguage
    }
}
