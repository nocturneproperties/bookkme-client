package me.bookk.database.business.encryption

import androidx.sqlite.SQLiteDriver
import net.zetetic.database.sqlcipher.SQLiteNotADatabaseException
import net.zetetic.database.sqlcipher.driver.SQLCipherDriver

class SqlCipherPlatform : CipherPlatform {

    override val hasConnectionPool: Boolean = true

    override fun create(key: ByteArray): SQLiteDriver {
        System.loadLibrary(NATIVE_LIBRARY)
        return SQLCipherDriver(key.rawKeyLiteral().encodeToByteArray(), null, null)
    }

    override fun isWrongKey(error: Throwable): Boolean {
        return error is SQLiteNotADatabaseException
    }

    private companion object {
        const val NATIVE_LIBRARY = "sqlcipher"
    }
}
