package me.bookk.core.domain.entity

data class BookingReference(
    val value: Int,
) {

    val formatted: String
        get() {
            val digits = value.toString()
            return "${digits.take(GROUP_SPLIT)} ${digits.drop(GROUP_SPLIT)}"
        }

    companion object {
        private val RANGE = 1_000_000..9_999_999
        private const val LENGTH = 7
        private const val GROUP_SPLIT = 3

        fun parse(text: String): BookingReference? {
            val digits = text.filterNot { it.isWhitespace() }
            if (digits.length != LENGTH || !digits.all { it in '0'..'9' }) return null

            return fromWire(digits.toInt())
        }

        fun fromWire(value: Int): BookingReference? {
            if (value !in RANGE) return null

            return BookingReference(value)
        }
    }
}
