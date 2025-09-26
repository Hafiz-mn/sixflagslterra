package com.sixflags.kmp.di

import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig
import org.koin.core.module.Module

expect val platformModule: Module
expect fun httpClient(config: HttpClientConfig<*>.() -> Unit = {}): HttpClient
