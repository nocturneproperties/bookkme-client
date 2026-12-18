package me.bookk.site.licenses

import androidx.compose.runtime.Composable
import com.varabyte.kobweb.compose.css.FontWeight
import com.varabyte.kobweb.compose.css.OverflowWrap
import com.varabyte.kobweb.compose.foundation.layout.Arrangement
import com.varabyte.kobweb.compose.foundation.layout.Column
import com.varabyte.kobweb.compose.foundation.layout.Row
import com.varabyte.kobweb.compose.ui.Alignment
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.columnGap
import com.varabyte.kobweb.compose.ui.modifiers.flexWrap
import com.varabyte.kobweb.compose.ui.modifiers.fontWeight
import com.varabyte.kobweb.compose.ui.modifiers.gap
import com.varabyte.kobweb.compose.ui.modifiers.margin
import com.varabyte.kobweb.compose.ui.modifiers.maxWidth
import com.varabyte.kobweb.compose.ui.modifiers.overflowWrap
import com.varabyte.kobweb.compose.ui.modifiers.padding
import com.varabyte.kobweb.compose.ui.modifiers.rowGap
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.base
import com.varabyte.kobweb.silk.style.toModifier
import dev.icerock.moko.resources.desc.desc
import dev.icerock.moko.resources.format
import me.bookk.designsystem.components.AppCard
import me.bookk.designsystem.components.Heading
import me.bookk.designsystem.components.HeadingLevel
import me.bookk.designsystem.components.HorizontalDivider
import me.bookk.designsystem.components.TextBlock
import me.bookk.designsystem.components.TextLink
import me.bookk.designsystem.theme.BodyLargeTextStyle
import me.bookk.designsystem.theme.BodyMediumTextStyle
import me.bookk.designsystem.theme.BodySmallTextStyle
import me.bookk.designsystem.theme.HeadlineLargeTextStyle
import me.bookk.designsystem.theme.HeadlineSmallTextStyle
import me.bookk.designsystem.theme.LabelMediumTextStyle
import me.bookk.designsystem.theme.LeadTextStyle
import me.bookk.designsystem.theme.TitleMediumTextStyle
import me.bookk.designsystem.theme.active
import me.bookk.designsystem.theme.primary
import me.bookk.designsystem.theme.secondary
import me.bookk.site.resources.SiteRes
import org.jetbrains.compose.web.css.FlexWrap
import org.jetbrains.compose.web.css.cssRem
import org.jetbrains.compose.web.css.px

val LicensesPageStyle = CssStyle.base {
    Modifier
        .maxWidth(56.cssRem)
        .gap(3.cssRem)
        .margin(top = 2.cssRem)
}

val LicensesSectionStyle = CssStyle.base {
    Modifier.gap(1.5.cssRem)
}

val LicensesGroupStyle = CssStyle.base {
    Modifier.gap(0.75.cssRem)
}

val LicensedLibraryRowStyle = CssStyle.base {
    Modifier
        .padding(topBottom = 0.75.cssRem, leftRight = 1.cssRem)
        .columnGap(1.5.cssRem)
        .rowGap(0.5.cssRem)
        .flexWrap(FlexWrap.Wrap)
}

@Composable
fun OpenSourceLicensesContent(licenses: OpenSourceLicenses) {
    Column(LicensesPageStyle.toModifier()) {
        LicensesHeader()
        licenses.apps.forEach { LicensedAppSection(it, licenses) }
    }
}

@Composable
private fun LicensesHeader() {
    Column(LicensesGroupStyle.toModifier()) {
        Heading(
            SiteRes.strings.site_licenses_title.desc(),
            HeadingLevel.H1,
            HeadlineLargeTextStyle.toModifier(),
        )
        TextBlock(
            SiteRes.strings.site_licenses_intro.desc(),
            LeadTextStyle
                .toModifier()
                .margin(0.px)
                .secondary(),
        )
    }
}

@Composable
private fun LicensedAppSection(app: LicensedAppPlatforms, licenses: OpenSourceLicenses) {
    Column(LicensesSectionStyle.toModifier()) {
        Heading(app.app.title.desc(), HeadingLevel.H2, HeadlineSmallTextStyle.toModifier())
        app.platforms.forEach { LicensedPlatformLibraries(it, licenses) }
    }
}

@Composable
private fun LicensedPlatformLibraries(platform: LicensedPlatform, licenses: OpenSourceLicenses) {
    Column(LicensesGroupStyle.toModifier()) {
        Row(
            Modifier.columnGap(0.75.cssRem),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Heading(
                platform.platform.title.desc(),
                HeadingLevel.H3,
                TitleMediumTextStyle.toModifier(),
            )
            TextBlock(
                SiteRes.strings.site_licenses_count.format(platform.libraries.size),
                BodyMediumTextStyle
                    .toModifier()
                    .margin(0.px)
                    .secondary(),
            )
        }
        AppCard {
            platform.libraries.forEachIndexed { index, library ->
                if (index > 0) HorizontalDivider()
                LicensedLibraryRow(library, licenses.licensesOf(library))
            }
        }
    }
}

@Composable
private fun LicensedLibraryRow(library: OpenSourceLibrary, licenses: List<OpenSourceLicense>) {
    Row(
        LicensedLibraryRowStyle.toModifier(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(Modifier.gap(0.25.cssRem)) {
            LibraryName(library)
            library.version?.let { LibraryDetail(it) }
            library.copyright.forEach { LibraryDetail(it) }
        }
        Row(
            Modifier
                .columnGap(1.cssRem)
                .flexWrap(FlexWrap.Wrap),
        ) {
            licenses.forEach {
                TextLink(
                    it.name.desc(),
                    it.url,
                    LabelMediumTextStyle
                        .toModifier()
                        .active(),
                )
            }
        }
    }
}

@Composable
private fun LibraryName(library: OpenSourceLibrary) {
    val modifier = BodyLargeTextStyle
        .toModifier()
        .fontWeight(FontWeight.SemiBold)
        .overflowWrap(OverflowWrap.Anywhere)
    if (library.website != null) {
        TextLink(library.name.desc(), library.website, modifier.primary())
    } else {
        TextBlock(
            library.name.desc(),
            modifier
                .margin(0.px)
                .primary(),
        )
    }
}

@Composable
private fun LibraryDetail(text: String) {
    TextBlock(
        text.desc(),
        BodySmallTextStyle
            .toModifier()
            .margin(0.px)
            .overflowWrap(OverflowWrap.Anywhere)
            .secondary(),
    )
}
