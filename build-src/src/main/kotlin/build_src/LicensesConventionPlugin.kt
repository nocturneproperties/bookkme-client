package build_src

import build_src.constants.ProductFlavour
import build_src.licenses.ExportNpmLicensesTask
import build_src.licenses.ExportSourceLicensesTask
import build_src.licenses.OpenSourceLicenseReports
import build_src.licenses.OpenSourceLicensesExtension
import com.mikepenz.aboutlibraries.plugin.AboutLibrariesExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.artifacts.Configuration
import org.gradle.api.attributes.Attribute
import org.gradle.api.attributes.AttributeContainer
import org.gradle.api.tasks.TaskProvider
import org.gradle.kotlin.dsl.register
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension
import org.jetbrains.kotlin.gradle.plugin.mpp.KotlinNativeTarget
import org.jetbrains.kotlin.gradle.targets.js.ir.KotlinJsIrTarget

class LicensesConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        val extension =
            target.extensions.create("openSourceLicenses", OpenSourceLicensesExtension::class.java)
        target.pluginManager.apply(ABOUT_LIBRARIES)
        val aboutLibraries = target.extensions.getByType(AboutLibrariesExtension::class.java)
        val elements = OpenSourceLicenseReports.consumable(target)
        configureAboutLibraries(target, aboutLibraries, elements)
        publishSources(target, extension, elements)
        target.pluginManager.withPlugin(ANDROID_APPLICATION) {
            aboutLibraries.export.variant.set(ProductFlavour.PROD.title + RELEASE)
        }
        target.pluginManager.withPlugin(KOTLIN_MULTIPLATFORM) {
            val kotlin = target.extensions.getByType(KotlinMultiplatformExtension::class.java)
            configureKotlinTargets(target, kotlin, aboutLibraries, elements)
        }
    }

    private fun configureAboutLibraries(
        target: Project,
        aboutLibraries: AboutLibrariesExtension,
        elements: Configuration,
    ) {
        val overrides = target.layout.projectDirectory.dir(OVERRIDES)
        if (overrides.asFile.isDirectory) aboutLibraries.collect.configPath.set(overrides)
        val report = target.layout.buildDirectory.file("$OUTPUT/libraries.json")
        aboutLibraries.export.outputFile.set(report)
        elements.outgoing.artifact(report) { builtBy(EXPORT_LIBRARY_DEFINITIONS) }
    }

    private fun publishSources(
        target: Project,
        extension: OpenSourceLicensesExtension,
        elements: Configuration,
    ) {
        val export = target.tasks.register<ExportSourceLicensesTask>("exportSourceLicenses") {
            group = GROUP
            description = "Reads the licences of the Swift packages and downloaded runtimes"
            swiftPackages.set(extension.swiftPackages)
            sources.set(extension.sources)
            outputFile.set(target.layout.buildDirectory.file("$OUTPUT/sources.json"))
        }
        target.afterEvaluate {
            if (extension.swiftPackages.isPresent || extension.sources.get().isNotEmpty()) {
                elements.outgoing.artifact(export.flatMap { it.outputFile })
            }
        }
    }

    private fun configureKotlinTargets(
        target: Project,
        kotlin: KotlinMultiplatformExtension,
        aboutLibraries: AboutLibrariesExtension,
        elements: Configuration,
    ) {
        kotlin.targets.withType(KotlinNativeTarget::class.java).named { it == IOS_TARGET }
            .configureEach {
                registerNativeClasspath(target)
                aboutLibraries.export.variant.set(IOS_TARGET + NATIVE_VARIANT)
            }
        kotlin.targets.withType(KotlinJsIrTarget::class.java).configureEach {
            aboutLibraries.export.variant.set(name)
            elements.outgoing.artifact(registerNpmExport(target, this).flatMap { it.outputFile })
        }
    }

    private fun registerNativeClasspath(target: Project) {
        val klibraries = target.configurations.named("${IOS_TARGET}CompileKlibraries")
        target.configurations.register("$IOS_TARGET${NATIVE_VARIANT}RuntimeClasspath") {
            isCanBeConsumed = false
            isCanBeResolved = true
            isVisible = false
            extendsFrom(klibraries.get())
            val source = klibraries.get().attributes
            source.keySet().forEach { key -> attributes.copy(key, source) }
        }
    }

    @Suppress("UNCHECKED_CAST")
    private fun AttributeContainer.copy(key: Attribute<*>, source: AttributeContainer) {
        attribute(key as Attribute<Any>, checkNotNull(source.getAttribute(key)))
    }

    private fun registerNpmExport(
        target: Project,
        jsTarget: KotlinJsIrTarget,
    ): TaskProvider<ExportNpmLicensesTask> {
        val npmProject = target.rootProject.layout.buildDirectory.dir("js")
        val manifest = jsTarget.outputModuleName.zip(npmProject) { module, directory ->
            directory.file("packages/$module/package.json")
        }
        return target.tasks.register<ExportNpmLicensesTask>("exportNpmLicenses") {
            group = GROUP
            description = "Reads the licences of the npm packages bundled into the app"
            dependsOn(":$KOTLIN_NPM_INSTALL")
            packageJson.set(manifest)
            nodeModules.set(npmProject.map { it.dir("node_modules") })
            outputFile.set(target.layout.buildDirectory.file("$OUTPUT/npm.json"))
        }
    }

    private companion object {
        const val ABOUT_LIBRARIES = "com.mikepenz.aboutlibraries.plugin"
        const val ANDROID_APPLICATION = "com.android.application"
        const val KOTLIN_MULTIPLATFORM = "org.jetbrains.kotlin.multiplatform"
        const val EXPORT_LIBRARY_DEFINITIONS = "exportLibraryDefinitions"
        const val KOTLIN_NPM_INSTALL = "kotlinNpmInstall"
        const val RELEASE = "Release"
        const val IOS_TARGET = "iosArm64"
        const val NATIVE_VARIANT = "Licenses"
        const val OVERRIDES = "aboutlibraries"
        const val OUTPUT = "licenses"
        const val GROUP = "licenses"
    }
}
