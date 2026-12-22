package build_src.web

import org.gradle.api.DefaultTask
import org.gradle.api.GradleException
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.Internal
import org.gradle.api.tasks.TaskAction
import java.io.File

abstract class VersionKobwebScriptTask : DefaultTask() {
    @get:Internal
    abstract val siteDirectory: DirectoryProperty

    @get:Input
    abstract val scriptName: Property<String>

    init {
        outputs.upToDateWhen { false }
    }

    @TaskAction
    fun stamp() {
        val site = siteDirectory.get().asFile
        val script = scriptName.get()
        val version = ScriptVersion.of(site.resolve("system/$script").readBytes())
        val stamped = site.htmlFiles().count { it.stamp(script, version) }
        if (stamped == 0) throw GradleException("No exported page in $site loads /$script")
        logger.lifecycle("Versioned /$script as v=$version in $stamped pages")
    }

    private fun File.htmlFiles(): Sequence<File> {
        return walkTopDown().filter { it.isFile && it.extension == "html" }
    }

    private fun File.stamp(script: String, version: String): Boolean {
        val html = readText()
        val stamped = ScriptVersion.stamp(html, script, version)
        if (stamped == html && "/$script?v=$version" !in html) return false
        writeText(stamped)
        return true
    }
}
