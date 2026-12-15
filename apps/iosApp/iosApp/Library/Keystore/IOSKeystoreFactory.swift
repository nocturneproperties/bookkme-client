import shared

final class IOSKeystoreFactory: KeystoreModuleFactory {

	func createSecretKeyStore() -> any SecretKeyStore {
		IOSSecretKeyStore()
	}
}
