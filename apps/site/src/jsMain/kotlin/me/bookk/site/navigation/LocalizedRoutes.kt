package me.bookk.site.navigation

import androidx.compose.runtime.Composable
import com.varabyte.kobweb.core.AppGlobals
import com.varabyte.kobweb.core.init.InitKobweb
import com.varabyte.kobweb.core.init.InitKobwebContext
import com.varabyte.kobweb.core.isExporting
import com.varabyte.kobweb.navigation.InitRouteMethod
import com.varabyte.kobweb.navigation.Router
import me.bookk.designsystem.resources.AppLanguage
import me.bookk.designsystem.resources.WebLocalization
import me.bookk.site.guides.GUIDES_LAYOUT_ID
import me.bookk.site.guides.GuideAudience
import me.bookk.site.layout.PAGE_LAYOUT_ID
import me.bookk.site.legal.LegalDocument
import me.bookk.site.pages.ClientsPage
import me.bookk.site.pages.ContactPage
import me.bookk.site.pages.DpaPage
import me.bookk.site.pages.GuidesPage
import me.bookk.site.pages.HomePage
import me.bookk.site.pages.LicensesPage
import me.bookk.site.pages.PrivacyPage
import me.bookk.site.pages.TermsPage
import me.bookk.site.pages.dpa.DpaVersionPage
import me.bookk.site.pages.dpa.initDpaVersionPage
import me.bookk.site.pages.guides.ClientGuidesPage
import me.bookk.site.pages.guides.GuidePage
import me.bookk.site.pages.guides.chapters.ChapterPage
import me.bookk.site.pages.guides.chapters.initChapterPage
import me.bookk.site.pages.guides.clients.ClientGuidePage
import me.bookk.site.pages.guides.clients.chapters.ClientChapterPage
import me.bookk.site.pages.guides.clients.chapters.initClientChapterPage
import me.bookk.site.pages.guides.clients.initClientGuidePage
import me.bookk.site.pages.guides.initClientGuidesPage
import me.bookk.site.pages.guides.initGuidePage
import me.bookk.site.pages.initClientsPage
import me.bookk.site.pages.initContactPage
import me.bookk.site.pages.initDpaPage
import me.bookk.site.pages.initGuidesPage
import me.bookk.site.pages.initHomePage
import me.bookk.site.pages.initLicensesPage
import me.bookk.site.pages.initPrivacyPage
import me.bookk.site.pages.initTermsPage
import me.bookk.site.pages.privacy.PrivacyVersionPage
import me.bookk.site.pages.privacy.initPrivacyVersionPage
import me.bookk.site.pages.terms.TermsVersionPage
import me.bookk.site.pages.terms.initTermsVersionPage

private class LocalizedPage(
    val route: String,
    val initRoute: InitRouteMethod,
    val layoutId: String = PAGE_LAYOUT_ID,
    val content: @Composable () -> Unit,
)

private val localizedPages = listOf(
    LocalizedPage(SiteNavigation.HOME_PATH, ::initHomePage) { HomePage() },
    LocalizedPage(SiteNavigation.CLIENTS_PATH, ::initClientsPage) { ClientsPage() },
    LocalizedPage(SiteNavigation.GUIDES_PATH, ::initGuidesPage, GUIDES_LAYOUT_ID) { GuidesPage() },
    LocalizedPage(SiteNavigation.CONTACT_PATH, ::initContactPage) { ContactPage() },
    LocalizedPage(LegalDocument.PRIVACY_POLICY.path, ::initPrivacyPage) { PrivacyPage() },
    LocalizedPage(LegalDocument.PRIVACY_POLICY.versionRoute, ::initPrivacyVersionPage) {
        PrivacyVersionPage()
    },
    LocalizedPage(LegalDocument.TERMS_OF_SERVICE.path, ::initTermsPage) { TermsPage() },
    LocalizedPage(LegalDocument.TERMS_OF_SERVICE.versionRoute, ::initTermsVersionPage) {
        TermsVersionPage()
    },
    LocalizedPage(LegalDocument.DATA_PROCESSING_AGREEMENT.path, ::initDpaPage) { DpaPage() },
    LocalizedPage(LegalDocument.DATA_PROCESSING_AGREEMENT.versionRoute, ::initDpaVersionPage) {
        DpaVersionPage()
    },
    LocalizedPage(SiteNavigation.LICENSES_PATH, ::initLicensesPage) { LicensesPage() },
    LocalizedPage(GuideAudience.CLIENTS.path, ::initClientGuidesPage, GUIDES_LAYOUT_ID) {
        ClientGuidesPage()
    },
    LocalizedPage("${GuideAudience.BUSINESS.path}/{guide}", ::initGuidePage, GUIDES_LAYOUT_ID) {
        GuidePage()
    },
    LocalizedPage(
        "${GuideAudience.CLIENTS.path}/{guide}",
        ::initClientGuidePage,
        GUIDES_LAYOUT_ID,
    ) {
        ClientGuidePage()
    },
    LocalizedPage(
        "${GuideAudience.BUSINESS.path}/chapters/{chapter}",
        ::initChapterPage,
        GUIDES_LAYOUT_ID,
    ) {
        ChapterPage()
    },
    LocalizedPage(
        "${GuideAudience.CLIENTS.path}/chapters/{chapter}",
        ::initClientChapterPage,
        GUIDES_LAYOUT_ID,
    ) {
        ClientChapterPage()
    },
)

private val LegalDocument.versionRoute: String
    get() = "$path/{version}"

internal val localizedPageRoutes: List<String>
    get() = localizedPages.map { it.route }

@InitKobweb
fun initLocalizedRoutes(ctx: InitKobwebContext) {
    AppLanguage.siteLanguages
        .filter { it != AppLanguage.DEFAULT }
        .forEach { ctx.router.registerPages(it) }
    ctx.router.addRouteInterceptor {
        path = LanguageRedirect.target(path, preferredLanguage())
    }
}

private fun Router.registerPages(language: AppLanguage) {
    localizedPages.forEach { page ->
        register(language.localize(page.route), page.layoutId, page.initRoute) { page.content() }
    }
}

internal fun preferredLanguage(): AppLanguage {
    if (AppGlobals.isExporting) return AppLanguage.DEFAULT
    return WebLocalization.preferredLanguage(AppLanguage.siteLanguages)
}
