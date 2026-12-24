package me.bookk.feature.business.domain.api.entity

import kotlinx.datetime.TimeZone
import library.money.api.Currency
import me.bookk.feature.authorization.domain.entity.DemoBusinessKind
import kotlin.time.Instant
import kotlin.uuid.Uuid

data class Business(
    val id: Uuid,
    val name: String,
    val description: String,
    val address: String,
    val location: Location?,
    val currency: Currency,
    val timeZone: TimeZone,
    val socials: Map<SocialKind, Social>,
    val schedule: WorkingSchedule,
    val permissions: BusinessPermissions,
    val ownerId: Uuid? = null,
    val employeeId: Uuid? = null,
    val clientId: Uuid? = null,
    val clientDataRetentionMonths: Int = ClientDataRetention.DEFAULT_MONTHS,
    val isScheduleSet: Boolean = false,
    val logoVersion: String? = null,
    val logoPath: String? = null,
    val isDemo: Boolean = false,
    val demoDetails: DemoDetails? = null,
) {
    data class Update(
        val id: Uuid,
        val name: String,
        val description: String,
        val address: String,
        val location: Location?,
        val currency: Currency,
        val socials: Map<SocialKind, Social>,
        val schedule: WorkingSchedule,
        val clientDataRetentionMonths: Int? = null,
        val logo: ByteArray? = null,
    )

    data class Location(
        val lat: Double,
        val lng: Double,
    ) {
        override fun toString(): String {
            return "$lat, $lng"
        }
    }

    data class Social(
        val kind: SocialKind,
        val value: String?,
    )

    data class DemoDetails(
        val startedAt: Instant,
        val expiresAt: Instant,
        val kind: DemoBusinessKind,
    )

    enum class SocialKind {
        PHONE,
        INSTAGRAM,
        TELEGRAM,
        VIBER,
        WHATSAPP,
    }
}
