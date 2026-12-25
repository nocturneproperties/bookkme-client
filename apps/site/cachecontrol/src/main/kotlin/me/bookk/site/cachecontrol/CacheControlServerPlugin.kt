package me.bookk.site.cachecontrol

import com.varabyte.kobweb.server.plugin.KobwebServerPlugin
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.Application
import io.ktor.server.application.createApplicationPlugin
import io.ktor.server.application.hooks.ResponseBodyReadyForSend
import io.ktor.server.application.install
import io.ktor.server.request.path

class CacheControlServerPlugin : KobwebServerPlugin {
    override fun configure(application: Application) {
        application.install(CacheControlHeaders)
    }
}

private val CacheControlHeaders = createApplicationPlugin("BookkmeCacheControl") {
    on(ResponseBodyReadyForSend) { call, content ->
        if (call.response.headers[HttpHeaders.CacheControl] != null) return@on
        val header = CacheControlPolicy.header(
            path = call.request.path(),
            status = (content.status ?: call.response.status() ?: HttpStatusCode.OK).value,
            hasVersion = call.request.queryParameters.contains(VERSION_PARAMETER),
            contentType = content.contentType?.withoutParameters()?.toString(),
        )
        header?.let { call.response.headers.append(HttpHeaders.CacheControl, it) }
    }
}

private const val VERSION_PARAMETER = "v"
