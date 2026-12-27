package com.ilkinbayramov.psst.utils

actual object AppConfig {
    // Production backend. For local work swap in "http://localhost:8080" (the simulator shares
    // this machine's loopback).
    actual val BASE_URL: String = "https://api.psstapp.app"
}
