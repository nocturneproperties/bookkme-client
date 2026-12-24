package me.bookk.database.business.encryption

import library.encryption.api.SecretKeyRead
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import okio.Path.Companion.toPath
import okio.fakefilesystem.FakeFileSystem
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue

class EncryptedSQLiteDriverTest {

    @Test
    fun `creates a key on the first open when none is stored`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        fixture.sut.open(DATABASE)

        then()
        assertEquals(listOf(KEY_NAME), fixture.keyStore.createdNames)
        assertEquals(listOf(createdKey().toHexString()), fixture.platform.createdKeys)
    }

    @Test
    fun `reuses the stored key`() = runUnitTest {
        given()
        val fixture = Fixture(stored = SecretKeyRead.Available(storedKey()))

        whenn()
        fixture.sut.open(DATABASE)

        then()
        assertTrue(fixture.keyStore.createdNames.isEmpty())
        assertEquals(listOf(storedKey().toHexString()), fixture.platform.createdKeys)
    }

    @Test
    fun `deletes the database files when the key is missing`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.writeDatabaseFiles()

        whenn()
        fixture.sut.open(DATABASE)

        then()
        assertTrue(SIDE_FILES.none { fixture.fileSystem.exists(it.toPath()) })
        assertEquals(createdKey().toHexString(), fixture.platform.encryptedWith[DATABASE])
    }

    @Test
    fun `keeps the database and fails when the key cannot be read right now`() = runUnitTest {
        given()
        val fixture = Fixture(stored = SecretKeyRead.Unavailable(IllegalStateException("locked")))
        fixture.writeDatabaseFiles()

        whenn()
        val error = assertFailsWith<DatabaseKeyUnavailableException> { fixture.sut.open(DATABASE) }

        then()
        assertIs<IllegalStateException>(error.cause)
        assertTrue(DATABASE_FILES.all { fixture.fileSystem.exists(it.toPath()) })
        assertTrue(fixture.keyStore.createdNames.isEmpty())
        assertTrue(fixture.platform.connections.isEmpty())
    }

    @Test
    fun `reads the key again after it could not be read`() = runUnitTest {
        given()
        val fixture = Fixture(stored = SecretKeyRead.Unavailable(IllegalStateException("locked")))
        assertFailsWith<DatabaseKeyUnavailableException> { fixture.sut.open(DATABASE) }
        fixture.keyStore.stored = SecretKeyRead.Available(storedKey())

        whenn()
        fixture.sut.open(DATABASE)

        then()
        assertEquals(listOf(storedKey().toHexString()), fixture.platform.createdKeys)
    }

    @Test
    fun `replaces a stored key of the wrong size and the database it opened`() = runUnitTest {
        given()
        val fixture = Fixture(stored = SecretKeyRead.Available(ByteArray(16)))
        fixture.writeDatabaseFiles()

        whenn()
        fixture.sut.open(DATABASE)

        then()
        assertEquals(listOf(KEY_NAME), fixture.keyStore.createdNames)
        assertEquals(listOf(createdKey().toHexString()), fixture.platform.createdKeys)
        assertFalse(fixture.fileSystem.exists("$DATABASE-wal".toPath()))
    }

    @Test
    fun `replaces the database when the stored key does not open it`() = runUnitTest {
        given()
        val fixture = Fixture(stored = SecretKeyRead.Available(storedKey()))
        fixture.writeDatabaseFiles()
        fixture.platform.encryptedWith[DATABASE] = "another key"

        whenn()
        fixture.sut.open(DATABASE)

        then()
        assertTrue(fixture.keyStore.createdNames.isEmpty())
        assertTrue(DATABASE_FILES.none { fixture.fileSystem.exists(it.toPath()) })
        assertTrue(fixture.platform.connections.first().isClosed)
    }

    @Test
    fun `keeps a database the stored key opens`() = runUnitTest {
        given()
        val fixture = Fixture(stored = SecretKeyRead.Available(storedKey()))
        fixture.writeDatabaseFiles()
        fixture.platform.encryptedWith[DATABASE] = storedKey().toHexString()

        whenn()
        fixture.sut.open(DATABASE)

        then()
        assertTrue(DATABASE_FILES.all { fixture.fileSystem.exists(it.toPath()) })
    }

    @Test
    fun `keeps the database and fails when it cannot be opened for another reason`() = runUnitTest {
        given()
        val fixture = Fixture(stored = SecretKeyRead.Available(storedKey()))
        fixture.writeDatabaseFiles()
        fixture.platform.openFailure = IllegalStateException("disk I/O error")

        whenn()
        assertFailsWith<IllegalStateException> { fixture.sut.open(DATABASE) }

        then()
        assertTrue(DATABASE_FILES.all { fixture.fileSystem.exists(it.toPath()) })
    }

    @Test
    fun `refuses a driver that does not encrypt`() = runUnitTest {
        given()
        val fixture = Fixture(stored = SecretKeyRead.Available(storedKey()))
        fixture.platform.cipherVersion = null

        whenn()
        assertFailsWith<DatabaseNotEncryptedException> { fixture.sut.open(DATABASE) }

        then()
        assertTrue(fixture.platform.connections.all { it.isClosed })
    }

    @Test
    fun `opens every connection through the driver made for the stored key`() = runUnitTest {
        given()
        val fixture = Fixture(stored = SecretKeyRead.Available(storedKey()))

        whenn()
        repeat(3) { fixture.sut.open(DATABASE) }

        then()
        assertEquals(listOf(storedKey().toHexString()), fixture.platform.createdKeys)
        assertEquals(4, fixture.platform.connections.size)
    }

    @Test
    fun `reads the key store only for the first connection`() = runUnitTest {
        given()
        val fixture = Fixture(stored = SecretKeyRead.Available(storedKey()))

        whenn()
        repeat(3) { fixture.sut.open(DATABASE) }

        then()
        assertEquals(listOf(KEY_NAME), fixture.keyStore.readNames)
    }

    @Test
    fun `reports an unavailable key once however often the open is retried`() = runUnitTest {
        given()
        val fixture = Fixture(stored = SecretKeyRead.Unavailable(IllegalStateException("locked")))

        whenn()
        repeat(3) {
            assertFailsWith<DatabaseKeyUnavailableException> { fixture.sut.open(DATABASE) }
        }

        then()
        val reported =
            assertIs<DatabaseKeyUnavailableException>(fixture.crashReporter.nonFatals.single())
        assertIs<IllegalStateException>(reported.cause)
    }

    @Test
    fun `reports a lost key when a database file exists`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.writeDatabaseFiles()

        whenn()
        fixture.sut.open(DATABASE)

        then()
        assertIs<DatabaseKeyLostException>(fixture.crashReporter.nonFatals.single())
    }

    @Test
    fun `reports a database file the stored key cannot open`() = runUnitTest {
        given()
        val fixture = Fixture(stored = SecretKeyRead.Available(storedKey()))
        fixture.writeDatabaseFiles()
        fixture.platform.encryptedWith[DATABASE] = "another key"

        whenn()
        fixture.sut.open(DATABASE)

        then()
        val reported =
            assertIs<DatabaseFileUnreadableException>(fixture.crashReporter.nonFatals.single())
        assertIs<FakeWrongKeyException>(reported.cause)
    }

    @Test
    fun `reports nothing when the first launch creates a key`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        fixture.sut.open(DATABASE)

        then()
        assertTrue(fixture.crashReporter.nonFatals.isEmpty())
    }

    @Test
    fun `reports nothing when the stored key opens the database`() = runUnitTest {
        given()
        val fixture = Fixture(stored = SecretKeyRead.Available(storedKey()))
        fixture.writeDatabaseFiles()
        fixture.platform.encryptedWith[DATABASE] = storedKey().toHexString()

        whenn()
        fixture.sut.open(DATABASE)

        then()
        assertTrue(fixture.crashReporter.nonFatals.isEmpty())
    }

    @Test
    fun `reports the connection pool of the platform driver`() = runUnitTest {
        given()
        val fixture = Fixture(hasConnectionPool = true)

        whenn()
        val hasConnectionPool = fixture.sut.hasConnectionPool

        then()
        assertTrue(hasConnectionPool)
        assertTrue(fixture.keyStore.readNames.isEmpty())
    }

    private class Fixture(
        stored: SecretKeyRead = SecretKeyRead.Missing,
        hasConnectionPool: Boolean = false,
    ) {
        val fileSystem = FakeFileSystem()
        val keyStore = FakeSecretKeyStore(stored)
        val platform = FakeCipherPlatform(fileSystem, hasConnectionPool)
        val crashReporter = FakeCrashReporter()
        val sut = EncryptedSQLiteDriver(DATABASE, platform, keyStore, crashReporter, fileSystem)

        fun writeDatabaseFiles() {
            fileSystem.createDirectories(DIRECTORY.toPath())
            DATABASE_FILES.forEach { file -> fileSystem.write(file.toPath()) { writeUtf8("data") } }
        }
    }

    private companion object {
        const val DIRECTORY = "/databases"
        const val DATABASE = "$DIRECTORY/bookkme.db"
        const val KEY_NAME = "business_database"
        val SIDE_FILES = listOf("$DATABASE-wal", "$DATABASE-shm", "$DATABASE-journal")
        val DATABASE_FILES = listOf(DATABASE) + SIDE_FILES

        fun storedKey(): ByteArray {
            return ByteArray(32) { it.toByte() }
        }

        fun createdKey(): ByteArray {
            return ByteArray(32) { (it + FakeSecretKeyStore.CREATED_KEY_OFFSET).toByte() }
        }
    }
}
