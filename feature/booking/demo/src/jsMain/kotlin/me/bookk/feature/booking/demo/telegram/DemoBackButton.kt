package me.bookk.feature.booking.demo.telegram

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import library.telegram.TelegramBackButton

internal class DemoBackButton : TelegramBackButton {
    private val handlers = PressHandlers()

    var isVisible: Boolean by mutableStateOf(false)
        private set

    override fun show(): TelegramBackButton {
        isVisible = true
        return this
    }

    override fun hide(): TelegramBackButton {
        isVisible = false
        return this
    }

    override fun onClick(callback: () -> Unit): TelegramBackButton {
        handlers.add(callback)
        return this
    }

    override fun offClick(callback: () -> Unit): TelegramBackButton {
        handlers.remove(callback)
        return this
    }

    fun press() {
        if (isVisible) handlers.press()
    }
}
