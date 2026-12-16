import build_src.constants.ApplicationConfig

plugins {
    id(libs.plugins.convention.kmm.library.kotlin.get().pluginId)
}

kotlin {
    android {
        namespace = "${ApplicationConfig.ROOT_PACKAGE}.library.encryption.impl"
    }
    sourceSets {
        commonMain.dependencies {
            api(projects.library.encryption.api)
        }
        androidMain.dependencies {
            implementation(libs.okio)
        }
        commonTest.dependencies {
            implementation(projects.core.testFixtures)
            implementation(libs.okio.fakefilesystem)
        }
    }
}
