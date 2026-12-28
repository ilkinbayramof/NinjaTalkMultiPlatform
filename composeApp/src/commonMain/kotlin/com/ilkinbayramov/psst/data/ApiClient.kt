package com.ilkinbayramov.psst.data

import io.ktor.client.*
import io.ktor.client.plugins.HttpResponseValidator
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.statement.request
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.serialization.kotlinx.json.*
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.serialization.json.Json

expect fun getPlatformBaseUrl(): String

object ApiClient {
    private val BASE_URL = getPlatformBaseUrl()

    private val _sessionEnded =
            MutableSharedFlow<Unit>(
                    extraBufferCapacity = 1,
                    onBufferOverflow = BufferOverflow.DROP_OLDEST
            )

    /** Emits when the server no longer accepts our token: expired, or the account was closed. */
    val sessionEnded: SharedFlow<Unit> = _sessionEnded

    val httpClient = HttpClient {
        HttpResponseValidator {
            validateResponse { response ->
                // Without the header it is a failed sign-in, which the login screen handles
                if (response.status == HttpStatusCode.Unauthorized &&
                                response.request.headers.contains(HttpHeaders.Authorization)
                ) {
                    _sessionEnded.tryEmit(Unit)
                }
            }
        }

        install(ContentNegotiation) {
            json(
                    Json {
                        prettyPrint = true
                        isLenient = true
                        ignoreUnknownKeys = true
                    }
            )
        }

        // No Logging plugin: request bodies contain passwords and private messages, and the device
        // log can be read by anyone who connects the phone to a computer.
    }

    fun getBaseUrl() = BASE_URL
}
