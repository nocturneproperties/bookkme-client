enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")
pluginManagement {
    includeBuild("build-src")
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}
plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "Bookk"

// Shared
include(":shared")
include(":shared:common")
include(":database:schema")
include(":database:business")
include(":database:client")

// App
include(":androidApp")
project(":androidApp").projectDir = file("apps/androidApp")

// Web
include(":site")
include(":site:domcompat")
include(":site:cachecontrol")
include(":client")
project(":site").projectDir = file("apps/site")
project(":site:domcompat").projectDir = file("apps/site/domcompat")
project(":site:cachecontrol").projectDir = file("apps/site/cachecontrol")
project(":client").projectDir = file("apps/client")

// Core
include(":designsystem")
include(":core")
include(":core:data")
include(":core:domain")
include(":core:presentation")
include(":core:testFixtures")
include(":designsystem:testFixtures")

// Library
include(":library:cache:api")
include(":library:cache:impl")
include(":library:credentials:api")
include(":library:credentials:impl")
include(":library:encryption:api")
include(":library:encryption:impl")
include(":library:permissions:api")
include(":library:permissions:impl")
include(":library:files:api")
include(":library:files:impl")
include(":library:images:api")
include(":library:images:impl")
include(":library:device:api")
include(":library:device:impl")
include(":library:money")
include(":library:biometry:api")
include(":library:biometry:impl")
include(":library:validation:api")
include(":library:validation:impl")
include(":library:picker")
include(":library:telegram")
include(":library:notifications:api")
include(":library:notifications:impl")
include(":library:crashreporting:api")

// Authorization
include(":feature:authorization:data")
include(":feature:authorization:data:source")
include(":feature:authorization:debug")
include(":feature:authorization:domain:api")
include(":feature:authorization:domain:impl")
include(":feature:authorization:presentation")

// Settings
include(":feature:settings:data")
include(":feature:settings:domain:api")
include(":feature:settings:domain:impl")
include(":feature:settings:data:source")
include(":feature:settings:presentation")

// Dashboard
include(":feature:dashboard:presentation")

// Business
include(":feature:business:data")
include(":feature:business:data:source")
include(":feature:business:domain:api")
include(":feature:business:domain:impl")
include(":feature:business:presentation")

// Clients
include(":feature:clients:data")
include(":feature:clients:data:source")
include(":feature:clients:domain:api")
include(":feature:clients:domain:impl")
include(":feature:clients:presentation")

// Services
include(":feature:services:data")
include(":feature:services:data:source")
include(":feature:services:domain:api")
include(":feature:services:domain:impl")
include(":feature:services:presentation")

// Employees
include(":feature:employees:data")
include(":feature:employees:data:source")
include(":feature:employees:domain:api")
include(":feature:employees:domain:impl")
include(":feature:employees:presentation")

// Analytics
include(":feature:analytics:data")
include(":feature:analytics:data:source")
include(":feature:analytics:domain:api")
include(":feature:analytics:domain:impl")
include(":feature:analytics:presentation")

// Appointments
include(":feature:appointments:data")
include(":feature:appointments:data:source")
include(":feature:appointments:domain:api")
include(":feature:appointments:domain:impl")
include(":feature:appointments:presentation")
include(":feature:booking:data")
include(":feature:booking:data:source")
include(":feature:booking:domain:api")
include(":feature:booking:domain:impl")
include(":feature:booking:presentation")
include(":feature:booking:demo")
