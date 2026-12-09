package me.bookk.feature.booking.demo.telegram

import library.telegram.TelegramDownloadFileParams
import library.telegram.TelegramFeature
import library.telegram.TelegramHapticFeedback
import library.telegram.TelegramInitData
import library.telegram.TelegramPopupParams
import library.telegram.TelegramSettingsButton
import library.telegram.TelegramWebApp

internal class DemoWebApp : TelegramWebApp {
    override val colorScheme: String = ""
    override val initData: String = ""
    override val initDataUnsafe: TelegramInitData = js("({})").unsafeCast<TelegramInitData>()
    override val mainButton = DemoBottomButton()
    override val secondaryButton = DemoBottomButton()
    override val backButton = DemoBackButton()
    override val settingsButton: TelegramSettingsButton = DemoSettingsButton()
    override val hapticFeedback: TelegramHapticFeedback = DemoHapticFeedback()

    override fun isVersionAtLeast(version: String): Boolean {
        return SUPPORTED_FEATURES.any { it.minVersion == version }
    }

    override fun ready() {
    }

    override fun expand() {
    }

    override fun openLink(url: String) {
    }

    override fun setHeaderColor(color: String) {
    }

    override fun setBackgroundColor(color: String) {
    }

    override fun setBottomBarColor(color: String) {
    }

    override fun showPopup(params: TelegramPopupParams, callback: (String?) -> Unit) {
        callback(null)
    }

    override fun downloadFile(params: TelegramDownloadFileParams, callback: (Boolean) -> Unit) {
        callback(false)
    }

    override fun requestWriteAccess(callback: (Boolean) -> Unit) {
        callback(false)
    }

    override fun onEvent(eventType: String, eventHandler: () -> Unit) {
    }

    override fun offEvent(eventType: String, eventHandler: () -> Unit) {
    }

    private companion object {
        val SUPPORTED_FEATURES = setOf(TelegramFeature.BACK_BUTTON)
    }
}

private class DemoSettingsButton : TelegramSettingsButton {
    override fun show(): TelegramSettingsButton {
        return this
    }

    override fun hide(): TelegramSettingsButton {
        return this
    }

    override fun onClick(callback: () -> Unit): TelegramSettingsButton {
        return this
    }

    override fun offClick(callback: () -> Unit): TelegramSettingsButton {
        return this
    }
}

private class DemoHapticFeedback : TelegramHapticFeedback {
    override fun notificationOccurred(type: String): TelegramHapticFeedback {
        return this
    }
}
