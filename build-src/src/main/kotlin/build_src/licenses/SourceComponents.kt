package build_src.licenses

import groovy.json.JsonSlurper
import java.io.Serializable

data class SourceComponent(
    val name: String,
    val version: String,
    val repository: String,
    val ref: String,
) : Serializable

object SwiftPackages {
    @Suppress("UNCHECKED_CAST")
    fun read(packageResolved: String): List<SourceComponent> {
        val root = JsonSlurper().parseText(packageResolved) as Map<String, Any?>
        val pins = root["pins"] as List<Map<String, Any?>>
        return pins.map { it.toComponent() }
    }

    @Suppress("UNCHECKED_CAST")
    private fun Map<String, Any?>.toComponent(): SourceComponent {
        val repository = (getValue("location") as String).removeSuffix(".git")
        val state = getValue("state") as Map<String, Any?>
        val revision = state.getValue("revision") as String
        return SourceComponent(
            name = repository.substringAfterLast('/'),
            version = state["version"] as String? ?: revision.take(SHORT_REVISION),
            repository = repository,
            ref = revision,
        )
    }

    private const val SHORT_REVISION = 7
}

fun SourceComponent.rawFileUrls(): List<String> {
    val path = repository.substringAfter("github.com/", missingDelimiterValue = "")
    check(path.isNotEmpty()) { "Cannot read the licence of $name: $repository is not on GitHub" }
    return LICENSE_FILES.map { "https://raw.githubusercontent.com/$path/$ref/$it" }
}

fun List<Pair<SourceComponent, String>>.toSourceReport(): LibraryReport {
    return LibraryReport.merge(map { (component, text) -> component.toReport(text) })
}

private fun SourceComponent.toReport(text: String): LibraryReport {
    val licenseId = checkNotNull(LicenseTexts.spdxId(text)) {
        "Cannot recognise the licence of $name ($repository at $ref)"
    }
    return LibraryReport(
        libraries = listOf(
            LicensedLibrary(
                id = "source:$repository",
                name = name,
                version = version,
                website = repository,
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

private val LICENSE_FILES = listOf("LICENSE", "LICENSE.txt", "LICENSE.md", "COPYING")
