package me.bookk.feature.authorization.debug

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import me.bookk.core.UsedInSwift
import me.bookk.core.coroutine.DispatcherProvider
import me.bookk.feature.authorization.debug.di.debugSignInModule
import me.bookk.feature.authorization.debug.domain.SignInWithoutPasskey
import org.koin.core.context.loadKoinModules
import org.koin.mp.KoinPlatform

@UsedInSwift
fun signInWithoutPasskey(email: String) {
    loadKoinModules(debugSignInModule())
    val signIn = KoinPlatform.getKoin().get<SignInWithoutPasskey>()
    CoroutineScope(DispatcherProvider.io).launch { signIn(email) }
}
