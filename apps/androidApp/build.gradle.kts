import build_src.constants.ApplicationConfig
import build_src.constants.ProductFlavour
import build_src.tools.libs
import com.android.build.api.dsl.ApkSigningConfig
import com.google.firebase.appdistribution.gradle.firebaseAppDistribution
import java.util.Properties

plugins {
    id(libs.plugins.convention.android.application.get().pluginId)
    id(libs.plugins.convention.licenses.get().pluginId)
}

fun loadProperties(fileName: String): Properties {
    val propertiesFile = file(fileName)
    return Properties().apply {
        if (propertiesFile.exists()) {
            propertiesFile.inputStream().use { load(it) }
        }
    }
}

fun ApkSigningConfig.readFrom(properties: Properties, key: String, defaultStoreFile: String) {
    keyAlias = properties.getProperty("${key}KeyAlias").orEmpty()
    keyPassword = properties.getProperty("${key}KeyPassword").orEmpty()
    storeFile = file(properties.getProperty("${key}StoreFile") ?: defaultStoreFile)
    storePassword = properties.getProperty("${key}StorePassword").orEmpty()
}

val keystoreProperties = loadProperties("keystore.properties")
val releaseKeystoreProperties = loadProperties("keystore.release.properties")

android {
    namespace = ApplicationConfig.ROOT_PACKAGE

    ndkVersion = "30.0.14904198"

    defaultConfig {
        applicationId = ApplicationConfig.ROOT_PACKAGE
        versionCode = ApplicationConfig.VERSION_CODE
        versionName = ApplicationConfig.VERSION_NAME
    }

    signingConfigs {
        getByName("debug") {
            keyAlias = keystoreProperties.getProperty("debugKeyAlias")
            keyPassword = keystoreProperties.getProperty("debugKeyPassword")
            storeFile = keystoreProperties.getProperty("debugStoreFile")?.let(::file)
            storePassword = keystoreProperties.getProperty("debugStorePassword")
        }
        create("stage") {
            readFrom(keystoreProperties, "stage", "keystore/stage.jks")
        }
        create("prod") {
            readFrom(releaseKeystoreProperties, "prod", "keystore/production.jks")
        }
    }

    productFlavors {
        getByName(ProductFlavour.DEV.title) {
            signingConfig = signingConfigs.getByName("debug")
        }
        getByName(ProductFlavour.STAGE.title) {
            signingConfig = signingConfigs.getByName("stage")
        }
        getByName(ProductFlavour.PROD.title) {
            signingConfig = signingConfigs.getByName("prod")
        }
    }

    buildTypes {
        getByName("debug") {
            signingConfig = null
            firebaseAppDistribution {
                groups = "qa"
            }
        }
        getByName("release") {
            firebaseAppDistribution {
                groups = "qa"
            }
        }
    }
}

dependencies {
    implementation(projects.shared)
    implementation(libs.androidx.splash)

    implementation(libs.koin.core)
    implementation(libs.koin.android)
    implementation(platform(libs.compose.bom))
    implementation(libs.compose.ui)
    debugImplementation(libs.compose.ui.tooling)
    implementation(libs.compose.material3)
    implementation(libs.navigation3.runtime)
    implementation(libs.navigation3.ui)
    implementation(libs.androidx.lifecycle.viewmodel.navigation3)
    implementation(libs.androidx.activity.compose)

    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.crashlytics)
    implementation(libs.play.billing)

    implementation(projects.library.credentials.impl)
    implementation(projects.library.encryption.impl)
}
