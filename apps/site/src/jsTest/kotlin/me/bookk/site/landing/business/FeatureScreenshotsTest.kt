package me.bookk.site.landing.business

import com.varabyte.kobweb.silk.theme.colors.ColorMode
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.designsystem.resources.AppLanguage
import me.bookk.site.config.SiteBuildConfig
import me.bookk.site.screenshots.AppScreenshots
import kotlin.test.Test
import kotlin.test.assertEquals

class FeatureScreenshotsTest {

    @Test
    fun `ships the screen of every feature in every language and colour mode`() = runUnitTest {
        given()
        val expected = expectedScreenshotPaths()

        whenn()
        val shipped = SiteBuildConfig.screenshotSizes.keys.filter {
            it.startsWith("/screenshots/$FEATURE_SCREENSHOT_FOLDER/")
        }

        then()
        assertEquals(expected.sorted(), shipped.sorted())
    }

    private fun expectedScreenshotPaths(): List<String> {
        return BusinessContent.features.flatMap { feature ->
            AppLanguage.siteLanguages.flatMap { language ->
                ColorMode.entries.map {
                    AppScreenshots.path(
                        FEATURE_SCREENSHOT_FOLDER,
                        feature.screenshot,
                        language,
                        it,
                    )
                }
            }
        }
    }
}
