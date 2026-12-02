package org.siepmann.intelbrasdevices.data.remote

/** Fornecido pelos apps (local.properties no Android, .xcconfig no iOS); nunca versionado. */
data class ApiConfig(
    val baseUrl: String,
    val token: String,
    val logRequests: Boolean = false,
)
