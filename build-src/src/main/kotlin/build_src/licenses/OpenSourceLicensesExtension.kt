package build_src.licenses

import org.gradle.api.file.RegularFileProperty
import org.gradle.api.provider.ListProperty

abstract class OpenSourceLicensesExtension {
    abstract val swiftPackages: RegularFileProperty

    abstract val sources: ListProperty<SourceComponent>
}
