package me.bookk.site.guides

import androidx.compose.runtime.Composable
import com.varabyte.kobweb.compose.css.AlignItems
import com.varabyte.kobweb.compose.foundation.layout.Column
import com.varabyte.kobweb.compose.foundation.layout.Row
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.alignItems
import com.varabyte.kobweb.compose.ui.modifiers.gap
import com.varabyte.kobweb.core.data.add
import com.varabyte.kobweb.core.init.InitRouteContext
import com.varabyte.kobweb.core.rememberPageContext
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.base
import com.varabyte.kobweb.silk.style.toModifier
import me.bookk.designsystem.components.Heading
import me.bookk.designsystem.components.HeadingLevel
import me.bookk.designsystem.components.IconTile
import me.bookk.designsystem.components.TextBlock
import me.bookk.designsystem.components.TextLink
import me.bookk.designsystem.resources.WebLocalization
import me.bookk.designsystem.theme.BodyMediumTextStyle
import me.bookk.designsystem.theme.HeadlineLargeTextStyle
import me.bookk.designsystem.theme.LeadTextStyle
import me.bookk.designsystem.theme.secondary
import me.bookk.site.layout.NotFoundMessage
import me.bookk.site.layout.PageLayoutData
import org.jetbrains.compose.web.css.cssRem
import org.jetbrains.compose.web.dom.Article

private const val CHAPTER_PARAM = "chapter"

val GuideChapterPageStyle = CssStyle.base {
    Modifier
        .alignItems(AlignItems.Stretch)
        .gap(2.cssRem)
}

val GuideChapterHeaderStyle = CssStyle.base {
    Modifier
        .alignItems(AlignItems.FlexStart)
        .gap(0.75.cssRem)
}

val GuideChapterTitleStyle = CssStyle.base {
    Modifier
        .alignItems(AlignItems.Center)
        .gap(1.cssRem)
}

fun InitRouteContext.addChapterPageData(audience: GuideAudience) {
    val chapter = route.dynamicParams[CHAPTER_PARAM]?.let { GuideCatalog.findChapter(audience, it) }
    if (chapter == null) {
        data.add(PageLayoutData.notFound())
    } else {
        data.add(PageLayoutData(chapter.title, chapter.description))
    }
    data.add(GuidesLayoutData(audience))
}

@Composable
fun GuideChapterPageContent(audience: GuideAudience) {
    val id = rememberPageContext().route.dynamicParams[CHAPTER_PARAM]
    val chapter = id?.let { GuideCatalog.findChapter(audience, it) }
    if (chapter == null) {
        NotFoundMessage()
    } else {
        GuideChapterArticle(audience, chapter)
    }
}

@Composable
private fun GuideChapterArticle(audience: GuideAudience, chapter: GuideChapter) {
    Article {
        Column(GuideChapterPageStyle.toModifier()) {
            Column(GuideChapterHeaderStyle.toModifier()) {
                TextLink(
                    audience.indexTitle(),
                    WebLocalization.localize(audience.path),
                    BodyMediumTextStyle.toModifier(),
                )
                Row(GuideChapterTitleStyle.toModifier()) {
                    IconTile(chapter.icon)
                    Heading(chapter.title, HeadingLevel.H1, HeadlineLargeTextStyle.toModifier())
                }
                TextBlock(
                    chapter.description,
                    LeadTextStyle
                        .toModifier()
                        .secondary(),
                )
            }
            GuideRows(audience, chapter.guides)
        }
    }
}
