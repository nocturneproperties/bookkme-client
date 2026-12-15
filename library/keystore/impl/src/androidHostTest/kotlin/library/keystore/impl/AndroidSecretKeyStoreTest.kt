package library.keystore.impl

import library.keystore.api.SecretKeyRead
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import okio.Path.Companion.toPath
import okio.fakefilesystem.FakeFileSystem
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertSame

class AndroidSecretKeyStoreTest {

    @Test
    fun `reads missing when no key was created`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val read = fixture.sut.read(KEY_NAME)

        then()
        assertSame(SecretKeyRead.Missing, read)
    }

    @Test
    fun `creates a key of the requested size`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val key = fixture.sut.create(KEY_NAME, 32)

        then()
        assertEquals(32, key.size)
    }

    @Test
    fun `reads back the key it created`() = runUnitTest {
        given()
        val fixture = Fixture()
        val created = fixture.sut.create(KEY_NAME, 32)

        whenn()
        val read = fixture.sut.read(KEY_NAME)

        then()
        assertContentEquals(created, assertIs<SecretKeyRead.Available>(read).key)
    }

    @Test
    fun `stores only the wrapped key`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val created = fixture.sut.create(KEY_NAME, 32)

        then()
        val stored = fixture.fileSystem.read(KEY_FILE.toPath()) { readByteArray() }
        assertContentEquals(KEY_NAME.encodeToByteArray() + created.reversedArray(), stored)
    }

    @Test
    fun `replaces the previous key`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.sut.create(KEY_NAME, 32)

        whenn()
        val second = fixture.sut.create(KEY_NAME, 32)

        then()
        val read = fixture.sut.read(KEY_NAME)
        assertContentEquals(second, assertIs<SecretKeyRead.Available>(read).key)
    }

    @Test
    fun `keeps the keys of different names apart`() = runUnitTest {
        given()
        val fixture = Fixture()
        val first = fixture.sut.create(KEY_NAME, 32)

        whenn()
        fixture.sut.create("other", 32)

        then()
        val read = fixture.sut.read(KEY_NAME)
        assertContentEquals(first, assertIs<SecretKeyRead.Available>(read).key)
    }

    @Test
    fun `reads missing when the stored key can no longer be unwrapped`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.sut.create(KEY_NAME, 32)
        fixture.wrapping.isLost = true

        whenn()
        val read = fixture.sut.read(KEY_NAME)

        then()
        assertSame(SecretKeyRead.Missing, read)
    }

    @Test
    fun `reads unavailable when unwrapping fails for now`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.sut.create(KEY_NAME, 32)
        val failure = IllegalStateException("keystore busy")
        fixture.wrapping.unwrapFailure = failure

        whenn()
        val read = fixture.sut.read(KEY_NAME)

        then()
        assertSame(failure, assertIs<SecretKeyRead.Unavailable>(read).cause)
    }

    @Test
    fun `keeps the previous key when wrapping a new one fails`() = runUnitTest {
        given()
        val fixture = Fixture()
        val first = fixture.sut.create(KEY_NAME, 32)
        fixture.wrapping.wrapFailure = IllegalStateException("keystore busy")

        whenn()
        assertFailsWith<IllegalStateException> { fixture.sut.create(KEY_NAME, 32) }

        then()
        fixture.wrapping.wrapFailure = null
        val read = fixture.sut.read(KEY_NAME)
        assertContentEquals(first, assertIs<SecretKeyRead.Available>(read).key)
        assertFalse(fixture.fileSystem.exists("$KEY_FILE.tmp".toPath()))
    }

    private class Fixture {
        val fileSystem = FakeFileSystem()
        val wrapping = FakeKeyWrapping()
        val sut = AndroidSecretKeyStore(DIRECTORY.toPath(), fileSystem, wrapping)
    }

    private companion object {
        const val DIRECTORY = "/no_backup/keystore"
        const val KEY_NAME = "business_database"
        const val KEY_FILE = "$DIRECTORY/$KEY_NAME.key"
    }
}
