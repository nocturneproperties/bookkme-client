package me.bookk.designsystem.components

import kotlinx.browser.window
import org.w3c.dom.AddEventListenerOptions
import org.w3c.dom.EventListenerOptions
import org.w3c.dom.HTMLElement
import org.w3c.dom.events.Event
import org.w3c.dom.events.WheelEvent
import org.w3c.dom.pointerevents.PointerEvent
import kotlin.math.abs

private const val PRIMARY_BUTTON = 0
private const val DRAG_SLOP_PX = 10.0
private const val WHEEL_IDLE_MS = 120
private const val WHEEL_LINE_PX = 16.0
private const val VELOCITY_STALE_MS = 100.0
private const val VELOCITY_SMOOTHING = 0.7
private const val MILLIS_PER_SECOND = 1000.0

private enum class WheelAxis {
    UNDECIDED,
    HORIZONTAL,
    VERTICAL,
}

private class PointerTrack(
    val id: Int,
    var startX: Double,
    val startY: Double,
    var lastX: Double,
    var lastTime: Double,
) {
    var isDragging = false
    private var velocity = 0.0

    fun startDragging(x: Double) {
        isDragging = true
        startX = x
        lastX = x
    }

    fun sample(x: Double, time: Double) {
        if (time > lastTime) {
            val instant = (x - lastX) / (time - lastTime) * MILLIS_PER_SECOND
            velocity = VELOCITY_SMOOTHING * instant + (1 - VELOCITY_SMOOTHING) * velocity
        }
        lastX = x
        lastTime = time
    }

    fun velocityAt(time: Double): Double {
        return if (time - lastTime > VELOCITY_STALE_MS) 0.0 else velocity
    }
}

internal class WeekPagerGestures(
    private val element: HTMLElement,
    private val isEnabled: () -> Boolean,
    private val onDrag: (translation: Double, width: Double) -> Unit,
    private val onRelease: (width: Double, velocity: Double) -> Unit,
) {

    private var pointer: PointerTrack? = null
    private var suppressesClick = false
    private var wheelTranslation = 0.0
    private var ignoresWheel = false
    private var wheelAxis = WheelAxis.UNDECIDED
    private var wheelSlopX = 0.0
    private var wheelSlopY = 0.0
    private var wheelTimer: Int? = null

    private val pointerDown: (Event) -> Unit = { onPointerDown(it.unsafeCast<PointerEvent>()) }
    private val pointerMove: (Event) -> Unit = { onPointerMove(it.unsafeCast<PointerEvent>()) }
    private val pointerEnd: (Event) -> Unit = { onPointerEnd(it.unsafeCast<PointerEvent>()) }
    private val touchMove: (Event) -> Unit = { onTouchMove(it) }
    private val wheel: (Event) -> Unit = { onWheel(it.unsafeCast<WheelEvent>()) }
    private val click: (Event) -> Unit = { onClick(it) }

    fun attach() {
        element.addEventListener("pointerdown", pointerDown)
        element.addEventListener("pointermove", pointerMove)
        element.addEventListener("pointerup", pointerEnd)
        element.addEventListener("pointercancel", pointerEnd)
        element.addEventListener("touchmove", touchMove, AddEventListenerOptions(passive = false))
        element.addEventListener("wheel", wheel, AddEventListenerOptions(passive = false))
        element.addEventListener("click", click, AddEventListenerOptions(capture = true))
    }

    fun detach() {
        element.removeEventListener("pointerdown", pointerDown)
        element.removeEventListener("pointermove", pointerMove)
        element.removeEventListener("pointerup", pointerEnd)
        element.removeEventListener("pointercancel", pointerEnd)
        element.removeEventListener("touchmove", touchMove)
        element.removeEventListener("wheel", wheel)
        element.removeEventListener("click", click, EventListenerOptions(capture = true))
        wheelTimer?.let { window.clearTimeout(it) }
    }

    private fun width(): Double {
        return element.clientWidth.toDouble()
    }

    private fun onPointerDown(event: PointerEvent) {
        if (event.button.toInt() != PRIMARY_BUTTON || !isEnabled()) return
        suppressesClick = false
        val x = event.clientX.toDouble()
        pointer = PointerTrack(
            id = event.pointerId,
            startX = x,
            startY = event.clientY.toDouble(),
            lastX = x,
            lastTime = event.timeStamp.toDouble(),
        )
    }

    private fun onPointerMove(event: PointerEvent) {
        val track = pointer?.takeIf { it.id == event.pointerId } ?: return
        val x = event.clientX.toDouble()
        if (!track.isDragging && !startsDragging(track, event)) return
        track.sample(x, event.timeStamp.toDouble())
        onDrag(x - track.startX, width())
    }

    private fun startsDragging(track: PointerTrack, event: PointerEvent): Boolean {
        val x = event.clientX.toDouble()
        val dx = abs(x - track.startX)
        val dy = abs(event.clientY.toDouble() - track.startY)
        if (dy > DRAG_SLOP_PX && dy >= dx) {
            pointer = null
            return false
        }
        if (dx <= DRAG_SLOP_PX) return false
        track.startDragging(x)
        element.setPointerCapture(event.pointerId)
        return true
    }

    private fun onPointerEnd(event: PointerEvent) {
        val track = pointer?.takeIf { it.id == event.pointerId } ?: return
        pointer = null
        if (!track.isDragging) return
        suppressesClick = true
        onRelease(width(), track.velocityAt(event.timeStamp.toDouble()))
    }

    private fun onTouchMove(event: Event) {
        if (pointer?.isDragging == true && event.cancelable) event.preventDefault()
    }

    private fun onClick(event: Event) {
        if (!suppressesClick) return
        suppressesClick = false
        event.stopPropagation()
        event.preventDefault()
    }

    private fun onWheel(event: WheelEvent) {
        if (event.ctrlKey) return
        restartWheelTimer()
        if (wheelAxis == WheelAxis.UNDECIDED) decideWheelAxis(event)
        if (wheelAxis == WheelAxis.VERTICAL) return
        if (abs(event.deltaX) > abs(event.deltaY) || wheelAxis == WheelAxis.HORIZONTAL) {
            event.preventDefault()
        }
        if (wheelAxis == WheelAxis.UNDECIDED) return
        if (ignoresWheel || !isEnabled()) {
            ignoresWheel = true
            return
        }
        wheelTranslation -= event.deltaX * wheelUnit(event)
        onDrag(wheelTranslation, width())
    }

    private fun decideWheelAxis(event: WheelEvent) {
        wheelSlopX += abs(event.deltaX * wheelUnit(event))
        wheelSlopY += abs(event.deltaY * wheelUnit(event))
        wheelAxis = when {
            maxOf(wheelSlopX, wheelSlopY) <= DRAG_SLOP_PX -> WheelAxis.UNDECIDED
            wheelSlopX > wheelSlopY -> WheelAxis.HORIZONTAL
            else -> WheelAxis.VERTICAL
        }
    }

    private fun wheelUnit(event: WheelEvent): Double {
        return when (event.deltaMode) {
            WheelEvent.DOM_DELTA_LINE -> WHEEL_LINE_PX
            WheelEvent.DOM_DELTA_PAGE -> width()
            else -> 1.0
        }
    }

    private fun restartWheelTimer() {
        wheelTimer?.let { window.clearTimeout(it) }
        wheelTimer = window.setTimeout({ onWheelIdle() }, WHEEL_IDLE_MS)
    }

    private fun onWheelIdle() {
        wheelTimer = null
        if (!ignoresWheel && wheelTranslation != 0.0) onRelease(width(), 0.0)
        ignoresWheel = false
        wheelAxis = WheelAxis.UNDECIDED
        wheelSlopX = 0.0
        wheelSlopY = 0.0
        wheelTranslation = 0.0
    }
}
