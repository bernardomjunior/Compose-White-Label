package com.bernardo.whitelabel.core.network.di

import org.koin.core.module.Module

/**
 * Binds the platform's `io.ktor.client.engine.HttpClientEngine` for real network calls.
 * Each target provides its own engine (OkHttp on Android and JVM).
 */
internal expect val platformEngineModule: Module
