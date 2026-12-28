package library.telegram

import dev.icerock.moko.resources.desc.RawStringDesc
import dev.icerock.moko.resources.desc.desc
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runCurrent
import me.bookk.core.presentation.error.ButtonDescriptor
import me.bookk.core.presentation.error.PresentationNotification
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.designsystem.uistate.PresentationNotificationState
import me.bookk.designsystem.uistate.WebNotificationState
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class TelegramNotificationQueueTest {

    private class Fixture {
        val openedMessages = mutableListOf<String>()
        val tapped = mutableListOf<String>()
        val webApp: TelegramWebApp = js("{}").unsafeCast<TelegramWebApp>().also { app ->
            val dynamicApp = app.asDynamic()
            dynamicApp.isVersionAtLeast = { _: String -> true }
            dynamicApp.showPopup = { params: TelegramPopupParams, onClosed: (String?) -> Unit ->
                check(closePopup == null) { "WebAppPopupOpened" }
                openedMessages += params.message
                closePopup = onClosed
            }
        }
        val sut = TelegramNotificationQueue()
        private var closePopup: ((String?) -> Unit)? = null

        fun closePopup(buttonId: String? = null) {
            val close = closePopup
            closePopup = null
            close?.invoke(buttonId)
        }

        fun screenState(vararg messages: String): PresentationNotificationState {
            return WebNotificationState().also { state ->
                messages.forEach { state.add(message(it)) }
            }
        }

        fun CoroutineScope.showScreen(state: PresentationNotificationState): Job {
            val notification = state.presentationNotification.first()
            val popup = (notification as PresentationNotification.Message).popup()
            return launch { sut.presentNext(state, notification) { webApp.show(popup) } }
        }

        private fun message(text: String): PresentationNotification.Message {
            val button = ButtonDescriptor("OK".desc(), onClick = { tapped += text })
            return PresentationNotification.Message(message = text.desc(), buttons = listOf(button))
        }

        private fun PresentationNotification.Message.popup(): TelegramPopup {
            return TelegramPopup.create(
                title = null,
                message = (message as RawStringDesc).string,
                buttons = buttons.map { TelegramPopupButton.of(it, "OK") },
            )
        }
    }

    private fun PresentationNotificationState.buttonId(): String {
        val message = presentationNotification.first() as PresentationNotification.Message
        return message.buttons.first().id.toString()
    }

    @Test
    fun `opens the popup of another screen after the open one is closed`() = runUnitTest {
        given()
        val fixture = Fixture()
        val home = fixture.screenState("home")
        val services = fixture.screenState("services")
        with(fixture) { showScreen(home) }
        runCurrent()

        whenn()
        with(fixture) { showScreen(services) }
        runCurrent()
        val openedBeforeClosing = fixture.openedMessages.toList()
        fixture.closePopup()
        runCurrent()
        fixture.closePopup()

        then()
        assertEquals(listOf("home"), openedBeforeClosing)
        assertEquals(listOf("home", "services"), fixture.openedMessages)
    }

    @Test
    fun `does not repeat a popup closed after its screen was left`() = runUnitTest {
        given()
        val fixture = Fixture()
        val home = fixture.screenState("home")
        val screen = with(fixture) { showScreen(home) }
        runCurrent()

        whenn()
        screen.cancel()
        runCurrent()
        fixture.closePopup()
        runCurrent()

        then()
        assertTrue(home.presentationNotification.isEmpty())
    }

    @Test
    fun `does not repeat an open popup when its screen is shown again`() = runUnitTest {
        given()
        val fixture = Fixture()
        val home = fixture.screenState("home")
        val screen = with(fixture) { showScreen(home) }
        runCurrent()
        screen.cancel()
        runCurrent()

        whenn()
        with(fixture) { showScreen(home) }
        runCurrent()
        fixture.closePopup()
        runCurrent()
        fixture.closePopup()

        then()
        assertEquals(listOf("home"), fixture.openedMessages)
    }

    @Test
    fun `runs the action of the tapped button after its screen was left`() = runUnitTest {
        given()
        val fixture = Fixture()
        val home = fixture.screenState("home")
        val buttonId = home.buttonId()
        val screen = with(fixture) { showScreen(home) }
        runCurrent()

        whenn()
        screen.cancel()
        runCurrent()
        fixture.closePopup(buttonId)
        runCurrent()

        then()
        assertEquals(listOf("home"), fixture.tapped)
    }

    @Test
    fun `keeps a waiting notification of a screen that was left`() = runUnitTest {
        given()
        val fixture = Fixture()
        val services = fixture.screenState("services")
        with(fixture) { showScreen(screenState("home")) }
        runCurrent()
        val waitingScreen = with(fixture) { showScreen(services) }
        runCurrent()

        whenn()
        waitingScreen.cancel()
        fixture.closePopup()
        runCurrent()

        then()
        assertEquals(listOf("home"), fixture.openedMessages)
        assertEquals(1, services.presentationNotification.size)
    }
}
