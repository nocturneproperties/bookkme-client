import build_src.constants.ApplicationConfig

plugins {
    id(libs.plugins.convention.kmm.library.kotlin.get().pluginId)
}

kotlin {
    android {
        namespace = "${ApplicationConfig.ROOT_PACKAGE}.library.keystore.impl"
    }
    sourceSets {
        commonMain.dependencies {
            api(projects.library.keystore.api)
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
