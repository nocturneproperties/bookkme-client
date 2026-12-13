package me.bookk.feature.booking.demo.telegram

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import library.telegram.TelegramBottomButton
import library.telegram.TelegramBottomButtonParams

internal class DemoBottomButton : TelegramBottomButton {
    private val handlers = PressHandlers()

    var text: String by mutableStateOf("")
        private set
    var isVisible: Boolean by mutableStateOf(false)
        private set
    var isActive: Boolean by mutableStateOf(true)
        private set
    var isProgressVisible: Boolean by mutableStateOf(false)
        private set

    override fun setParams(params: TelegramBottomButtonParams): TelegramBottomButton {
        params.text?.let { text = it }
        params.isActive?.let { isActive = it }
        params.isVisible?.let { isVisible = it }
        return this
    }

    override fun hide(): TelegramBottomButton {
        isVisible = false
        return this
    }

    override fun showProgress(leaveActive: Boolean): TelegramBottomButton {
        isProgressVisible = true
        if (!leaveActive) isActive = false
        return this
    }

    override fun hideProgress(): TelegramBottomButton {
        isProgressVisible = false
        return this
    }

    override fun onClick(callback: () -> Unit): TelegramBottomButton {
        handlers.add(callback)
        return this
    }

    override fun offClick(callback: () -> Unit): TelegramBottomButton {
        handlers.remove(callback)
        return this
    }

    fun press() {
        if (isVisible && isActive) handlers.press()
    }
}
