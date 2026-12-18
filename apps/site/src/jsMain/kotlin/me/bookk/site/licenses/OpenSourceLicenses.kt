package me.bookk.site.licenses

import dev.icerock.moko.resources.StringResource
import me.bookk.site.resources.SiteRes

enum class LicensedApp(
    val title: StringResource,
) {
    BUSINESS(SiteRes.strings.site_licenses_business_app),
    CLIENT(SiteRes.strings.site_licenses_client_app),
}

enum class LicensePlatform(
    val app: LicensedApp,
    val title: StringResource,
) {
    ANDROID(LicensedApp.BUSINESS, SiteRes.strings.site_licenses_platform_android),
    IOS(LicensedApp.BUSINESS, SiteRes.strings.site_licenses_platform_ios),
    WEB(LicensedApp.CLIENT, SiteRes.strings.site_licenses_platform_web),
}

data class OpenSourceLibrary(
    val name: String,
    val version: String?,
    val website: String?,
    val licenseIds: List<String>,
    val copyright: List<String>,
)

data class OpenSourceLicense(
    val id: String,
    val name: String,
    val url: String,
)

data class LicensedPlatform(
    val platform: LicensePlatform,
    val libraries: List<OpenSourceLibrary>,
)

data class LicensedAppPlatforms(
    val app: LicensedApp,
    val platforms: List<LicensedPlatform>,
)

class OpenSourceLicenses(
    val platforms: List<LicensedPlatform>,
    val licenses: List<OpenSourceLicense>,
) {
    private val licensesById = licenses.associateBy { it.id }

    val apps: List<LicensedAppPlatforms>
        get() = platforms
            .filter { it.libraries.isNotEmpty() }
            .groupBy { it.platform.app }
            .map { (app, platforms) -> LicensedAppPlatforms(app, platforms) }

    fun licensesOf(library: OpenSourceLibrary): List<OpenSourceLicense> {
        return library.licenseIds.mapNotNull { licensesById[it] }
    }
}
