package build_src.licenses

import org.gradle.api.DefaultTask
import org.gradle.api.file.ConfigurableFileCollection
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.tasks.CacheableTask
import org.gradle.api.tasks.InputFiles
import org.gradle.api.tasks.OutputDirectory
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction
import java.io.File

@CacheableTask
abstract class GenerateOpenSourceLicensesTask : DefaultTask() {
    @get:InputFiles
    @get:PathSensitive(PathSensitivity.NAME_ONLY)
    abstract val androidReports: ConfigurableFileCollection

    @get:InputFiles
    @get:PathSensitive(PathSensitivity.NAME_ONLY)
    abstract val iosReports: ConfigurableFileCollection

    @get:InputFiles
    @get:PathSensitive(PathSensitivity.NAME_ONLY)
    abstract val webReports: ConfigurableFileCollection

    @get:OutputDirectory
    abstract val outputDirectory: DirectoryProperty

    @TaskAction
    fun generate() {
        val platforms = listOf(
            PlatformLibraries("ANDROID", read(androidReports)),
            PlatformLibraries("IOS", read(iosReports)),
            PlatformLibraries("WEB", read(webReports)),
        )
        val output = outputDirectory.get().asFile
        output.deleteRecursively()
        val file = output.resolve("me/bookk/site/licenses/PublishedOpenSourceLicenses.kt")
        file.parentFile.mkdirs()
        file.writeText(OpenSourceLicensesSource.write(platforms))
    }

    private fun read(reports: ConfigurableFileCollection): LibraryReport {
        return LibraryReport.merge(reports.files.sortedBy(File::getName).map { read(it) })
    }

    private fun read(report: File): LibraryReport {
        return LibraryReportJson.read(report.readText())
    }
}
