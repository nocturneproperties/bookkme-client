package me.bookk.site.guides

import dev.icerock.moko.resources.ImageResource
import dev.icerock.moko.resources.desc.StringDesc

enum class GuideAudience(
    val path: String,
    val screenshotFolder: String,
) {
    BUSINESS("/guides", "business"),
    CLIENTS("/guides/clients", "clients"),
    ;

    fun pathOf(guide: Guide): String {
        return "$path/${guide.slug}"
    }
}

enum class AppTab(
    val screenshot: String,
) {
    DASHBOARD("tab-dashboard"),
    BUSINESS("tab-business"),
    SETTINGS("tab-settings"),
}

sealed class ScreenControl(
    val isTapped: Boolean,
) {
    class Icon(
        val image: ImageResource,
        isTapped: Boolean = false,
    ) : ScreenControl(isTapped)

    class Label(
        val text: StringDesc,
        isTapped: Boolean = false,
    ) : ScreenControl(isTapped)

    class Button(
        val text: StringDesc,
        isTapped: Boolean = false,
    ) : ScreenControl(isTapped)
}

class ScreenRow(
    val icon: ImageResource,
    val text: StringDesc,
    val isTapped: Boolean = false,
)

class ScreenSection(
    val title: StringDesc?,
    val rows: List<ScreenRow>,
)

enum class SketchAlignment {
    START,
    CENTER,
    END,
}

sealed class GuideScreen(
    val instruction: StringDesc,
) {
    class Sketch(
        val title: StringDesc,
        val titleAlignment: SketchAlignment = SketchAlignment.CENTER,
        val startControls: List<ScreenControl> = emptyList(),
        val endControls: List<ScreenControl> = emptyList(),
        val contentControls: List<ScreenControl> = emptyList(),
        val contentAlignment: SketchAlignment = SketchAlignment.END,
        val bottomControls: List<ScreenControl> = emptyList(),
        val section: ScreenSection? = null,
        instruction: StringDesc,
    ) : GuideScreen(instruction)

    class Screenshot(
        val name: String,
        instruction: StringDesc,
    ) : GuideScreen(instruction)
}

class TabStep(
    val tab: AppTab,
    val instruction: StringDesc,
)

class GuideLocation(
    val tabStep: TabStep?,
    val screens: List<GuideScreen>,
    val hiddenControlNote: StringDesc?,
)

class GuideProblem(
    val message: StringDesc,
    val fix: StringDesc,
)

class Guide(
    val slug: String,
    val title: StringDesc,
    val summary: StringDesc,
    val location: GuideLocation,
    val beforeYouStart: StringDesc? = null,
    val beforeYouStartGuides: List<String> = emptyList(),
    val steps: List<StringDesc>,
    val goodToKnow: List<StringDesc>,
    val problems: List<GuideProblem>,
)

class GuideChapter(
    val id: String,
    val title: StringDesc,
    val guides: List<Guide>,
) {
    fun contains(guide: Guide?): Boolean {
        return guides.any { it.slug == guide?.slug }
    }
}
