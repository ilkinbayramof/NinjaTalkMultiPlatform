package com.ilkinbayramov.psst.data

expect class TokenManager() {
    suspend fun saveToken(token: String)
    suspend fun getToken(): String?
    suspend fun clearToken()
    suspend fun saveUserId(userId: String)
    suspend fun getUserId(): String?
    suspend fun clearUserId()
    suspend fun saveNotificationsEnabled(enabled: Boolean)
    suspend fun getNotificationsEnabled(): Boolean
    suspend fun saveLanguage(languageCode: String)
    suspend fun getLanguage(): String?
    /** ISO date until which this device may not sign up, set after an under-18 birth date. */
    suspend fun saveSignUpBlockedUntil(date: String)
    suspend fun getSignUpBlockedUntil(): String?
}
