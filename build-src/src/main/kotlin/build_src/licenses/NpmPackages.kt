package build_src.licenses

import groovy.json.JsonSlurper
import java.io.File

data class NpmPackage(
    val name: String,
    val version: String,
    val license: String?,
    val website: String?,
    val licenseText: String?,
)

class NpmPackages(
    private val nodeModules: File,
) {
    fun bundled(rootDependencies: Collection<String>): List<NpmPackage> {
        val found = linkedMapOf<File, Map<String, Any?>>()
        rootDependencies.forEach { visit(it, nodeModules, found) }
        return found.map { (directory, manifest) -> manifest.toPackage(directory) }
    }

    private fun visit(name: String, from: File, found: MutableMap<File, Map<String, Any?>>) {
        val directory = locate(name, from)
        if (directory in found) return

        val manifest = readManifest(directory)
        found[directory] = manifest
        if (manifest.isWebpackExtension()) return

        manifest.dependencyNames().forEach { visit(it, directory, found) }
    }

    private fun locate(name: String, from: File): File {
        return generateSequence(from) { it.parentFile?.takeIf { _ -> it != nodeModules } }
            .map { it.resolve("node_modules/$name") }
            .plus(nodeModules.resolve(name))
            .firstOrNull { it.resolve(MANIFEST).isFile }
            ?: error("The npm package $name is not installed in $nodeModules")
    }

    @Suppress("UNCHECKED_CAST")
    private fun readManifest(directory: File): Map<String, Any?> {
        return JsonSlurper().parse(directory.resolve(MANIFEST)) as Map<String, Any?>
    }

    private fun Map<String, Any?>.isWebpackExtension(): Boolean {
        return dependencyNames(PEER_DEPENDENCIES).contains(WEBPACK)
    }

    @Suppress("UNCHECKED_CAST")
    private fun Map<String, Any?>.dependencyNames(field: String = DEPENDENCIES): Set<String> {
        return (this[field] as Map<String, Any?>?)?.keys.orEmpty()
    }

    private fun Map<String, Any?>.toPackage(directory: File): NpmPackage {
        return NpmPackage(
            name = getValue("name") as String,
            version = getValue("version") as String,
            license = this["license"] as String?,
            website = this["homepage"] as String? ?: repositoryUrl(),
            licenseText = licenseFile(directory)?.readText()?.trim(),
        )
    }

    private fun Map<String, Any?>.repositoryUrl(): String? {
        val repository = when (val value = this["repository"]) {
            is String -> value
            is Map<*, *> -> value["url"] as String?
            else -> null
        } ?: return null
        return repository.toWebUrl()
    }

    private fun String.toWebUrl(): String {
        val url = removePrefix("git+").removeSuffix(".git")
        return if (url.contains("://")) url else "https://github.com/$url"
    }

    private fun licenseFile(directory: File): File? {
        return directory.listFiles()
            ?.filter { it.isFile && LICENSE_FILE.matches(it.name) }
            ?.minByOrNull { it.name.length }
    }

    private companion object {
        const val MANIFEST = "package.json"
        const val DEPENDENCIES = "dependencies"
        const val PEER_DEPENDENCIES = "peerDependencies"
        const val WEBPACK = "webpack"
        val LICENSE_FILE = Regex("""^(licen[cs]e|copying)(\.(md|txt))?$""", RegexOption.IGNORE_CASE)
    }
}

fun List<NpmPackage>.toReport(): LibraryReport {
    return LibraryReport.merge(map { it.toReport() })
}

private fun NpmPackage.toReport(): LibraryReport {
    val text = licenseText.orEmpty()
    val licenseId = license ?: LicenseTexts.spdxId(text) ?: "LicenseRef-$name"
    return LibraryReport(
        libraries = listOf(
            LicensedLibrary(
                id = "npm:$name",
                name = name,
                version = version,
                website = website ?: "https://www.npmjs.com/package/$name",
                licenseIds = listOf(licenseId),
                copyright = LicenseTexts.copyrightLines(text),
            ),
        ),
        licenses = listOf(
            LicenseText(
                id = licenseId,
                name = licenseId,
                url = LicenseTexts.spdxUrl(licenseId),
            ),
        ),
    )
}
