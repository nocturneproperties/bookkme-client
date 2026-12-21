package me.bookk.site.guides

import com.varabyte.kobweb.silk.theme.colors.ColorMode
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.designsystem.resources.AppLanguage
import me.bookk.site.config.SiteBuildConfig
import kotlin.test.Test
import kotlin.test.assertEquals

class GuideScreenshotsTest {

    @Test
    fun `places a screenshot by audience, language and colour mode`() = runUnitTest {
        given()
        val name = "tab-business"

        whenn()
        val path = GuideScreenshots.path(
            GuideAudience.BUSINESS,
            name,
            AppLanguage.UK,
            ColorMode.DARK,
        )

        then()
        assertEquals("/screenshots/business/uk/dark/tab-business.webp", path)
    }

    @Test
    fun `places a client guide screenshot in the clients folder`() = runUnitTest {
        given()
        val name = "booking-services"

        whenn()
        val path = GuideScreenshots.path(
            GuideAudience.CLIENTS,
            name,
            AppLanguage.EN,
            ColorMode.LIGHT,
        )

        then()
        assertEquals("/screenshots/clients/en/light/booking-services.webp", path)
    }

    @Test
    fun `ships every guide screenshot in every language and colour mode`() = runUnitTest {
        given()
        val shipped = SiteBuildConfig.screenshotPaths.toSet()

        whenn()
        val missing = expectedScreenshotPaths().filterNot { it in shipped }

        then()
        assertEquals(emptyList(), missing)
    }

    @Test
    fun `ships no screenshot that no guide shows`() = runUnitTest {
        given()
        val expected = expectedScreenshotPaths().toSet()

        whenn()
        val unused = SiteBuildConfig.screenshotPaths.filterNot { it in expected }

        then()
        assertEquals(emptyList(), unused)
    }

    private fun expectedScreenshotPaths(): List<String> {
        return GuideAudience.entries.flatMap { audience ->
            screenshotNames(audience).flatMap { name ->
                AppLanguage.entries.flatMap { language ->
                    ColorMode.entries.map { GuideScreenshots.path(audience, name, language, it) }
                }
            }
        }.distinct()
    }

    private fun screenshotNames(audience: GuideAudience): List<String> {
        return GuideCatalog.chapters(audience)
            .flatMap { it.guides }
            .flatMap { guide ->
                val tab = listOfNotNull(guide.location.tabStep?.tab?.screenshot)
                tab +
                    guide.location.screens.filterIsInstance<GuideScreen.Screenshot>().map {
                        it.name
                    }
            }
    }
}
