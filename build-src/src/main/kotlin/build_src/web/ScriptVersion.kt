package build_src.web

import java.security.MessageDigest

internal object ScriptVersion {
    private const val LENGTH = 12

    fun of(bundle: ByteArray): String {
        return MessageDigest.getInstance("SHA-256")
            .digest(bundle)
            .joinToString("") { "%02x".format(it) }
            .take(LENGTH)
    }

    fun stamp(html: String, script: String, version: String): String {
        val source = Regex("""src="/${Regex.escape(script)}(?:\?v=[0-9a-f]+)?"""")
        return source.replace(html, """src="/$script?v=$version"""")
    }
}
