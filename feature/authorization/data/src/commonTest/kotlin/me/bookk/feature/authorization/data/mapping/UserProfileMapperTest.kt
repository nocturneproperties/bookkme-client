package me.bookk.feature.authorization.data.mapping

import me.bookk.core.data.dataSerializer
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.feature.authorization.data.remote.model.UserProfileRemote
import me.bookk.feature.authorization.domain.entity.UserProfile
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.uuid.Uuid

class UserProfileMapperTest {

    private fun remote(telegramUserId: Long?): UserProfileRemote {
        return UserProfileRemote(
            id = Uuid.parse("00000000-0000-0000-0000-000000000001"),
            firstName = "Anna",
            lastName = "Smith",
            email = "anna@example.com",
            phone = null,
            telegramUserId = telegramUserId,
        )
    }

    private fun profile(isTelegramAttached: Boolean): UserProfile {
        return UserProfile(
            id = Uuid.parse("00000000-0000-0000-0000-000000000001"),
            firstName = "Anna",
            lastName = "Smith",
            email = "anna@example.com",
            isTelegramAttached = isTelegramAttached,
        )
    }

    @Test
    fun `marks telegram as attached when the profile has a telegram user`() = runUnitTest {
        given()
        val remote = remote(telegramUserId = 42L)

        whenn()
        val profile = remote.toDomain()

        then()
        assertTrue(profile.isTelegramAttached)
    }

    @Test
    fun `marks telegram as not attached when the profile has no telegram user`() = runUnitTest {
        given()
        val remote = remote(telegramUserId = null)

        whenn()
        val profile = remote.toDomain()

        then()
        assertFalse(profile.isTelegramAttached)
    }

    @Test
    fun `keeps the telegram attachment in the database`() = runUnitTest {
        given()
        val profile = profile(isTelegramAttached = true)

        whenn()
        val restored = profile.toDb().toDomain()

        then()
        assertEquals(profile, restored)
    }

    @Test
    fun `sends no telegram user when the profile is edited`() = runUnitTest {
        given()
        val profile = profile(isTelegramAttached = true)

        whenn()
        val bytes = dataSerializer.encodeToByteArray(
            UserProfileRemote.serializer(),
            profile.toRemote(),
        )

        then()
        val sent = dataSerializer.decodeFromByteArray(UserProfileRemote.serializer(), bytes)
        assertNull(sent.telegramUserId)
    }
}
