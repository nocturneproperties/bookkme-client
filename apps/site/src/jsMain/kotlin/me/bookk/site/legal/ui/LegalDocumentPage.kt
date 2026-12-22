package me.bookk.site.legal.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.varabyte.kobweb.core.data.add
import com.varabyte.kobweb.core.init.InitRouteContext
import com.varabyte.kobweb.core.rememberPageContext
import dev.icerock.moko.resources.desc.desc
import me.bookk.designsystem.resources.AppLanguage
import me.bookk.designsystem.resources.WebLocalization
import me.bookk.site.layout.NotFoundMessage
import me.bookk.site.layout.PageLayoutData
import me.bookk.site.legal.LegalDocument
import me.bookk.site.legal.LegalDocuments
import me.bookk.site.legal.LegalPageRequest
import me.bookk.site.legal.LegalPages
import kotlin.time.Clock

private const val VERSION_PARAM = "version"

fun InitRouteContext.addLegalPageData(document: LegalDocument) {
    val language = AppLanguage.fromPath(route.path) ?: AppLanguage.DEFAULT
    val isPublished = LegalPages.isPublished(
        LegalDocuments.history(document),
        LegalPageRequest(route.dynamicParams[VERSION_PARAM]),
        language,
        Clock.System.now(),
    )
    if (isPublished) {
        data.add(PageLayoutData(document.title.desc(), document.description.desc()))
    } else {
        data.add(PageLayoutData.notFound())
    }
}

@Composable
fun LegalDocumentPage(document: LegalDocument) {
    val version = rememberPageContext().route.dynamicParams[VERSION_PARAM]
    val language = WebLocalization.language
    val history = LegalDocuments.history(document)
    val request = LegalPageRequest(version)
    val url = remember(document, version, language) {
        LegalPages.textUrl(history, request, language, Clock.System.now())
    }
    if (url == null) {
        NotFoundMessage()
    } else {
        LegalText(url) { markdown ->
            val page = remember(url, markdown) {
                LegalPages.build(history, request, language, Clock.System.now(), markdown)
            }
            if (page == null) {
                NotFoundMessage()
            } else {
                LegalDocumentContent(page)
            }
        }
    }
}
