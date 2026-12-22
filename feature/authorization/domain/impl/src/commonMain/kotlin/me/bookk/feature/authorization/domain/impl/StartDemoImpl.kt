package me.bookk.feature.authorization.domain.impl

import kotlinx.datetime.TimeZone
import library.device.api.DeviceFacade
import me.bookk.core.coroutine.runSuspendCatching
import me.bookk.core.domain.entity.Error
import me.bookk.core.domain.entity.onBusinessError
import me.bookk.feature.authorization.domain.api.InitialAppDataFetch
import me.bookk.feature.authorization.domain.api.StartDemo
import me.bookk.feature.authorization.domain.datasource.AuthErrorCodes
import me.bookk.feature.authorization.domain.datasource.authorization.AuthorizationDataSource
import me.bookk.feature.authorization.domain.datasource.authorization.DemoStartData
import me.bookk.feature.authorization.domain.datasource.authorization.SignInData
import me.bookk.feature.authorization.domain.datasource.device.DeviceDataSource
import me.bookk.feature.authorization.domain.entity.AcceptedLegalDocuments
import me.bookk.feature.authorization.domain.entity.DemoBusinessKind
import me.bookk.feature.authorization.domain.entity.TokenInfo
import me.bookk.feature.business.domain.api.business.AwaitDemoBusiness

internal class StartDemoImpl(
    private val deviceDataSource: DeviceDataSource,
    private val deviceFacade: DeviceFacade,
    private val authorizationDataSource: AuthorizationDataSource,
    private val awaitDemoBusiness: AwaitDemoBusiness,
    private val initialAppDataFetch: InitialAppDataFetch,
) : StartDemo {

    override suspend fun invoke(
        acceptedDocuments: AcceptedLegalDocuments,
        businessKind: DemoBusinessKind?,
    ) {
        val tokenInfo = startDemo(createDemoStartData(acceptedDocuments, businessKind))
        authorizationDataSource.saveAuthorizationTokens(tokenInfo)
        authorizationDataSource.invalidateClientTokens()
        awaitDemoBusiness(hasSampleData = businessKind?.hasSampleData ?: true)
        initialAppDataFetch.rawFetch()
        authorizationDataSource.setAuthorizationStatus(true)
    }

    private suspend fun createDemoStartData(
        acceptedDocuments: AcceptedLegalDocuments,
        businessKind: DemoBusinessKind?,
    ): DemoStartData {
        return DemoStartData(
            deviceInfo = SignInData.DeviceInfo(
                deviceUUID = deviceDataSource.getOrCreateDeviceUUID(),
                deviceName = deviceFacade.getDeviceName(),
            ),
            acceptedDocuments = acceptedDocuments,
            timeZone = TimeZone.currentSystemDefault(),
            businessKind = businessKind,
        )
    }

    private suspend fun startDemo(data: DemoStartData): TokenInfo {
        return runSuspendCatching { authorizationDataSource.startDemo(data) }
            .onBusinessError { throw it.toStartDemoError() }
            .getOrThrow()
    }

    private fun Error.BusinessError.toStartDemoError(): Throwable {
        return when (errorCode) {
            AuthErrorCodes.DEMO_UNAVAILABLE -> {
                StartDemo.Error.Unavailable()
            }

            AuthErrorCodes.ACCOUNT_CREATION_FAILED -> {
                StartDemo.Error.AccountCreationFailed()
            }

            AuthErrorCodes.LEGAL_DOCUMENT_VERSION_UNKNOWN -> {
                StartDemo.Error.LegalDocumentVersionUnknown()
            }

            AuthErrorCodes.LEGAL_DOCUMENTS_NOT_ACCEPTED -> {
                StartDemo.Error.LegalDocumentsNotAccepted()
            }

            else -> {
                this
            }
        }
    }
}
