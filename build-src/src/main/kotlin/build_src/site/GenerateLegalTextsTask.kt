package build_src.site

import org.gradle.api.DefaultTask
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.tasks.CacheableTask
import org.gradle.api.tasks.InputDirectory
import org.gradle.api.tasks.OutputDirectory
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction
import java.io.File

@CacheableTask
abstract class GenerateLegalTextsTask : DefaultTask() {
    @get:InputDirectory
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val legalDirectory: DirectoryProperty

    @get:OutputDirectory
    abstract val outputDirectory: DirectoryProperty

    @get:OutputDirectory
    abstract val resourcesDirectory: DirectoryProperty

    @TaskAction
    fun generate() {
        val texts = LegalTextsReader(legalDirectory.get().asFile).read()
        writeSource(texts, outputDirectory.get().asFile.cleared())
        writeTexts(texts, resourcesDirectory.get().asFile.cleared())
    }

    private fun writeSource(texts: List<LegalText>, output: File) {
        val file = output.resolve("me/bookk/site/legal/PublishedLegalTexts.kt")
        file.parentFile.mkdirs()
        file.writeText(LegalTextsWriter.write(texts))
    }

    private fun writeTexts(texts: List<LegalText>, output: File) {
        texts.forEach { text ->
            val file = output.resolve("public/${LegalTextFiles.path(text)}")
            file.parentFile.mkdirs()
            file.writeText(text.markdown)
        }
    }

    private fun File.cleared(): File {
        deleteRecursively()
        mkdirs()
        return this
    }
}
