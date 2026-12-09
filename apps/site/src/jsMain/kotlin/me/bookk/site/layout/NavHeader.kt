package me.bookk.site.layout

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.varabyte.kobweb.compose.css.FontWeight
import com.varabyte.kobweb.compose.css.JustifyContent
import com.varabyte.kobweb.compose.foundation.layout.Row
import com.varabyte.kobweb.compose.foundation.layout.Spacer
import com.varabyte.kobweb.compose.ui.Alignment
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.fillMaxHeight
import com.varabyte.kobweb.compose.ui.modifiers.fillMaxWidth
import com.varabyte.kobweb.compose.ui.modifiers.fontSize
import com.varabyte.kobweb.compose.ui.modifiers.fontWeight
import com.varabyte.kobweb.compose.ui.modifiers.gap
import com.varabyte.kobweb.compose.ui.modifiers.justifyContent
import com.varabyte.kobweb.compose.ui.modifiers.maxWidth
import com.varabyte.kobweb.compose.ui.modifiers.padding
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.silk.components.navigation.Link
import com.varabyte.kobweb.silk.components.navigation.UncoloredLinkVariant
import com.varabyte.kobweb.silk.components.navigation.UndecoratedLinkVariant
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.base
import com.varabyte.kobweb.silk.style.breakpoint.Breakpoint
import com.varabyte.kobweb.silk.style.breakpoint.displayIfAtLeast
import com.varabyte.kobweb.silk.style.breakpoint.displayUntil
import com.varabyte.kobweb.silk.style.toModifier
import dev.icerock.moko.resources.desc.desc
import me.bookk.designsystem.components.ColorModeButton
import me.bookk.designsystem.components.ContentMaxWidth
import me.bookk.designsystem.components.LanguagePicker
import me.bookk.designsystem.components.NavigationBar
import me.bookk.designsystem.components.NavigationMenuButton
import me.bookk.designsystem.components.TextBlock
import me.bookk.designsystem.components.TextLink
import me.bookk.designsystem.resources.WebLocalization
import me.bookk.designsystem.resources.localized
import me.bookk.designsystem.theme.LabelMediumTextStyle
import me.bookk.designsystem.theme.TitleMediumTextStyle
import me.bookk.site.navigation.SiteNavigation
import me.bookk.site.resources.SiteRes
import org.jetbrains.compose.web.css.cssRem
import org.jetbrains.compose.web.dom.Span
import org.jetbrains.compose.web.dom.Text

private val CompactNavigationBreakpoint = Breakpoint.MD

val NavBarStyle = CssStyle.base {
    Modifier
        .fillMaxWidth()
        .maxWidth(ContentMaxWidth)
        .fillMaxHeight()
        .padding(leftRight = 1.cssRem)
        .gap(2.cssRem)
}

val MenuLanguageRowStyle = CssStyle.base {
    Modifier
        .fillMaxWidth()
        .gap(1.cssRem)
        .justifyContent(JustifyContent.SpaceBetween)
}

val HomeLinkTextStyle = CssStyle.base {
    Modifier
        .fontSize(1.25.cssRem)
        .fontWeight(FontWeight.Bold)
}

@Composable
fun NavHeader() {
    var isMenuExpanded by remember { mutableStateOf(false) }
    NavigationBar(
        height = 3.cssRem,
        isExpanded = isMenuExpanded,
        onCollapse = { isMenuExpanded = false },
        menuBreakpoint = CompactNavigationBreakpoint,
        bar = {
            Row(NavBarStyle.toModifier(), verticalAlignment = Alignment.CenterVertically) {
                HomeLink()
                SectionLinks()
                Spacer()
                LanguagePicker(
                    SiteRes.strings.site_language.desc(),
                    Modifier.displayIfAtLeast(CompactNavigationBreakpoint),
                )
                ColorModeButton(SiteRes.strings.site_toggle_color_mode.desc())
                NavigationMenuButton(
                    title = SiteRes.strings.site_menu.desc(),
                    isExpanded = isMenuExpanded,
                    onClick = { isMenuExpanded = !isMenuExpanded },
                    modifier = Modifier.displayUntil(CompactNavigationBreakpoint),
                )
            }
        },
        menu = {
            SiteNavigation.header.forEach {
                TextLink(
                    it.title,
                    WebLocalization.localize(it.path),
                    TitleMediumTextStyle.toModifier(),
                )
            }
            MenuLanguagePicker()
        },
    )
}

@Composable
private fun MenuLanguagePicker() {
    Row(MenuLanguageRowStyle.toModifier(), verticalAlignment = Alignment.CenterVertically) {
        TextBlock(SiteRes.strings.site_language.desc(), TitleMediumTextStyle.toModifier())
        LanguagePicker(SiteRes.strings.site_language.desc())
    }
}

@Composable
private fun HomeLink() {
    Link(
        WebLocalization.localize("/"),
        variant = UndecoratedLinkVariant.then(UncoloredLinkVariant),
    ) {
        Span(HomeLinkTextStyle.toModifier().toAttrs()) {
            Text(SiteRes.strings.site_app_name.desc().localized())
        }
    }
}

@Composable
private fun SectionLinks() {
    Row(
        Modifier
            .gap(1.5.cssRem)
            .displayIfAtLeast(CompactNavigationBreakpoint),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SiteNavigation.header.forEach {
            TextLink(it.title, WebLocalization.localize(it.path), LabelMediumTextStyle.toModifier())
        }
    }
}
