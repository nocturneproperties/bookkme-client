import shared

final class IOSEncryptionModuleFactory: EncryptionModuleFactory {

	func createSecretKeyStore() -> any SecretKeyStore {
		IOSSecretKeyStore()
	}

	func createAuthenticatedCipher() -> any AuthenticatedCipher {
		IOSAuthenticatedCipher()
	}
}
