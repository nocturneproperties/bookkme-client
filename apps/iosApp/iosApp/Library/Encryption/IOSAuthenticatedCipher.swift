import CryptoKit
import Foundation
import shared

final class IOSAuthenticatedCipher: AuthenticatedCipher {

	func seal(key: KotlinByteArray, plaintext: KotlinByteArray, associatedData: KotlinByteArray) throws -> KotlinByteArray {
		let box = try AES.GCM.seal(plaintext.data, using: SymmetricKey(data: key.data), authenticating: associatedData.data)
		guard let combined = box.combined else {
			throw SecretKeyStoreException(message: "AES-GCM sealed box has no combined representation").asError()
		}
		return combined.kotlinByteArray
	}

	func open(key: KotlinByteArray, sealed: KotlinByteArray, associatedData: KotlinByteArray) -> KotlinByteArray? {
		guard let box = try? AES.GCM.SealedBox(combined: sealed.data) else { return nil }
		let opened = try? AES.GCM.open(box, using: SymmetricKey(data: key.data), authenticating: associatedData.data)
		return opened?.kotlinByteArray
	}
}
