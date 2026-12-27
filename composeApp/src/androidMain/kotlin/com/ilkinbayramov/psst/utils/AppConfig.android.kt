package com.ilkinbayramov.psst.utils

actual object AppConfig {
    // Production backend. For local work swap in "http://10.0.2.2:8080" (the emulator's route to
    // this machine) here and in ApiClient.android.kt - both are read, missing one gives a 404.
    actual val BASE_URL: String = "https://api.psstapp.app"
}
