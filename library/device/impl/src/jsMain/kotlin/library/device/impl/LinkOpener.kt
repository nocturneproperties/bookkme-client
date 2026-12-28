package library.device.impl

internal external interface TelegramLinkHost {
    val initData: String

    fun openLink(url: String)

    fun openTelegramLink(url: String)
}

internal class LinkOpener(
    private val telegramWebApp: () -> TelegramLinkHost?,
    private val openInBrowser: (String) -> Unit,
    private val openInApp: (String) -> Unit,
) {

    fun open(url: String) {
        val webApp = telegramWebApp()?.takeIf { it.initData.isNotEmpty() }
        when {
            !url.isWebLink() -> openInApp(url)
            webApp == null -> openInBrowser(url)
            url.startsWith(TELEGRAM_LINK_PREFIX) -> webApp.openTelegramLink(url)
            else -> webApp.openLink(url)
        }
    }

    private fun String.isWebLink(): Boolean {
        return startsWith("https://") || startsWith("http://")
    }

    private companion object {
        const val TELEGRAM_LINK_PREFIX = "https://t.me/"
    }
}
