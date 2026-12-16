package me.bookk.database.business.encryption

import androidx.sqlite.SQLiteConnection
import androidx.sqlite.driver.NativeSQLiteDriver
import androidx.sqlite.execSQL
import library.encryption.api.SecretKeyRead
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import okio.FileSystem
import okio.Path
import okio.Path.Companion.toPath
import platform.Foundation.NSTemporaryDirectory
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.uuid.Uuid

class SqlCipherDatabaseTest {

    private val directory = "${NSTemporaryDirectory()}bookkme-sqlcipher-${Uuid.random()}".toPath()
    private val database = directory / "bookkme.db"

    @BeforeTest
    fun setUp() {
        FileSystem.SYSTEM.createDirectories(directory)
    }

    @AfterTest
    fun tearDown() {
        FileSystem.SYSTEM.deleteRecursively(directory)
    }

    @Test
    fun `writes a file that plain SQLite cannot read`() = runUnitTest {
        given()
        val driver = encryptedDriver(SecretKeyRead.Available(firstKey()))

        whenn()
        driver.open(database.toString()).use { it.insertNote("secret") }

        then()
        assertNotEquals(
            PLAIN_SQLITE_HEADER,
            FileSystem.SYSTEM.read(database) {
                readUtf8(PLAIN_SQLITE_HEADER.length.toLong())
            },
        )
    }

    @Test
    fun `reads the database again with the same key`() = runUnitTest {
        given()
        encryptedDriver(SecretKeyRead.Available(firstKey())).open(database.toString()).use {
            it.insertNote("secret")
        }

        whenn()
        val notes = encryptedDriver(
            SecretKeyRead.Available(firstKey()),
        ).open(database.toString()).use {
            it.notes()
        }

        then()
        assertEquals(listOf("secret"), notes)
    }

    @Test
    fun `replaces a database encrypted with another key`() = runUnitTest {
        given()
        encryptedDriver(SecretKeyRead.Available(firstKey())).open(database.toString()).use {
            it.insertNote("secret")
        }

        whenn()
        val tables = encryptedDriver(
            SecretKeyRead.Available(secondKey()),
        ).open(database.toString()).use {
            it.tableCount()
        }

        then()
        assertEquals(0L, tables)
    }

    @Test
    fun `replaces a plain database`() = runUnitTest {
        given()
        NativeSQLiteDriver().open(database.toString()).use { it.insertNote("plain") }

        whenn()
        val tables = encryptedDriver(
            SecretKeyRead.Available(firstKey()),
        ).open(database.toString()).use {
            it.tableCount()
        }

        then()
        assertEquals(0L, tables)
    }

    @Test
    fun `turns on secure delete on every connection`() = runUnitTest {
        given()
        val driver = encryptedDriver(SecretKeyRead.Available(firstKey()))

        whenn()
        val values = List(2) { driver.open(database.toString()).use { it.secureDelete() } }

        then()
        assertEquals(listOf(1L, 1L), values)
    }

    private fun encryptedDriver(stored: SecretKeyRead): EncryptedSQLiteDriver {
        return EncryptedSQLiteDriver(
            database.toString(),
            NativeCipherPlatform(),
            FakeSecretKeyStore(stored),
            FakeCrashReporter(),
            FileSystem.SYSTEM,
        )
    }

    private fun SQLiteConnection.insertNote(text: String) {
        execSQL("CREATE TABLE IF NOT EXISTS note (text TEXT NOT NULL)")
        execSQL("INSERT INTO note (text) VALUES ('$text')")
    }

    private fun SQLiteConnection.notes(): List<String> {
        return prepare("SELECT text FROM note").use { statement ->
            buildList { while (statement.step()) add(statement.getText(0)) }
        }
    }

    private fun SQLiteConnection.tableCount(): Long {
        return prepare("SELECT count(*) FROM sqlite_master").use { statement ->
            statement.step()
            statement.getLong(0)
        }
    }

    private fun SQLiteConnection.secureDelete(): Long {
        return prepare("PRAGMA secure_delete").use { statement ->
            statement.step()
            statement.getLong(0)
        }
    }

    private operator fun Path.div(child: String): Path {
        return resolve(child)
    }

    private companion object {
        const val PLAIN_SQLITE_HEADER = "SQLite format 3"

        fun firstKey(): ByteArray {
            return ByteArray(32) { it.toByte() }
        }

        fun secondKey(): ByteArray {
            return ByteArray(32) { (it + 1).toByte() }
        }
    }
}
