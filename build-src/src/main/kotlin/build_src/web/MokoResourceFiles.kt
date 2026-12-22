package build_src.web

import java.io.File
import java.util.zip.ZipFile

internal class MokoResourceFile(
    val name: String,
    val bytes: ByteArray,
)

internal class MokoResourceFiles(
    private val folder: String,
) {
    private val klibFolder = "default/resources/moko-resources-js/$folder/"

    fun read(files: Iterable<File>): List<MokoResourceFile> {
        return files.flatMap(::readOne)
    }

    private fun readOne(file: File): List<MokoResourceFile> {
        return when {
            file.isDirectory && file.name == folder -> readFolder(file)
            file.isDirectory -> readFolder(file.resolve(klibFolder))
            file.isFile && file.extension == "klib" -> readArchive(file)
            else -> emptyList()
        }
    }

    private fun readFolder(directory: File): List<MokoResourceFile> {
        return directory.listFiles().orEmpty()
            .filter { it.isFile }
            .sortedBy { it.name }
            .map { MokoResourceFile(it.name, it.readBytes()) }
    }

    private fun readArchive(archive: File): List<MokoResourceFile> {
        return ZipFile(archive).use { zip ->
            zip.entries().asSequence()
                .filter { !it.isDirectory && it.name.startsWith(klibFolder) }
                .filter { '/' !in it.name.removePrefix(klibFolder) }
                .sortedBy { it.name }
                .map { entry ->
                    MokoResourceFile(
                        entry.name.removePrefix(klibFolder),
                        zip.getInputStream(entry).use { it.readBytes() },
                    )
                }
                .toList()
        }
    }
}
