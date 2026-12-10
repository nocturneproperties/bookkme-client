package me.bookk.core.presentation.date

import kotlinx.datetime.LocalDate
import me.bookk.core.presentation.intl.Intl
import me.bookk.core.presentation.intl.intlLocales

class JsDateLocalizer : DateLocalizer {

    override fun forStyle(dateStyle: DateStyle): DateLocalizer.Formatter {
        return JsDateFormatter(dateStyle)
    }

    override fun strict(pattern: String, respectUserSettings: Boolean): DateLocalizer.Formatter {
        return when (respectUserSettings) {
            true -> JsSkeletonDateFormatter(IntlPattern.Skeleton(pattern))
            false -> JsStrictDateFormatter(pattern)
        }
    }

    override fun formatRange(start: LocalDate, end: LocalDate, withYear: Boolean): String {
        val options = IntlPattern.Skeleton(rangeSkeleton(withYear)).options()
        return Intl.DateTimeFormat(intlLocales(), options).formatRange(start.jsDate(), end.jsDate())
    }
}
