package build_src.licenses

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class OpenSourceLicensesSourceTest {
    @Test
    fun `writes the libraries of each platform and the licences they use`() {
        val android = LibraryReport(
            libraries = listOf(
                library("okio", "Okio", "MIT"),
                library("activity", "Activity", "Apache-2.0", copyright = listOf("© \"AOSP\"")),
            ),
            licenses = listOf(
                LicenseText("Apache-2.0", "Apache License 2.0", "https://spdx.org/a"),
                LicenseText("MIT", "MIT License", "https://spdx.org/m"),
                LicenseText("ISC", "ISC", "https://spdx.org/i"),
            ),
        )

        val source = OpenSourceLicensesSource.write(listOf(PlatformLibraries("ANDROID", android)))

        assertEquals(
            """
            package me.bookk.site.licenses

            internal val publishedOpenSourceLicenses = OpenSourceLicenses(
                platforms = listOf(
                    LicensedPlatform(
                        LicensePlatform.ANDROID,
                        listOf(
                            OpenSourceLibrary("Activity", "1.0", null, listOf("Apache-2.0"), listOf("© \"AOSP\"")),
                            OpenSourceLibrary("Okio", "1.0", null, listOf("MIT"), listOf()),
                        ),
                    ),
                ),
                licenses = listOf(
                    OpenSourceLicense("Apache-2.0", "Apache License 2.0", "https://spdx.org/a"),
                    OpenSourceLicense("MIT", "MIT License", "https://spdx.org/m"),
                ),
            )

            """.trimIndent(),
            source,
        )
    }

    @Test
    fun `fails when a library uses a licence the reports do not describe`() {
        val report = LibraryReport(listOf(library("okio", "Okio", "MIT")), emptyList())

        assertFailsWith<IllegalStateException> {
            OpenSourceLicensesSource.write(listOf(PlatformLibraries("ANDROID", report)))
        }
    }

    @Test
    fun `fails when a licence has no name`() {
        val report = LibraryReport(
            libraries = listOf(library("sqlcipher", "SQLCipher", "45546b23")),
            licenses = listOf(LicenseText("45546b23", "", "https://www.zetetic.net")),
        )

        assertFailsWith<IllegalStateException> {
            OpenSourceLicensesSource.write(listOf(PlatformLibraries("ANDROID", report)))
        }
    }

    @Test
    fun `fails when a licence links no text`() {
        val report = LibraryReport(
            libraries = listOf(library("odd", "Odd", "LicenseRef-odd")),
            licenses = listOf(LicenseText("LicenseRef-odd", "LicenseRef-odd", null)),
        )

        assertFailsWith<IllegalStateException> {
            OpenSourceLicensesSource.write(listOf(PlatformLibraries("ANDROID", report)))
        }
    }

    private fun library(
        id: String,
        name: String,
        licenseId: String,
        copyright: List<String> = emptyList(),
    ): LicensedLibrary {
        return LicensedLibrary(id, name, "1.0", null, listOf(licenseId), copyright)
    }
}
