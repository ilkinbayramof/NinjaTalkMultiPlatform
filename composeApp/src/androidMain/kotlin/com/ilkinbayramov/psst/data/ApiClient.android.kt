package com.ilkinbayramov.psst.data

actual fun getPlatformBaseUrl(): String {
    // Keep in step with AppConfig.android.kt - both are used.
    return "https://api.psstapp.app"
}
