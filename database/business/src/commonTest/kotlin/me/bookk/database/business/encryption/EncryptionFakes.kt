package me.bookk.database.business.encryption

import androidx.sqlite.SQLiteConnection
import androidx.sqlite.SQLiteDriver
import androidx.sqlite.SQLiteStatement
import library.crashreporting.api.CrashReporter
import library.encryption.api.SecretKeyRead
import library.encryption.api.SecretKeyStore
import okio.Path.Companion.toPath
import okio.fakefilesystem.FakeFileSystem

internal class FakeSecretKeyStore(
    var stored: SecretKeyRead = SecretKeyRead.Missing,
) : SecretKeyStore {

    val readNames = mutableListOf<String>()
    val createdNames = mutableListOf<String>()

    override fun read(name: String): SecretKeyRead {
        readNames += name
        return stored
    }

    override fun create(name: String, size: Int): ByteArray {
        createdNames += name
        val key = ByteArray(size) { (it + CREATED_KEY_OFFSET).toByte() }
        stored = SecretKeyRead.Available(key)
        return key
    }

    companion object {
        const val CREATED_KEY_OFFSET = 100
    }
}

internal class FakeCrashReporter : CrashReporter {

    val nonFatals = mutableListOf<Throwable>()

    override fun isCollectionEnabled(): Boolean {
        return true
    }

    override fun setCollectionEnabled(enabled: Boolean) {
        return
    }

    override fun deleteUnsentReports() {
        return
    }

    override fun recordNonFatal(error: Throwable) {
        nonFatals += error
    }
}

internal class FakeWrongKeyException : Exception("file is not a database")

internal class FakeCipherPlatform(
    private val fileSystem: FakeFileSystem,
    override val hasConnectionPool: Boolean = false,
) : CipherPlatform {

    var cipherVersion: String? = "4.22.0"
    var openFailure: Exception? = null
    val encryptedWith = mutableMapOf<String, String>()
    val createdKeys = mutableListOf<String>()
    val connections = mutableListOf<FakeSQLiteConnection>()

    override fun create(key: ByteArray): SQLiteDriver {
        createdKeys += key.toHexString()
        return FakeKeyedSQLiteDriver(this, key.toHexString())
    }

    override fun isWrongKey(error: Throwable): Boolean {
        return error is FakeWrongKeyException
    }

    fun open(fileName: String, keyHex: String): SQLiteConnection {
        openFailure?.let { throw it }
        return FakeSQLiteConnection { sql -> answer(fileName, keyHex, sql) }.also {
            connections +=
                it
        }
    }

    private fun answer(fileName: String, keyHex: String, sql: String): String? {
        return when (sql) {
            "PRAGMA cipher_version" -> cipherVersion
            "SELECT count(*) FROM sqlite_master" -> readSchema(fileName, keyHex)
            else -> error("Unexpected SQL: $sql")
        }
    }

    private fun readSchema(fileName: String, keyHex: String): String {
        val path = fileName.toPath()
        if (fileSystem.exists(path) &&
            encryptedWith[fileName] != keyHex
        ) {
            throw FakeWrongKeyException()
        }
        if (!fileSystem.exists(path)) {
            path.parent?.let { fileSystem.createDirectories(it) }
            fileSystem.write(path) { writeUtf8("encrypted") }
            encryptedWith[fileName] = keyHex
        }
        return "0"
    }
}

internal class FakeKeyedSQLiteDriver(
    private val platform: FakeCipherPlatform,
    val keyHex: String,
) : SQLiteDriver {

    override fun open(fileName: String): SQLiteConnection {
        return platform.open(fileName, keyHex)
    }
}

internal class FakeSQLiteDriver : SQLiteDriver {

    val connections = mutableListOf<FakeSQLiteConnection>()
    var answers: (String) -> String? = { null }

    override fun open(fileName: String): SQLiteConnection {
        return FakeSQLiteConnection { sql -> answers(sql) }.also { connections += it }
    }
}

internal class FakeSQLiteConnection(
    private val answer: (String) -> String?,
) : SQLiteConnection {

    val executed = mutableListOf<String>()
    var isClosed = false

    override fun prepare(sql: String): SQLiteStatement {
        executed += sql
        return FakeSQLiteStatement { answer(sql) }
    }

    override fun close() {
        isClosed = true
    }
}

internal class FakeSQLiteStatement(
    private val result: () -> String?,
) : SQLiteStatement {

    private var row: String? = null

    override fun step(): Boolean {
        row = result()
        return row != null
    }

    override fun getText(index: Int): String {
        return requireNotNull(row)
    }

    override fun getLong(index: Int): Long {
        return requireNotNull(row).toLong()
    }

    override fun isNull(index: Int): Boolean {
        return row == null
    }

    override fun close() {
    }

    override fun bindBlob(index: Int, value: ByteArray) {
        error("unused")
    }

    override fun bindDouble(index: Int, value: Double) {
        error("unused")
    }

    override fun bindLong(index: Int, value: Long) {
        error("unused")
    }

    override fun bindText(index: Int, value: String) {
        error("unused")
    }

    override fun bindNull(index: Int) {
        error("unused")
    }

    override fun getBlob(index: Int): ByteArray {
        error("unused")
    }

    override fun getDouble(index: Int): Double {
        error("unused")
    }

    override fun getColumnCount(): Int {
        return 1
    }

    override fun getColumnName(index: Int): String {
        error("unused")
    }

    override fun getColumnType(index: Int): Int {
        error("unused")
    }

    override fun reset() {
    }

    override fun clearBindings() {
    }
}
