package build_src.sqlite

import build_src.licenses.OpenSourceLicensesExtension
import build_src.licenses.SourceComponent
import org.gradle.api.Project
import org.gradle.api.file.Directory
import org.gradle.api.provider.Provider
import org.gradle.api.tasks.Copy
import org.gradle.api.tasks.TaskProvider
import org.gradle.kotlin.dsl.register
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension
import org.jetbrains.kotlin.gradle.targets.js.ir.KotlinJsIrTarget
import java.io.File

object Sqlite3mc {
    const val VERSION = "2.8.0"
    const val SQLITE_VERSION = "3.54.1"
    const val SHA256 = "d032813fc21743846c5a53715f9288593de4986999ba67b259c7b653d033586d"
    const val NAME = "SQLite3 Multiple Ciphers"
    const val REPOSITORY = "https://github.com/utelle/SQLite3MultipleCiphers"
    const val URL = "$REPOSITORY/releases/download/" +
        "v$VERSION/sqlite3mc-$VERSION-sqlite-$SQLITE_VERSION-wasm.zip"
    const val RUNTIME_DIRECTORY = "sqlite3mc-wasm-3540100/jswasm"
    const val MODULE_FILE = "sqlite3.mjs"
    const val SERVED_MODULE_FILE = "sqlite3.js"
    const val SERVED_DIRECTORY = "public/sqlite"

    val runtimeFiles = listOf(MODULE_FILE, "sqlite3.wasm", "sqlite3-opfs-async-proxy.js")

    val requiredFiles = runtimeFiles.map { "$RUNTIME_DIRECTORY/$it" }

    fun cacheDirectory(gradleUserHome: File): File {
        return gradleUserHome.resolve("caches/bookkme/sqlite3mc/$VERSION-$SHA256")
    }
}

internal fun Project.bundleSqlite3mc(kotlin: KotlinMultiplatformExtension) {
    kotlin.targets.withType(KotlinJsIrTarget::class.java).configureEach {
        declareSqlite3mcLicense()
        val resources = layout.buildDirectory.dir("generated/sqliteWasm")
        val copy = registerSqlite3mcCopy(registerSqlite3mcDownload(), resources)
        compilations.getByName("main").defaultSourceSet.resources.srcDir(
            copy.map { resources.get() },
        )
    }
}

private fun Project.declareSqlite3mcLicense() {
    pluginManager.withPlugin("convention.licenses") {
        extensions.getByType(OpenSourceLicensesExtension::class.java).sources.add(
            SourceComponent(
                name = Sqlite3mc.NAME,
                version = Sqlite3mc.VERSION,
                repository = Sqlite3mc.REPOSITORY,
                ref = "v${Sqlite3mc.VERSION}",
            ),
        )
    }
}

private fun Project.registerSqlite3mcDownload(): TaskProvider<DownloadVerifiedArchiveTask> {
    return tasks.register<DownloadVerifiedArchiveTask>("downloadSqlite3mc") {
        group = "build"
        description = "Downloads the SQLite3 Multiple Ciphers WASM release and checks its SHA-256"
        url.set(Sqlite3mc.URL)
        sha256.set(Sqlite3mc.SHA256)
        requiredFiles.set(Sqlite3mc.requiredFiles)
        cacheDirectory.set(Sqlite3mc.cacheDirectory(gradle.gradleUserHomeDir))
    }
}

private fun Project.registerSqlite3mcCopy(
    download: TaskProvider<DownloadVerifiedArchiveTask>,
    resources: Provider<Directory>,
): TaskProvider<Copy> {
    return tasks.register<Copy>("copySqliteWasm") {
        group = "build"
        description = "Copies the SQLite3 Multiple Ciphers WASM runtime into " +
            "${Sqlite3mc.SERVED_DIRECTORY} for the Room web worker"
        dependsOn(download)
        from(download.map { it.cacheDirectory.dir(Sqlite3mc.RUNTIME_DIRECTORY) }) {
            include(Sqlite3mc.runtimeFiles)
            rename(Sqlite3mc.MODULE_FILE, Sqlite3mc.SERVED_MODULE_FILE)
        }
        into(resources.map { it.dir(Sqlite3mc.SERVED_DIRECTORY) })
    }
}
