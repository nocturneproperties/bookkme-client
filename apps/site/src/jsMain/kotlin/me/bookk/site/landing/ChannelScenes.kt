package me.bookk.site.landing

import androidx.compose.runtime.Composable
import com.varabyte.kobweb.compose.css.FontWeight
import com.varabyte.kobweb.compose.css.OverflowWrap
import com.varabyte.kobweb.compose.foundation.layout.Box
import com.varabyte.kobweb.compose.foundation.layout.Column
import com.varabyte.kobweb.compose.foundation.layout.ColumnScope
import com.varabyte.kobweb.compose.foundation.layout.Row
import com.varabyte.kobweb.compose.ui.Alignment
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.backgroundColor
import com.varabyte.kobweb.compose.ui.modifiers.borderBottom
import com.varabyte.kobweb.compose.ui.modifiers.borderRadius
import com.varabyte.kobweb.compose.ui.modifiers.boxShadow
import com.varabyte.kobweb.compose.ui.modifiers.fillMaxWidth
import com.varabyte.kobweb.compose.ui.modifiers.flexBasis
import com.varabyte.kobweb.compose.ui.modifiers.flexGrow
import com.varabyte.kobweb.compose.ui.modifiers.flexShrink
import com.varabyte.kobweb.compose.ui.modifiers.fontWeight
import com.varabyte.kobweb.compose.ui.modifiers.gap
import com.varabyte.kobweb.compose.ui.modifiers.height
import com.varabyte.kobweb.compose.ui.modifiers.margin
import com.varabyte.kobweb.compose.ui.modifiers.maxWidth
import com.varabyte.kobweb.compose.ui.modifiers.minWidth
import com.varabyte.kobweb.compose.ui.modifiers.overflowWrap
import com.varabyte.kobweb.compose.ui.modifiers.padding
import com.varabyte.kobweb.compose.ui.modifiers.size
import com.varabyte.kobweb.compose.ui.modifiers.width
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.base
import com.varabyte.kobweb.silk.style.toModifier
import dev.icerock.moko.resources.desc.StringDesc
import me.bookk.android.designsystem.resources.DesignSystem
import me.bookk.designsystem.components.IconTile
import me.bookk.designsystem.components.IconTileSize
import me.bookk.designsystem.components.SuccessMark
import me.bookk.designsystem.components.TextBlock
import me.bookk.designsystem.components.TintedIcon
import me.bookk.designsystem.resources.color.ColorToken
import me.bookk.designsystem.resources.localized
import me.bookk.designsystem.theme.BodyLargeTextStyle
import me.bookk.designsystem.theme.BodyMediumTextStyle
import me.bookk.designsystem.theme.HeadlineSmallTextStyle
import me.bookk.designsystem.theme.LabelSmallTextStyle
import me.bookk.designsystem.theme.SurfaceCardColor
import me.bookk.designsystem.theme.SurfaceInsetColor
import me.bookk.designsystem.theme.active
import me.bookk.designsystem.theme.resolve
import me.bookk.designsystem.theme.secondary
import me.bookk.designsystem.theme.webColors
import me.bookk.site.resources.SiteRes
import org.jetbrains.compose.web.css.LineStyle
import org.jetbrains.compose.web.css.cssRem
import org.jetbrains.compose.web.css.em
import org.jetbrains.compose.web.css.percent
import org.jetbrains.compose.web.css.px
import org.jetbrains.compose.web.css.rgba
import org.jetbrains.compose.web.dom.Span
import org.jetbrains.compose.web.dom.Text

enum class ChannelScene {
    INSTAGRAM,
    MINI_APP,
    SIGN_IN,
    BOT_CHAT,
    BROWSER_BOOKING,
    REQUEST_SENT,
    EMAIL,
}

class ChatSample(
    val title: StringDesc,
    val subtitle: StringDesc,
    val messages: List<StringDesc>,
)

class MiniAppSample(
    val closeLabel: StringDesc,
    val title: StringDesc,
    val subtitle: StringDesc,
    val greeting: StringDesc,
    val screenTitle: StringDesc,
    val serviceName: StringDesc,
    val serviceDuration: StringDesc,
)

class BusinessSample(
    val name: StringDesc,
    val bio: StringDesc,
    val linkPrefix: String,
    val linkName: StringDesc,
)

class SignInSample(
    val signedIn: StringDesc,
    val terms: StringDesc,
)

class RequestSample(
    val title: StringDesc,
    val details: StringDesc,
)

class EmailSample(
    val inbox: StringDesc,
    val sender: StringDesc,
    val subject: StringDesc,
    val body: StringDesc,
)

class ChannelSamples(
    val business: BusinessSample,
    val chat: ChatSample,
    val miniApp: MiniAppSample,
    val signIn: SignInSample,
    val request: RequestSample,
    val email: EmailSample,
)

private const val SHEET_SHADOW_ALPHA = 0.1

val SceneBarStyle = CssStyle.base {
    Modifier
        .fillMaxWidth()
        .gap(0.75.cssRem)
        .padding(topBottom = 0.75.cssRem, leftRight = 1.cssRem)
        .borderBottom(1.px, LineStyle.Solid, colorMode.webColors().divider)
}

val SceneBodyStyle = CssStyle.base {
    Modifier
        .fillMaxWidth()
        .flexGrow(1)
        .gap(0.625.cssRem)
        .padding(1.25.cssRem)
}

val SceneChatStyle = CssStyle.base {
    Modifier
        .fillMaxWidth()
        .flexGrow(1)
        .gap(0.5.cssRem)
        .padding(1.cssRem)
        .backgroundColor(SurfaceCardColor.value())
}

val SceneBubbleStyle = CssStyle.base {
    Modifier
        .maxWidth(85.percent)
        .padding(topBottom = 0.625.cssRem, leftRight = 0.875.cssRem)
        .borderRadius(1.cssRem, 1.cssRem, 1.cssRem, 0.25.cssRem)
        .backgroundColor(SurfaceInsetColor.value())
        .overflowWrap(OverflowWrap.Anywhere)
}

val SceneSheetStyle = CssStyle.base {
    Modifier
        .fillMaxWidth()
        .borderRadius(1.25.cssRem, 1.25.cssRem, 0.px, 0.px)
        .backgroundColor(SurfaceInsetColor.value())
        .boxShadow(
            offsetY = (-10).px,
            blurRadius = 30.px,
            color = rgba(0, 0, 0, SHEET_SHADOW_ALPHA),
        )
}

val SceneBarSideStyle = CssStyle.base {
    Modifier
        .flexGrow(1)
        .flexShrink(1)
        .flexBasis(0.px)
        .minWidth(0.px)
}

val SceneRowStyle = CssStyle.base {
    Modifier
        .fillMaxWidth()
        .gap(0.125.cssRem)
        .padding(topBottom = 0.75.cssRem, leftRight = 1.cssRem)
        .borderRadius(1.cssRem)
        .backgroundColor(SurfaceCardColor.value())
        .overflowWrap(OverflowWrap.Anywhere)
}

val SceneLinkStyle = CssStyle.base {
    Modifier
        .fillMaxWidth()
        .gap(0.5.cssRem)
        .padding(topBottom = 0.625.cssRem, leftRight = 0.875.cssRem)
        .borderRadius(0.75.cssRem)
        .backgroundColor(SurfaceCardColor.value())
        .overflowWrap(OverflowWrap.Anywhere)
}

val SceneFadedLineStyle = CssStyle.base {
    Modifier
        .height(0.75.cssRem)
        .borderRadius(0.375.cssRem)
        .backgroundColor(ColorToken.Divider.resolve(colorMode.webColors()))
}

@Composable
fun ChannelSceneContent(scene: ChannelScene, samples: ChannelSamples) {
    when (scene) {
        ChannelScene.INSTAGRAM -> InstagramScene(samples.business)
        ChannelScene.MINI_APP -> MiniAppScene(samples.business, samples.miniApp)
        ChannelScene.SIGN_IN -> SignInScene(samples.miniApp, samples.signIn)
        ChannelScene.BOT_CHAT -> BotChatScene(samples.chat)
        ChannelScene.BROWSER_BOOKING -> BrowserBookingScene(samples.business, samples.miniApp)
        ChannelScene.REQUEST_SENT -> RequestSentScene(samples.business, samples.request)
        ChannelScene.EMAIL -> EmailScene(samples.email)
    }
}

@Composable
private fun InstagramScene(business: BusinessSample) {
    Row(SceneBarStyle.toModifier(), verticalAlignment = Alignment.CenterVertically) {
        IconTile(DesignSystem.images.instagram, size = IconTileSize.SMALL)
        SemiboldText(business.name)
    }
    Column(SceneBodyStyle.toModifier()) {
        IconTile(SiteRes.images.material_storefront)
        TextBlock(
            business.name,
            HeadlineSmallTextStyle
                .toModifier()
                .fontWeight(FontWeight.Bold),
        )
        TextBlock(business.bio, BodyLargeTextStyle.toModifier())
        BookingLink(business)
    }
}

@Composable
private fun MiniAppScene(business: BusinessSample, miniApp: MiniAppSample) {
    Row(SceneBarStyle.toModifier(), verticalAlignment = Alignment.CenterVertically) {
        IconTile(SiteRes.images.material_storefront, size = IconTileSize.SMALL)
        SemiboldText(business.name)
    }
    Column(SceneChatStyle.toModifier()) {
        Box(SceneBubbleStyle.toModifier()) {
            LinkText(business, BodyMediumTextStyle.toModifier())
        }
    }
    Column(SceneSheetStyle.toModifier()) {
        MiniAppBar(miniApp)
        Column(SceneBodyStyle.toModifier()) {
            ServicePicker(miniApp.greeting, miniApp)
        }
    }
}

@Composable
private fun SignInScene(miniApp: MiniAppSample, signIn: SignInSample) {
    MiniAppBar(miniApp)
    Column(SceneBodyStyle.toModifier()) {
        IconTile(DesignSystem.images.telegram)
        TextBlock(
            miniApp.greeting,
            HeadlineSmallTextStyle
                .toModifier()
                .fontWeight(FontWeight.Bold),
        )
        TextBlock(
            signIn.signedIn,
            BodyLargeTextStyle
                .toModifier()
                .secondary(),
        )
        Row(
            SceneRowStyle
                .toModifier()
                .gap(0.625.cssRem)
                .margin(top = 0.5.cssRem),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TintedIcon(
                DesignSystem.images.material_check_circle,
                ColorToken.ActionText,
                Modifier.size(1.5.cssRem),
            )
            TextBlock(signIn.terms, BodyLargeTextStyle.toModifier())
        }
    }
}

@Composable
private fun BotChatScene(chat: ChatSample) {
    Row(SceneBarStyle.toModifier(), verticalAlignment = Alignment.CenterVertically) {
        IconTile(DesignSystem.images.telegram, size = IconTileSize.SMALL)
        Column {
            SemiboldText(chat.title)
            TextBlock(
                chat.subtitle,
                LabelSmallTextStyle
                    .toModifier()
                    .secondary(),
            )
        }
    }
    Column(SceneChatStyle.toModifier()) {
        chat.messages.forEach { message ->
            Box(SceneBubbleStyle.toModifier()) {
                TextBlock(message, BodyMediumTextStyle.toModifier())
            }
        }
    }
}

@Composable
private fun BrowserBookingScene(business: BusinessSample, miniApp: MiniAppSample) {
    AddressBar(business)
    Column(SceneBodyStyle.toModifier()) {
        ServicePicker(business.name, miniApp)
    }
}

@Composable
private fun RequestSentScene(business: BusinessSample, request: RequestSample) {
    AddressBar(business)
    Column(SceneBodyStyle.toModifier()) {
        SuccessMark()
        TextBlock(
            request.title,
            HeadlineSmallTextStyle
                .toModifier()
                .fontWeight(FontWeight.Bold),
        )
        Column(SceneRowStyle.toModifier()) {
            SemiboldText(business.name)
            TextBlock(
                request.details,
                BodyMediumTextStyle
                    .toModifier()
                    .secondary(),
            )
        }
    }
}

@Composable
private fun EmailScene(email: EmailSample) {
    Row(SceneBarStyle.toModifier(), verticalAlignment = Alignment.CenterVertically) {
        IconTile(DesignSystem.images.material_inbox, size = IconTileSize.SMALL)
        SemiboldText(email.inbox)
    }
    Column(SceneBodyStyle.toModifier()) {
        Column(SceneRowStyle.toModifier()) {
            SemiboldText(email.sender)
            TextBlock(
                email.subject,
                BodyMediumTextStyle
                    .toModifier()
                    .fontWeight(FontWeight.SemiBold)
                    .active(),
            )
            TextBlock(
                email.body,
                BodyMediumTextStyle
                    .toModifier()
                    .secondary(),
            )
        }
        FadedEmail()
        FadedEmail()
    }
}

@Composable
private fun FadedEmail() {
    Column(
        Modifier
            .fillMaxWidth()
            .gap(0.5.cssRem)
            .padding(topBottom = 0.75.cssRem, leftRight = 1.cssRem),
    ) {
        Box(SceneFadedLineStyle.toModifier().width(40.percent))
        Box(SceneFadedLineStyle.toModifier().width(75.percent))
    }
}

@Composable
private fun ColumnScope.ServicePicker(eyebrow: StringDesc, miniApp: MiniAppSample) {
    TextBlock(
        eyebrow,
        BodyMediumTextStyle
            .toModifier()
            .fontWeight(FontWeight.SemiBold)
            .active(),
    )
    TextBlock(
        miniApp.screenTitle,
        HeadlineSmallTextStyle
            .toModifier()
            .fontWeight(FontWeight.Bold),
    )
    Column(SceneRowStyle.toModifier()) {
        SemiboldText(miniApp.serviceName)
        TextBlock(
            miniApp.serviceDuration,
            BodyMediumTextStyle
                .toModifier()
                .secondary(),
        )
    }
}

@Composable
private fun MiniAppBar(miniApp: MiniAppSample) {
    Row(SceneBarStyle.toModifier(), verticalAlignment = Alignment.CenterVertically) {
        TextBlock(
            miniApp.closeLabel,
            BodyMediumTextStyle
                .toModifier()
                .then(SceneBarSideStyle.toModifier())
                .fontWeight(FontWeight.SemiBold)
                .active(),
        )
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            SemiboldText(miniApp.title)
            TextBlock(
                miniApp.subtitle,
                LabelSmallTextStyle
                    .toModifier()
                    .secondary(),
            )
        }
        Box(SceneBarSideStyle.toModifier())
    }
}

@Composable
private fun AddressBar(business: BusinessSample) {
    Row(SceneBarStyle.toModifier(), verticalAlignment = Alignment.CenterVertically) {
        Row(SceneLinkStyle.toModifier(), verticalAlignment = Alignment.CenterVertically) {
            TintedIcon(SiteRes.images.material_lock, ColorToken.SecondaryText, Modifier.size(1.em))
            LinkText(business, BodyMediumTextStyle.toModifier())
        }
    }
}

@Composable
private fun BookingLink(business: BusinessSample) {
    Row(
        SceneLinkStyle
            .toModifier()
            .margin(top = 0.5.cssRem),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TintedIcon(SiteRes.images.material_link, ColorToken.ActionText, Modifier.size(1.25.em))
        LinkText(business, BodyLargeTextStyle.toModifier())
    }
}

@Composable
private fun LinkText(business: BusinessSample, modifier: Modifier) {
    Span(modifier.toAttrs()) {
        Span(Modifier.secondary().toAttrs()) {
            Text(business.linkPrefix)
        }
        Span(
            Modifier
                .fontWeight(FontWeight.SemiBold)
                .active()
                .toAttrs(),
        ) {
            Text(business.linkName.localized())
        }
    }
}

@Composable
private fun SemiboldText(text: StringDesc) {
    TextBlock(
        text,
        BodyLargeTextStyle
            .toModifier()
            .fontWeight(FontWeight.SemiBold),
    )
}
