package me.bookk.database.business.encryption

import androidx.sqlite.SQLiteDriver
import androidx.sqlite.SQLiteException
import androidx.sqlite.driver.NativeSQLiteDriver

class NativeCipherPlatform : CipherPlatform {

    override val hasConnectionPool: Boolean = false

    override fun create(key: ByteArray): SQLiteDriver {
        return PragmaKeySQLiteDriver(NativeSQLiteDriver(), key)
    }

    override fun isWrongKey(error: Throwable): Boolean {
        return error is SQLiteException && error.message.orEmpty().startsWith(NOT_A_DATABASE)
    }

    private companion object {
        const val NOT_A_DATABASE = "Error code: 26,"
    }
}
