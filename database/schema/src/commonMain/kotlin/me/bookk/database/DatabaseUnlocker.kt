package me.bookk.database

interface DatabaseUnlocker {
    suspend fun unlock(key: ByteArray)
}
