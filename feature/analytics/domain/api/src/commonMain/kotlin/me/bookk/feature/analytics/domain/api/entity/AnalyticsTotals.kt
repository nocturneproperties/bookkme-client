package me.bookk.feature.analytics.domain.api.entity

import library.money.api.Money

data class AnalyticsTotals(
    val completed: Int,
    val cancelled: Int,
    val noShow: Int,
    val unresolved: Int,
    val scheduled: Int,
    val earned: Money,
    val lost: Money,
    val upsellValue: Money,
    val upsellVisits: Int,
    val bookedMinutes: Int,
    val workingMinutes: Int?,
    val onlineCount: Int,
    val lastMinuteCancellations: Int,
    val leadTimeDays: List<AnalyticsBucket>,
) {
    val appointments: Int
        get() {
            return completed + cancelled + noShow + unresolved + scheduled
        }

    val noShowRate: Double?
        get() {
            return share(noShow, completed + noShow)
        }

    val averageTicket: Money?
        get() {
            return if (completed > 0) earned / completed else null
        }

    val upsellShare: Double?
        get() {
            return share(upsellVisits, completed)
        }

    val onlineShare: Double?
        get() {
            return share(onlineCount, appointments)
        }

    val occupancy: Double?
        get() {
            return workingMinutes?.let { share(bookedMinutes, it) }
        }

    val medianLeadTimeDays: Int?
        get() {
            return leadTimeDays.median()
        }

    companion object {
        fun empty(currency: Money.SupportedCurrency, workingMinutes: Int?): AnalyticsTotals {
            val zero = Money(0L, currency)
            return AnalyticsTotals(
                completed = 0,
                cancelled = 0,
                noShow = 0,
                unresolved = 0,
                scheduled = 0,
                earned = zero,
                lost = zero,
                upsellValue = zero,
                upsellVisits = 0,
                bookedMinutes = 0,
                workingMinutes = workingMinutes,
                onlineCount = 0,
                lastMinuteCancellations = 0,
                leadTimeDays = emptyList(),
            )
        }
    }
}

private fun share(part: Int, whole: Int): Double? {
    return if (whole > 0) part.toDouble() / whole else null
}

private fun List<AnalyticsBucket>.median(): Int? {
    val total = sumOf { it.count }
    if (total == 0) return null
    val middle = (total + 1) / 2
    var counted = 0
    return sortedBy { it.start }.first {
        counted += it.count
        counted >= middle
    }.start
}
