package me.bookk.designsystem

import android.content.Context
import android.graphics.BitmapFactory
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.fromHtml
import androidx.compose.ui.text.style.TextDecoration
import dev.icerock.moko.resources.ColorResource
import dev.icerock.moko.resources.ImageResource
import dev.icerock.moko.resources.compose.localized
import dev.icerock.moko.resources.compose.painterResource
import dev.icerock.moko.resources.desc.StringDesc
import dev.icerock.moko.resources.desc.image.ImageDesc
import dev.icerock.moko.resources.desc.image.ImageDescResource
import me.bookk.core.Logger
import me.bookk.designsystem.resources.icon.SystemImageDesc
import me.bookk.designsystem.resources.icon.imageVector
import me.bookk.designsystem.resources.image.BytesImageDesc
import me.bookk.designsystem.theme.color.LocalColors
import me.bookk.designsystem.uistate.ValidationState

private val logger = Logger.create("DesignSystemExtensions")

@Composable
fun ColorResource.get(): Color {
    // If recreate context is off
    LocalConfiguration.current
    val context: Context = LocalContext.current
    return Color(getColor(context))
}

@Composable
fun ImageResource.painter(): Painter {
    return painterResource(this)
}

@Composable
fun ImageDesc.painter(): Painter {
    return when (this) {
        is SystemImageDesc -> rememberVectorPainter(icon.imageVector)
        is ImageDescResource -> painterResource(resource)
        is BytesImageDesc -> remember(this) { bitmapPainter() }
        else -> throw IllegalArgumentException("Unsupported image description: $this")
    }
}

private fun BytesImageDesc.bitmapPainter(): Painter {
    val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
        ?: return ColorPainter(Color.Transparent)
    return BitmapPainter(bitmap.asImageBitmap())
}

@Composable
fun StringDesc.html(): AnnotatedString {
    val uriHandler = if (!LocalInspectionMode.current) {
        LocalUriHandler.current
    } else {
        null
    }
    return AnnotatedString.fromHtml(
        htmlString = localized(),
        linkStyles = TextLinkStyles(
            style = SpanStyle(
                color = LocalColors.current.actionText,
                fontWeight = FontWeight.Medium,
                textDecoration = TextDecoration.Underline,
            ),
        ),
        linkInteractionListener = { annotation ->
            when (annotation) {
                is LinkAnnotation.Url -> {
                    runCatching {
                        uriHandler?.openUri(annotation.url)
                    }.getOrElse {
                        logger.e("Failed to open url: ${annotation.url}", it)
                    }
                }
            }
        },
    )
}

val ValidationState.color: Color
    @Composable
    get() = when (this) {
        ValidationState.ERROR -> LocalColors.current.error
        ValidationState.WARNING -> LocalColors.current.error
        ValidationState.DEFAULT -> LocalColors.current.secondaryText
    }
