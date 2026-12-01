package pe.edu.upeu.clinicamobil.data.repository

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import pe.edu.upeu.clinicamobil.data.remote.DespachoApi
import pe.edu.upeu.clinicamobil.db.ClinicaDb
import pe.edu.upeu.clinicamobil.db.DespachoLocal
import pe.edu.upeu.clinicamobil.domain.model.Despacho
import pe.edu.upeu.clinicamobil.domain.model.NuevoDespacho
import pe.edu.upeu.clinicamobil.domain.model.TipoError
import pe.edu.upeu.clinicamobil.domain.model.ErrorDespacho
import pe.edu.upeu.clinicamobil.domain.repository.DespachoRepository

/**
 * Repositorio con base local. La pantalla lee siempre de SQLite; la red solo alimenta esa base.
 */
class DespachoLocalRepository(
    private val api: DespachoApi,
    private val db: ClinicaDb,
) : DespachoRepository {

    private val q = db.despachoQueries

    override fun observar(fecha: String): Flow<List<Despacho>> =
        q.selectPorFecha(fecha)
            .asFlow()
            .mapToList(Dispatchers.Default)
            .map { filas -> filas.map { it.aDominio() } }

    override suspend fun sincronizar(fecha: String) {
        // 1. Lo que dice el servicio pasa a la base local, sin duplicar filas.
        val remotos = api.listar(fecha)
        remotos.forEach { d ->
            q.upsertServidor(
                servidorId = d.id!!.toLong(),
                producto = d.producto,
                cantidad = d.cantidad.toLong(),
                almacen = d.almacen,
                fechaDespacho = d.fechaDespacho,
                destinatario = d.destinatario,
                estado = d.estado,
            )
        }

        // 2. Lo que ya no existe en el servicio se borra de la base local.
        val idsRemotos = remotos.mapNotNull { it.id }.toSet()
        q.selectSincronizadosPorFecha(fecha).executeAsList()
            .filter { fila -> fila.servidorId != null && fila.servidorId.toInt() !in idsRemotos }
            .forEach { fila -> q.eliminarPorServidorId(fila.servidorId) }

        // 3. Los registros creados sin red se envían ahora. Un rechazo no detiene a los demás:
        //    se sigue con el resto y al final se informa cuáles no se aceptaron. La red caída sí detiene todo.
        val rechazados = mutableListOf<String>()
        q.selectPendientes().executeAsList().forEach { p ->
            try {
                val creado = api.registrar(
                    NuevoDespacho(
                        producto = p.producto,
                        cantidad = p.cantidad.toInt(),
                        almacen = p.almacen,
                        fechaDespacho = p.fechaDespacho,
                        destinatario = p.destinatario,
                        estado = p.estado,
                    )
                )
                q.marcarEnviado(servidorId = creado.id!!.toLong(), localId = p.localId)
            } catch (e: ErrorDespacho) {
                if (e.tipo == TipoError.RED) throw e
                rechazados += "${p.producto}: ${e.message}"
            }
        }
        if (rechazados.isNotEmpty()) {
            throw ErrorDespacho(
                tipo = TipoError.VALIDACION,
                campo = null,
                mensaje = "El servicio no aceptó registros pendientes: " + rechazados.joinToString("; "),
            )
        }
    }

    override suspend fun registrar(nuevo: NuevoDespacho): Despacho =
        try {
            val creado = api.registrar(nuevo)
            q.upsertServidor(
                servidorId = creado.id!!.toLong(),
                producto = creado.producto,
                cantidad = creado.cantidad.toLong(),
                almacen = creado.almacen,
                fechaDespacho = creado.fechaDespacho,
                destinatario = creado.destinatario,
                estado = creado.estado,
            )
            creado
        } catch (e: ErrorDespacho) {
            // Sin red: se guarda como pendiente. Un rechazo del servicio (400) no se guarda.
            if (e.tipo != TipoError.RED) throw e
            q.insertarPendiente(
                producto = nuevo.producto,
                cantidad = nuevo.cantidad.toLong(),
                almacen = nuevo.almacen,
                fechaDespacho = nuevo.fechaDespacho,
                destinatario = nuevo.destinatario,
                estado = nuevo.estado,
            )
            Despacho(
                id = null,
                producto = nuevo.producto,
                cantidad = nuevo.cantidad,
                almacen = nuevo.almacen,
                fechaDespacho = nuevo.fechaDespacho,
                destinatario = nuevo.destinatario,
                estado = nuevo.estado,
                pendiente = true,
            )
        }

    override suspend fun actualizar(id: Int, cambios: NuevoDespacho): Despacho {
        val actualizado = api.actualizar(id, cambios)
        q.upsertServidor(
            servidorId = id.toLong(),
            producto = actualizado.producto,
            cantidad = actualizado.cantidad.toLong(),
            almacen = actualizado.almacen,
            fechaDespacho = actualizado.fechaDespacho,
            destinatario = actualizado.destinatario,
            estado = actualizado.estado,
        )
        return actualizado
    }

    override suspend fun eliminar(id: Int) {
        api.eliminar(id)
        q.eliminarPorServidorId(id.toLong())
    }

    private fun DespachoLocal.aDominio(): Despacho = Despacho(
        id = servidorId?.toInt(),
        producto = producto,
        cantidad = cantidad.toInt(),
        almacen = almacen,
        fechaDespacho = fechaDespacho,
        destinatario = destinatario,
        estado = estado,
        pendiente = pendiente == 1L,
    )
}
