plugins {
    id(libs.plugins.convention.kmm.web.get().pluginId)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.kmm.resources)
}

group = "me.bookk.feature.booking.demo"
version = "1.0-SNAPSHOT"

kotlin {
    js {
        browser {
            testTask { enabled = false }
        }
        nodejs {
            testTask { useMocha { timeout = "10s" } }
        }
    }

    sourceSets {
        jsMain.dependencies {
            implementation(projects.core)
            implementation(projects.core.presentation)
            implementation(projects.designsystem)
            implementation(projects.library.device.api)
            implementation(projects.library.money)
            implementation(projects.library.telegram)
            implementation(projects.feature.booking.domain.api)
            implementation(projects.feature.booking.presentation)
            implementation(libs.koin.core)
            implementation(libs.kmm.resources)
            implementation(libs.kotlinx.datetime)
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.kobweb.compose.runtime)
            implementation(libs.compose.html.core)
            implementation(libs.kobweb.core)
            implementation(libs.kobweb.silk)
        }
        jsTest.dependencies {
            implementation(projects.core.testFixtures)
            implementation(projects.designsystem.testFixtures)
            implementation(libs.test.kotlin)
            implementation(libs.kotlinx.coroutines.test)
        }
    }
}

multiplatformResources {
    resourcesPackage.set("me.bookk.feature.booking.demo.resources")
    resourcesClassName.set("BookingDemoRes")
}
