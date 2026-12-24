package build_src.licenses

import java.io.IOException
import java.time.Duration

data class DownloadResponse(
    val status: Int,
    val body: String,
)

class LicenseFileDownloader(
    private val request: (String) -> DownloadResponse,
    private val pause: (Duration) -> Unit = { Thread.sleep(it) },
) {
    fun download(url: String): String? {
        var attempt = attempt(url)
        for (delay in RETRY_DELAYS) {
            if (attempt !is Attempt.Failed) break
            pause(delay)
            attempt = attempt(url)
        }
        return attempt.textOrThrow(url)
    }

    private fun attempt(url: String): Attempt {
        return try {
            request(url).toAttempt()
        } catch (error: IOException) {
            Attempt.Failed(error.toString(), error)
        }
    }

    private fun DownloadResponse.toAttempt(): Attempt {
        return when (status) {
            HTTP_OK -> Attempt.Finished(body)
            HTTP_NOT_FOUND -> Attempt.Finished(null)
            else -> Attempt.Failed("HTTP $status")
        }
    }

    private fun Attempt.textOrThrow(url: String): String? {
        return when (this) {
            is Attempt.Finished -> text

            is Attempt.Failed -> throw IllegalStateException(
                "Cannot download $url after ${RETRY_DELAYS.size + 1} attempts: $reason",
                cause,
            )
        }
    }

    private sealed interface Attempt {
        class Finished(
            val text: String?,
        ) : Attempt
        class Failed(
            val reason: String,
            val cause: IOException? = null,
        ) : Attempt
    }

    private companion object {
        const val HTTP_OK = 200
        const val HTTP_NOT_FOUND = 404
        val RETRY_DELAYS = listOf(2L, 4L, 8L, 16L, 32L).map(Duration::ofSeconds)
    }
}
