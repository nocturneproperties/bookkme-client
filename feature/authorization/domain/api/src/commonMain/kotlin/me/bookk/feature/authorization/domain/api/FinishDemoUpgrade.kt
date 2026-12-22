package me.bookk.feature.authorization.domain.api

interface FinishDemoUpgrade {
    suspend operator fun invoke(code: String)

    sealed class Error : Throwable() {
        class UpgradeNotStarted : Error()
        class EmailAlreadyExist : Error()
        class PasskeyCreationFailed : Error()
        class PasskeyVerificationFailed : Error()
        class ChallengeWindowExpired : Error()
        class NotADemoAccount : Error()
        class DemoOver : Error()
    }
}
