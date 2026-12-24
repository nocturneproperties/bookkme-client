package build_src.licenses

import groovy.json.JsonSlurper
import org.gradle.api.DefaultTask
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.tasks.CacheableTask
import org.gradle.api.tasks.InputDirectory
import org.gradle.api.tasks.InputFile
import org.gradle.api.tasks.OutputFile
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction

@CacheableTask
abstract class ExportNpmLicensesTask : DefaultTask() {
    @get:InputFile
    @get:PathSensitive(PathSensitivity.NONE)
    abstract val packageJson: RegularFileProperty

    @get:InputDirectory
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val nodeModules: DirectoryProperty

    @get:OutputFile
    abstract val outputFile: RegularFileProperty

    @TaskAction
    fun export() {
        val packages = NpmPackages(nodeModules.get().asFile).bundled(rootDependencies())
        outputFile.get().asFile.writeText(LibraryReportJson.write(packages.toReport()))
    }

    @Suppress("UNCHECKED_CAST")
    private fun rootDependencies(): Set<String> {
        val manifest = JsonSlurper().parse(packageJson.get().asFile) as Map<String, Any?>
        return (manifest["dependencies"] as Map<String, Any?>?)?.keys.orEmpty()
    }
}
