package me.bookk.feature.booking.demo.telegram

internal class PressHandlers {
    private val handlers = mutableListOf<() -> Unit>()

    fun add(handler: () -> Unit) {
        handlers.add(handler)
    }

    fun remove(handler: () -> Unit) {
        handlers.remove(handler)
    }

    fun press() {
        handlers.toList().forEach { it() }
    }
}
