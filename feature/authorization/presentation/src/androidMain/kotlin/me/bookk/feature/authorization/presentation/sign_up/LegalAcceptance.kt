package me.bookk.feature.authorization.presentation.sign_up

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.icerock.moko.resources.compose.localized
import me.bookk.designsystem.components.CheckBox
import me.bookk.designsystem.components.StateTextButton
import me.bookk.designsystem.theme.color.LocalColors
import me.bookk.feature.authorization.presentation.sign_up.state.LegalAcceptanceState

@Composable
internal fun LegalAcceptance(state: LegalAcceptanceState) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        CheckBox(
            state.legalAcceptance,
            text = legalAcceptanceText(state),
            textColor = LocalColors.current.secondaryText,
            textSize = 12.sp,
            textLineHeight = 16.sp,
        )
        if (state.reloadLegalDocuments.isVisible) {
            StateTextButton(state.reloadLegalDocuments)
        }
    }
}

@Composable
private fun legalAcceptanceText(state: LegalAcceptanceState): AnnotatedString {
    val text = state.legalAcceptance.text.localized()
    val links = state.legalDocuments?.links.orEmpty()
        .map { it to it.linkText.localized() }
    val linkColor = LocalColors.current.actionText
    return buildAnnotatedString {
        append(text)
        links.forEach { (document, linkText) ->
            val linkStart = text.indexOf(linkText)
            if (linkStart >= 0 && linkText.isNotEmpty()) {
                addLink(
                    LinkAnnotation.Url(
                        url = document.linkUrl,
                        styles = TextLinkStyles(
                            style = SpanStyle(
                                color = linkColor,
                                textDecoration = TextDecoration.Underline,
                            ),
                        ),
                        linkInteractionListener = { document.onLinkClick?.invoke() },
                    ),
                    start = linkStart,
                    end = linkStart + linkText.length,
                )
            }
        }
    }
}
