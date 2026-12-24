package build_src.licenses

import kotlin.test.Test
import kotlin.test.assertEquals

class LibraryReportTest {
    @Test
    fun `keeps a library listed by two reports once`() {
        val first = report(library("ktor", "3.0"))
        val second = report(library("ktor", "3.0"), library("ws", "8.0"))

        val merged = LibraryReport.merge(listOf(first, second))

        assertEquals(listOf("ktor", "ws"), merged.libraries.map { it.id })
    }

    @Test
    fun `prefers the licence that links its text over the same licence without a link`() {
        val withoutUrl = license("ISC", null)
        val withUrl = license("ISC", "https://spdx.org/licenses/ISC.html")

        val merged = LibraryReport.merge(
            listOf(report(licenses = listOf(withoutUrl)), report(licenses = listOf(withUrl))),
        )

        assertEquals(listOf(withUrl), merged.licenses)
    }

    private fun report(
        vararg libraries: LicensedLibrary,
        licenses: List<LicenseText> = emptyList(),
    ): LibraryReport {
        return LibraryReport(libraries.toList(), licenses)
    }

    private fun library(id: String, version: String): LicensedLibrary {
        return LicensedLibrary(id, id, version, null, listOf("MIT"), emptyList())
    }

    private fun license(id: String, url: String?): LicenseText {
        return LicenseText(id, id, url)
    }
}
