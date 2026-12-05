package build_src.site

import kotlinx.html.HEAD
import kotlinx.html.link
import kotlinx.html.meta

class SiteHead(
    private val name: String,
    private val origin: String,
    private val lightBackground: String,
    private val darkBackground: String,
) {
    fun HEAD.render() {
        icons()
        themeColors()
        shareTags()
    }

    private fun HEAD.icons() {
        link(rel = "icon", href = "/favicon.ico") { attributes["sizes"] = "32x32" }
        link(rel = "icon", href = "/favicon.svg", type = "image/svg+xml")
        link(rel = "apple-touch-icon", href = "/apple-touch-icon.png")
        link(rel = "manifest", href = "/${WebManifest.FILE_NAME}")
    }

    private fun HEAD.themeColors() {
        meta(name = "theme-color", content = lightBackground) {
            attributes["media"] = "(prefers-color-scheme: light)"
        }
        meta(name = "theme-color", content = darkBackground) {
            attributes["media"] = "(prefers-color-scheme: dark)"
        }
    }

    private fun HEAD.shareTags() {
        meta(content = "website") { attributes["property"] = "og:type" }
        meta(content = name) { attributes["property"] = "og:site_name" }
        meta(content = "$origin/share-image.png") { attributes["property"] = "og:image" }
        meta(content = "1200") { attributes["property"] = "og:image:width" }
        meta(content = "630") { attributes["property"] = "og:image:height" }
        meta(name = "twitter:card", content = "summary_large_image")
    }
}
