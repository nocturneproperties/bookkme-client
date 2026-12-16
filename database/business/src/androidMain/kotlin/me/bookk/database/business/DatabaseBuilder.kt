package me.bookk.database.business

import android.content.Context
import androidx.room3.Room
import androidx.room3.RoomDatabase
import library.crashreporting.api.CrashReporter
import library.encryption.api.SecretKeyStore
import me.bookk.database.business.encryption.EncryptedSQLiteDriver
import me.bookk.database.business.encryption.SqlCipherPlatform
import okio.FileSystem

fun getDatabaseBuilder(
    ctx: Context,
    keyStore: SecretKeyStore,
    crashReporter: CrashReporter,
): RoomDatabase.Builder<BusinessDatabase> {
    val appContext = ctx.applicationContext
    deleteLegacyDatabase(appContext)
    val dbFile = appContext.getDatabasePath(BusinessDatabase.DATABASE_NAME)
    dbFile.parentFile?.mkdirs()
    val path = dbFile.absolutePath
    return Room.databaseBuilder<BusinessDatabase>(
        context = appContext,
        name = path,
    ).setDriver(
        EncryptedSQLiteDriver(
            path,
            SqlCipherPlatform(),
            keyStore,
            crashReporter,
            FileSystem.SYSTEM,
        ),
    )
}

private fun deleteLegacyDatabase(context: Context) {
    context.deleteDatabase(BusinessDatabase.LEGACY_DATABASE_NAME)
    context.getDatabasePath("${BusinessDatabase.LEGACY_DATABASE_NAME}$LOCK_FILE_SUFFIX").delete()
}

private const val LOCK_FILE_SUFFIX = ".lck"
