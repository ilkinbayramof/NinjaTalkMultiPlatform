package com.ilkinbayramov.psst.data

import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.ilkinbayramov.psst.PsstApplication
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

actual class TokenManager {
        private val context = PsstApplication.appContext
        private val masterKey =
                MasterKey.Builder(context).setKeyScheme(MasterKey.KeyScheme.AES256_GCM).build()

        private val sharedPreferences =
                EncryptedSharedPreferences.create(
                        context,
                        "secure_prefs",
                        masterKey,
                        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
                )

        actual suspend fun saveToken(token: String) =
                withContext(Dispatchers.IO) {
                        sharedPreferences.edit().putString("auth_token", token).apply()
                }

        actual suspend fun getToken(): String? =
                withContext(Dispatchers.IO) { sharedPreferences.getString("auth_token", null) }

        actual suspend fun clearToken() =
                withContext(Dispatchers.IO) {
                        sharedPreferences.edit().remove("auth_token").apply()
                }

        actual suspend fun saveUserId(userId: String) =
                withContext(Dispatchers.IO) {
                        sharedPreferences.edit().putString("user_id", userId).apply()
                }

        actual suspend fun getUserId(): String? =
                withContext(Dispatchers.IO) { sharedPreferences.getString("user_id", null) }

        actual suspend fun clearUserId() =
                withContext(Dispatchers.IO) { sharedPreferences.edit().remove("user_id").apply() }

        actual suspend fun saveNotificationsEnabled(enabled: Boolean) =
                withContext(Dispatchers.IO) {
                        sharedPreferences
                                .edit()
                                .putBoolean("notifications_enabled", enabled)
                                .apply()
                }

        actual suspend fun getNotificationsEnabled(): Boolean =
                withContext(Dispatchers.IO) {
                        sharedPreferences.getBoolean(
                                "notifications_enabled",
                                true
                        ) // Default to enabled
                }

        actual suspend fun saveLanguage(languageCode: String) =
                withContext(Dispatchers.IO) {
                        sharedPreferences.edit().putString("app_language", languageCode).apply()
                }

        actual suspend fun getLanguage(): String? =
                withContext(Dispatchers.IO) { sharedPreferences.getString("app_language", null) }

        actual suspend fun saveSignUpBlockedUntil(date: String) =
                withContext(Dispatchers.IO) {
                        sharedPreferences.edit().putString("sign_up_blocked_until", date).apply()
                }

        actual suspend fun getSignUpBlockedUntil(): String? =
                withContext(Dispatchers.IO) {
                        sharedPreferences.getString("sign_up_blocked_until", null)
                }
}
