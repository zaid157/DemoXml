package dev.zaidaziz.shared.data.network

import io.ktor.client.HttpClient

// Platform-specific implementation
expect fun createKtorHttpClient(okHttpClient: Any): HttpClient
