package me.bookk.database.business

import androidx.room3.Room
import androidx.room3.RoomDatabase
import kotlinx.cinterop.ExperimentalForeignApi
import library.crashreporting.api.CrashReporter
import library.encryption.api.SecretKeyStore
import me.bookk.database.business.encryption.EncryptedSQLiteDriver
import me.bookk.database.business.encryption.NativeCipherPlatform
import okio.FileSystem
import okio.Path.Companion.toPath
import platform.Foundation.NSApplicationSupportDirectory
import platform.Foundation.NSDocumentDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSNumber
import platform.Foundation.NSSearchPathDirectory
import platform.Foundation.NSURL
import platform.Foundation.NSURLIsExcludedFromBackupKey
import platform.Foundation.NSUserDomainMask

fun getDatabaseBuilder(
    keyStore: SecretKeyStore,
    crashReporter: CrashReporter,
): RoomDatabase.Builder<BusinessDatabase> {
    deleteLegacyDatabase()
    val path = databasePath()
    return Room.databaseBuilder<BusinessDatabase>(
        name = path,
    ).setDriver(
        EncryptedSQLiteDriver(
            path,
            NativeCipherPlatform(),
            keyStore,
            crashReporter,
            FileSystem.SYSTEM,
        ),
    )
}

private fun deleteLegacyDatabase() {
    val legacyPath =
        directory(NSDocumentDirectory, create = false).path +
            "/${BusinessDatabase.LEGACY_DATABASE_NAME}"
    LEGACY_DATABASE_FILE_SUFFIXES.forEach { suffix ->
        FileSystem.SYSTEM.delete("$legacyPath$suffix".toPath(), mustExist = false)
    }
}

@OptIn(ExperimentalForeignApi::class)
private fun databasePath(): String {
    val directory = requireNotNull(
        directory(
            NSApplicationSupportDirectory,
            create = true,
        ).URLByAppendingPathComponent(DATABASE_DIRECTORY),
    )
    NSFileManager.defaultManager.createDirectoryAtURL(
        directory,
        withIntermediateDirectories = true,
        attributes = null,
        error = null,
    )
    directory.setResourceValue(
        NSNumber(bool = true),
        forKey = NSURLIsExcludedFromBackupKey,
        error = null,
    )
    return requireNotNull(directory.path) + "/${BusinessDatabase.DATABASE_NAME}"
}

@OptIn(ExperimentalForeignApi::class)
private fun directory(directory: NSSearchPathDirectory, create: Boolean): NSURL {
    return requireNotNull(
        NSFileManager.defaultManager.URLForDirectory(
            directory = directory,
            inDomain = NSUserDomainMask,
            appropriateForURL = null,
            create = create,
            error = null,
        ),
    )
}

private const val DATABASE_DIRECTORY = "databases"
private val LEGACY_DATABASE_FILE_SUFFIXES = listOf("", "-wal", "-shm", "-journal", ".lck")
