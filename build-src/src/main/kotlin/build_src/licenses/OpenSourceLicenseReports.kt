package build_src.licenses

import org.gradle.api.Project
import org.gradle.api.artifacts.Configuration
import org.gradle.api.attributes.Usage

object OpenSourceLicenseReports {
    const val ELEMENTS = "openSourceLicenseElements"
    private const val USAGE = "bookkme-open-source-licenses"

    fun consumable(project: Project): Configuration {
        return project.configurations.create(ELEMENTS) {
            isCanBeConsumed = true
            isCanBeResolved = false
            isVisible = false
            attributes.attribute(Usage.USAGE_ATTRIBUTE, project.usage())
        }
    }

    fun resolvable(project: Project, name: String): Configuration {
        return project.configurations.create(name) {
            isCanBeConsumed = false
            isCanBeResolved = true
            isVisible = false
            isTransitive = false
            attributes.attribute(Usage.USAGE_ATTRIBUTE, project.usage())
        }
    }

    private fun Project.usage(): Usage {
        return objects.named(Usage::class.java, USAGE)
    }
}
