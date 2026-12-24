package me.bookk.site.guides

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.varabyte.kobweb.compose.css.AlignItems
import com.varabyte.kobweb.compose.css.AlignSelf
import com.varabyte.kobweb.compose.foundation.layout.Column
import com.varabyte.kobweb.compose.foundation.layout.Row
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.alignItems
import com.varabyte.kobweb.compose.ui.modifiers.alignSelf
import com.varabyte.kobweb.compose.ui.modifiers.border
import com.varabyte.kobweb.compose.ui.modifiers.borderRadius
import com.varabyte.kobweb.compose.ui.modifiers.display
import com.varabyte.kobweb.compose.ui.modifiers.gap
import com.varabyte.kobweb.compose.ui.modifiers.margin
import com.varabyte.kobweb.compose.ui.modifiers.padding
import com.varabyte.kobweb.compose.ui.styleModifier
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.base
import com.varabyte.kobweb.silk.style.breakpoint.Breakpoint
import com.varabyte.kobweb.silk.style.toModifier
import dev.icerock.moko.resources.desc.StringDesc
import dev.icerock.moko.resources.desc.desc
import me.bookk.android.designsystem.resources.DesignSystem
import me.bookk.designsystem.components.AppCard
import me.bookk.designsystem.components.ButtonLink
import me.bookk.designsystem.components.ButtonLinkVariant
import me.bookk.designsystem.components.CardCornerRadius
import me.bookk.designsystem.components.Heading
import me.bookk.designsystem.components.HeadingLevel
import me.bookk.designsystem.components.IconTile
import me.bookk.designsystem.components.IconTileSize
import me.bookk.designsystem.components.TextBlock
import me.bookk.designsystem.components.TextLink
import me.bookk.designsystem.components.TintedIcon
import me.bookk.designsystem.resources.WebLocalization
import me.bookk.designsystem.resources.color.ColorToken
import me.bookk.designsystem.resources.localized
import me.bookk.designsystem.theme.BodyLargeTextStyle
import me.bookk.designsystem.theme.BodyMediumTextStyle
import me.bookk.designsystem.theme.HeadlineSmallTextStyle
import me.bookk.designsystem.theme.TitleMediumTextStyle
import me.bookk.designsystem.theme.active
import me.bookk.designsystem.theme.resolve
import me.bookk.designsystem.theme.secondary
import me.bookk.designsystem.theme.webColors
import me.bookk.site.navigation.SiteNavigation
import me.bookk.site.resources.SiteRes
import org.jetbrains.compose.web.css.DisplayStyle
import org.jetbrains.compose.web.css.LineStyle
import org.jetbrains.compose.web.css.cssRem
import org.jetbrains.compose.web.css.px
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.Span
import org.jetbrains.compose.web.dom.Text

private const val CHAPTER_CARD_GUIDES = 3
private const val CHAPTER_COLUMNS_MD = 2
private const val CHAPTER_COLUMNS_LG = 3
private const val SUPPORT_SPAN_MD = "--support-card-span-md"
private const val SUPPORT_SPAN_LG = "--support-card-span-lg"

val GuidesIndexStyle = CssStyle.base {
    Modifier
        .alignItems(AlignItems.Stretch)
        .gap(2.75.cssRem)
}

val GuidesIndexSectionStyle = CssStyle.base {
    Modifier
        .alignItems(AlignItems.Stretch)
        .gap(1.cssRem)
}

val EverydayTasksStyle = CssStyle {
    base {
        Modifier
            .display(DisplayStyle.Grid)
            .gap(0.75.cssRem)
            .styleModifier { property("grid-template-columns", "repeat(2, minmax(0, 1fr))") }
    }
    Breakpoint.LG {
        Modifier.styleModifier {
            property("grid-template-columns", "repeat(3, minmax(0, 1fr))")
        }
    }
}

val ChapterCardsStyle = CssStyle {
    base { Modifier.display(DisplayStyle.None) }
    Breakpoint.MD {
        Modifier
            .display(DisplayStyle.Grid)
            .gap(0.75.cssRem)
            .styleModifier {
                property("grid-template-columns", "repeat($CHAPTER_COLUMNS_MD, minmax(0, 1fr))")
            }
    }
    Breakpoint.LG {
        Modifier.styleModifier {
            property("grid-template-columns", "repeat($CHAPTER_COLUMNS_LG, minmax(0, 1fr))")
        }
    }
}

val SupportCardStyle = CssStyle {
    base {
        Modifier
            .border(1.px, LineStyle.Dashed, ColorToken.HintText.resolve(colorMode.webColors()))
            .borderRadius(CardCornerRadius)
            .padding(1.5.cssRem)
            .gap(0.5.cssRem)
    }
    Breakpoint.MD {
        Modifier.styleModifier { property("grid-column", "span var($SUPPORT_SPAN_MD)") }
    }
    Breakpoint.LG {
        Modifier.styleModifier { property("grid-column", "span var($SUPPORT_SPAN_LG)") }
    }
}

val ChapterTilesStyle = CssStyle {
    base {
        Modifier
            .display(DisplayStyle.Grid)
            .gap(0.75.cssRem)
            .styleModifier { property("grid-template-columns", "repeat(2, minmax(0, 1fr))") }
    }
    Breakpoint.MD { Modifier.display(DisplayStyle.None) }
}

val ChapterCardHeaderStyle = CssStyle.base {
    Modifier
        .alignItems(AlignItems.Center)
        .gap(0.75.cssRem)
}

val ChapterCardGuidesStyle = CssStyle.base {
    Modifier
        .alignSelf(AlignSelf.Stretch)
        .alignItems(AlignItems.Stretch)
        .padding(top = 0.375.cssRem)
}

@Composable
fun GuidesIndex(audience: GuideAudience) {
    var query by remember(audience) { mutableStateOf("") }
    Column(GuidesIndexStyle.toModifier()) {
        GuideSearchField(query) { query = it }
        if (query.isBlank()) {
            StartPath(audience)
            EverydayTasks(audience)
            AllChapters(audience)
        } else {
            SearchResults(audience, query)
        }
    }
}

@Composable
private fun StartPath(audience: GuideAudience) {
    val chapter = GuideCatalog.chapters(audience).first()
    IndexSection(SiteRes.strings.site_guides_start_title.desc()) {
        TextBlock(
            audience.startLead(),
            BodyLargeTextStyle
                .toModifier()
                .secondary(),
        )
        NumberedGuideRows(audience, chapter.guides)
    }
}

@Composable
private fun EverydayTasks(audience: GuideAudience) {
    IndexSection(SiteRes.strings.site_guides_everyday.desc()) {
        Div(EverydayTasksStyle.toModifier().toAttrs()) {
            GuideCatalog.everydayTasks(audience).forEach { task ->
                GuideTileLink(WebLocalization.localize(audience.pathOf(task.guide))) {
                    IconTile(task.icon, size = IconTileSize.SMALL)
                    Span(TitleMediumTextStyle.toModifier().toAttrs()) {
                        Text(task.guide.title.localized())
                    }
                    Span(
                        BodyMediumTextStyle
                            .toModifier()
                            .secondary()
                            .toAttrs(),
                    ) { GuideRichSpans(task.guide.summary) }
                }
            }
        }
    }
}

@Composable
private fun AllChapters(audience: GuideAudience) {
    val chapters = GuideCatalog.chapters(audience)
    IndexSection(SiteRes.strings.site_guides_all.desc()) {
        Div(ChapterCardsStyle.toModifier().toAttrs()) {
            chapters.forEach { ChapterCard(audience, it) }
            SupportCard(chapters.size)
        }
        Div(ChapterTilesStyle.toModifier().toAttrs()) {
            chapters.forEach { chapter ->
                ChapterTile(
                    chapter.icon,
                    chapter.title,
                    chapter.guides.size.toString(),
                    WebLocalization.localize(audience.pathOf(chapter)),
                )
            }
            ChapterTile(
                DesignSystem.images.material_email,
                SiteRes.strings.site_guides_contact_link.desc(),
                null,
                WebLocalization.localize(SiteNavigation.CONTACT_PATH),
            )
        }
    }
}

@Composable
private fun ChapterCard(audience: GuideAudience, chapter: GuideChapter) {
    val chapterPath = WebLocalization.localize(audience.pathOf(chapter))
    AppCard {
        Row(ChapterCardHeaderStyle.toModifier()) {
            IconTile(chapter.icon, size = IconTileSize.SMALL)
            TextLink(chapter.title, chapterPath, TitleMediumTextStyle.toModifier())
        }
        TextBlock(
            chapter.description,
            BodyMediumTextStyle
                .toModifier()
                .margin(0.px)
                .secondary(),
        )
        Column(ChapterCardGuidesStyle.toModifier()) {
            chapter.guides.take(CHAPTER_CARD_GUIDES).forEach {
                ChapterCardGuideLink(it.title, WebLocalization.localize(audience.pathOf(it)))
            }
        }
        if (chapter.guides.size > CHAPTER_CARD_GUIDES) {
            TextLink(
                allGuidesLabel(chapter.guides.size),
                chapterPath,
                BodyLargeTextStyle
                    .toModifier()
                    .active()
                    .styleModifier { property("margin-top", "auto") },
            )
        }
    }
}

@Composable
private fun SupportCard(chapterCount: Int) {
    Column(
        SupportCardStyle
            .toModifier()
            .styleModifier {
                property(SUPPORT_SPAN_MD, "${supportCardSpan(chapterCount, CHAPTER_COLUMNS_MD)}")
                property(SUPPORT_SPAN_LG, "${supportCardSpan(chapterCount, CHAPTER_COLUMNS_LG)}")
            },
    ) {
        TintedIcon(DesignSystem.images.material_email, ColorToken.SecondaryText)
        Heading(
            SiteRes.strings.site_guides_support_title.desc(),
            HeadingLevel.H3,
            TitleMediumTextStyle.toModifier(),
        )
        TextBlock(
            SiteRes.strings.site_guides_support_text.desc(),
            BodyMediumTextStyle
                .toModifier()
                .margin(0.px)
                .secondary(),
        )
        ButtonLink(
            SiteRes.strings.site_guides_contact_link.desc(),
            WebLocalization.localize(SiteNavigation.CONTACT_PATH),
            ButtonLinkVariant.TONAL,
            Modifier
                .alignSelf(AlignSelf.FlexStart)
                .styleModifier { property("margin-top", "auto") },
        )
    }
}

@Composable
private fun SearchResults(audience: GuideAudience, query: String) {
    val guides = GuideCatalog.chapters(audience).flatMap { it.guides }
    val texts = guides
        .flatMap { listOf(it.title, it.summary) }
        .associateWith { it.localized() }
    val found = GuideSearch.find(guides, query) { texts.getValue(it) }
    if (found.isEmpty()) {
        NothingFound()
    } else {
        GuideRows(audience, found)
    }
}

@Composable
private fun NothingFound() {
    AppCard {
        Heading(
            SiteRes.strings.site_guides_search_empty.desc(),
            HeadingLevel.H2,
            TitleMediumTextStyle.toModifier(),
        )
        TextBlock(
            SiteRes.strings.site_guides_support_text.desc(),
            BodyMediumTextStyle
                .toModifier()
                .margin(0.px)
                .secondary(),
        )
        ButtonLink(
            SiteRes.strings.site_guides_contact_link.desc(),
            WebLocalization.localize(SiteNavigation.CONTACT_PATH),
            ButtonLinkVariant.FILLED,
            Modifier.alignSelf(AlignSelf.FlexStart),
        )
    }
}

@Composable
private fun IndexSection(title: StringDesc, content: @Composable () -> Unit) {
    Column(GuidesIndexSectionStyle.toModifier()) {
        Heading(title, HeadingLevel.H2, HeadlineSmallTextStyle.toModifier())
        content()
    }
}

@Composable
private fun allGuidesLabel(count: Int): StringDesc {
    return "${SiteRes.strings.site_guides_all.desc().localized()} ($count)".desc()
}

private fun supportCardSpan(chapterCount: Int, columns: Int): Int {
    return columns - chapterCount % columns
}

private fun GuideAudience.startLead(): StringDesc {
    return when (this) {
        GuideAudience.BUSINESS -> SiteRes.strings.site_guides_start_lead_business.desc()
        GuideAudience.CLIENTS -> SiteRes.strings.site_guides_start_lead_clients.desc()
    }
}
