package build_src

import build_src.sqlite.bundleSqlite3mc
import build_src.sqlite.linkSqlCipher
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

class SqliteConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        target.pluginManager.withPlugin("org.jetbrains.kotlin.multiplatform") {
            val kotlin = target.extensions.getByType(KotlinMultiplatformExtension::class.java)
            target.linkSqlCipher(kotlin)
            target.bundleSqlite3mc(kotlin)
        }
    }
}
