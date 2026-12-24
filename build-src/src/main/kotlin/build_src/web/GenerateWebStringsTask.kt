package build_src.web

import org.gradle.api.DefaultTask
import org.gradle.api.file.ConfigurableFileCollection
import org.gradle.api.file.DirectoryProperty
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
abstract class GenerateWebStringsTask : DefaultTask() {
    @get:Classpath
    abstract val dependencies: ConfigurableFileCollection

    @get:InputFiles
    @get:PathSensitive(PathSensitivity.NAME_ONLY)
    abstract val ownLocalization: ConfigurableFileCollection

    @get:Input
    abstract val packageName: Property<String>

    @get:OutputDirectory
    abstract val outputDirectory: DirectoryProperty

    @TaskAction
    fun generate() {
        val own = MokoLocalizationFiles.read(ownLocalization.files)
        val files = own + MokoLocalizationFiles.read(dependencies.files)
        val strings = WebStrings.merge(files, WebStrings.languagesOf(own))
        val source = WebStrings.kotlin(packageName.get(), strings)
        val output = outputDirectory.get().asFile
        output.deleteRecursively()
        val file = output.resolve("${packageName.get().replace('.', '/')}/GeneratedWebStrings.kt")
        file.parentFile.mkdirs()
        file.writeText(source)
    }
}
