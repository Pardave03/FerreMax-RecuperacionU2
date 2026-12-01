package com.ferremax

import io.ktor.http.HttpStatusCode
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.application.install
import io.ktor.server.engine.embeddedServer
import io.ktor.server.netty.Netty
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.put
import io.ktor.server.routing.delete
import io.ktor.server.routing.routing
import kotlinx.serialization.Serializable
import java.time.LocalDate
import java.util.concurrent.atomic.AtomicInteger

// Despacho tal como lo describe la hoja: los nombres del JSON coinciden con las propiedades.
@Serializable
data class Despacho(
    val id: Int,
    val producto: String,
    val cantidad: Int,
    val almacen: String,
    val fecha_despacho: String,
    val destinatario: String,
    val estado: String,
)

// Entrada que envía la app (sin id, que lo asigna el servidor).
@Serializable
data class NuevoDespacho(
    val producto: String,
    val cantidad: Int,
    val almacen: String,
    val fecha_despacho: String,
    val destinatario: String,
    val estado: String = "PREPARANDO",
)

// Respuesta de la lista: envoltorio con contenido, pagina y total.
@Serializable
data class ListaDespachos(
    val contenido: List<Despacho>,
    val pagina: Int,
    val total: Int,
)

// Error de validación: nombre del campo y mensaje.
@Serializable
data class ErrorCampo(
    val campo: String,
    val mensaje: String,
)

// Mensaje genérico para 404 y 409.
@Serializable
data class Mensaje(
    val mensaje: String,
)

// Almacenamiento en memoria. Se pierde al reiniciar el servidor.
private val despachos = mutableListOf<Despacho>()
private val siguienteId = AtomicInteger(1)

fun main() {
    embeddedServer(Netty, port = 8080, host = "0.0.0.0") {
        install(ContentNegotiation) {
            json()
        }
        routing {
            get("/api/despachos") {
                val fecha = call.request.queryParameters["fecha"] ?: LocalDate.now().toString()
                val lista = despachos.filter { it.fecha_despacho == fecha }
                call.respond(ListaDespachos(contenido = lista, pagina = 1, total = lista.size))
            }

            post("/api/despachos") {
                val nuevo = call.receive<NuevoDespacho>()
                if (nuevo.cantidad < 1 || nuevo.cantidad > 500) {
                    call.respond(
                        HttpStatusCode.BadRequest,
                        ErrorCampo(
                            campo = "cantidad",
                            mensaje = "La cantidad debe estar entre 1 y 500 unidades",
                        ),
                    )
                    return@post
                }
                val creado = Despacho(
                    id = siguienteId.getAndIncrement(),
                    producto = nuevo.producto,
                    cantidad = nuevo.cantidad,
                    almacen = nuevo.almacen,
                    fecha_despacho = nuevo.fecha_despacho,
                    destinatario = nuevo.destinatario,
                    estado = nuevo.estado,
                )
                despachos.add(creado)
                call.respond(HttpStatusCode.Created, creado)
            }

            // PUT: actualiza un despacho. 404 si no existe, 409 si está EN_RUTA (no se puede modificar).
            put("/api/despachos/{id}") {
                val id = call.parameters["id"]?.toIntOrNull()
                val actual = despachos.find { it.id == id }
                if (actual == null) {
                    call.respond(HttpStatusCode.NotFound, Mensaje("El despacho no existe"))
                    return@put
                }
                if (actual.estado == "EN_RUTA") {
                    call.respond(HttpStatusCode.Conflict, Mensaje("El despacho ya salio a ruta y no se puede modificar"))
                    return@put
                }
                val cambios = call.receive<NuevoDespacho>()
                if (cambios.cantidad < 1 || cambios.cantidad > 500) {
                    call.respond(
                        HttpStatusCode.BadRequest,
                        ErrorCampo(campo = "cantidad", mensaje = "La cantidad debe estar entre 1 y 500 unidades"),
                    )
                    return@put
                }
                val actualizado = actual.copy(
                    producto = cambios.producto,
                    cantidad = cambios.cantidad,
                    almacen = cambios.almacen,
                    fecha_despacho = cambios.fecha_despacho,
                    destinatario = cambios.destinatario,
                    estado = cambios.estado,
                )
                despachos[despachos.indexOf(actual)] = actualizado
                call.respond(HttpStatusCode.OK, actualizado)
            }

            // DELETE: elimina un despacho. 404 si no existe, 409 si está EN_RUTA (RN-03), 204 si se elimina.
            delete("/api/despachos/{id}") {
                val id = call.parameters["id"]?.toIntOrNull()
                val actual = despachos.find { it.id == id }
                if (actual == null) {
                    call.respond(HttpStatusCode.NotFound, Mensaje("El despacho no existe"))
                    return@delete
                }
                if (actual.estado == "EN_RUTA") {
                    call.respond(HttpStatusCode.Conflict, Mensaje("El despacho ya salio a ruta y no se puede eliminar"))
                    return@delete
                }
                despachos.remove(actual)
                call.respond(HttpStatusCode.NoContent)
            }
        }
    }.start(wait = true)
}
