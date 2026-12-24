package me.bookk.feature.authorization.debug.domain

interface SignInWithoutPasskey {
    suspend operator fun invoke(email: String)
}
