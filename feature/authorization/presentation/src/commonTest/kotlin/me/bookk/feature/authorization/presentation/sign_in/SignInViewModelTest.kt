package me.bookk.feature.authorization.presentation.sign_in

import dev.icerock.moko.resources.desc.desc
import dev.icerock.moko.resources.desc.image.ImageDesc
import dev.mokkery.answering.returns
import dev.mokkery.answering.throws
import dev.mokkery.everySuspend
import dev.mokkery.mock
import dev.mokkery.verifySuspend
import me.bookk.android.feature.authorization.resources.AuthRes
import me.bookk.core.presentation.VmArgs
import me.bookk.core.presentation.error.PresentationNotification
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.designsystem.resources.icon.play
import me.bookk.designsystem.test.FakeErrorMapper
import me.bookk.designsystem.test.TestException
import me.bookk.designsystem.test.ViewModelTestDispatchers
import me.bookk.designsystem.test.assertMappedSingle
import me.bookk.designsystem.test.assertSingle
import me.bookk.feature.authorization.domain.api.SignIn
import me.bookk.feature.authorization.presentation.FakeAuthStateFactory
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class SignInViewModelTest {

    private val dispatchers = ViewModelTestDispatchers()

    @BeforeTest
    fun setUp() {
        dispatchers.install()
    }

    @AfterTest
    fun tearDown() {
        dispatchers.uninstall()
    }

    private class Fixture {
        val signIn = mock<SignIn>()
        val errorMapper = FakeErrorMapper()

        fun sut() = SignInViewModel(
            signIn = signIn,
            stateFactory = FakeAuthStateFactory(),
            vmArgs = VmArgs(errorMapper),
        )
    }

    @Test
    fun `signs in and stops loading`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.signIn() } returns Unit
        val sut = fixture.sut()

        whenn()
        sut.onSignInClick()

        then()
        verifySuspend { fixture.signIn() }
        assertTrue(sut.uiState.notification.presentationNotification.isEmpty())
        assertFalse(sut.uiState.signInButton.isLoading)
    }

    @Test
    fun `shows message when passkey has no account`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.signIn() } throws SignIn.Error.NoAccountForThisPasskey()
        val sut = fixture.sut()

        whenn()
        sut.onSignInClick()

        then()
        sut.uiState.notification.assertSingle<PresentationNotification.Message>()
        assertTrue(fixture.errorMapper.mappedErrors.isEmpty())
    }

    @Test
    fun `shows message when passkey verification fails`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.signIn() } throws SignIn.Error.PasskeyVerificationFailed()
        val sut = fixture.sut()

        whenn()
        sut.onSignInClick()

        then()
        sut.uiState.notification.assertSingle<PresentationNotification.Message>()
    }

    @Test
    fun `shows message when device has no passkeys`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.signIn() } throws SignIn.Error.NoCredentialsAvailable()
        val sut = fixture.sut()

        whenn()
        sut.onSignInClick()

        then()
        sut.uiState.notification.assertSingle<PresentationNotification.Message>()
    }

    @Test
    fun `shows mapped error when sign in fails unexpectedly`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.signIn() } throws TestException()
        val sut = fixture.sut()

        whenn()
        sut.onSignInClick()

        then()
        fixture.errorMapper.assertMappedSingle(TestException::class)
        assertFalse(sut.uiState.signInButton.isLoading)
    }

    @Test
    fun `labels the sign in, troubleshoot and sign up buttons`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(AuthRes.strings.sign_in_passkey_button.desc(), sut.uiState.signInButton.text)
        assertEquals(
            AuthRes.strings.sign_in_troubleshoot_button.desc(),
            sut.uiState.troubleshootButton.text,
        )
        assertEquals(AuthRes.strings.sign_in_sign_up_button.desc(), sut.uiState.signUpButton.text)
    }

    @Test
    fun `offers the demo with its length and what it holds`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(AuthRes.strings.sign_in_demo_headline.desc(), sut.uiState.demoHeadline)
        assertEquals(AuthRes.strings.sign_in_demo_button.desc(), sut.uiState.demoButton.text)
        assertEquals(ImageDesc.play, sut.uiState.demoButton.icon)
        assertEquals(AuthRes.strings.sign_in_demo_length.desc(), sut.uiState.demoLength)
        assertEquals(
            AuthRes.strings.sign_in_demo_description.desc(),
            sut.uiState.demoDescription,
        )
    }

    @Test
    fun `opens the demo start screen from the demo row`() = runUnitTest {
        given()
        val sut = Fixture().sut()

        whenn()
        sut.uiState.demoButton.onClick?.invoke()

        then()
        assertEquals(
            listOf<SignInNavigationDestination>(SignInNavigationDestination.Demo),
            sut.uiState.navigation.navigationDestination,
        )
    }

    @Test
    fun `pushes main destination on back`() = runUnitTest {
        given()
        val sut = Fixture().sut()

        whenn()
        sut.onBackClick()

        then()
        assertEquals(
            listOf<SignInNavigationDestination>(SignInNavigationDestination.Main),
            sut.uiState.navigation.navigationDestination,
        )
    }
}
