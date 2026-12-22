package me.bookk.site.guides

import androidx.compose.runtime.Composable
import com.varabyte.kobweb.compose.css.AlignItems
import com.varabyte.kobweb.compose.foundation.layout.Column
import com.varabyte.kobweb.compose.foundation.layout.ColumnScope
import com.varabyte.kobweb.compose.foundation.layout.Row
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.alignItems
import com.varabyte.kobweb.compose.ui.modifiers.fillMaxWidth
import com.varabyte.kobweb.compose.ui.modifiers.flex
import com.varabyte.kobweb.compose.ui.modifiers.flexWrap
import com.varabyte.kobweb.compose.ui.modifiers.gap
import com.varabyte.kobweb.compose.ui.modifiers.minWidth
import com.varabyte.kobweb.compose.ui.modifiers.padding
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.base
import com.varabyte.kobweb.silk.style.toModifier
import dev.icerock.moko.resources.ImageResource
import dev.icerock.moko.resources.desc.StringDesc
import dev.icerock.moko.resources.desc.desc
import me.bookk.designsystem.components.Heading
import me.bookk.designsystem.components.HeadingLevel
import me.bookk.designsystem.components.SegmentedLinkItem
import me.bookk.designsystem.components.SegmentedLinks
import me.bookk.designsystem.components.SegmentedLinksSize
import me.bookk.designsystem.components.TextBlock
import me.bookk.designsystem.resources.WebLocalization
import me.bookk.designsystem.theme.HeadlineLargeTextStyle
import me.bookk.designsystem.theme.LeadTextStyle
import me.bookk.designsystem.theme.secondary
import me.bookk.site.resources.SiteRes
import org.jetbrains.compose.web.css.FlexWrap
import org.jetbrains.compose.web.css.cssRem
import org.jetbrains.compose.web.css.px

val GuideShellStyle = CssStyle.base {
    Modifier
        .fillMaxWidth()
        .alignItems(AlignItems.Stretch)
        .gap(1.5.cssRem)
        .padding(top = 2.5.cssRem)
}

val GuidesIndexHeaderStyle = CssStyle.base {
    Modifier
        .flexWrap(FlexWrap.Wrap)
        .alignItems(AlignItems.FlexEnd)
        .gap(rowGap = 1.25.cssRem, columnGap = 2.cssRem)
}

val GuidesIndexTitleStyle = CssStyle.base {
    Modifier
        .flex("1 1 24rem")
        .minWidth(0.px)
        .gap(0.75.cssRem)
}

@Composable
fun GuideShell(
    audience: GuideAudience,
    isIndex: Boolean,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(GuideShellStyle.toModifier()) {
        if (isIndex) {
            GuidesIndexHeader(audience)
        }
        content()
    }
}

@Composable
private fun GuidesIndexHeader(audience: GuideAudience) {
    Row(GuidesIndexHeaderStyle.toModifier()) {
        Column(GuidesIndexTitleStyle.toModifier()) {
            Heading(
                audience.indexTitle(),
                HeadingLevel.H1,
                HeadlineLargeTextStyle.toModifier(),
            )
            TextBlock(
                audience.indexLead(),
                LeadTextStyle
                    .toModifier()
                    .secondary(),
            )
        }
        AudienceSwitch(audience)
    }
}

@Composable
private fun AudienceSwitch(audience: GuideAudience) {
    SegmentedLinks(
        SiteRes.strings.site_guides_audience.desc(),
        GuideAudience.entries.map {
            SegmentedLinkItem(
                it.title(),
                WebLocalization.localize(it.path),
                it == audience,
                it.icon(),
            )
        },
        size = SegmentedLinksSize.REGULAR,
    )
}

internal fun GuideAudience.indexTitle(): StringDesc {
    return when (this) {
        GuideAudience.BUSINESS -> SiteRes.strings.site_guides_title.desc()
        GuideAudience.CLIENTS -> SiteRes.strings.site_guides_clients_title.desc()
    }
}

private fun GuideAudience.indexLead(): StringDesc {
    return when (this) {
        GuideAudience.BUSINESS -> SiteRes.strings.site_guides_business_lead.desc()
        GuideAudience.CLIENTS -> SiteRes.strings.site_guides_clients_lead.desc()
    }
}

private fun GuideAudience.title(): StringDesc {
    return when (this) {
        GuideAudience.BUSINESS -> SiteRes.strings.site_guides_business.desc()
        GuideAudience.CLIENTS -> SiteRes.strings.site_guides_clients.desc()
    }
}

private fun GuideAudience.icon(): ImageResource {
    return when (this) {
        GuideAudience.BUSINESS -> SiteRes.images.material_business
        GuideAudience.CLIENTS -> SiteRes.images.material_person
    }
}
