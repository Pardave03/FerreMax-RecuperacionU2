package pe.edu.upeu.clinicamobil.data.remote

import io.ktor.client.engine.HttpClientEngineFactory

/**
 * Motor HTTP de la plataforma. Se declara en común y cada plataforma lo implementa (expect/actual).
 */
expect fun motorHttp(): HttpClientEngineFactory<*>
