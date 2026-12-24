package build_src.licenses

import java.io.IOException
import java.time.Duration
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs
import kotlin.test.assertNull

class LicenseFileDownloaderTest {
    @Test
    fun `returns the text of an existing file`() {
        val fixture = Fixture({ DownloadResponse(200, "Apache License") })

        val text = fixture.sut.download(URL)

        assertEquals("Apache License", text)
        assertEquals(emptyList(), fixture.pauses)
    }

    @Test
    fun `returns null for a missing file without retrying`() {
        val fixture = Fixture({ DownloadResponse(404, "404: Not Found") })

        val text = fixture.sut.download(URL)

        assertNull(text)
        assertEquals(listOf(URL), fixture.requestedUrls)
    }

    @Test
    fun `retries with a growing pause when the server refuses`() {
        val fixture = Fixture(
            { DownloadResponse(429, "") },
            { DownloadResponse(503, "") },
            { DownloadResponse(200, "MIT License") },
        )

        val text = fixture.sut.download(URL)

        assertEquals("MIT License", text)
        assertEquals(listOf(Duration.ofSeconds(2), Duration.ofSeconds(4)), fixture.pauses)
    }

    @Test
    fun `retries when the connection fails`() {
        val fixture = Fixture(
            { throw IOException("connection reset") },
            { DownloadResponse(200, "MIT License") },
        )

        val text = fixture.sut.download(URL)

        assertEquals("MIT License", text)
    }

    @Test
    fun `returns null when the file turns out to be missing after a retry`() {
        val fixture = Fixture({ DownloadResponse(429, "") }, { DownloadResponse(404, "") })

        val text = fixture.sut.download(URL)

        assertNull(text)
    }

    @Test
    fun `fails with the url and the status when every attempt is refused`() {
        val fixture = Fixture({ DownloadResponse(429, "") })

        val error = assertFailsWith<IllegalStateException> { fixture.sut.download(URL) }

        assertContains(error.message.orEmpty(), URL)
        assertContains(error.message.orEmpty(), "HTTP 429")
        assertEquals(6, fixture.requestedUrls.size)
        assertEquals(listOf(2L, 4L, 8L, 16L, 32L), fixture.pauses.map { it.toSeconds() })
    }

    @Test
    fun `fails with the connection error when every attempt fails to connect`() {
        val fixture = Fixture({ throw IOException("connection reset") })

        val error = assertFailsWith<IllegalStateException> { fixture.sut.download(URL) }

        assertContains(error.message.orEmpty(), "connection reset")
        assertIs<IOException>(error.cause)
    }

    private class Fixture(
        vararg responses: () -> DownloadResponse,
    ) {
        val requestedUrls = mutableListOf<String>()
        val pauses = mutableListOf<Duration>()
        val sut = LicenseFileDownloader(
            request = { url ->
                val response = responses[requestedUrls.size.coerceAtMost(responses.lastIndex)]
                requestedUrls += url
                response()
            },
            pause = { pauses += it },
        )
    }

    private companion object {
        const val URL = "https://raw.githubusercontent.com/google/abseil-cpp-binary/abc/LICENSE"
    }
}
