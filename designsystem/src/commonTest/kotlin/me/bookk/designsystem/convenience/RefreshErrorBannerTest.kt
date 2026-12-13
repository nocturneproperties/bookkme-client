package me.bookk.designsystem.convenience

import kotlinx.coroutines.CancellationException
import me.bookk.core.presentation.error.PresentationNotification
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class RefreshErrorBannerTest {

    private class Fixture {
        val notifications = FakeNotificationState()
        val sut = TestListViewModel()
        var retries = 0

        fun bannerFor(error: Throwable) = sut.bannerFor(error, notifications) { retries++ }
    }

    @Test
    fun `shows a retry banner without a notification when the refresh fails`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val banner = fixture.bannerFor(IllegalStateException())

        then()
        assertNotNull(banner)
        assertFalse(banner.isRetrying)
        assertTrue(fixture.notifications.presentationNotification.isEmpty())
    }

    @Test
    fun `retries the refresh from the banner`() = runUnitTest {
        given()
        val fixture = Fixture()
        val banner = assertNotNull(fixture.bannerFor(IllegalStateException()))

        whenn()
        banner.onRetryClick()

        then()
        assertEquals(1, fixture.retries)
    }

    @Test
    fun `signs out without a banner when the session is no longer valid`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val banner = fixture.bannerFor(UnauthorizedTestError())

        then()
        assertNull(banner)
        assertEquals(
            listOf<PresentationNotification>(PresentationNotification.Unauthorized),
            fixture.notifications.presentationNotification,
        )
    }

    @Test
    fun `shows the suspended access notice and a banner when the access is suspended`() =
        runUnitTest {
            given()
            val fixture = Fixture()

            whenn()
            val banner = fixture.bannerFor(AccessSuspendedTestError())

            then()
            assertNotNull(banner)
            assertEquals(
                listOf<PresentationNotification>(
                    PresentationNotification.BusinessAccessSuspended,
                ),
                fixture.notifications.presentationNotification,
            )
        }

    @Test
    fun `shows nothing when the refresh is cancelled`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val banner = fixture.bannerFor(CancellationException())

        then()
        assertNull(banner)
        assertTrue(fixture.notifications.presentationNotification.isEmpty())
    }
}
