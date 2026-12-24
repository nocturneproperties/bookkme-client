package build_src.licenses

import groovy.json.JsonOutput
import groovy.json.JsonSlurper

object LibraryReportJson {
    fun read(json: String): LibraryReport {
        val root = JsonSlurper().parseText(json).asMap()
        return LibraryReport(
            libraries = root["libraries"].asList().map { it.asMap().toLibrary() },
            licenses = root["licenses"].asMap().map { (id, license) ->
                license.asMap().toLicense(id)
            },
        )
    }

    fun write(report: LibraryReport): String {
        val root = mapOf(
            "libraries" to report.libraries.map { it.toJson() },
            "licenses" to report.licenses.associate { it.id to it.toJson() },
        )
        return JsonOutput.prettyPrint(JsonOutput.toJson(root))
    }

    private fun Map<String, Any?>.toLibrary(): LicensedLibrary {
        return LicensedLibrary(
            id = getValue("uniqueId") as String,
            name = getValue("name") as String,
            version = this["artifactVersion"] as String?,
            website = this["website"] as String?,
            licenseIds = this["licenses"].asList().map { it as String },
            copyright = this["copyright"]?.asList()?.map { it as String } ?: holderNotice(),
        )
    }

    private fun Map<String, Any?>.holderNotice(): List<String> {
        val organization = this["organization"]?.asMap()?.get("name") as String?
        val developers = this["developers"]?.asList()
            ?.mapNotNull { it.asMap()["name"] as String? }
            .orEmpty()
        val holder = organization ?: developers.takeIf { it.isNotEmpty() }?.joinToString()
        return listOfNotNull(holder?.let { "© $it" })
    }

    private fun Map<String, Any?>.toLicense(id: String): LicenseText {
        return LicenseText(
            id = id,
            name = this["name"] as String? ?: "",
            url = this["url"] as String?,
        )
    }

    private fun LicensedLibrary.toJson(): Map<String, Any?> {
        return mapOf(
            "uniqueId" to id,
            "name" to name,
            "artifactVersion" to version,
            "website" to website,
            "licenses" to licenseIds,
            "copyright" to copyright,
        )
    }

    private fun LicenseText.toJson(): Map<String, Any?> {
        return mapOf(
            "name" to name,
            "url" to url,
        )
    }

    @Suppress("UNCHECKED_CAST")
    private fun Any?.asMap(): Map<String, Any?> {
        return this as Map<String, Any?>? ?: emptyMap()
    }

    private fun Any?.asList(): List<Any?> {
        return this as List<Any?>? ?: emptyList()
    }
}
