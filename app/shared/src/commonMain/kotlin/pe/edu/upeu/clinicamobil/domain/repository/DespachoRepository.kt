package pe.edu.upeu.clinicamobil.domain.repository

import kotlinx.coroutines.flow.Flow
import pe.edu.upeu.clinicamobil.domain.model.Despacho
import pe.edu.upeu.clinicamobil.domain.model.NuevoDespacho

/**
 * Contrato de despachos para la pantalla. La pantalla solo observa [observar];
 * la red únicamente alimenta lo guardado a través de [sincronizar], [registrar], [actualizar] y [eliminar].
 */
interface DespachoRepository {
    /** Flujo de la base local de una fecha (YYYY-MM-DD). Funciona sin conexión. */
    fun observar(fecha: String): Flow<List<Despacho>>

    /** Trae la fecha desde el servicio, actualiza lo guardado y envía los registros pendientes. */
    suspend fun sincronizar(fecha: String)

    /** Crea un despacho. Si no hay red, lo guarda como pendiente y lo devuelve con pendiente = true. */
    suspend fun registrar(nuevo: NuevoDespacho): Despacho

    suspend fun actualizar(id: Int, cambios: NuevoDespacho): Despacho

    suspend fun eliminar(id: Int)
}
