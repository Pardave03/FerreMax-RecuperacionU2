package pe.edu.upeu.clinicamobil.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import pe.edu.upeu.clinicamobil.domain.model.Despacho
import pe.edu.upeu.clinicamobil.domain.model.ErrorDespacho
import pe.edu.upeu.clinicamobil.domain.model.NuevoDespacho
import pe.edu.upeu.clinicamobil.domain.model.TipoError

/**
 * Cliente HTTP del servicio de despachos. Solo habla con la red:
 * cada método devuelve el resultado o lanza un [ErrorDespacho] con la causa.
 */
class DespachoApi(private val client: HttpClient) {

    /** Lista los despachos de una fecha. Si fecha es null, el servicio devuelve los de hoy. */
    suspend fun listar(fecha: String?): List<Despacho> {
        val respuesta = ejecutar {
            client.get("$BASE_URL/api/despachos") {
                fecha?.let { parameter("fecha", it) }
            }
        }
        if (respuesta.status != HttpStatusCode.OK) throw respuesta.aError()
        return respuesta.body<ListaDespachosDto>().contenido.map { it.aDominio() }
    }

    suspend fun registrar(nuevo: NuevoDespacho): Despacho {
        val respuesta = ejecutar {
            client.post("$BASE_URL/api/despachos") {
                contentType(ContentType.Application.Json)
                setBody(nuevo.aDto())
            }
        }
        if (respuesta.status != HttpStatusCode.Created) throw respuesta.aError()
        return respuesta.body<DespachoDto>().aDominio()
    }

    suspend fun actualizar(id: Int, cambios: NuevoDespacho): Despacho {
        val respuesta = ejecutar {
            client.put("$BASE_URL/api/despachos/$id") {
                contentType(ContentType.Application.Json)
                setBody(cambios.aDto())
            }
        }
        if (respuesta.status != HttpStatusCode.OK) throw respuesta.aError()
        return respuesta.body<DespachoDto>().aDominio()
    }

    suspend fun eliminar(id: Int) {
        val respuesta = ejecutar { client.delete("$BASE_URL/api/despachos/$id") }
        if (respuesta.status != HttpStatusCode.NoContent) throw respuesta.aError()
    }

    /** Cualquier fallo de transporte (sin red, timeout) se convierte en error de red. */
    private suspend fun ejecutar(bloque: suspend () -> HttpResponse): HttpResponse =
        try {
            bloque()
        } catch (e: Exception) {
            throw ErrorDespacho(
                tipo = TipoError.RED,
                campo = null,
                mensaje = "Sin conexión con el servidor. Se usan los datos guardados.",
            )
        }

    /** Traduce una respuesta de error del servicio en un [ErrorDespacho]. */
    private suspend fun HttpResponse.aError(): ErrorDespacho {
        val cuerpo = runCatching { jsonDespachos.decodeFromString<ErrorDto>(bodyAsText()) }.getOrNull()
        val mensaje = cuerpo?.mensaje ?: "Error del servidor (${status.value})"
        return when (status.value) {
            400 -> ErrorDespacho(TipoError.VALIDACION, cuerpo?.campo, mensaje)
            404 -> ErrorDespacho(TipoError.NO_ENCONTRADO, null, mensaje)
            409 -> ErrorDespacho(TipoError.CONFLICTO, null, mensaje)
            else -> ErrorDespacho(TipoError.SERVIDOR, null, mensaje)
        }
    }
}
