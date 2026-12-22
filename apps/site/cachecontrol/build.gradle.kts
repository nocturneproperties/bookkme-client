plugins {
    alias(libs.plugins.kotlin.jvm)
}

group = "me.bookk.site.cachecontrol"
version = "1.0"

kotlin {
    jvmToolchain(21)
}

dependencies {
    compileOnly(libs.kobweb.server.plugin)
    testImplementation(kotlin("test"))
}

tasks.test {
    useJUnitPlatform()
}
