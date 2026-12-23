import build_src.constants.ApplicationConfig

plugins {
    id(libs.plugins.convention.kmm.library.kotlin.get().pluginId)
}

kotlin {
    android {
        namespace = "${ApplicationConfig.ROOT_PACKAGE}.feature.business.domain.api"
    }
    sourceSets {
        commonMain.dependencies {
            implementation(projects.core.domain)
            api(projects.library.notifications.api)
            api(projects.library.money)
            api(projects.feature.authorization.domain.api)
        }
    }
}
