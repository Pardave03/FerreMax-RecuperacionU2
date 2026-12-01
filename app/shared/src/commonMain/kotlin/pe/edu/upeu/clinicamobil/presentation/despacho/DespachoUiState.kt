package pe.edu.upeu.clinicamobil.presentation.despacho

import pe.edu.upeu.clinicamobil.domain.model.Despacho

/**
 * Estado de la lista. Son cuatro situaciones excluyentes, modeladas con una clase sellada
 * en lugar de banderas booleanas sueltas.
 */
sealed interface DespachoUiState {
    /** La sincronización está en curso y aún no hay datos guardados. */
    data object Cargando : DespachoUiState

    /** La sincronización terminó bien y no hay despachos para la fecha. */
    data object SinDatos : DespachoUiState

    /**
     * Hay datos guardados en la base local. [aviso] se muestra cuando la última sincronización falló,
     * para distinguir los datos guardados de los sincronizados.
     */
    data class ConDatos(val despachos: List<Despacho>, val aviso: String?) : DespachoUiState

    /** No hay datos guardados y la sincronización falló. */
    data class Error(val mensaje: String) : DespachoUiState
}

/** Resultado de la última sincronización con el servicio. */
sealed interface Sincronizacion {
    data object Inactiva : Sincronizacion
    data object EnCurso : Sincronizacion
    data object Correcta : Sincronizacion
    data class Fallida(val mensaje: String) : Sincronizacion
}

/** Campos del formulario. [idEditando] distingue entre registrar (null) y editar. */
data class FormularioDespacho(
    val producto: String = "",
    val cantidad: String = "",
    val almacen: String = "",
    val fecha: String = "",
    val destinatario: String = "",
    val idEditando: Int? = null,
    val errorCantidad: String? = null,
    val aviso: String? = null,
    val exito: String? = null,
    val guardando: Boolean = false,
)
