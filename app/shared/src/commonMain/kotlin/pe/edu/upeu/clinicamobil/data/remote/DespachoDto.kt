package pe.edu.upeu.clinicamobil.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import pe.edu.upeu.clinicamobil.domain.model.Despacho
import pe.edu.upeu.clinicamobil.domain.model.NuevoDespacho

/**
 * DTO de un despacho tal como llega del servicio.
 * @SerialName resuelve "fecha_despacho": el nombre del JSON no coincide con la propiedad de Kotlin.
 */
@Serializable
data class DespachoDto(
    val id: Int,
    val producto: String,
    val cantidad: Int,
    val almacen: String,
    @SerialName("fecha_despacho") val fechaDespacho: String,
    val destinatario: String,
    val estado: String,
)

/** Cuerpo que se envía en POST y PUT. */
@Serializable
data class NuevoDespachoDto(
    val producto: String,
    val cantidad: Int,
    val almacen: String,
    @SerialName("fecha_despacho") val fechaDespacho: String,
    val destinatario: String,
    val estado: String,
)

/** Envoltorio de la respuesta de la lista. */
@Serializable
data class ListaDespachosDto(
    val contenido: List<DespachoDto>,
    val pagina: Int,
    val total: Int,
)

/** Cuerpo de error: 400 trae "campo"; 404 y 409 solo traen "mensaje". */
@Serializable
data class ErrorDto(
    val campo: String? = null,
    val mensaje: String,
)

fun DespachoDto.aDominio(): Despacho = Despacho(
    id = id,
    producto = producto,
    cantidad = cantidad,
    almacen = almacen,
    fechaDespacho = fechaDespacho,
    destinatario = destinatario,
    estado = estado,
)

fun NuevoDespacho.aDto(): NuevoDespachoDto = NuevoDespachoDto(
    producto = producto,
    cantidad = cantidad,
    almacen = almacen,
    fechaDespacho = fechaDespacho,
    destinatario = destinatario,
    estado = estado,
)
