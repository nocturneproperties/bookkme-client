package me.bookk.feature.business.domain.api.entity

import kotlin.uuid.Uuid

data class BusinessLink(
    val businessId: Uuid,
    val name: String,
) {
    companion object {
        const val MAX_NAME_LENGTH = 32
        private const val MIN_NAME_LENGTH = 3
        private val NAME_PATTERN =
            Regex("^(?=.{$MIN_NAME_LENGTH,$MAX_NAME_LENGTH}$)[a-z0-9]+(-[a-z0-9]+)*$")

        fun normalizeName(name: String): String {
            return name.trim().lowercase()
        }

        fun isValidName(name: String): Boolean {
            return NAME_PATTERN.matches(normalizeName(name))
        }
    }
}
