package build_src.licenses

import build_src.site.kotlinLiteral

data class PlatformLibraries(
    val platform: String,
    val report: LibraryReport,
)

object OpenSourceLicensesSource {
    fun write(platforms: List<PlatformLibraries>): String {
        val licenses = usedLicenses(platforms)
        return buildString {
            appendLine("package me.bookk.site.licenses")
            appendLine()
            appendLine("internal val publishedOpenSourceLicenses = OpenSourceLicenses(")
            appendLine("    platforms = listOf(")
            platforms.forEach { appendPlatform(it) }
            appendLine("    ),")
            appendLine("    licenses = listOf(")
            licenses.forEach { appendLine("        ${it.constructor()},") }
            appendLine("    ),")
            appendLine(")")
        }
    }

    private fun usedLicenses(platforms: List<PlatformLibraries>): List<LicenseText> {
        val described = LibraryReport.merge(
            platforms.map {
                it.report
            },
        ).licenses.associateBy { it.id }
        return platforms.flatMap { platform -> platform.report.libraries.flatMap { it.licenseIds } }
            .distinct()
            .map { id -> described.describing(id) }
            .sortedBy { it.name.lowercase() }
    }

    private fun Map<String, LicenseText>.describing(id: String): LicenseText {
        val license =
            checkNotNull(this[id]) { "No licence $id is described by the library reports" }
        check(license.name.isNotBlank()) {
            "The licence $id (${license.url}) has no name: describe it in the module's " +
                "aboutlibraries/licenses folder"
        }
        checkNotNull(license.url) {
            "The licence ${license.name} links no text: describe it with a url in the module's " +
                "aboutlibraries/licenses folder"
        }
        return license
    }

    private fun StringBuilder.appendPlatform(platform: PlatformLibraries) {
        appendLine("        LicensedPlatform(")
        appendLine("            LicensePlatform.${platform.platform},")
        appendLine("            listOf(")
        platform.report.libraries
            .sortedBy { it.name.lowercase() }
            .forEach { appendLine("                ${it.constructor()},") }
        appendLine("            ),")
        appendLine("        ),")
    }

    private fun LicensedLibrary.constructor(): String {
        val arguments = listOf(
            name.kotlinLiteral(),
            version.nullableLiteral(),
            website.nullableLiteral(),
            licenseIds.listLiteral(),
            copyright.listLiteral(),
        )
        return "OpenSourceLibrary(${arguments.joinToString()})"
    }

    private fun LicenseText.constructor(): String {
        val arguments = listOf(
            id.kotlinLiteral(),
            name.kotlinLiteral(),
            checkNotNull(url).kotlinLiteral(),
        )
        return "OpenSourceLicense(${arguments.joinToString()})"
    }

    private fun String?.nullableLiteral(): String {
        return this?.kotlinLiteral() ?: "null"
    }

    private fun List<String>.listLiteral(): String {
        return joinToString(prefix = "listOf(", postfix = ")") { it.kotlinLiteral() }
    }
}
