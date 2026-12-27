package com.ilkinbayramov.psst.data

actual fun getPlatformBaseUrl(): String {
    // Keep in step with AppConfig.ios.kt - both are used.
    return "https://api.psstapp.app"
}
