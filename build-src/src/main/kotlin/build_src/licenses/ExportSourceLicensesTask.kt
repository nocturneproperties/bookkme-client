package build_src.licenses

import org.gradle.api.DefaultTask
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.provider.ListProperty
import org.gradle.api.tasks.CacheableTask
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.InputFile
import org.gradle.api.tasks.Optional
import org.gradle.api.tasks.OutputFile
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.time.Duration

@CacheableTask
abstract class ExportSourceLicensesTask : DefaultTask() {
    @get:Optional
    @get:InputFile
    @get:PathSensitive(PathSensitivity.NONE)
    abstract val swiftPackages: RegularFileProperty

    @get:Input
    abstract val sources: ListProperty<SourceComponent>

    @get:OutputFile
    abstract val outputFile: RegularFileProperty

    @TaskAction
    fun export() {
        val client = HttpClient.newBuilder()
            .followRedirects(HttpClient.Redirect.NORMAL)
            .connectTimeout(TIMEOUT)
            .build()
        val report = components().map { it to client.licenseText(it) }.toSourceReport()
        outputFile.get().asFile.writeText(LibraryReportJson.write(report))
    }

    private fun components(): List<SourceComponent> {
        val swift = swiftPackages.orNull?.asFile?.readText()?.let(SwiftPackages::read).orEmpty()
        return swift + sources.get()
    }

    private fun HttpClient.licenseText(component: SourceComponent): String {
        return component.rawFileUrls().firstNotNullOfOrNull { download(it) }
            ?: error("No licence file found for ${component.name} in ${component.repository}")
    }

    private fun HttpClient.download(url: String): String? {
        val request = HttpRequest.newBuilder(URI(url)).timeout(TIMEOUT).GET().build()
        val response = send(request, HttpResponse.BodyHandlers.ofString())
        return response.body().takeIf { response.statusCode() == HTTP_OK }
    }

    private companion object {
        const val HTTP_OK = 200
        val TIMEOUT: Duration = Duration.ofSeconds(30)
    }
}
