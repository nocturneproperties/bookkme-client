import Foundation
import Security
import shared

final class IOSSecretKeyStore: SecretKeyStore {

	private static let service = "bookkme.keystore"

	func read(name: String) -> any SecretKeyRead {
		var item: CFTypeRef?
		let status = SecItemCopyMatching(readQuery(name: name) as CFDictionary, &item)
		switch status {
		case errSecSuccess:
			return storedKey(item)
		case errSecItemNotFound:
			return SecretKeyReadMissing.shared
		default:
			return SecretKeyReadUnavailable(cause: keychainError(status))
		}
	}

	func create(name: String, size: Int32) throws -> KotlinByteArray {
		let key = try randomKey(size: Int(size))
		try deleteItem(name: name)
		try addItem(name: name, key: key)
		return key.kotlinByteArray
	}

	private func readQuery(name: String) -> [CFString: Any] {
		var query = itemQuery(name: name)
		query[kSecReturnData] = true
		query[kSecMatchLimit] = kSecMatchLimitOne
		return query
	}

	private func storedKey(_ item: CFTypeRef?) -> any SecretKeyRead {
		guard let data = item as? Data else {
			return SecretKeyReadUnavailable(cause: SecretKeyStoreException(message: "Keychain item has no data"))
		}
		return SecretKeyReadAvailable(key: data.kotlinByteArray)
	}

	private func randomKey(size: Int) throws -> Data {
		var bytes = [UInt8](repeating: 0, count: size)
		let status = SecRandomCopyBytes(kSecRandomDefault, size, &bytes)
		guard status == errSecSuccess else { throw keychainError(status).asError() }
		return Data(bytes)
	}

	private func deleteItem(name: String) throws {
		let status = SecItemDelete(itemQuery(name: name) as CFDictionary)
		guard status == errSecSuccess || status == errSecItemNotFound else { throw keychainError(status).asError() }
	}

	private func addItem(name: String, key: Data) throws {
		var attributes = itemQuery(name: name)
		attributes[kSecValueData] = key
		attributes[kSecAttrAccessible] = kSecAttrAccessibleAfterFirstUnlockThisDeviceOnly
		let status = SecItemAdd(attributes as CFDictionary, nil)
		guard status == errSecSuccess else { throw keychainError(status).asError() }
	}

	private func itemQuery(name: String) -> [CFString: Any] {
		[
			kSecClass: kSecClassGenericPassword,
			kSecAttrService: Self.service,
			kSecAttrAccount: name,
		]
	}

	private func keychainError(_ status: OSStatus) -> SecretKeyStoreException {
		SecretKeyStoreException(message: "Keychain operation failed with status \(status)")
	}
}

private extension Data {

	var kotlinByteArray: KotlinByteArray {
		let array = KotlinByteArray(size: Int32(count))
		for (index, byte) in enumerated() {
			array.set(index: Int32(index), value: Int8(bitPattern: byte))
		}
		return array
	}
}
