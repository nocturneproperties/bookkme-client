import build_src.constants.ApplicationConfig

plugins {
    id(libs.plugins.convention.kmm.database.get().pluginId)
    id(libs.plugins.convention.sqlite.get().pluginId)
}

kotlin {
    android {
        namespace = "${ApplicationConfig.ROOT_PACKAGE}.database.business"
    }
    sourceSets {
        commonMain.dependencies {
            api(projects.database.schema)
            implementation(projects.core)
            implementation(projects.library.encryption.api)
            implementation(projects.library.crashreporting.api)
            implementation(libs.okio)
        }
        androidMain.dependencies {
            implementation(libs.sqlcipher.android)
        }
        iosMain.dependencies {
            implementation(libs.room.sqlite.framework)
        }
        commonTest.dependencies {
            implementation(projects.core.testFixtures)
            implementation(libs.okio.fakefilesystem)
        }
        getByName("androidHostTest").dependencies {
            runtimeOnly("androidx.sqlite:sqlite-bundled-jvm:${libs.versions.sqlite.get()}")
        }
    }
}

room3 {
    schemaDirectory("$projectDir/schemas")
}
