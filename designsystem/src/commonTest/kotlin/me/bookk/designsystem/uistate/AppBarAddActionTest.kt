package me.bookk.designsystem.uistate

import dev.icerock.moko.resources.desc.StringDesc
import dev.icerock.moko.resources.desc.desc
import dev.icerock.moko.resources.desc.image.ImageDesc
import me.bookk.core.presentation.error.ActionType
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.designsystem.convenience.FakeListState
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertSame
import kotlin.test.assertTrue

class AppBarAddActionTest {

    private class Fixture {
        val appBar = TestAppBarState()
    }

    @Test
    fun `addAction appends the action after the existing actions`() = runUnitTest {
        given()
        val fixture = Fixture()
        val existing = fixture.appBar.addAction(contentDescription = "Share".desc(), onClick = {})

        whenn()
        val save = fixture.appBar.addAction(contentDescription = "Save".desc(), onClick = {})

        then()
        assertEquals(listOf(existing, save), fixture.appBar.actions.items)
    }

    @Test
    fun `addAction returns the action it adds`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val save = fixture.appBar.addAction(contentDescription = "Save".desc(), onClick = {})

        then()
        assertSame(save, fixture.appBar.actions.items.single())
    }

    @Test
    fun `addAction is enabled and visible by default`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val save = fixture.appBar.addAction(contentDescription = "Save".desc(), onClick = {})

        then()
        assertTrue(save.isEnabled)
        assertTrue(save.isVisible)
    }

    @Test
    fun `addAction applies the given enabled and visible flags`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val save = fixture.appBar.addAction(
            contentDescription = "Save".desc(),
            isEnabled = false,
            isVisible = false,
            onClick = {},
        )

        then()
        assertFalse(save.isEnabled)
        assertFalse(save.isVisible)
    }

    @Test
    fun `addAction calls the given onClick when the action is clicked`() = runUnitTest {
        given()
        val fixture = Fixture()
        var clicks = 0
        val save = fixture.appBar.addAction(contentDescription = "Save".desc(), onClick = {
            clicks++
        })

        whenn()
        save.onClick()

        then()
        assertEquals(1, clicks)
    }
}

private class TestAppBarState : AppBarState {
    override var title: StringDesc = "".desc()
    override var subtitle: StringDesc? = null
    override var onBackClick: (() -> Unit)? = null
    override var size: TopBarSize = TopBarSize.SMALL
    override val actions = FakeListState<AppBarActionState>()
    override var id: String = "app_bar"
    override var isVisible: Boolean = true

    override fun createAction(): AppBarActionState {
        return TestAppBarActionState()
    }

    override fun refreshIdentity() = Unit
}

private class TestAppBarActionState : AppBarActionState {
    override var icon: ImageDesc? = null
    override var contentDescription: StringDesc = "".desc()
    override var type: ActionType = ActionType.POSITIVE
    override var isEnabled: Boolean = true
    override var isLoading: Boolean = false
    override var onClick: () -> Unit = {}
    override var id: String = "action"
    override var isVisible: Boolean = true

    override fun refreshIdentity() = Unit
}
