package build_src.web

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

class ScriptVersionTest {
    @Test
    fun `gives the same bundle the same version`() {
        val first = ScriptVersion.of("console.log(1)".toByteArray())
        val second = ScriptVersion.of("console.log(1)".toByteArray())

        assertEquals(first, second)
        assertEquals(12, first.length)
    }

    @Test
    fun `gives a changed bundle a new version`() {
        val first = ScriptVersion.of("console.log(1)".toByteArray())
        val second = ScriptVersion.of("console.log(2)".toByteArray())

        assertNotEquals(first, second)
    }

    @Test
    fun `adds the version to the script source`() {
        val html = """<body><script src="/site.js" defer=""></script></body>"""

        val stamped = ScriptVersion.stamp(html, "site.js", "abc123")

        assertEquals("""<body><script src="/site.js?v=abc123" defer=""></script></body>""", stamped)
    }

    @Test
    fun `replaces the version of an earlier stamp`() {
        val html = """<script src="/site.js?v=aaa000"></script>"""

        val stamped = ScriptVersion.stamp(html, "site.js", "new111")

        assertEquals("""<script src="/site.js?v=new111"></script>""", stamped)
    }

    @Test
    fun `leaves other scripts alone`() {
        val html = """<script src="/client.js"></script><script src="/site.js.map"></script>"""

        val stamped = ScriptVersion.stamp(html, "site.js", "abc123")

        assertEquals(html, stamped)
    }
}
