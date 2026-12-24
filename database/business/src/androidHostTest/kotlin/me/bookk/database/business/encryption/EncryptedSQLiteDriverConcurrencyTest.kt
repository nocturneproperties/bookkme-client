package me.bookk.database.business.encryption

import library.encryption.api.SecretKeyRead
import library.encryption.api.SecretKeyStore
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import okio.fakefilesystem.FakeFileSystem
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import kotlin.concurrent.thread
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class EncryptedSQLiteDriverConcurrencyTest {

    @Test
    fun `prepares the key once when connections open at the same time`() = runUnitTest {
        given()
        val fixture = Fixture()
        val first = thread { fixture.sut.open(DATABASE) }
        assertTrue(fixture.keyStore.firstReadStarted.await(TIMEOUT_SECONDS, TimeUnit.SECONDS))

        whenn()
        val second = thread { fixture.sut.open(DATABASE) }
        second.awaitParked()
        fixture.keyStore.release.countDown()
        first.join()
        second.join()

        then()
        assertEquals(listOf(KEY_NAME), fixture.keyStore.readNames)
        assertEquals(listOf(KEY_NAME), fixture.keyStore.createdNames)
        assertEquals(1, fixture.platform.createdKeys.size)
    }

    private fun Thread.awaitParked() {
        while (state != Thread.State.BLOCKED && state != Thread.State.WAITING) {
            Thread.onSpinWait()
        }
    }

    private class Fixture {
        val fileSystem = FakeFileSystem()
        val keyStore = GatedSecretKeyStore(FakeSecretKeyStore())
        val platform = FakeCipherPlatform(fileSystem)
        val sut =
            EncryptedSQLiteDriver(DATABASE, platform, keyStore, FakeCrashReporter(), fileSystem)
    }

    private class GatedSecretKeyStore(
        private val store: FakeSecretKeyStore,
    ) : SecretKeyStore {

        val firstReadStarted = CountDownLatch(1)
        val release = CountDownLatch(1)
        val readNames: List<String> get() = store.readNames
        val createdNames: List<String> get() = store.createdNames

        override fun read(name: String): SecretKeyRead {
            firstReadStarted.countDown()
            release.await()
            return store.read(name)
        }

        override fun create(name: String, size: Int): ByteArray {
            return store.create(name, size)
        }
    }

    private companion object {
        const val DATABASE = "/databases/bookkme.db"
        const val KEY_NAME = "business_database"
        const val TIMEOUT_SECONDS = 5L
    }
}
