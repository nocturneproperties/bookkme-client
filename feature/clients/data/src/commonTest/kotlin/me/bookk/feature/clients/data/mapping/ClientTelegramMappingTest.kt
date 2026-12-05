package me.bookk.feature.clients.data.mapping

import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.feature.clients.data.remote.model.ClientRemote
import me.bookk.feature.clients.domain.api.entity.Client
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.uuid.Uuid

class ClientTelegramMappingTest {
    private val id = Uuid.parse("00000000-0000-0000-0000-000000000001")
    private val businessId = Uuid.parse("00000000-0000-0000-0000-000000000002")
    private val userId = Uuid.parse("00000000-0000-0000-0000-000000000003")

    @Test
    fun `keeps telegram username of remote integrated client`() = runUnitTest {
        given()
        val remote = ClientRemote(
            id = id,
            name = "Olena",
            lastName = "Kovalenko",
            phone = null,
            email = null,
            userId = userId,
            description = null,
            telegramUsername = "olena_k",
        )

        whenn()
        val result = remote.toDomain(businessId)

        then()
        assertEquals("olena_k", result.telegramUsername)
    }

    @Test
    fun `keeps telegram username through the local database`() = runUnitTest {
        given()
        val client = Client.Integrated(
            id = id,
            name = "Olena",
            lastName = "Kovalenko",
            phone = null,
            email = null,
            businessId = businessId,
            userId = userId,
            telegramUsername = "olena_k",
        )

        whenn()
        val result = client.toDbEntity().toDomain()

        then()
        assertEquals("olena_k", result.telegramUsername)
    }
}
