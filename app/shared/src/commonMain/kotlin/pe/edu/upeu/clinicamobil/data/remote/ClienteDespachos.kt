package pe.edu.upeu.clinicamobil.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

/**
 * Dirección base del servicio. Está en un solo lugar.
 * 10.0.2.2 es el localhost de la PC visto desde el emulador Android.
 */
const val BASE_URL = "http://10.0.2.2:8080"

/** Configuración JSON: tolera campos que no estén en el DTO. */
val jsonDespachos = Json { ignoreUnknownKeys = true }

/**
 * Crea el cliente HTTP. Se llama una sola vez (Koin lo registra como single) y se reutiliza.
 * expectSuccess = false: los códigos 400, 404 y 409 se leen y se traducen manualmente.
 */
fun crearClienteHttp(): HttpClient = HttpClient(motorHttp()) {
    expectSuccess = false
    install(ContentNegotiation) {
        json(jsonDespachos)
    }
}
