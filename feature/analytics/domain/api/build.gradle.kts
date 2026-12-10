import build_src.constants.ApplicationConfig

plugins {
    id(libs.plugins.convention.kmm.library.kotlin.get().pluginId)
}

kotlin {
    android {
        namespace = "${ApplicationConfig.ROOT_PACKAGE}.feature.analytics.domain.api"
    }
    sourceSets {
        commonMain.dependencies {
            api(projects.library.money)
        }
        commonTest.dependencies {
            implementation(projects.core.testFixtures)
        }
    }
}
