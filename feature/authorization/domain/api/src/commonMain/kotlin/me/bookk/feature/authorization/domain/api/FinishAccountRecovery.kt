package me.bookk.feature.authorization.domain.api

interface FinishAccountRecovery {
    suspend operator fun invoke(code: String)

    sealed class Error : Throwable() {
        class RecoveryNotStarted : Error()
        class RecoveryClosed : Error()
        class PasskeyCreationFailed : Error()
        class PasskeyVerificationFailed : Error()
        class ChallengeWindowExpired : Error()
        class RecoveryUnconfirmed : Error()
        class SignInFailed : Error()
    }
}
