package build_src.licenses

import java.io.File
import java.nio.file.Files
import kotlin.test.Test
import kotlin.test.assertEquals

class NpmPackagesTest {
    private val nodeModules: File = Files.createTempDirectory("node_modules").toFile()

    private fun install(
        name: String,
        version: String = "1.0.0",
        license: String? = "MIT",
        dependencies: List<String> = emptyList(),
        peerDependencies: List<String> = emptyList(),
        licenseText: String? = "Copyright (c) 2020 $name authors\n\nPermission is hereby granted",
        homepage: String? = null,
        repository: String? = null,
        directory: File = nodeModules,
    ): File {
        val packageDirectory = directory.resolve(name).apply { mkdirs() }
        val fields = listOfNotNull(
            "\"name\": \"$name\"",
            "\"version\": \"$version\"",
            license?.let { "\"license\": \"$it\"" },
            homepage?.let { "\"homepage\": \"$it\"" },
            repository?.let { "\"repository\": $it" },
            "\"dependencies\": ${dependencies.asVersions()}",
            "\"peerDependencies\": ${peerDependencies.asVersions()}",
        )
        packageDirectory.resolve(
            "package.json",
        ).writeText(fields.joinToString(prefix = "{", postfix = "}"))
        licenseText?.let { packageDirectory.resolve("LICENSE").writeText(it) }
        return packageDirectory
    }

    private fun List<String>.asVersions(): String {
        return joinToString(prefix = "{", postfix = "}") { "\"$it\": \"*\"" }
    }

    @Test
    fun `lists a dependency and the dependencies it brings`() {
        install("bcp-47", dependencies = listOf("is-alphabetical"))
        install("is-alphabetical")

        val packages = NpmPackages(nodeModules).bundled(listOf("bcp-47"))

        assertEquals(listOf("bcp-47", "is-alphabetical"), packages.map { it.name })
    }

    @Test
    fun `lists a webpack loader without the tooling it depends on`() {
        install(
            "css-loader",
            dependencies = listOf("postcss"),
            peerDependencies = listOf("webpack"),
        )
        install("postcss")

        val packages = NpmPackages(nodeModules).bundled(listOf("css-loader"))

        assertEquals(listOf("css-loader"), packages.map { it.name })
    }

    @Test
    fun `reads a nested copy of a dependency before the top level one`() {
        val parent = install("@messageformat/core", dependencies = listOf("make-plural"))
        install("make-plural", version = "6.0.0")
        install("make-plural", version = "7.5.0", directory = parent.resolve("node_modules"))

        val packages = NpmPackages(nodeModules).bundled(listOf("@messageformat/core"))

        assertEquals("7.5.0", packages.single { it.name == "make-plural" }.version)
    }

    @Test
    fun `reads the licence and its text of a package`() {
        install("ws", version = "8.20.1", homepage = "https://github.com/websockets/ws")

        val npmPackage = NpmPackages(nodeModules).bundled(listOf("ws")).single()

        assertEquals(
            NpmPackage(
                name = "ws",
                version = "8.20.1",
                license = "MIT",
                website = "https://github.com/websockets/ws",
                licenseText = "Copyright (c) 2020 ws authors\n\nPermission is hereby granted",
            ),
            npmPackage,
        )
    }

    @Test
    fun `links the repository of a package without a homepage`() {
        install(
            "moo",
            repository = "{\"type\": \"git\", \"url\": \"git+https://github.com/tjvr/moo.git\"}",
        )
        install("bcp-47", repository = "\"wooorm/bcp-47\"")

        val packages = NpmPackages(nodeModules).bundled(listOf("moo", "bcp-47"))

        assertEquals(
            listOf("https://github.com/tjvr/moo", "https://github.com/wooorm/bcp-47"),
            packages.map { it.website },
        )
    }

    @Test
    fun `turns the packages into a report linking the spdx text of their licence`() {
        install(
            "safe-identifier",
            license = "ISC",
            licenseText = "ISC License\n\nCopyright (c) Eemeli Aro\n\nPermission to use",
        )

        val report = NpmPackages(nodeModules).bundled(listOf("safe-identifier")).toReport()

        assertEquals(
            LibraryReport(
                libraries = listOf(
                    LicensedLibrary(
                        id = "npm:safe-identifier",
                        name = "safe-identifier",
                        version = "1.0.0",
                        website = "https://www.npmjs.com/package/safe-identifier",
                        licenseIds = listOf("ISC"),
                        copyright = listOf("Copyright (c) Eemeli Aro"),
                    ),
                ),
                licenses = listOf(
                    LicenseText("ISC", "ISC", "https://spdx.org/licenses/ISC.html"),
                ),
            ),
            report,
        )
    }

    @Test
    fun `links no text for a licence that is not an spdx id`() {
        install("odd", license = null, licenseText = "All rights reserved.")

        val report = NpmPackages(nodeModules).bundled(listOf("odd")).toReport()

        assertEquals(listOf(LicenseText("LicenseRef-odd", "LicenseRef-odd", null)), report.licenses)
    }
}
