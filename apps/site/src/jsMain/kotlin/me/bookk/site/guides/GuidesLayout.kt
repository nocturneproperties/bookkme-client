package me.bookk.site.guides

import androidx.compose.runtime.Composable
import com.varabyte.kobweb.compose.foundation.layout.ColumnScope
import com.varabyte.kobweb.core.PageContext
import com.varabyte.kobweb.core.data.getValue
import com.varabyte.kobweb.core.layout.Layout

const val GUIDES_LAYOUT_ID = "me.bookk.site.guides.GuidesLayout"

class GuidesLayoutData(
    val audience: GuideAudience,
    val currentGuide: Guide? = null,
)

@Composable
@Layout(".layout.PageLayout")
fun GuidesLayout(ctx: PageContext, content: @Composable ColumnScope.() -> Unit) {
    val data: GuidesLayoutData = ctx.data.getValue()
    GuideShell(data.audience, data.currentGuide, content)
}
