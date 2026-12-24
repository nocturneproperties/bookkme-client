import build_src.constants.ApplicationConfig
import build_src.tools.libs

plugins {
    id(libs.plugins.convention.kmm.library.kotlin.get().pluginId)
    alias(libs.plugins.kotlin.serialization)
}

kotlin {
    android {
        namespace = "${ApplicationConfig.ROOT_PACKAGE}.feature.authorization.debug"
    }
    sourceSets {
        all {
            languageSettings.optIn("kotlinx.serialization.ExperimentalSerializationApi")
        }
        commonMain.dependencies {
            implementation(projects.core)
            implementation(projects.core.domain)
            implementation(projects.core.data)
            implementation(projects.feature.authorization.domain.api)
            implementation(projects.feature.authorization.data.source)
            implementation(projects.library.device.api)
            implementation(libs.ktor.client.resources)
            implementation(libs.kotlin.serialization)
        }
        commonTest.dependencies {
            implementation(libs.ktor.client.negotiation)
            implementation(libs.ktor.client.mock)
            implementation(libs.ktor.client.protobuf)
            implementation(projects.core.testFixtures)
        }
    }
}
