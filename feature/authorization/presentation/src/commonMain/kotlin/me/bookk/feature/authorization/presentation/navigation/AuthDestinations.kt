package me.bookk.feature.authorization.presentation.navigation

import kotlinx.serialization.Serializable

sealed class AuthDestination {
    @Serializable
    data object SignUp : AuthDestination()

    @Serializable
    data object SignIn : AuthDestination()

    @Serializable
    data object Demo : AuthDestination()

    @Serializable
    data object DemoEnded : AuthDestination()

    @Serializable
    data object Troubleshoot : AuthDestination()

    @Serializable
    data object RestoreAccess : AuthDestination()

    @Serializable
    data class RestoreAccessCode(
        val email: String,
        val maskedEmail: String,
        val verificationId: String,
        val expiresAtMillis: Long,
        val resendAvailableAtMillis: Long,
    ) : AuthDestination()

    @Serializable
    data class VerifyEmail(
        val maskedEmail: String,
        val expiresAtMillis: Long,
        val resendAvailableAtMillis: Long,
    ) : AuthDestination()
}
