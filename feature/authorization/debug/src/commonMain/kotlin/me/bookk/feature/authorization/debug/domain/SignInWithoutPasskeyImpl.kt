package me.bookk.feature.authorization.debug.domain

import library.device.api.DeviceFacade
import me.bookk.feature.authorization.domain.api.InitialAppDataFetch
import me.bookk.feature.authorization.domain.api.IsUserLoggedIn
import me.bookk.feature.authorization.domain.datasource.authorization.AuthorizationDataSource
import me.bookk.feature.authorization.domain.datasource.authorization.SignInData
import me.bookk.feature.authorization.domain.datasource.device.DeviceDataSource

internal class SignInWithoutPasskeyImpl(
    private val isUserLoggedIn: IsUserLoggedIn,
    private val deviceDataSource: DeviceDataSource,
    private val deviceFacade: DeviceFacade,
    private val debugSignInDataSource: DebugSignInDataSource,
    private val authorizationDataSource: AuthorizationDataSource,
    private val initialAppDataFetch: InitialAppDataFetch,
) : SignInWithoutPasskey {

    override suspend fun invoke(email: String) {
        if (isUserLoggedIn()) return

        val tokenInfo = debugSignInDataSource.signIn(email, thisDevice())
        authorizationDataSource.saveAuthorizationTokens(tokenInfo)
        authorizationDataSource.invalidateClientTokens()
        initialAppDataFetch.rawFetch()
        authorizationDataSource.setAuthorizationStatus(true)
    }

    private suspend fun thisDevice(): SignInData.DeviceInfo {
        return SignInData.DeviceInfo(
            deviceUUID = deviceDataSource.getOrCreateDeviceUUID(),
            deviceName = deviceFacade.getDeviceName(),
        )
    }
}
