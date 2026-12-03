package me.bookk.core.presentation.navigation

import androidx.compose.runtime.saveable.SaverScope
import androidx.navigation3.runtime.NavEntry
import kotlinx.serialization.Serializable
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.uuid.Uuid

class BackStackTest {

    @Serializable
    data object Root

    @Serializable
    data object Second

    @Serializable
    data class Details(
        val id: Uuid,
        val parentId: Uuid? = null,
        val name: String,
    )

    private class Fixture {
        val sut = BackStack(Root)
    }

    @Test
    fun `push puts the key on top`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        fixture.sut.push(Second)

        then()
        assertEquals(listOf(Root, Second), fixture.sut.keys)
    }

    @Test
    fun `pop removes the top key`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.sut.push(Second)

        whenn()
        fixture.sut.pop()

        then()
        assertEquals(listOf<Any>(Root), fixture.sut.keys)
    }

    @Test
    fun `pop keeps the root key`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        fixture.sut.pop()

        then()
        assertEquals(listOf<Any>(Root), fixture.sut.keys)
    }

    @Test
    fun `popUpTo removes the keys above the given key`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.sut.push(Second)
        fixture.sut.push(stubDetails())

        whenn()
        fixture.sut.popUpTo(Second, inclusive = false)

        then()
        assertEquals(listOf(Root, Second), fixture.sut.keys)
    }

    @Test
    fun `popUpTo inclusive removes the given key too`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.sut.push(Second)
        fixture.sut.push(stubDetails())

        whenn()
        fixture.sut.popUpTo(Second, inclusive = true)

        then()
        assertEquals(listOf<Any>(Root), fixture.sut.keys)
    }

    @Test
    fun `popUpTo inclusive keeps the root key`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.sut.push(Second)

        whenn()
        fixture.sut.popUpTo(Root, inclusive = true)

        then()
        assertEquals(listOf<Any>(Root), fixture.sut.keys)
    }

    @Test
    fun `popUpTo keeps the stack when the key is not in it`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.sut.push(Second)

        whenn()
        fixture.sut.popUpTo(stubDetails(), inclusive = true)

        then()
        assertEquals(listOf(Root, Second), fixture.sut.keys)
    }

    @Test
    fun `reset leaves only the given root key`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.sut.push(Second)

        whenn()
        fixture.sut.reset(Second)

        then()
        assertEquals(listOf<Any>(Second), fixture.sut.keys)
    }

    @Test
    fun `popToRoot leaves only the root key`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.sut.push(Second)
        fixture.sut.push(stubDetails())

        whenn()
        fixture.sut.popToRoot()

        then()
        assertEquals(listOf<Any>(Root), fixture.sut.keys)
    }

    @Test
    fun `entries give a repeated key its own content key`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.sut.push(stubDetails())
        fixture.sut.push(Second)
        fixture.sut.push(stubDetails())

        whenn()
        val contentKeys = fixture.sut.entries { NavEntry(it) {} }.map { it.contentKey }

        then()
        assertEquals(contentKeys.size, contentKeys.toSet().size)
    }

    @Test
    fun `entries keep the content key of a key that stays in the stack`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.sut.push(stubDetails())
        val before = fixture.sut.entries { NavEntry(it) {} }.map { it.contentKey }

        whenn()
        fixture.sut.push(Second)

        then()
        val after = fixture.sut.entries { NavEntry(it) {} }.map { it.contentKey }
        assertEquals(before, after.dropLast(1))
    }

    @Test
    fun `saver restores keys with arguments`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.sut.push(stubDetails())
        fixture.sut.push(stubDetails(parentId = Uuid.parse(PARENT_ID)))

        whenn()
        val restored = restore(save(fixture.sut))

        then()
        assertEquals(fixture.sut.keys, restored.keys)
    }

    @Test
    fun `saver restores object keys`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.sut.push(Second)

        whenn()
        val restored = restore(save(fixture.sut))

        then()
        assertEquals(listOf(Root, Second), restored.keys)
    }

    private fun save(backStack: BackStack): Any {
        return with(BackStack.Saver) { SaverScope { true }.save(backStack) }!!
    }

    private fun restore(saved: Any): BackStack {
        return BackStack.Saver.restore(saved)!!
    }

    private fun stubDetails(parentId: Uuid? = null): Details {
        return Details(id = Uuid.parse(DETAILS_ID), parentId = parentId, name = "Anna")
    }

    private companion object {
        const val DETAILS_ID = "0b6c2f1e-5d0a-4a4e-9a51-2a0c2f3e7b11"
        const val PARENT_ID = "6f1d9c2a-8e3b-4f7d-b0a2-91c4d5e6f708"
    }
}
