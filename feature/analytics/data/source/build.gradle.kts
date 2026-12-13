import build_src.constants.ApplicationConfig

plugins {
    id(libs.plugins.convention.kmm.library.kotlin.get().pluginId)
}

kotlin {
    android {
        namespace = "${ApplicationConfig.ROOT_PACKAGE}.feature.analytics.data.source"
    }
    sourceSets {
        commonMain.dependencies {
            implementation(projects.feature.analytics.domain.api)
        }
    }
}
