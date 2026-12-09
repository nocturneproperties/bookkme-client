package me.bookk.site.landing

enum class BookingChannel {
    TELEGRAM,
    BROWSER,
    ;

    companion object {
        fun startingWith(first: BookingChannel): List<BookingChannel> {
            return listOf(first) + entries.filter { it != first }
        }
    }
}

data class ChannelSelection(
    val channel: BookingChannel,
    val point: Int,
) {
    fun withChannel(next: BookingChannel): ChannelSelection {
        return if (next == channel) this else ChannelSelection(next, 0)
    }

    fun withPoint(index: Int): ChannelSelection {
        return copy(point = index)
    }

    companion object {
        fun startingWith(first: BookingChannel): ChannelSelection {
            return ChannelSelection(first, 0)
        }
    }
}
