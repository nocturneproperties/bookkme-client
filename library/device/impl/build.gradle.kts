import build_src.constants.ApplicationConfig

plugins {
    id(libs.plugins.convention.kmm.library.kotlin.get().pluginId)
}

kotlin {
    android {
        namespace = "${ApplicationConfig.ROOT_PACKAGE}.library.device.impl"
    }
    sourceSets {
        androidMain.dependencies {
            implementation(libs.androidx.core)
        }
        commonMain.dependencies {
            implementation(projects.core)
            implementation(projects.library.device.api)
        }
        jsMain.dependencies {
            implementation(libs.kmm.resources)
        }
        commonTest.dependencies {
            implementation(projects.core.testFixtures)
        }
    }
}
