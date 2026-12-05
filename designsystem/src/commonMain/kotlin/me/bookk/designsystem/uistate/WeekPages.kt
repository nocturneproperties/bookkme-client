package me.bookk.designsystem.uistate

class WeekPages<T>(
    val previous: List<T>?,
    val current: List<T>,
    val next: List<T>?,
) {

    companion object {
        fun <T> empty(): WeekPages<T> {
            return WeekPages(previous = null, current = emptyList(), next = null)
        }
    }
}
