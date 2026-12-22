package build_src

import build_src.web.CopyMokoStaticFilesTask
import build_src.web.GenerateWebStringsTask
import build_src.web.VersionKobwebScriptTask
import com.varabyte.kobweb.gradle.application.extensions.app
import com.varabyte.kobweb.gradle.application.extensions.index
import com.varabyte.kobweb.gradle.core.extensions.KobwebBlock
import org.gradle.api.Plugin
import org.gradle.api.Project

class WebAppConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        registerWebStrings(target)
        registerMokoStaticFiles(target)
        target.pluginManager.withPlugin(KOBWEB_APPLICATION) {
            deferScript(target)
            versionExportedScript(target)
            addCacheControl(target)
        }
    }

    private fun registerWebStrings(target: Project) {
        target.tasks.register("generateWebStrings", GenerateWebStringsTask::class.java) {
            group = "build"
            description =
                "Merges the moko strings of every module into one JSON per language for the web app"
            dependsOn(MOKO_GENERATE_TASK)
            dependencies.from(target.configurations.named(RUNTIME_CLASSPATH))
            ownLocalization.from(target.layout.buildDirectory.dir(MOKO_LOCALIZATION))
            packageName.set(target.provider { target.group.toString() })
            outputDirectory.set(target.layout.buildDirectory.dir("generated/webStrings/kotlin"))
        }
    }

    private fun registerMokoStaticFiles(target: Project) {
        target.tasks.register("copyMokoStaticFiles", CopyMokoStaticFilesTask::class.java) {
            group = "build"
            description =
                "Copies the moko images and files of every module into the served resources"
            dependsOn(MOKO_GENERATE_TASK)
            dependencies.from(target.configurations.named(RUNTIME_CLASSPATH))
            ownResources.set(target.layout.buildDirectory.dir(MOKO_RESOURCES))
            folders.set(listOf("images", "files"))
            servedPath.set("moko")
            outputDirectory.set(
                target.layout.buildDirectory.dir("generated/mokoStaticFiles/resources"),
            )
        }
    }

    private fun deferScript(target: Project) {
        val app = target.extensions.getByType(KobwebBlock::class.java).app
        app.index.scriptAttributes.put("defer", "")
    }

    private fun versionExportedScript(target: Project) {
        val version = target.tasks.register(
            "versionKobwebScript",
            VersionKobwebScriptTask::class.java,
        ) {
            group = "kobweb"
            description = "Adds the bundle's content hash to the script URL of every exported page"
            siteDirectory.set(target.layout.projectDirectory.dir(".kobweb/site"))
            scriptName.set("${target.name}.js")
        }
        target.tasks.matching { it.name == KOBWEB_EXPORT }.configureEach {
            finalizedBy(version, SYNC_SERVER_PLUGINS)
        }
    }

    private fun addCacheControl(target: Project) {
        target.dependencies.add(
            SERVER_PLUGIN_CONFIGURATION,
            target.dependencies.project(mapOf("path" to CACHE_CONTROL)),
        )
    }

    private companion object {
        const val KOBWEB_APPLICATION = "com.varabyte.kobweb.application"
        const val KOBWEB_EXPORT = "kobwebExport"
        const val SYNC_SERVER_PLUGINS = "kobwebSyncServerPluginJars"
        const val SERVER_PLUGIN_CONFIGURATION = "kobwebServerPlugin"
        const val CACHE_CONTROL = ":site:cachecontrol"
        const val RUNTIME_CLASSPATH = "jsRuntimeClasspath"
        const val MOKO_GENERATE_TASK = "generateMRjsMain"
        const val MOKO_RESOURCES = "generated/moko-resources/jsMain/res"
        const val MOKO_LOCALIZATION = "$MOKO_RESOURCES/localization"
    }
}
