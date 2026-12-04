package me.bookk.feature.business.domain.api.entity

enum class NotificationsStep {
    TO_DO,
    TURNED_OFF,
    SKIPPED,
    DONE,
    ;

    fun isAnswered(): Boolean {
        return this == SKIPPED || this == DONE
    }
}
