package library.device.impl

import dev.icerock.moko.resources.desc.StringDesc
import kotlinx.browser.document
import kotlinx.browser.window
import library.device.api.DeviceFacade
import org.w3c.dom.HTMLAnchorElement
import kotlin.js.json

private external fun encodeURIComponent(value: String): String

class JsDeviceFacade : DeviceFacade {

    private val linkOpener = LinkOpener(
        telegramWebApp = { window.asDynamic().Telegram?.WebApp.unsafeCast<TelegramLinkHost?>() },
        openInBrowser = { window.open(it, "_blank", "noopener") },
        openInApp = ::clickLink,
    )

    override fun getPlatformName(): String {
        return "web"
    }

    override fun getLocaleId(): String {
        return WebLocaleId.from(StringDesc.localeType, window.navigator.language)
    }

    override fun getCurrencyCode(): String? {
        return null
    }

    override fun getDeviceName(): String {
        return BrowserDeviceName.from(window.navigator.userAgent)
    }

    override fun openUrlPreview(url: String) {
        linkOpener.open(url)
    }

    override fun openMapAt(lat: Double, lng: Double) {
        openUrlPreview("$MAP_SEARCH_URL$lat,$lng")
    }

    override fun openMapFor(address: String) {
        openUrlPreview("$MAP_SEARCH_URL${encodeURIComponent(address)}")
    }

    override fun dial(number: String) {
        clickLink("tel:$number")
    }

    override fun mail(email: String) {
        window.location.assign("mailto:$email")
    }

    override fun copyToClipboard(text: String) {
        window.navigator.clipboard.writeText(text)
    }

    override fun share(text: String) {
        val navigator = window.navigator.asDynamic()
        if (navigator.share == undefined) {
            copyToClipboard(text)
        } else {
            navigator.share(json("text" to text)).`catch` { _: dynamic -> }
        }
    }

    override fun openAppSettings() {
        return
    }

    private fun clickLink(url: String) {
        val link = document.createElement("a") as HTMLAnchorElement
        link.href = url
        document.body?.appendChild(link)
        link.click()
        link.remove()
    }

    private companion object {
        const val MAP_SEARCH_URL = "https://www.google.com/maps/search/?api=1&query="
    }
}
