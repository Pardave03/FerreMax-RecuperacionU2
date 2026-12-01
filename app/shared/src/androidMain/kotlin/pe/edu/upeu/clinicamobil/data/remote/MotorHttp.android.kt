package pe.edu.upeu.clinicamobil.data.remote

import io.ktor.client.engine.HttpClientEngineFactory
import io.ktor.client.engine.okhttp.OkHttp

/**
 * Implementación Android del motor HTTP, basada en OkHttp.
 */
actual fun motorHttp(): HttpClientEngineFactory<*> = OkHttp
