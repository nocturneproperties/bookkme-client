package me.bookk.database.business.encryption

import androidx.sqlite.SQLiteConnection
import androidx.sqlite.SQLiteDriver
import androidx.sqlite.execSQL

class PragmaKeySQLiteDriver(
    private val delegate: SQLiteDriver,
    private val key: ByteArray,
) : SQLiteDriver {

    override fun open(fileName: String): SQLiteConnection {
        val connection = delegate.open(fileName)
        try {
            connection.execSQL("PRAGMA key = \"${key.rawKeyLiteral()}\"")
        } catch (error: Throwable) {
            connection.close()
            throw error
        }
        return connection
    }
}

fun ByteArray.rawKeyLiteral(): String {
    return "x'${toHexString()}'"
}
