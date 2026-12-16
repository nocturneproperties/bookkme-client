package build_src.sqlite

import org.gradle.api.DefaultTask
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.provider.ListProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.Internal
import org.gradle.api.tasks.TaskAction
import org.gradle.api.tasks.UntrackedTask
import java.io.File
import java.net.URI

@UntrackedTask(
    because = "It installs into the Gradle user home cache that every build and module shares",
)
abstract class DownloadVerifiedArchiveTask : DefaultTask() {

    @get:Input
    abstract val url: Property<String>

    @get:Input
    abstract val sha256: Property<String>

    @get:Input
    abstract val requiredFiles: ListProperty<String>

    @get:Internal
    abstract val cacheDirectory: DirectoryProperty

    @TaskAction
    fun download() {
        val cache = VerifiedArchiveCache(
            directory = cacheDirectory.get().asFile,
            sha256 = sha256.get(),
            requiredFiles = requiredFiles.get(),
        )
        cache.install { archive -> downloadTo(archive) }
    }

    private fun downloadTo(archive: File) {
        URI(url.get()).toURL().openStream().use { input ->
            archive.outputStream().use { input.copyTo(it) }
        }
    }
}
