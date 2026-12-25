import build_src.site.GenerateLegalTextsTask
import com.varabyte.kobweb.gradle.application.util.configAsKobwebApplication

plugins {
    id(libs.plugins.convention.kmm.web.get().pluginId)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.kobweb.application)
    alias(libs.plugins.kmm.resources)
    id(libs.plugins.convention.site.application.get().pluginId)
    id(libs.plugins.convention.web.application.get().pluginId)
}

group = "me.bookk.site"
version = "0.1.1"

site {
    origin.set("https://bookkme.com")
    pagePaths.set(
        listOf(
            "/",
            "/clients",
            "/guides",
            "/contact",
            "/privacy",
            "/terms",
            "/dpa",
            "/licenses",
            "/guides/clients",
        ),
    )
    guidePaths.set(
        listOf(
            "/guides/chapters/getting-started",
            "/guides/chapters/appointments",
            "/guides/chapters/clients",
            "/guides/chapters/services",
            "/guides/chapters/team",
            "/guides/chapters/business",
            "/guides/chapters/account",
            "/guides/try-the-demo",
            "/guides/keep-your-demo-account",
            "/guides/create-your-account",
            "/guides/sign-in",
            "/guides/your-first-business",
            "/guides/set-up-online-booking",
            "/guides/check-your-calendar",
            "/guides/create-an-appointment",
            "/guides/answer-booking-requests",
            "/guides/change-a-booking-request",
            "/guides/reschedule-an-appointment",
            "/guides/change-an-appointment",
            "/guides/cancel-an-appointment",
            "/guides/complete-an-appointment",
            "/guides/mark-a-no-show",
            "/guides/browse-appointment-history",
            "/guides/set-booking-rules",
            "/guides/add-a-client",
            "/guides/import-clients-from-your-contacts",
            "/guides/edit-a-client",
            "/guides/suspend-a-client",
            "/guides/delete-a-client",
            "/guides/add-a-service",
            "/guides/edit-or-delete-a-service",
            "/guides/invite-an-employee",
            "/guides/set-up-an-employee",
            "/guides/suspend-or-reinstate-an-employee",
            "/guides/edit-your-business-profile",
            "/guides/set-work-hours-and-days-off",
            "/guides/choose-and-share-your-booking-link",
            "/guides/choose-how-long-client-data-is-kept",
            "/guides/export-your-business-data",
            "/guides/create-a-business",
            "/guides/join-a-business",
            "/guides/edit-your-profile",
            "/guides/change-your-email",
            "/guides/manage-your-passkeys",
            "/guides/choose-your-notifications",
            "/guides/review-privacy-and-legal-documents",
            "/guides/export-your-personal-data",
            "/guides/delete-your-account",
            "/guides/change-the-apps-appearance",
            "/guides/clients/chapters/getting-started",
            "/guides/clients/chapters/booking",
            "/guides/clients/chapters/bookings",
            "/guides/clients/chapters/account",
            "/guides/clients/chapters/privacy",
            "/guides/clients/open-a-booking-link",
            "/guides/clients/create-your-account",
            "/guides/clients/book-a-visit",
            "/guides/clients/book-again",
            "/guides/clients/check-your-bookings",
            "/guides/clients/withdraw-a-booking-request",
            "/guides/clients/edit-your-booking-profile",
            "/guides/clients/add-or-change-your-email",
            "/guides/clients/choose-your-notifications",
            "/guides/clients/review-the-legal-documents",
            "/guides/clients/export-your-personal-data",
            "/guides/clients/delete-your-account",
        ),
    )
    defaultLanguage.set("en")
    otherLanguages.set(listOf("uk", "pl"))
}

kotlin {
    configAsKobwebApplication("site")
    js {
        nodejs {
            testTask { useMocha { timeout = "10s" } }
        }
    }

    sourceSets {
        jsMain {
            resources.srcDir(tasks.named("generateWebManifest"))
            resources.srcDir(tasks.named("generateSitemap"))
            kotlin.srcDir(
                tasks.named<GenerateLegalTextsTask>("generateLegalTexts").flatMap {
                    it.outputDirectory
                },
            )
            resources.srcDir(
                tasks.named<GenerateLegalTextsTask>("generateLegalTexts").flatMap {
                    it.resourcesDirectory
                },
            )
            kotlin.srcDir(tasks.named("generateWebStrings"))
            resources.srcDir(tasks.named("copyMokoStaticFiles"))
            kotlin.srcDir(tasks.named("generateSiteBuildConfig"))
            kotlin.srcDir(tasks.named("generateOpenSourceLicenses"))
        }
        jsMain.dependencies {
            implementation(projects.core)
            implementation(projects.designsystem)
            implementation(projects.feature.business.domain.api)
            implementation(projects.feature.booking.demo)
            implementation(projects.library.money)
            implementation(projects.site.domcompat)
            implementation(libs.kmm.resources)
            implementation(libs.kobweb.compose.runtime)
            implementation(libs.compose.html.core)
            implementation(libs.kobweb.core)
            implementation(libs.kobweb.silk)
            implementation(libs.kotlinx.datetime)
        }
        jsTest.dependencies {
            implementation(projects.core.testFixtures)
            implementation(libs.test.kotlin)
            implementation(libs.kotlinx.coroutines.test)
        }
    }
}

dependencies {
    androidLicenses(projects.androidApp)
    iosLicenses(projects.shared)
    webLicenses(projects.client)
}

multiplatformResources {
    resourcesPackage.set("me.bookk.site.resources")
    resourcesClassName.set("SiteRes")
}

configurations.configureEach {
    exclude(group = "org.jetbrains.kotlin", module = "kotlin-dom-api-compat")
}

tasks.withType<org.jetbrains.kotlin.gradle.targets.js.ir.KotlinJsIrLink>().configureEach {
    compilerOptions.freeCompilerArgs.add("-Xpartial-linkage-loglevel=ERROR")
    outputs.cacheIf("moko-resources writes webpack.config.d only when the link task runs") { false }
}
