import build_src.constants.ApplicationConfig

plugins {
    id(libs.plugins.convention.kmm.library.kotlin.get().pluginId)
}

kotlin {
    android {
        namespace = "${ApplicationConfig.ROOT_PACKAGE}.library.notifications.api"
    }
    sourceSets {
        commonMain.dependencies {
            implementation(projects.core)
            api(projects.core.domain)
            implementation(projects.feature.settings.domain.api)
        }
        commonTest.dependencies {
            implementation(projects.core.testFixtures)
        }
    }
}
