package me.bookk.site.layout

class PageLoadHold(
    private val isLoaded: () -> Boolean,
    private val delayLoad: (onDone: () -> Unit) -> Unit,
) {
    private var holders = 0
    private var isDelaying = false

    fun hold() {
        holders++
        if (isDelaying || isLoaded()) return

        delay()
    }

    fun release() {
        holders--
    }

    private fun delay() {
        isDelaying = true
        delayLoad(::onDelayDone)
    }

    private fun onDelayDone() {
        isDelaying = false
        if (holders > 0) delay()
    }
}
