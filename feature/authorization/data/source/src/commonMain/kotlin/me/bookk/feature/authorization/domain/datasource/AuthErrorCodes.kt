package me.bookk.feature.authorization.domain.datasource

object AuthErrorCodes {
    const val EMAIL_EXIST = 1
    const val INVALID_EMAIL_FORMAT = 2
    const val USER_ALREADY_EXIST = 3
    const val VERIFICATION_FAILED = 4
    const val ACCOUNT_CREATION_FAILED = 5
    const val CHALLENGE_WINDOW_EXPIRED = 6
    const val PASSKEY_OWNER_NOT_FOUND = 7
    const val PASSKEY_NOT_OWNED = 11
    const val ACTION_CONFIRMATION_INVALID = 12
    const val TELEGRAM_DATA_INVALID = 14
    const val TELEGRAM_DATA_EXPIRED = 15
    const val TELEGRAM_SIGN_IN_UNAVAILABLE = 16
    const val EMAIL_DOMAIN_UNSUPPORTED = 17
    const val ACCOUNT_DELETION_ON_HOLD = 18
    const val TELEGRAM_CONFIRMATION_EXPIRED = 20
    const val TELEGRAM_ACCOUNT_MISMATCH = 21
    const val TELEGRAM_CHAT_UNREACHABLE = 22
    const val TELEGRAM_CONFIRMATION_TOO_FREQUENT = 23
    const val PASSKEY_UNKNOWN = 26
    const val DEMO_EXPIRED = 27
    const val DEMO_UNAVAILABLE = 28
    const val NOT_A_DEMO_ACCOUNT = 29
    const val DEMO_UPGRADE_REQUIRED = 30
    const val ACCOUNT_RECOVERY_CLOSED = 31
    const val LEGAL_DOCUMENT_VERSION_UNKNOWN = 100003
    const val LEGAL_DOCUMENTS_NOT_ACCEPTED = 100004
    const val EMAIL_CODE_INVALID = 910001
    const val EMAIL_CODE_EXPIRED = 910002
    const val EMAIL_CODE_ATTEMPTS_EXCEEDED = 910003
    const val EMAIL_CODE_RESEND_TOO_SOON = 910004
    const val EMAIL_UNDELIVERABLE = 910005
}
