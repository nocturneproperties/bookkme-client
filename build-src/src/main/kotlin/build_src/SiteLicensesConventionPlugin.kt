package build_src

import build_src.licenses.GenerateOpenSourceLicensesTask
import build_src.licenses.OpenSourceLicenseReports
import org.gradle.api.Plugin
import org.gradle.api.Project

class SiteLicensesConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        val android = OpenSourceLicenseReports.resolvable(target, "androidLicenses")
        val ios = OpenSourceLicenseReports.resolvable(target, "iosLicenses")
        val web = OpenSourceLicenseReports.resolvable(target, "webLicenses")
        target.tasks.register(
            "generateOpenSourceLicenses",
            GenerateOpenSourceLicensesTask::class.java,
        ) {
            group = "build"
            description = "Lists the open-source libraries the apps ship with for the licences page"
            androidReports.from(android)
            iosReports.from(ios)
            webReports.from(web)
            outputDirectory.set(
                target.layout.buildDirectory.dir("generated/openSourceLicenses/kotlin"),
            )
        }
    }
}
