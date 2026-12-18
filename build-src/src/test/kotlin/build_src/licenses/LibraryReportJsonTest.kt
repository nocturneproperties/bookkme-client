package build_src.licenses

import kotlin.test.Test
import kotlin.test.assertEquals

class LibraryReportJsonTest {
    @Test
    fun `reads a library of an aboutlibraries export`() {
        val report = LibraryReportJson.read(ABOUT_LIBRARIES_EXPORT)

        assertEquals(
            LicensedLibrary(
                id = "androidx.activity:activity",
                name = "Activity",
                version = "1.13.0",
                website = "https://developer.android.com/jetpack/androidx/releases/activity",
                licenseIds = listOf("Apache-2.0"),
                copyright = listOf("© The Android Open Source Project"),
            ),
            report.libraries.first(),
        )
    }

    @Test
    fun `names the developers when a library has no organization`() {
        val report = LibraryReportJson.read(ABOUT_LIBRARIES_EXPORT)

        assertEquals(listOf("© Ann, Bob"), report.libraries[1].copyright)
    }

    @Test
    fun `leaves the copyright empty when a library names nobody`() {
        val report = LibraryReportJson.read(ABOUT_LIBRARIES_EXPORT)

        assertEquals(emptyList(), report.libraries[2].copyright)
    }

    @Test
    fun `reads a licence with the link to its text`() {
        val report = LibraryReportJson.read(ABOUT_LIBRARIES_EXPORT)

        assertEquals(
            LicenseText(
                id = "MIT",
                name = "MIT License",
                url = "https://spdx.org/licenses/MIT.html",
            ),
            report.licenses.single { it.id == "MIT" },
        )
    }

    @Test
    fun `reads back a report it wrote`() {
        val report = LibraryReport(
            libraries = listOf(
                LicensedLibrary(
                    id = "npm:ws",
                    name = "ws",
                    version = "8.20.1",
                    website = "https://github.com/websockets/ws",
                    licenseIds = listOf("MIT"),
                    copyright = listOf("Copyright (c) 2011 Einar Otto Stangvik"),
                ),
            ),
            licenses = listOf(
                LicenseText(
                    id = "MIT",
                    name = "MIT",
                    url = "https://spdx.org/licenses/MIT.html",
                ),
            ),
        )

        assertEquals(report, LibraryReportJson.read(LibraryReportJson.write(report)))
    }

    private companion object {
        val ABOUT_LIBRARIES_EXPORT = """
            {
              "libraries": [
                {
                  "uniqueId": "androidx.activity:activity",
                  "artifactVersion": "1.13.0",
                  "name": "Activity",
                  "website": "https://developer.android.com/jetpack/androidx/releases/activity",
                  "developers": [{ "name": "The Android Open Source Project" }],
                  "organization": { "name": "The Android Open Source Project" },
                  "licenses": ["Apache-2.0"],
                  "funding": []
                },
                {
                  "uniqueId": "org.example:people",
                  "artifactVersion": "2.0",
                  "name": "People",
                  "developers": [{ "name": "Ann" }, { "name": "Bob" }],
                  "licenses": ["MIT"]
                },
                {
                  "uniqueId": "javax.inject:javax.inject",
                  "artifactVersion": "1",
                  "name": "javax.inject",
                  "licenses": ["Apache-2.0"]
                }
              ],
              "licenses": {
                "Apache-2.0": {
                  "name": "Apache License 2.0",
                  "url": "https://spdx.org/licenses/Apache-2.0.html",
                  "content": "Apache License"
                },
                "MIT": {
                  "name": "MIT License",
                  "url": "https://spdx.org/licenses/MIT.html",
                  "content": "Copyright (c) <<var;name=copyright;original=<year> <copyright holders>;match=.+>>"
                }
              }
            }
        """.trimIndent()
    }
}
