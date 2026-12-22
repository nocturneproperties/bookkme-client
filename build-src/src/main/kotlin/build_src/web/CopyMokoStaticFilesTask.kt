package build_src.web

import org.gradle.api.DefaultTask
import org.gradle.api.file.ConfigurableFileCollection
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.provider.ListProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.CacheableTask
import org.gradle.api.tasks.Classpath
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.InputFiles
import org.gradle.api.tasks.OutputDirectory
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction

@CacheableTask
abstract class CopyMokoStaticFilesTask : DefaultTask() {
    @get:Classpath
    abstract val dependencies: ConfigurableFileCollection

    @get:InputFiles
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val ownResources: DirectoryProperty

    @get:Input
    abstract val folders: ListProperty<String>

    @get:Input
    abstract val servedPath: Property<String>

    @get:OutputDirectory
    abstract val outputDirectory: DirectoryProperty

    @TaskAction
    fun copy() {
        val output = outputDirectory.get().asFile
        output.deleteRecursively()
        folders.get().forEach(::copyFolder)
    }

    private fun copyFolder(folder: String) {
        val own = ownResources.get().asFile.resolve(folder)
        val files = MokoResourceFiles(folder).read(listOf(own) + dependencies.files)
        val target = outputDirectory.get().asFile.resolve("public/${servedPath.get()}/$folder")
        MokoStaticFiles.distinct(files).forEach { file ->
            target.mkdirs()
            target.resolve(file.name).writeBytes(file.bytes)
        }
    }
}
