package build_src.site

import org.gradle.api.provider.ListProperty
import org.gradle.api.provider.Property

abstract class SiteExtension {
    abstract val origin: Property<String>

    abstract val pagePaths: ListProperty<String>

    abstract val guidePaths: ListProperty<String>

    abstract val defaultLanguage: Property<String>

    abstract val otherLanguages: ListProperty<String>
}
