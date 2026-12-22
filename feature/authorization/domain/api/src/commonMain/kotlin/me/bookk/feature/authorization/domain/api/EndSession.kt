package me.bookk.feature.authorization.domain.api

interface EndSession {
    suspend operator fun invoke()
}
