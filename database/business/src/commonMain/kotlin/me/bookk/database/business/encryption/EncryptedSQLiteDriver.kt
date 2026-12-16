package me.bookk.database.business.encryption

import androidx.sqlite.SQLiteConnection
import androidx.sqlite.SQLiteDriver
import library.crashreporting.api.CrashReporter
import library.encryption.api.SecretKeyRead
import library.encryption.api.SecretKeyStore
import okio.FileSystem
import okio.Path.Companion.toPath

class EncryptedSQLiteDriver(
    private val databasePath: String,
    private val platform: CipherPlatform,
    private val keyStore: SecretKeyStore,
    private val crashReporter: CrashReporter,
    private val fileSystem: FileSystem,
) : SQLiteDriver {

    private val keyedDriver by lazy { prepare(databasePath) }
    private var isUnavailableReported = false

    override val hasConnectionPool: Boolean
        get() = platform.hasConnectionPool

    override fun open(fileName: String): SQLiteConnection {
        return keyedDriver.open(fileName)
    }

    private fun prepare(fileName: String): SQLiteDriver {
        val key = storedKey() ?: replaceKey(fileName)
        val driver = platform.create(key)
        wrongKeyError(driver, fileName)?.let { deleteUnreadable(fileName, it) }
        return driver
    }

    private fun storedKey(): ByteArray? {
        return when (val read = keyStore.read(KEY_NAME)) {
            is SecretKeyRead.Available -> read.key.takeIf { it.size == KEY_SIZE }
            SecretKeyRead.Missing -> null
            is SecretKeyRead.Unavailable -> throw unavailable(read.cause)
        }
    }

    private fun unavailable(cause: Throwable): DatabaseKeyUnavailableException {
        val error = DatabaseKeyUnavailableException(cause)
        if (!isUnavailableReported) crashReporter.recordNonFatal(error)
        isUnavailableReported = true
        return error
    }

    private fun replaceKey(fileName: String): ByteArray {
        val hasDatabase = fileSystem.exists(fileName.toPath())
        if (hasDatabase) crashReporter.recordNonFatal(DatabaseKeyLostException())
        deleteDatabase(fileName)
        return keyStore.create(KEY_NAME, KEY_SIZE)
    }

    private fun wrongKeyError(driver: SQLiteDriver, fileName: String): Exception? {
        return try {
            driver.open(fileName).use { connection -> checkEncrypted(connection) }
            null
        } catch (error: Exception) {
            if (!platform.isWrongKey(error)) throw error
            error
        }
    }

    private fun checkEncrypted(connection: SQLiteConnection) {
        if (cipherVersion(connection).isNullOrEmpty()) throw DatabaseNotEncryptedException()
        connection.prepare(SCHEMA_QUERY).use { it.step() }
    }

    private fun cipherVersion(connection: SQLiteConnection): String? {
        return connection.prepare(CIPHER_VERSION_QUERY).use { statement ->
            if (statement.step()) statement.getText(0) else null
        }
    }

    private fun deleteUnreadable(fileName: String, error: Exception) {
        crashReporter.recordNonFatal(DatabaseFileUnreadableException(error))
        deleteDatabase(fileName)
    }

    private fun deleteDatabase(fileName: String) {
        DATABASE_FILE_SUFFIXES.forEach { suffix ->
            fileSystem.delete("$fileName$suffix".toPath(), mustExist = false)
        }
    }

    private companion object {
        const val KEY_NAME = "business_database"
        const val KEY_SIZE = 32
        const val SCHEMA_QUERY = "SELECT count(*) FROM sqlite_master"
        const val CIPHER_VERSION_QUERY = "PRAGMA cipher_version"
        val DATABASE_FILE_SUFFIXES = listOf("", "-wal", "-shm", "-journal")
    }
}

class DatabaseKeyUnavailableException(
    cause: Throwable,
) : Exception(cause)

class DatabaseNotEncryptedException : Exception("The SQLite library does not encrypt")

class DatabaseKeyLostException : Exception("No usable key for an existing database")

class DatabaseFileUnreadableException(
    cause: Throwable,
) : Exception("The stored key does not open the database", cause)
