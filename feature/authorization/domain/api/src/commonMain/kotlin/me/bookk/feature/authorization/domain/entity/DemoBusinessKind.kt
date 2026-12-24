package me.bookk.feature.authorization.domain.entity

enum class DemoBusinessKind {
    GENERAL,
    BEAUTY,
    FITNESS,
    TUTORING,
    HEALTH,
    EMPTY,
    ;

    val hasSampleData: Boolean
        get() = this != EMPTY
}
