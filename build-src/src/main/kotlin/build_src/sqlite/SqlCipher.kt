package build_src.sqlite

import org.gradle.api.Project
import org.gradle.api.services.BuildService
import org.gradle.api.services.BuildServiceParameters
import org.gradle.api.tasks.TaskProvider
import org.gradle.kotlin.dsl.register
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension
import org.jetbrains.kotlin.gradle.plugin.mpp.KotlinNativeTarget
import org.jetbrains.kotlin.gradle.plugin.mpp.TestExecutable
import java.io.File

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

abstract class SqlCipherInstallService : BuildService<BuildServiceParameters.None>

internal fun Project.linkSqlCipher(kotlin: KotlinMultiplatformExtension) {
    val cacheDirectory = SqlCipher.cacheDirectory(gradle.gradleUserHomeDir)
    val download = lazy { registerSqlCipherDownload(cacheDirectory) }
    kotlin.targets.withType(KotlinNativeTarget::class.java).configureEach {
        val slice = SqlCipher.slices[name] ?: return@configureEach
        linkSlice(cacheDirectory.resolve("SQLCipher.xcframework/$slice"), download.value)
    }
}

private fun Project.registerSqlCipherDownload(
    cacheDirectory: File,
): TaskProvider<DownloadVerifiedArchiveTask> {
    val installs = gradle.sharedServices.registerIfAbsent(
        "sqlCipherInstall",
        SqlCipherInstallService::class.java,
    ) {
        maxParallelUsages.set(1)
    }
    return tasks.register<DownloadVerifiedArchiveTask>("downloadSqlCipher") {
        group = "build"
        description = "Downloads the SQLCipher xcframework release and checks its SHA-256"
        url.set(SqlCipher.URL)
        sha256.set(SqlCipher.SHA256)
        requiredFiles.set(SqlCipher.sliceBinaries)
        this.cacheDirectory.set(cacheDirectory)
        usesService(installs)
    }
}

private fun KotlinNativeTarget.linkSlice(
    slice: File,
    download: TaskProvider<DownloadVerifiedArchiveTask>,
) {
    binaries.all {
        linkerOpts("-F${slice.absolutePath}", "-framework", "SQLCipher")
        if (this is TestExecutable) {
            linkerOpts("-rpath", slice.absolutePath)
        }
        linkTaskProvider.configure { dependsOn(download) }
    }
}
