package build_src.licenses

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class SourceComponentsTest {
    @Test
    fun `reads every swift package pin`() {
        val components = SwiftPackages.read(PACKAGE_RESOLVED)

        assertEquals(
            listOf(
                SourceComponent(
                    name = "firebase-ios-sdk",
                    version = "12.16.0",
                    repository = "https://github.com/firebase/firebase-ios-sdk",
                    ref = "9ab4a7e6e5d6d3df2a2aa002a11d25e078c8d6e5",
                ),
                SourceComponent(
                    name = "GoogleUtilities",
                    version = "8.1.2",
                    repository = "https://github.com/google/GoogleUtilities",
                    ref = "9f183ae842be978784f2963a343682e0c46d8fb3",
                ),
            ),
            components,
        )
    }

    @Test
    fun `turns a component and its licence file into a report`() {
        val component = SourceComponent(
            name = "leveldb",
            version = "1.22.5",
            repository = "https://github.com/firebase/leveldb",
            ref = "a0bc79961d7be727d258d33d5a6b2f1023270ba1",
        )
        val licenseText = "Copyright (c) 2011 The LevelDB Authors. All rights reserved.\n\n" +
            "Redistribution and use in source and binary forms, with or without modification. " +
            "Neither the name of Google Inc. nor the names of its contributors may be used " +
            "to endorse or promote products"

        val report = listOf(component to licenseText).toSourceReport()

        assertEquals(
            LibraryReport(
                libraries = listOf(
                    LicensedLibrary(
                        id = "source:https://github.com/firebase/leveldb",
                        name = "leveldb",
                        version = "1.22.5",
                        website = "https://github.com/firebase/leveldb",
                        licenseIds = listOf("BSD-3-Clause"),
                        copyright = listOf(
                            "Copyright (c) 2011 The LevelDB Authors. All rights reserved.",
                        ),
                    ),
                ),
                licenses = listOf(
                    LicenseText(
                        id = "BSD-3-Clause",
                        name = "BSD-3-Clause",
                        url = "https://spdx.org/licenses/BSD-3-Clause.html",
                    ),
                ),
            ),
            report,
        )
    }

    @Test
    fun `fails on a licence it does not recognise`() {
        val component = SourceComponent("odd", "1.0", "https://github.com/example/odd", "abc")

        assertFailsWith<IllegalStateException> {
            listOf(component to "All rights reserved.").toSourceReport()
        }
    }

    @Test
    fun `finds the raw licence file urls of a github repository`() {
        val component = SourceComponent(
            name = "SQLCipher.swift",
            version = "4.22.0",
            repository = "https://github.com/sqlcipher/SQLCipher.swift",
            ref = "4.22.0",
        )

        assertEquals(
            "https://raw.githubusercontent.com/sqlcipher/SQLCipher.swift/4.22.0/LICENSE.md",
            component.rawFileUrls().single { it.endsWith("LICENSE.md") },
        )
    }

    private companion object {
        val PACKAGE_RESOLVED = """
            {
              "originHash" : "170ad6188f",
              "pins" : [
                {
                  "identity" : "firebase-ios-sdk",
                  "kind" : "remoteSourceControl",
                  "location" : "https://github.com/firebase/firebase-ios-sdk",
                  "state" : {
                    "revision" : "9ab4a7e6e5d6d3df2a2aa002a11d25e078c8d6e5",
                    "version" : "12.16.0"
                  }
                },
                {
                  "identity" : "googleutilities",
                  "kind" : "remoteSourceControl",
                  "location" : "https://github.com/google/GoogleUtilities.git",
                  "state" : {
                    "revision" : "9f183ae842be978784f2963a343682e0c46d8fb3",
                    "version" : "8.1.2"
                  }
                }
              ],
              "version" : 3
            }
        """.trimIndent()
    }
}
