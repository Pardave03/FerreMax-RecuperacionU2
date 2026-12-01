package pe.edu.upeu.clinicamobil.data.repository

import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import pe.edu.upeu.clinicamobil.domain.model.Medico
import pe.edu.upeu.clinicamobil.domain.repository.MedicoRepository

/**
 * Implementación en memoria del cuerpo médico.
 * Sincroniza el acceso concurrente mediante un [Mutex], genera identificadores
 * correlativos iniciando en 1 y simula latencia de procesamiento.
 */
class MedicoRepositorioEnMemoria(
    private val delayMs: Long = 400L
) : MedicoRepository {
    private val mutex = Mutex()
    private val medicos = mutableListOf<Medico>()
    private var siguienteId = 1L

    override suspend fun registrar(medico: Medico): Medico {
        if (delayMs > 0) delay(delayMs)
        return mutex.withLock {
            val nuevoMedico = medico.copy(id = siguienteId++)
            medicos.add(nuevoMedico)
            nuevoMedico
        }
    }

    override suspend fun listar(): List<Medico> {
        if (delayMs > 0) delay(delayMs)
        return mutex.withLock {
            medicos.toList()
        }
    }
}
