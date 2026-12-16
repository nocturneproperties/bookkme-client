package library.encryption.impl

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

internal class AndroidKeystoreWrapping : KeyWrapping {

    override fun wrap(key: ByteArray, wrappingKeyName: String): ByteArray {
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, generateWrappingKey(alias(wrappingKeyName)))
        return cipher.iv + cipher.doFinal(key)
    }

    override fun unwrap(wrappedKey: ByteArray, wrappingKeyName: String): ByteArray? {
        if (wrappedKey.size < IV_SIZE + TAG_BITS / Byte.SIZE_BITS) return null

        return try {
            wrappingKey(alias(wrappingKeyName))?.let { decrypt(it, wrappedKey) }
        } catch (error: Exception) {
            if (!error.meansWrappedKeyLost()) throw error
            null
        }
    }

    private fun alias(wrappingKeyName: String): String {
        return "$ALIAS_PREFIX$wrappingKeyName"
    }

    private fun generateWrappingKey(alias: String): SecretKey {
        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, KEYSTORE)
        generator.init(wrappingKeySpec(alias))
        return generator.generateKey()
    }

    private fun wrappingKeySpec(alias: String): KeyGenParameterSpec {
        return KeyGenParameterSpec.Builder(
            alias,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT,
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(WRAPPING_KEY_BITS)
            .build()
    }

    private fun wrappingKey(alias: String): SecretKey? {
        val keyStore = KeyStore.getInstance(KEYSTORE).apply { load(null) }
        return keyStore.getKey(alias, null) as? SecretKey
    }

    private fun decrypt(wrappingKey: SecretKey, wrappedKey: ByteArray): ByteArray {
        val cipher = Cipher.getInstance(TRANSFORMATION)
        val iv = GCMParameterSpec(TAG_BITS, wrappedKey, 0, IV_SIZE)
        cipher.init(Cipher.DECRYPT_MODE, wrappingKey, iv)
        return cipher.doFinal(wrappedKey, IV_SIZE, wrappedKey.size - IV_SIZE)
    }

    private companion object {
        const val KEYSTORE = "AndroidKeyStore"
        const val ALIAS_PREFIX = "bookkme.keystore."
        const val TRANSFORMATION = "AES/GCM/NoPadding"
        const val WRAPPING_KEY_BITS = 256
        const val TAG_BITS = 128
        const val IV_SIZE = 12
    }
}
