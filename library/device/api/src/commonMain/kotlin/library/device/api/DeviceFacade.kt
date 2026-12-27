package library.device.api

interface DeviceFacade {
    fun getPlatformName(): String
    fun getLocaleId(): String
    fun getCurrencyCode(): String?
    fun getDeviceName(): String
    fun openUrlPreview(url: String)
    fun openMapAt(lat: Double, lng: Double)
    fun openMapFor(address: String)
    fun dial(number: String)
    fun mail(email: String)
    fun copyToClipboard(text: String)
    fun share(text: String)
    fun openAppSettings()
}
