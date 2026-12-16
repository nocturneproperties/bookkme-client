package library.files.impl

import kotlinx.cinterop.ExperimentalForeignApi
import okio.FileSystem
import okio.Path
import okio.Path.Companion.toPath
import platform.Foundation.NSApplicationSupportDirectory
import platform.Foundation.NSCachesDirectory
import platform.Foundation.NSDocumentDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSFileProtectionComplete
import platform.Foundation.NSFileProtectionKey
import platform.Foundation.NSNumber
import platform.Foundation.NSSearchPathDirectory
import platform.Foundation.NSURL
import platform.Foundation.NSURLIsExcludedFromBackupKey
import platform.Foundation.NSUserDomainMask

class IosFileProvider internal constructor(
    private val preferencesDirectory: Path,
    private val legacyPreferencesDirectory: Path,
    private val cacheDirectory: Path,
) : CommonFileProvider(FileSystem.SYSTEM) {

    constructor() : this(
        preferencesDirectory =
        systemDirectory(NSApplicationSupportDirectory) / PREFERENCES_DIRECTORY,
        legacyPreferencesDirectory = systemDirectory(NSDocumentDirectory),
        cacheDirectory = systemDirectory(NSCachesDirectory),
    )

    override fun touchPrefsFile(fileName: String): Path {
        FileSystem.SYSTEM.delete(legacyPreferencesDirectory / fileName, mustExist = false)
        createExcludedFromBackup(preferencesDirectory)
        return preferencesDirectory / fileName
    }

    override fun touchCacheFile(fileName: String): Path {
        return cacheDirectory / fileName
    }

    override fun writeText(file: Path, content: String) {
        super.writeText(file, content)
        protectWhileLocked(file)
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun protectWhileLocked(file: Path) {
        val isProtected = NSFileManager.defaultManager.setAttributes(
            mapOf(NSFileProtectionKey to NSFileProtectionComplete),
            ofItemAtPath = file.toString(),
            error = null,
        )
        check(isProtected) { "Could not protect $file" }
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun createExcludedFromBackup(directory: Path) {
        FileSystem.SYSTEM.createDirectories(directory)
        NSURL.fileURLWithPath(directory.toString()).setResourceValue(
            NSNumber(bool = true),
            forKey = NSURLIsExcludedFromBackupKey,
            error = null,
        )
    }

    private companion object {
        const val PREFERENCES_DIRECTORY = "datastore"
    }
}

@OptIn(ExperimentalForeignApi::class)
private fun systemDirectory(directory: NSSearchPathDirectory): Path {
    val url = NSFileManager.defaultManager.URLForDirectory(
        directory = directory,
        inDomain = NSUserDomainMask,
        appropriateForURL = null,
        create = true,
        error = null,
    )
    return requireNotNull(url?.path).toPath()
}
