package me.bookk.feature.booking.demo

import library.device.api.DeviceFacade

internal class DemoDeviceFacade : DeviceFacade {
    override fun getPlatformName(): String {
        return "web"
    }

    override fun getLocaleId(): String {
        return "en"
    }

    override fun getCurrencyCode(): String? {
        return null
    }

    override fun getDeviceName(): String {
        return "demo"
    }

    override fun openUrlPreview(url: String) {
    }

    override fun openMapAt(lat: Double, lng: Double) {
    }

    override fun openMapFor(address: String) {
    }

    override fun dial(number: String) {
    }

    override fun mail(email: String) {
    }

    override fun copyToClipboard(text: String) {
    }

    override fun share(text: String) {
    }

    override fun openAppSettings() {
    }
}
