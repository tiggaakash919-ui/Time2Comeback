package com.time2comeback.app.data.preferences

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import javax.inject.Inject
import javax.inject.Singleton

interface GeminiApiKeyStore {
    val isConfigured: Flow<Boolean>
    suspend fun save(key: String)
    suspend fun read(): String?
    suspend fun clear()
}

@Singleton
class EncryptedGeminiApiKeyStore @Inject constructor(
    private val dataStore: DataStore<Preferences>
) : GeminiApiKeyStore {
    override val isConfigured: Flow<Boolean> = dataStore.data.map { values ->
        !values[CIPHERTEXT].isNullOrBlank() && !values[IV].isNullOrBlank()
    }

    override suspend fun save(key: String): Unit = withContext(Dispatchers.IO) {
        require(key.isNotBlank())
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateSecretKey())
        val encrypted = Base64.encodeToString(cipher.doFinal(key.toByteArray(Charsets.UTF_8)), Base64.NO_WRAP)
        val iv = Base64.encodeToString(cipher.iv, Base64.NO_WRAP)
        dataStore.edit { values ->
            values[CIPHERTEXT] = encrypted
            values[IV] = iv
        }
        Unit
    }

    override suspend fun read(): String? = withContext(Dispatchers.IO) {
        val stored = dataStore.data.map { values -> values[CIPHERTEXT] to values[IV] }
        val (encrypted, iv) = stored.firstOrNull() ?: return@withContext null
        if (encrypted.isNullOrBlank() || iv.isNullOrBlank()) return@withContext null

        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(
            Cipher.DECRYPT_MODE,
            getOrCreateSecretKey(),
            GCMParameterSpec(GCM_TAG_BITS, Base64.decode(iv, Base64.NO_WRAP))
        )
        String(cipher.doFinal(Base64.decode(encrypted, Base64.NO_WRAP)), Charsets.UTF_8)
    }

    override suspend fun clear() = withContext(Dispatchers.IO) {
        dataStore.edit { values ->
            values.remove(CIPHERTEXT)
            values.remove(IV)
        }
        val keyStore = KeyStore.getInstance(ANDROID_KEY_STORE).apply { load(null) }
        if (keyStore.containsAlias(KEY_ALIAS)) keyStore.deleteEntry(KEY_ALIAS)
    }

    private fun getOrCreateSecretKey(): SecretKey {
        val keyStore = KeyStore.getInstance(ANDROID_KEY_STORE).apply { load(null) }
        (keyStore.getKey(KEY_ALIAS, null) as? SecretKey)?.let { return it }

        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEY_STORE)
        generator.init(
            KeyGenParameterSpec.Builder(
                KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setRandomizedEncryptionRequired(true)
                .build()
        )
        return generator.generateKey()
    }

    private companion object {
        val CIPHERTEXT = stringPreferencesKey("gemini_key_ciphertext")
        val IV = stringPreferencesKey("gemini_key_iv")
        const val ANDROID_KEY_STORE = "AndroidKeyStore"
        const val KEY_ALIAS = "com.time2comeback.app.gemini.aes"
        const val TRANSFORMATION = "AES/GCM/NoPadding"
        const val GCM_TAG_BITS = 128
    }
}
