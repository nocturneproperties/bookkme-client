package me.bookk.site.contact

import androidx.compose.runtime.Composable
import com.varabyte.kobweb.compose.foundation.layout.Column
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.columnGap
import com.varabyte.kobweb.compose.ui.modifiers.fillMaxWidth
import com.varabyte.kobweb.compose.ui.modifiers.gap
import com.varabyte.kobweb.compose.ui.modifiers.margin
import com.varabyte.kobweb.compose.ui.modifiers.minWidth
import com.varabyte.kobweb.compose.ui.modifiers.rowGap
import com.varabyte.kobweb.silk.components.layout.SimpleGrid
import com.varabyte.kobweb.silk.components.layout.numColumns
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.base
import com.varabyte.kobweb.silk.style.toModifier
import dev.icerock.moko.resources.desc.desc
import me.bookk.designsystem.components.Heading
import me.bookk.designsystem.components.HeadingLevel
import me.bookk.designsystem.components.TextBlock
import me.bookk.designsystem.components.TextLink
import me.bookk.designsystem.theme.BodyLargeTextStyle
import me.bookk.designsystem.theme.BodyMediumTextStyle
import me.bookk.designsystem.theme.HeadlineSmallTextStyle
import me.bookk.designsystem.theme.active
import me.bookk.designsystem.theme.secondary
import me.bookk.site.resources.SiteRes
import org.jetbrains.compose.web.css.cssRem
import org.jetbrains.compose.web.css.px

val CompanyDetailsStyle = CssStyle.base {
    Modifier
        .fillMaxWidth()
        .gap(1.cssRem)
        .margin(top = 3.cssRem)
}

val CompanyDetailsGridStyle = CssStyle.base {
    Modifier
        .fillMaxWidth()
        .rowGap(1.25.cssRem)
        .columnGap(2.cssRem)
}

val CompanyDetailStyle = CssStyle.base {
    Modifier
        .minWidth(0.px)
        .gap(0.25.cssRem)
}

@Composable
fun CompanyDetails(details: List<CompanyDetail>) {
    Column(CompanyDetailsStyle.toModifier()) {
        Heading(
            SiteRes.strings.site_contact_company_title.desc(),
            HeadingLevel.H2,
            HeadlineSmallTextStyle.toModifier(),
        )
        SimpleGrid(numColumns(1, md = 2, lg = 4), CompanyDetailsGridStyle.toModifier()) {
            details.forEach { CompanyDetailCell(it) }
        }
    }
}

@Composable
private fun CompanyDetailCell(detail: CompanyDetail) {
    Column(CompanyDetailStyle.toModifier()) {
        TextBlock(
            detail.label,
            BodyMediumTextStyle
                .toModifier()
                .secondary(),
        )
        detail.lines.forEach { CompanyDetailLineText(it) }
    }
}

@Composable
private fun CompanyDetailLineText(line: CompanyDetailLine) {
    val link = line.link
    if (link == null) {
        TextBlock(line.text, BodyLargeTextStyle.toModifier())
    } else {
        TextLink(
            line.text,
            link,
            BodyLargeTextStyle
                .toModifier()
                .active(),
        )
    }
}
