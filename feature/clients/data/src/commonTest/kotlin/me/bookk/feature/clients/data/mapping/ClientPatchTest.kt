package me.bookk.feature.clients.data.mapping

import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.feature.clients.domain.api.entity.Client
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.uuid.Uuid

class ClientPatchTest {
    private val id = Uuid.parse("00000000-0000-0000-0000-000000000001")

    @Test
    fun `integrated client patch only includes the description`() = runUnitTest {
        given()
        val client = Client.Integrated(
            id = id,
            name = "John",
            lastName = "Doe",
            phone = "123",
            email = "john@example.com",
            businessId = id,
            userId = id,
            description = "Note",
            telegramUsername = "john_d",
        )

        whenn()
        val result = client.toUpdateRemote()

        then()
        assertEquals(id, result.id)
        assertEquals("Note", result.description)
        assertNull(result.name)
        assertNull(result.lastName)
        assertNull(result.phone)
        assertNull(result.email)
        assertNull(result.telegramUsername)
    }

    @Test
    fun `detached client patch retains editable personal details`() = runUnitTest {
        given()
        val client = Client.Detached(
            id = id,
            name = "John",
            lastName = "Doe",
            phone = "123",
            email = "john@example.com",
            businessId = id,
            description = "Note",
            telegramUsername = "john_d",
        )

        whenn()
        val result = client.toUpdateRemote()

        then()
        assertEquals("John", result.name)
        assertEquals("Doe", result.lastName)
        assertEquals("123", result.phone)
        assertEquals("john@example.com", result.email)
        assertEquals("Note", result.description)
        assertEquals("john_d", result.telegramUsername)
    }
}
