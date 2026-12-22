package build_src.web

import build_src.site.kotlinLiteral
import groovy.json.JsonGenerator
import groovy.json.JsonSlurper
import org.gradle.api.GradleException
import java.io.File
import java.util.zip.ZipFile

internal class MokoLocalizationFile(
    val name: String,
    val json: String,
)

internal class MergedWebStrings(
    val fallback: Map<String, String>,
    val languages: Map<String, Map<String, String>>,
)

internal object WebStrings {
    private val fileName = Regex("^.+_(?:strings|plurals)Json(?:_([A-Za-z-]+))?\\.json$")
    private val json = JsonGenerator.Options().disableUnicodeEscaping().build()

    fun languagesOf(files: List<MokoLocalizationFile>): Set<String> {
        return files.byLanguage().keys - FALLBACK
    }

    fun merge(files: List<MokoLocalizationFile>, languages: Set<String>): MergedWebStrings {
        val byLanguage = files.byLanguage()
        return MergedWebStrings(
            fallback = byLanguage[FALLBACK].orEmpty().mergeKeys(),
            languages = byLanguage
                .filterKeys { it in languages }
                .mapValues { (_, languageFiles) -> languageFiles.mergeKeys() }
                .toSortedMap(),
        )
    }

    fun kotlin(packageName: String, strings: MergedWebStrings): String {
        return buildString {
            appendLine("package $packageName")
            appendLine()
            appendLine("import me.bookk.designsystem.resources.WebStrings")
            appendLine()
            appendLine("internal val webStrings: WebStrings = WebStrings(")
            appendLine("    fallback = ${strings.fallback.toJson().kotlinLiteral()},")
            appendLine("    languages = mapOf(")
            strings.languages.forEach { (language, values) ->
                appendLine(
                    "        ${language.kotlinLiteral()} to ${values.toJson().kotlinLiteral()},",
                )
            }
            appendLine("    ),")
            appendLine(")")
        }
    }

    private fun List<MokoLocalizationFile>.byLanguage(): Map<String, List<MokoLocalizationFile>> {
        return mapNotNull { file -> fileName.find(file.name)?.let { it.groupValues[1] to file } }
            .groupBy({ it.first }, { it.second })
    }

    private fun List<MokoLocalizationFile>.mergeKeys(): Map<String, String> {
        val merged = sortedMapOf<String, String>()
        val owners = mutableMapOf<String, String>()
        forEach { file ->
            file.values().forEach { (key, value) ->
                owners[key]?.let { throw duplicateKey(key, it, file.name) }
                owners[key] = file.name
                merged[key] = value
            }
        }
        return merged
    }

    @Suppress("UNCHECKED_CAST")
    private fun MokoLocalizationFile.values(): Map<String, String> {
        return (JsonSlurper().parseText(json) as Map<String, Any?>).mapValues {
            it.value.toString()
        }
    }

    private fun duplicateKey(key: String, first: String, second: String): GradleException {
        return GradleException("String '$key' is defined in both $first and $second")
    }

    private fun Map<String, String>.toJson(): String {
        return json.toJson(this)
    }

    private const val FALLBACK = ""
}

internal object MokoLocalizationFiles {
    private const val KLIB_LOCALIZATION = "default/resources/moko-resources-js/localization/"

    fun read(files: Iterable<File>): List<MokoLocalizationFile> {
        return files.flatMap(::readOne)
    }

    private fun readOne(file: File): List<MokoLocalizationFile> {
        return when {
            file.isDirectory && file.name == "localization" -> readFolder(file)
            file.isDirectory -> readFolder(file.resolve(KLIB_LOCALIZATION))
            file.isFile && file.extension == "klib" -> readArchive(file)
            else -> emptyList()
        }
    }

    private fun readFolder(folder: File): List<MokoLocalizationFile> {
        return folder.listFiles().orEmpty()
            .filter { it.isFile && it.extension == "json" }
            .sortedBy { it.name }
            .map { MokoLocalizationFile(it.name, it.readText()) }
    }

    private fun readArchive(archive: File): List<MokoLocalizationFile> {
        return ZipFile(archive).use { zip ->
            zip.entries().asSequence()
                .filter {
                    !it.isDirectory && it.name.startsWith(KLIB_LOCALIZATION) &&
                        it.name.endsWith(".json")
                }
                .sortedBy { it.name }
                .map { entry ->
                    MokoLocalizationFile(
                        entry.name.removePrefix(KLIB_LOCALIZATION),
                        zip.getInputStream(entry).use { it.readBytes().decodeToString() },
                    )
                }
                .toList()
        }
    }
}
