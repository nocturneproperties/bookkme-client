package me.bookk.site.landing.business

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.varabyte.kobweb.compose.css.AlignItems
import com.varabyte.kobweb.compose.css.Cursor
import com.varabyte.kobweb.compose.css.FontWeight
import com.varabyte.kobweb.compose.css.JustifyContent
import com.varabyte.kobweb.compose.css.Overflow
import com.varabyte.kobweb.compose.css.TextAlign
import com.varabyte.kobweb.compose.css.Transition
import com.varabyte.kobweb.compose.css.TransitionTimingFunction
import com.varabyte.kobweb.compose.foundation.layout.Arrangement
import com.varabyte.kobweb.compose.foundation.layout.Box
import com.varabyte.kobweb.compose.foundation.layout.Column
import com.varabyte.kobweb.compose.foundation.layout.Row
import com.varabyte.kobweb.compose.foundation.layout.Spacer
import com.varabyte.kobweb.compose.ui.Alignment
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.attrsModifier
import com.varabyte.kobweb.compose.ui.graphics.Colors
import com.varabyte.kobweb.compose.ui.modifiers.alignItems
import com.varabyte.kobweb.compose.ui.modifiers.backgroundColor
import com.varabyte.kobweb.compose.ui.modifiers.border
import com.varabyte.kobweb.compose.ui.modifiers.borderBottom
import com.varabyte.kobweb.compose.ui.modifiers.borderRadius
import com.varabyte.kobweb.compose.ui.modifiers.boxShadow
import com.varabyte.kobweb.compose.ui.modifiers.color
import com.varabyte.kobweb.compose.ui.modifiers.cursor
import com.varabyte.kobweb.compose.ui.modifiers.display
import com.varabyte.kobweb.compose.ui.modifiers.fillMaxWidth
import com.varabyte.kobweb.compose.ui.modifiers.flexGrow
import com.varabyte.kobweb.compose.ui.modifiers.fontFamily
import com.varabyte.kobweb.compose.ui.modifiers.fontSize
import com.varabyte.kobweb.compose.ui.modifiers.fontWeight
import com.varabyte.kobweb.compose.ui.modifiers.gap
import com.varabyte.kobweb.compose.ui.modifiers.justifyContent
import com.varabyte.kobweb.compose.ui.modifiers.margin
import com.varabyte.kobweb.compose.ui.modifiers.minHeight
import com.varabyte.kobweb.compose.ui.modifiers.minWidth
import com.varabyte.kobweb.compose.ui.modifiers.opacity
import com.varabyte.kobweb.compose.ui.modifiers.overflow
import com.varabyte.kobweb.compose.ui.modifiers.padding
import com.varabyte.kobweb.compose.ui.modifiers.position
import com.varabyte.kobweb.compose.ui.modifiers.size
import com.varabyte.kobweb.compose.ui.modifiers.textAlign
import com.varabyte.kobweb.compose.ui.modifiers.transition
import com.varabyte.kobweb.compose.ui.styleModifier
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.base
import com.varabyte.kobweb.silk.style.toModifier
import dev.icerock.moko.resources.ImageResource
import dev.icerock.moko.resources.desc.StringDesc
import dev.icerock.moko.resources.desc.desc
import kotlinx.datetime.LocalDate
import me.bookk.android.designsystem.resources.DesignSystem
import me.bookk.core.presentation.date.DateStyle
import me.bookk.core.presentation.date.JsDateLocalizer
import me.bookk.designsystem.components.Header
import me.bookk.designsystem.components.InitialsAvatar
import me.bookk.designsystem.components.MotionAllowed
import me.bookk.designsystem.components.TextBlock
import me.bookk.designsystem.components.TintedIcon
import me.bookk.designsystem.resources.WebLocalization
import me.bookk.designsystem.resources.color.ColorToken
import me.bookk.designsystem.resources.localized
import me.bookk.designsystem.theme.BodyLargeTextStyle
import me.bookk.designsystem.theme.BodyMediumTextStyle
import me.bookk.designsystem.theme.LabelMediumTextStyle
import me.bookk.designsystem.theme.LabelSmallTextStyle
import me.bookk.designsystem.theme.TitleMediumTextStyle
import me.bookk.designsystem.theme.resolve
import me.bookk.designsystem.theme.secondary
import me.bookk.designsystem.theme.themed
import me.bookk.designsystem.theme.webColors
import me.bookk.site.landing.clients.ClientDemoPerson
import me.bookk.site.landing.clients.ClientDemoPrice
import me.bookk.site.landing.clients.formatted
import me.bookk.site.resources.SiteRes
import org.jetbrains.compose.web.css.DisplayStyle
import org.jetbrains.compose.web.css.LineStyle
import org.jetbrains.compose.web.css.Position
import org.jetbrains.compose.web.css.cssRem
import org.jetbrains.compose.web.css.ms
import org.jetbrains.compose.web.css.percent
import org.jetbrains.compose.web.css.px
import org.jetbrains.compose.web.css.rgba
import org.jetbrains.compose.web.dom.Button
import org.jetbrains.compose.web.dom.H3
import org.jetbrains.compose.web.dom.Span
import org.jetbrains.compose.web.dom.Text

private const val PASS_SHADOW_ALPHA = 0.08
private const val MENU_SHADOW_ALPHA = 0.16
private const val PASS_REVEAL_MS = 350

private val weekdayFormat = JsDateLocalizer().forStyle(DateStyle.NARROW_WEEKDAY)
private val timeFormat = JsDateLocalizer().forStyle(DateStyle.SHORT)
private val scheduleFormat = JsDateLocalizer().forStyle(DateStyle.D_MMM_YYYY_RELATIVE)
private val HeaderModifier = Modifier.padding(top = 0.75.cssRem)

private class WalletPassPosition(
    val isStacked: Boolean,
    val isLast: Boolean,
)

val WalletPassStyle = CssStyle.base {
    val colors = colorMode.webColors()
    Modifier
        .fillMaxWidth()
        .position(Position.Relative)
        .borderRadius(1.375.cssRem)
        .border(1.px, LineStyle.Solid, colors.divider)
        .backgroundColor(colors.elevated)
        .color(colors.primaryText)
        .boxShadow(offsetY = (-6).px, blurRadius = 16.px, color = rgba(0, 0, 0, PASS_SHADOW_ALPHA))
}

val StackedWalletPassStyle = CssStyle.base {
    Modifier.margin(top = (-1.125).cssRem)
}

val WalletPassRevealStyle = CssStyle {
    base {
        Modifier.display(DisplayStyle.Grid)
    }
    cssRule(MotionAllowed) {
        Modifier.transition(
            Transition.group(
                listOf("grid-template-rows", "opacity"),
                PASS_REVEAL_MS.ms,
                TransitionTimingFunction.cubicBezier(0.2, 0.8, 0.2, 1.0),
            ),
        )
    }
}

val WalletPassClipStyle = CssStyle.base {
    Modifier
        .minHeight(0.px)
        .overflow(Overflow.Hidden)
}

val WalletPassButtonStyle = CssStyle {
    base {
        Modifier
            .fillMaxWidth()
            .minHeight(4.cssRem)
            .padding(1.125.cssRem)
            .display(DisplayStyle.Flex)
            .alignItems(AlignItems.Center)
            .gap(0.75.cssRem)
            .border(0.px, LineStyle.None, Colors.Transparent)
            .backgroundColor(Colors.Transparent)
            .styleModifier { property("color", "inherit") }
            .fontFamily("inherit")
            .fontSize(1.125.cssRem)
            .fontWeight(FontWeight.Bold)
            .textAlign(TextAlign.Start)
            .cursor(Cursor.Pointer)
    }
    cssRule("[aria-expanded=\"false\"]::after") {
        Modifier
            .position(Position.Absolute)
            .styleModifier {
                property("content", "\"\"")
                property("inset", "0")
            }
    }
}

val WalletPassBodyStyle = CssStyle.base {
    Modifier
        .fillMaxWidth()
        .gap(0.875.cssRem)
}

val WalletScreenStyle = CssStyle.base {
    val colors = colorMode.webColors()
    Modifier
        .fillMaxWidth()
        .gap(0.5.cssRem)
        .padding(0.75.cssRem)
        .borderRadius(1.125.cssRem)
        .backgroundColor(colors.background)
        .color(colors.primaryText)
        .overflow(Overflow.Hidden)
}

val WalletCardStyle = CssStyle.base {
    Modifier
        .fillMaxWidth()
        .borderRadius(0.75.cssRem)
        .backgroundColor(colorMode.webColors().elevated)
}

val WalletSelectedDayStyle = CssStyle.base {
    val colors = colorMode.webColors()
    Modifier
        .backgroundColor(colors.buttonActive)
        .color(colors.onAction)
}

val WalletServiceChipStyle = CssStyle.base {
    val colors = colorMode.webColors()
    Modifier
        .padding(topBottom = 0.25.cssRem, leftRight = 0.5.cssRem)
        .borderRadius(0.5.cssRem)
        .border(1.px, LineStyle.Solid, colors.divider)
        .backgroundColor(colors.background)
}

val WalletActionStyle = CssStyle.base {
    Modifier
        .flexGrow(1)
        .display(DisplayStyle.Flex)
        .alignItems(AlignItems.Center)
        .justifyContent(JustifyContent.Center)
        .minHeight(2.5.cssRem)
        .borderRadius(0.75.cssRem)
        .fontWeight(FontWeight.SemiBold)
}

val WalletDeclineStyle = CssStyle.base {
    val colors = colorMode.webColors()
    Modifier
        .border(1.px, LineStyle.Solid, colors.divider)
        .color(colors.error)
}

val WalletApproveStyle = CssStyle.base {
    val colors = colorMode.webColors()
    Modifier
        .backgroundColor(colors.buttonActive)
        .color(colors.onAction)
}

val WalletRowStyle = CssStyle.base {
    Modifier
        .fillMaxWidth()
        .minHeight(3.cssRem)
        .alignItems(AlignItems.Center)
        .gap(0.75.cssRem)
        .borderBottom(1.px, LineStyle.Solid, ColorToken.Divider.resolve(colorMode.webColors()))
}

val WalletMenuStyle = CssStyle.base {
    Modifier
        .fillMaxWidth()
        .padding(topBottom = 0.5.cssRem)
        .borderRadius(0.5.cssRem)
        .backgroundColor(colorMode.webColors().elevated)
        .boxShadow(offsetY = 4.px, blurRadius = 12.px, color = rgba(0, 0, 0, MENU_SHADOW_ALPHA))
}

@Composable
fun FeatureWallet(features: List<ShowcaseFeature>, samples: FeatureSamples, modifier: Modifier) {
    var openIndex by remember { mutableStateOf(0) }
    Column(modifier.fillMaxWidth()) {
        features.forEachIndexed { index, feature ->
            WalletPass(
                feature,
                samples,
                isOpen = index == openIndex,
                position = WalletPassPosition(
                    isStacked = index > 0,
                    isLast =
                    index == features.lastIndex,
                ),
            ) {
                openIndex = index
            }
        }
    }
}

@Composable
private fun WalletPass(
    feature: ShowcaseFeature,
    samples: FeatureSamples,
    isOpen: Boolean,
    position: WalletPassPosition,
    onOpen: () -> Unit,
) {
    val stacked = if (position.isStacked) StackedWalletPassStyle.toModifier() else Modifier
    Column(
        WalletPassStyle
            .toModifier()
            .then(stacked),
    ) {
        H3(
            Modifier
                .fillMaxWidth()
                .margin(0.px)
                .toAttrs(),
        ) {
            Button(
                WalletPassButtonStyle
                    .toModifier()
                    .attrsModifier { attr("aria-expanded", isOpen.toString()) }
                    .toAttrs { onClick { onOpen() } },
            ) {
                TintedIcon(feature.icon, ColorToken.ActionText)
                Text(feature.title.localized())
            }
        }
        WalletPassReveal(isOpen) {
            WalletPassBody(feature, samples, position.isLast)
        }
    }
}

@Composable
private fun WalletPassReveal(isOpen: Boolean, content: @Composable () -> Unit) {
    Box(
        WalletPassRevealStyle
            .toModifier()
            .opacity(if (isOpen) 1 else 0)
            .styleModifier { property("grid-template-rows", if (isOpen) "1fr" else "0fr") }
            .then(if (isOpen) Modifier else Modifier.attrsModifier { attr("inert", "") }),
    ) {
        Column(WalletPassClipStyle.toModifier()) {
            content()
        }
    }
}

@Composable
private fun WalletPassBody(feature: ShowcaseFeature, samples: FeatureSamples, isLast: Boolean) {
    val bottom = if (isLast) 1.25.cssRem else 2.375.cssRem
    Column(
        WalletPassBodyStyle
            .toModifier()
            .padding(left = 1.125.cssRem, right = 1.125.cssRem, bottom = bottom),
    ) {
        TextBlock(
            feature.description,
            BodyLargeTextStyle
                .toModifier()
                .secondary(),
        )
        Column(
            WalletScreenStyle
                .toModifier()
                .attrsModifier { attr("aria-hidden", "true") },
        ) {
            FeaturePreviewContent(feature.preview, samples)
        }
    }
}

@Composable
private fun FeaturePreviewContent(preview: FeaturePreview, samples: FeatureSamples) {
    when (preview) {
        FeaturePreview.APPOINTMENTS -> AppointmentsPreview(samples)
        FeaturePreview.REQUESTS -> RequestPreview(samples.request)
        FeaturePreview.CLIENTS -> NameRows(samples.clients)
        FeaturePreview.SERVICES -> ServicesPreview(samples)
        FeaturePreview.TEAM -> TeamPreview(samples.team)
        FeaturePreview.BUSINESSES -> BusinessesPreview(samples)
    }
}

@Composable
private fun AppointmentsPreview(samples: FeatureSamples) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(bottom = 0.5.cssRem)
            .borderBottom(1.px, LineStyle.Solid, ColorToken.Divider.themed),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        samples.week.forEach { day ->
            DateCell(day, isSelected = day == samples.selectedDay)
        }
    }
    samples.appointments.forEach { appointment ->
        Row(
            WalletCardStyle
                .toModifier()
                .gap(1.cssRem)
                .padding(topBottom = 0.5.cssRem, leftRight = 1.cssRem),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Span(
                Modifier
                    .fontSize(1.375.cssRem)
                    .fontWeight(FontWeight.Medium)
                    .toAttrs(),
            ) { Text(timeFormat.format(appointment.time)) }
            Column(
                Modifier
                    .flexGrow(1)
                    .minWidth(0.px),
            ) {
                PersonName(appointment.client, TitleMediumTextStyle.toModifier())
                TextBlock(
                    appointment.service.name.desc(),
                    BodyMediumTextStyle
                        .toModifier()
                        .secondary(),
                )
            }
            PriceText(appointment.service.price)
        }
    }
}

@Composable
private fun DateCell(day: LocalDate, isSelected: Boolean) {
    val selected = if (isSelected) WalletSelectedDayStyle.toModifier() else Modifier
    Column(
        Modifier.gap(0.25.cssRem),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Span(LabelSmallTextStyle.toModifier().toAttrs()) {
            Text(weekdayFormat.format(day))
        }
        Box(
            Modifier
                .size(1.875.cssRem)
                .borderRadius(50.percent)
                .fontSize(0.875.cssRem)
                .fontWeight(FontWeight.SemiBold)
                .then(selected),
            contentAlignment = Alignment.Center,
        ) {
            Text(day.day.toString())
        }
    }
}

@Composable
private fun RequestPreview(request: SampleRequest) {
    Column(
        WalletCardStyle
            .toModifier()
            .gap(0.75.cssRem)
            .padding(1.cssRem),
    ) {
        Row(Modifier.gap(0.75.cssRem), verticalAlignment = Alignment.CenterVertically) {
            InitialsAvatar(request.client.initials())
            Column(Modifier.minWidth(0.px)) {
                PersonName(
                    request.client,
                    TitleMediumTextStyle.toModifier(),
                )
                Row(Modifier.gap(0.25.cssRem), verticalAlignment = Alignment.CenterVertically) {
                    TintedIcon(
                        SiteRes.images.material_calendar_today,
                        ColorToken.SecondaryText,
                        Modifier.size(0.875.cssRem),
                    )
                    TextBlock(
                        scheduleFormat.format(request.start).desc(),
                        BodyMediumTextStyle
                            .toModifier()
                            .secondary(),
                    )
                }
            }
        }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Span(
                WalletServiceChipStyle
                    .toModifier()
                    .then(LabelMediumTextStyle.toModifier())
                    .secondary()
                    .toAttrs(),
            ) { Text(request.service.name.desc().localized()) }
            Spacer()
            PriceText(request.service.price)
        }
        Row(
            Modifier
                .fillMaxWidth()
                .gap(0.5.cssRem),
        ) {
            RequestAction(
                DesignSystem.strings.action_decline.desc(),
                WalletDeclineStyle.toModifier(),
            )
            RequestAction(
                DesignSystem.strings.action_approve.desc(),
                WalletApproveStyle.toModifier(),
            )
        }
    }
}

@Composable
private fun RequestAction(text: StringDesc, look: Modifier) {
    Span(
        WalletActionStyle
            .toModifier()
            .then(look)
            .toAttrs(),
    ) { Text(text.localized()) }
}

@Composable
private fun ServicesPreview(samples: FeatureSamples) {
    samples.serviceGroups.forEach { group ->
        Header(group.name.desc(), HeaderModifier)
        group.services.forEach { service ->
            NameRow { TextBlock(service.name.desc(), BodyLargeTextStyle.toModifier()) }
        }
    }
}

@Composable
private fun TeamPreview(team: List<ClientDemoPerson>) {
    team.forEach { person ->
        Header(person.name.desc().localized().take(1).desc(), HeaderModifier)
        NameRow { PersonName(person, BodyLargeTextStyle.toModifier()) }
    }
}

@Composable
private fun NameRows(people: List<ClientDemoPerson>) {
    people.forEach { person ->
        NameRow { PersonName(person, BodyLargeTextStyle.toModifier()) }
    }
}

@Composable
private fun BusinessesPreview(samples: FeatureSamples) {
    Column(WalletMenuStyle.toModifier()) {
        samples.businesses.forEachIndexed { index, business ->
            MenuItem(
                business.desc(),
                trailing = if (index ==
                    0
                ) {
                    DesignSystem.images.material_check
                } else {
                    null
                },
            )
        }
        MenuItem(samples.createBusiness.desc(), leading = DesignSystem.images.material_add)
        MenuItem(samples.joinBusiness.desc(), leading = SiteRes.images.material_person_add)
    }
}

@Composable
private fun MenuItem(
    text: StringDesc,
    leading: ImageResource? = null,
    trailing: ImageResource? = null,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .minHeight(3.cssRem)
            .gap(0.75.cssRem)
            .padding(leftRight = 1.cssRem),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        leading?.let { TintedIcon(it, ColorToken.PrimaryText) }
        TextBlock(text, BodyLargeTextStyle.toModifier())
        Spacer()
        trailing?.let { TintedIcon(it, ColorToken.PrimaryText) }
    }
}

@Composable
private fun NameRow(content: @Composable () -> Unit) {
    Row(WalletRowStyle.toModifier(), verticalAlignment = Alignment.CenterVertically) {
        content()
    }
}

@Composable
private fun PersonName(person: ClientDemoPerson, modifier: Modifier) {
    TextBlock(person.fullName().desc(), modifier)
}

@Composable
private fun PriceText(price: ClientDemoPrice) {
    Span(
        Modifier
            .fontSize(0.875.cssRem)
            .fontWeight(FontWeight.SemiBold)
            .toAttrs(),
    ) { Text(price.formatted(WebLocalization.language).localized()) }
}

@Composable
private fun ClientDemoPerson.fullName(): String {
    return listOf(name.desc().localized(), lastName.desc().localized()).joinToString(" ")
}

@Composable
private fun ClientDemoPerson.initials(): String {
    return name.desc().localized().take(1) + lastName.desc().localized().take(1)
}
