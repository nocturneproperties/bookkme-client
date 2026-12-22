package me.bookk.site.guides

import dev.icerock.moko.resources.desc.desc
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import kotlin.test.Test
import kotlin.test.assertEquals

class GuideTest {

    @Test
    fun `names the screenshots of its steps in step order`() = runUnitTest {
        given()
        val guide = stubGuide(
            "create",
            GuideStep("tab".desc(), GuideScreen.Screenshot(AppTab.DASHBOARD)),
            GuideStep("screen".desc(), GuideScreen.Screenshot("appointments-new")),
        )

        whenn()
        val names = guide.screenshotNames()

        then()
        assertEquals(listOf("tab-dashboard", "appointments-new"), names)
    }

    @Test
    fun `names no screenshot for a step without a picture or with a sketch`() = runUnitTest {
        given()
        val guide = stubGuide(
            "create",
            GuideStep("sketch".desc(), GuideScreen.Sketch(title = "title".desc())),
            GuideStep("text only".desc()),
        )

        whenn()
        val names = guide.screenshotNames()

        then()
        assertEquals(emptyList(), names)
    }
}
