package build_src

import build_src.site.DesignSystemColors
import build_src.site.GenerateSiteBuildConfigTask
import build_src.site.GenerateSitemapTask
import build_src.site.GenerateWebManifestTask
import build_src.site.LegalVersionPaths
import build_src.site.MokoStrings
import build_src.site.SiteExtension
import build_src.site.SiteHead
import build_src.site.SitePages
import com.varabyte.kobweb.gradle.application.extensions.app
import com.varabyte.kobweb.gradle.application.extensions.export
import com.varabyte.kobweb.gradle.application.extensions.index
import com.varabyte.kobweb.gradle.core.extensions.KobwebBlock
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.provider.Provider

class SiteConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        applySitePlugins(target)
        val site = target.extensions.create("site", SiteExtension::class.java)
        val strings = MokoStrings.read(target.file(BASE_STRINGS))
        val colors = DesignSystemColors.read(target.rootDir)
        val versionedPaths = LegalVersionPaths.read(target.file(LEGAL_DIRECTORY))
        val dynamicPaths = site.guidePaths.map { versionedPaths + it }
        configureWebManifest(target, strings, colors)
        configureBuildConfig(target, site)
        configureSitemap(target, site, dynamicPaths)
        target.pluginManager.withPlugin(KOBWEB_APPLICATION) {
            target.afterEvaluate {
                configureKobweb(target, site, strings, colors, dynamicPaths.get())
            }
        }
    }

    private fun applySitePlugins(target: Project) {
        with(target.pluginManager) {
            apply(SiteLegalTextsConventionPlugin::class.java)
            apply(SiteSecurityTxtConventionPlugin::class.java)
            apply(SiteWebManifestConventionPlugin::class.java)
            apply(SiteSitemapConventionPlugin::class.java)
            apply(SiteBuildConfigConventionPlugin::class.java)
            apply(SiteLicensesConventionPlugin::class.java)
        }
    }

    private fun configureWebManifest(
        target: Project,
        strings: MokoStrings,
        colors: DesignSystemColors,
    ) {
        target.tasks.named("generateWebManifest", GenerateWebManifestTask::class.java) {
            manifestName.set(strings.value(SITE_NAME))
            manifestDescription.set(strings.value(SITE_DESCRIPTION))
            themeColor.set(colors.opaque(LIGHT_BACKGROUND))
            backgroundColor.set(colors.opaque(LIGHT_BACKGROUND))
        }
    }

    private fun configureBuildConfig(target: Project, site: SiteExtension) {
        target.tasks.named("generateSiteBuildConfig", GenerateSiteBuildConfigTask::class.java) {
            origin.set(site.origin)
            pagePaths.set(site.pagePaths)
            guidePaths.set(site.guidePaths)
            screenshotsDirectory.set(target.layout.projectDirectory.dir(SCREENSHOTS_DIRECTORY))
            languages.set(
                site.defaultLanguage.zip(site.otherLanguages) { default, others ->
                    listOf(default) +
                        others
                },
            )
        }
    }

    private fun configureSitemap(
        target: Project,
        site: SiteExtension,
        dynamicPaths: Provider<List<String>>,
    ) {
        target.tasks.named("generateSitemap", GenerateSitemapTask::class.java) {
            origin.set(site.origin)
            pagePaths.set(site.pagePaths)
            versionedPaths.set(dynamicPaths)
            defaultLanguage.set(site.defaultLanguage)
            otherLanguages.set(site.otherLanguages)
        }
    }

    private fun configureKobweb(
        target: Project,
        site: SiteExtension,
        strings: MokoStrings,
        colors: DesignSystemColors,
        dynamicPaths: List<String>,
    ) {
        val app = target.extensions.getByType(KobwebBlock::class.java).app
        val head = SiteHead(
            name = strings.value(SITE_NAME),
            origin = site.origin.get(),
            lightBackground = colors.opaque(LIGHT_BACKGROUND),
            darkBackground = colors.opaque(DARK_BACKGROUND),
        )
        app.index.faviconPath.set("")
        app.index.head.add { with(head) { render() } }
        app.export.suppressLayoutWarning.set(true)
        sitePages(site, dynamicPaths).extraExportRoutes().forEach { app.export.addExtraRoute(it) }
    }

    private fun sitePages(site: SiteExtension, dynamicPaths: List<String>): SitePages {
        return SitePages(
            pagePaths = site.pagePaths.get(),
            versionedPaths = dynamicPaths,
            defaultLanguage = site.defaultLanguage.get(),
            otherLanguages = site.otherLanguages.get(),
        )
    }

    private companion object {
        const val KOBWEB_APPLICATION = "com.varabyte.kobweb.application"
        const val BASE_STRINGS = "src/commonMain/moko-resources/base/strings.xml"
        const val LEGAL_DIRECTORY = "legal"
        const val SCREENSHOTS_DIRECTORY = "src/jsMain/resources/public/screenshots"
        const val SITE_NAME = "site_app_name"
        const val SITE_DESCRIPTION = "site_description"
        const val LIGHT_BACKGROUND = "lightBackground"
        const val DARK_BACKGROUND = "darkBackground"
    }
}
