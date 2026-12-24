package me.bookk.site.licenses

import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import kotlin.test.Test
import kotlin.test.assertEquals

class OpenSourceLicensesTest {

    @Test
    fun `groups the platforms by the app they ship with`() = runUnitTest {
        given()
        val android = LicensedPlatform(LicensePlatform.ANDROID, listOf(library("Okio", "MIT")))
        val ios = LicensedPlatform(LicensePlatform.IOS, listOf(library("Ktor", "Apache-2.0")))
        val web = LicensedPlatform(LicensePlatform.WEB, listOf(library("ws", "MIT")))
        val licenses = OpenSourceLicenses(listOf(android, ios, web), emptyList())

        whenn()
        val apps = licenses.apps

        then()
        assertEquals(
            listOf(
                LicensedAppPlatforms(LicensedApp.BUSINESS, listOf(android, ios)),
                LicensedAppPlatforms(LicensedApp.CLIENT, listOf(web)),
            ),
            apps,
        )
    }

    @Test
    fun `leaves out a platform that ships no library`() = runUnitTest {
        given()
        val android = LicensedPlatform(LicensePlatform.ANDROID, listOf(library("Okio", "MIT")))
        val ios = LicensedPlatform(LicensePlatform.IOS, emptyList())
        val licenses = OpenSourceLicenses(listOf(android, ios), emptyList())

        whenn()
        val apps = licenses.apps

        then()
        assertEquals(listOf(LicensedAppPlatforms(LicensedApp.BUSINESS, listOf(android))), apps)
    }

    @Test
    fun `finds the licences of a library in its order`() = runUnitTest {
        given()
        val mit = license("MIT")
        val apache = license("Apache-2.0")
        val licenses = OpenSourceLicenses(emptyList(), listOf(mit, apache))

        whenn()
        val found = licenses.licensesOf(library("Dual", "Apache-2.0", "MIT"))

        then()
        assertEquals(listOf(apache, mit), found)
    }

    private fun library(name: String, vararg licenseIds: String): OpenSourceLibrary {
        return OpenSourceLibrary(name, "1.0", null, licenseIds.toList(), emptyList())
    }

    private fun license(id: String): OpenSourceLicense {
        return OpenSourceLicense(id, id, "https://spdx.org/licenses/$id.html")
    }
}
