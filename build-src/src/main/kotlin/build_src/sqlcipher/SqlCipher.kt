package build_src.sqlcipher

import org.gradle.api.DefaultTask
import org.gradle.api.Project
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.provider.ListProperty
import org.gradle.api.provider.Property
import org.gradle.api.services.BuildService
import org.gradle.api.services.BuildServiceParameters
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.Internal
import org.gradle.api.tasks.TaskAction
import org.gradle.api.tasks.UntrackedTask
import org.gradle.kotlin.dsl.register
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension
import org.jetbrains.kotlin.gradle.plugin.mpp.KotlinNativeTarget
import org.jetbrains.kotlin.gradle.plugin.mpp.TestExecutable
import java.io.File
import java.net.URI

object SqlCipher {
    const val VERSION = "4.22.0"
    const val SHA256 = "6f9bb444b0044ef5d05dd4fdcc85c0b4d4b5ce4ed938d7b6684c6b23fd4d960a"
    const val URL = "https://github.com/sqlcipher/SQLCipher.swift/releases/download/" +
        "$VERSION/SQLCipher.xcframework.zip"

    val slices = mapOf(
        "iosArm64" to "ios-arm64",
        "iosSimulatorArm64" to "ios-arm64_x86_64-simulator",
    )

    val sliceBinaries = slices.values.map {
        "SQLCipher.xcframework/$it/SQLCipher.framework/SQLCipher"
    }

    fun cacheDirectory(gradleUserHome: File): File {
        return gradleUserHome.resolve("caches/bookkme/sqlcipher/$VERSION-$SHA256")
    }
}

@UntrackedTask(
    because = "It installs into the Gradle user home cache that every build and module shares",
)
abstract class DownloadSqlCipherTask : DefaultTask() {

    @get:Input
    abstract val url: Property<String>

    @get:Input
    abstract val sha256: Property<String>

    @get:Input
    abstract val sliceBinaries: ListProperty<String>

    @get:Internal
    abstract val cacheDirectory: DirectoryProperty

    @TaskAction
    fun download() {
        val cache = SqlCipherArchiveCache(
            directory = cacheDirectory.get().asFile,
            sha256 = sha256.get(),
            requiredFiles = sliceBinaries.get(),
        )
        cache.install { archive -> downloadTo(archive) }
    }

    private fun downloadTo(archive: File) {
        URI(url.get()).toURL().openStream().use { input ->
            archive.outputStream().use { input.copyTo(it) }
        }
    }
}

abstract class SqlCipherInstallService : BuildService<BuildServiceParameters.None>

fun KotlinMultiplatformExtension.linkSqlCipher(project: Project) {
    val cacheDirectory = SqlCipher.cacheDirectory(project.gradle.gradleUserHomeDir)
    val installs = project.gradle.sharedServices.registerIfAbsent(
        "sqlCipherInstall",
        SqlCipherInstallService::class.java,
    ) {
        maxParallelUsages.set(1)
    }
    val download = project.tasks.register<DownloadSqlCipherTask>("downloadSqlCipher") {
        url.set(SqlCipher.URL)
        sha256.set(SqlCipher.SHA256)
        sliceBinaries.set(SqlCipher.sliceBinaries)
        this.cacheDirectory.set(cacheDirectory)
        usesService(installs)
    }
    targets.withType(KotlinNativeTarget::class.java).configureEach {
        val slice = SqlCipher.slices[name] ?: return@configureEach
        val directory = cacheDirectory.resolve("SQLCipher.xcframework/$slice").absolutePath
        binaries.all {
            linkerOpts("-F$directory", "-framework", "SQLCipher")
            if (this is TestExecutable) {
                linkerOpts("-rpath", directory)
            }
            linkTaskProvider.configure { dependsOn(download) }
        }
    }
}
