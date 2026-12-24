package build_src.web

import org.gradle.api.GradleException

internal object MokoStaticFiles {
    fun distinct(files: List<MokoResourceFile>): List<MokoResourceFile> {
        return files
            .groupBy { it.name }
            .map { (name, copies) -> single(name, copies) }
    }

    private fun single(name: String, copies: List<MokoResourceFile>): MokoResourceFile {
        val first = copies.first()
        if (copies.any { !it.bytes.contentEquals(first.bytes) }) {
            throw GradleException("Two modules ship different moko files named '$name'")
        }
        return first
    }
}
