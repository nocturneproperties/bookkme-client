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

    fun pathOf(chapter: GuideChapter): String {
        return "$path/chapters/${chapter.id}"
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

sealed class GuideScreen {
    class Sketch(
        val title: StringDesc,
        val titleAlignment: SketchAlignment = SketchAlignment.CENTER,
        val startControls: List<ScreenControl> = emptyList(),
        val endControls: List<ScreenControl> = emptyList(),
        val contentControls: List<ScreenControl> = emptyList(),
        val contentAlignment: SketchAlignment = SketchAlignment.END,
        val bottomControls: List<ScreenControl> = emptyList(),
        val section: ScreenSection? = null,
    ) : GuideScreen()

    class Screenshot(
        val name: String,
    ) : GuideScreen() {
        constructor(tab: AppTab) : this(tab.screenshot)
    }
}

class GuideStep(
    val text: StringDesc,
    val screen: GuideScreen? = null,
    val note: StringDesc? = null,
)

class GuideProblem(
    val message: StringDesc,
    val fix: StringDesc,
)

class Guide(
    val slug: String,
    val title: StringDesc,
    val summary: StringDesc,
    val beforeYouStart: StringDesc? = null,
    val beforeYouStartGuides: List<String> = emptyList(),
    val steps: List<GuideStep>,
    val goodToKnow: List<StringDesc>,
    val problems: List<GuideProblem>,
) {
    fun screenshotNames(): List<String> {
        return steps
            .map { it.screen }
            .filterIsInstance<GuideScreen.Screenshot>()
            .map { it.name }
    }
}

class GuideChapter(
    val id: String,
    val title: StringDesc,
    val description: StringDesc,
    val icon: ImageResource,
    val guides: List<Guide>,
) {
    fun contains(guide: Guide?): Boolean {
        return guides.any { it.slug == guide?.slug }
    }
}

class EverydayTask(
    val guide: Guide,
    val icon: ImageResource,
)
