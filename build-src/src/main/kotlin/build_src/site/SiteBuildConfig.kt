package build_src.site

import org.gradle.api.DefaultTask
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.provider.ListProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.CacheableTask
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.InputDirectory
import org.gradle.api.tasks.OutputDirectory
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction
import java.io.File

object SiteBuildConfig {
    fun kotlin(
        origin: String,
        pagePaths: List<String>,
        guidePaths: List<String>,
        languages: List<String>,
        screenshotPaths: List<String>,
    ): String {
        return buildString {
            appendLine("package me.bookk.site.config")
            appendLine()
            appendLine("object SiteBuildConfig {")
            appendLine("    const val ORIGIN = ${origin.kotlinLiteral()}")
            appendLine("    val pagePaths: List<String> = ${pagePaths.kotlinListOf()}")
            appendLine("    val guidePaths: List<String> = ${guidePaths.kotlinListOf()}")
            appendLine("    val languages: List<String> = ${languages.kotlinListOf()}")
            appendLine("    val screenshotPaths: List<String> = ${screenshotPaths.kotlinListOf()}")
            appendLine("}")
        }
    }

    fun screenshotPaths(directory: File): List<String> {
        return directory.walkTopDown()
            .filter { it.isFile && it.extension == SCREENSHOT_EXTENSION }
            .map { "/$SCREENSHOTS_PATH/${it.relativeTo(directory).invariantSeparatorsPath}" }
            .sorted()
            .toList()
    }

    private const val SCREENSHOT_EXTENSION = "webp"
    private const val SCREENSHOTS_PATH = "screenshots"
}

@CacheableTask
abstract class GenerateSiteBuildConfigTask : DefaultTask() {
    @get:Input
    abstract val origin: Property<String>

    @get:Input
    abstract val pagePaths: ListProperty<String>

    @get:Input
    abstract val guidePaths: ListProperty<String>

    @get:Input
    abstract val languages: ListProperty<String>

    @get:InputDirectory
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val screenshotsDirectory: DirectoryProperty

    @get:OutputDirectory
    abstract val outputDirectory: DirectoryProperty

    @TaskAction
    fun generate() {
        val output = outputDirectory.get().asFile
        output.deleteRecursively()
        val file = output.resolve("me/bookk/site/config/SiteBuildConfig.kt")
        file.parentFile.mkdirs()
        file.writeText(
            SiteBuildConfig.kotlin(
                origin.get(),
                pagePaths.get(),
                guidePaths.get(),
                languages.get(),
                SiteBuildConfig.screenshotPaths(screenshotsDirectory.get().asFile),
            ),
        )
    }
}
