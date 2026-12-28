package library.device.impl

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.Intent.FLAG_ACTIVITY_NEW_TASK
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.getSystemService
import androidx.core.net.toUri
import library.device.api.DeviceFacade
import me.bookk.core.Logger
import java.util.Currency
import java.util.Locale

class AndroidDeviceFacade(
    private val appContext: Context,
) : DeviceFacade {

    private val logger = Logger.create("DeviceFacade")

    override fun getPlatformName(): String {
        return "android"
    }

    override fun getLocaleId(): String {
        return Locale.getDefault(Locale.Category.FORMAT).toLanguageTag()
    }

    override fun getCurrencyCode(): String? {
        return runCatching { Currency.getInstance(Locale.getDefault(Locale.Category.FORMAT)) }
            .getOrNull()
            ?.currencyCode
    }

    override fun getDeviceName(): String {
        if (Build.MODEL.startsWith(Build.MANUFACTURER)) return Build.MODEL
        return buildString {
            append(Build.MANUFACTURER)
            append(" ")
            append(Build.MODEL)
        }
    }

    override fun openUrlPreview(url: String) {
        val browserIntent = Intent(Intent.ACTION_VIEW, url.toUri())
            .addFlags(FLAG_ACTIVITY_NEW_TASK)
        runCatching { appContext.startActivity(browserIntent) }
    }

    override fun openMapAt(lat: Double, lng: Double) {
        val geoUrl = "geo:$lat,$lng?z=15"
        openUrlPreview(geoUrl)
    }

    override fun openMapFor(address: String) {
        openUrlPreview("geo:0,0?q=${Uri.encode(address)}")
    }

    override fun dial(number: String) {
        val intent = Intent(Intent.ACTION_DIAL, "tel:$number".toUri())
            .addFlags(FLAG_ACTIVITY_NEW_TASK)
        runCatching { appContext.startActivity(intent) }
            .onFailure { logger.e(it) }
    }

    override fun mail(email: String) {
        val intent = Intent(Intent.ACTION_SENDTO, "mailto:$email".toUri())
            .addFlags(FLAG_ACTIVITY_NEW_TASK)
        runCatching { appContext.startActivity(Intent.createChooser(intent, "Chooser Title")) }
            .onFailure { logger.e(it) }
    }

    override fun openAppSettings() {
        val intent = Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.fromParts("package", appContext.packageName, null),
        ).addFlags(FLAG_ACTIVITY_NEW_TASK)
        runCatching { appContext.startActivity(intent) }
            .onFailure { logger.e(it) }
    }

    override fun copyToClipboard(text: String) {
        val clipboardManager = appContext.getSystemService<ClipboardManager>()
        clipboardManager?.setPrimaryClip(ClipData.newPlainText(text, text))
    }

    override fun share(text: String) {
        val intent = Intent(Intent.ACTION_SEND)
            .setType(TEXT_MIME_TYPE)
            .putExtra(Intent.EXTRA_TEXT, text)
        val chooser = Intent.createChooser(intent, null)
            .addFlags(FLAG_ACTIVITY_NEW_TASK)
        runCatching { appContext.startActivity(chooser) }
            .onFailure { logger.e(it) }
    }

    private companion object {
        const val TEXT_MIME_TYPE = "text/plain"
    }
}
