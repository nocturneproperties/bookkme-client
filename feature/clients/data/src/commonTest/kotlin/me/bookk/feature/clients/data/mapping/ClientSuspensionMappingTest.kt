package me.bookk.feature.clients.data.mapping

import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.feature.clients.data.remote.model.ClientRemote
import me.bookk.feature.clients.domain.api.entity.Client
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Instant
import kotlin.uuid.Uuid

class ClientSuspensionMappingTest {
    private val id = Uuid.parse("00000000-0000-0000-0000-000000000001")
    private val businessId = Uuid.parse("00000000-0000-0000-0000-000000000002")
    private val suspendedAt = Instant.fromEpochMilliseconds(1_800_000_000_000)

    private fun remote(userId: Uuid?, suspendedAt: Instant?) = ClientRemote(
        id = id,
        name = "Olena",
        lastName = "Kovalenko",
        phone = "+380501",
        email = null,
        userId = userId,
        description = null,
        suspendedAt = suspendedAt,
    )

    private fun detached() = Client.Detached(
        id = id,
        name = "Olena",
        lastName = "Kovalenko",
        phone = "+380501",
        email = null,
        businessId = businessId,
        suspendedAt = suspendedAt,
    )

    private fun integrated() = Client.Integrated(
        id = id,
        name = "Olena",
        lastName = "Kovalenko",
        phone = "+380501",
        email = null,
        businessId = businessId,
        userId = id,
        suspendedAt = suspendedAt,
    )

    @Test
    fun `reads the suspension of clients with and without an account`() = runUnitTest {
        given()
        val remotes = listOf(remote(userId = null, suspendedAt), remote(userId = id, suspendedAt))

        whenn()
        val clients = remotes.map { it.toDomain(businessId) }

        then()
        assertEquals(listOf(suspendedAt, suspendedAt), clients.map { it.suspendedAt })
        assertTrue(clients.all { it.isSuspended })
    }

    @Test
    fun `a client without a suspension time is not suspended`() = runUnitTest {
        given()
        val remote = remote(userId = null, suspendedAt = null)

        whenn()
        val client = remote.toDomain(businessId)

        then()
        assertFalse(client.isSuspended)
    }

    @Test
    fun `keeps the suspension through the local database`() = runUnitTest {
        given()
        val clients = listOf(detached(), integrated())

        whenn()
        val stored = clients.map { it.toDbEntity().toDomain() }

        then()
        assertEquals(clients, stored)
    }

    @Test
    fun `editing a suspended client leaves the suspension out`() = runUnitTest {
        given()
        val clients = listOf(detached(), integrated())

        whenn()
        val updates = clients.map { it.toUpdateRemote() }

        then()
        updates.forEach { assertNull(it.suspended) }
    }
}
