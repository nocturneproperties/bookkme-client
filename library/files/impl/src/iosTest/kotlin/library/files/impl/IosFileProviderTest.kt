package library.files.impl

import kotlinx.cinterop.ExperimentalForeignApi
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import okio.FileSystem
import okio.Path
import okio.Path.Companion.toPath
import platform.Foundation.NSNumber
import platform.Foundation.NSTemporaryDirectory
import platform.Foundation.NSURL
import platform.Foundation.NSURLIsExcludedFromBackupKey
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.uuid.Uuid

class IosFileProviderTest {

    private val root = "${NSTemporaryDirectory()}bookkme-files-${Uuid.random()}".toPath()

    @AfterTest
    fun tearDown() {
        FileSystem.SYSTEM.deleteRecursively(root)
    }

    @Test
    fun `keeps a preferences file in the preferences directory`() = runUnitTest {
        given()
        val fixture = Fixture(root)

        whenn()
        val file = fixture.sut.touchPrefsFile(FILE_NAME)

        then()
        assertEquals(fixture.preferences / FILE_NAME, file)
    }

    @Test
    fun `excludes the preferences directory from backup`() = runUnitTest {
        given()
        val fixture = Fixture(root)

        whenn()
        fixture.sut.touchPrefsFile(FILE_NAME)

        then()
        assertTrue(fixture.preferences.isExcludedFromBackup())
    }

    @Test
    fun `deletes the preferences file an earlier version kept in documents`() = runUnitTest {
        given()
        val fixture = Fixture(root)
        FileSystem.SYSTEM.createDirectories(fixture.documents)
        FileSystem.SYSTEM.write(fixture.documents / FILE_NAME) { writeUtf8("plain token") }

        whenn()
        fixture.sut.touchPrefsFile(FILE_NAME)

        then()
        assertFalse(FileSystem.SYSTEM.exists(fixture.documents / FILE_NAME))
    }

    @Test
    fun `keeps a cache file in the cache directory`() = runUnitTest {
        given()
        val fixture = Fixture(root)

        whenn()
        val file = fixture.sut.touchCacheFile("export.zip")

        then()
        assertEquals(fixture.caches / "export.zip", file)
    }

    private class Fixture(
        root: Path,
    ) {
        val preferences = root / "Application Support" / "datastore"
        val documents = root / "Documents"
        val caches = root / "Caches"
        val sut = IosFileProvider(
            preferencesDirectory = preferences,
            legacyPreferencesDirectory = documents,
            cacheDirectory = caches,
        )
    }

    private companion object {
        const val FILE_NAME = "authorization_prefs.preferences_pb"
    }
}

@OptIn(ExperimentalForeignApi::class)
private fun Path.isExcludedFromBackup(): Boolean {
    val values = NSURL.fileURLWithPath(toString())
        .resourceValuesForKeys(listOf(NSURLIsExcludedFromBackupKey), error = null)
    return (values?.get(NSURLIsExcludedFromBackupKey) as NSNumber).boolValue
}
