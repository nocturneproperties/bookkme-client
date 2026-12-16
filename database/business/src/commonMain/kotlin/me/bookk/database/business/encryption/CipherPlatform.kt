package me.bookk.database.business.encryption

import androidx.sqlite.SQLiteDriver

interface CipherPlatform {
    val hasConnectionPool: Boolean

    fun create(key: ByteArray): SQLiteDriver

    fun isWrongKey(error: Throwable): Boolean
}
