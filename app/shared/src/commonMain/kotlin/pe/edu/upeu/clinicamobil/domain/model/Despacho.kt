package pe.edu.upeu.clinicamobil.domain.model

/** Despacho de almacén en el modelo de dominio (nombres en camelCase). */
data class Despacho(
    /** Id asignado por el servicio. Es null mientras el registro está pendiente de envío. */
    val id: Int?,
    val producto: String,
    val cantidad: Int,
    val almacen: String,
    val fechaDespacho: String,
    val destinatario: String,
    val estado: String,
    /** true si el registro se creó sin red y aún no se envió al servicio. */
    val pendiente: Boolean = false,
)

/** Datos que la app envía para crear o editar un despacho. */
data class NuevoDespacho(
    val producto: String,
    val cantidad: Int,
    val almacen: String,
    val fechaDespacho: String,
    val destinatario: String,
    val estado: String = "PREPARANDO",
)

/** Tipo de fallo, para mostrar mensajes distintos según la causa. */
enum class TipoError { RED, VALIDACION, NO_ENCONTRADO, CONFLICTO, SERVIDOR }

/** Error del servicio o de la red. [campo] solo viene en las validaciones (400). */
class ErrorDespacho(
    val tipo: TipoError,
    val campo: String?,
    mensaje: String,
) : Exception(mensaje)
