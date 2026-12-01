package pe.edu.upeu.clinicamobil.data.repository

import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import pe.edu.upeu.clinicamobil.domain.model.Paciente
import pe.edu.upeu.clinicamobil.domain.repository.PacienteRepository

/**
 * Implementación en memoria del padrón de pacientes.
 * Sincroniza el acceso concurrente mediante un [Mutex], genera identificadores
 * correlativos iniciando en 1 y simula latencia de procesamiento.
 */
class PacienteRepositorioEnMemoria(
    private val delayMs: Long = 400L
) : PacienteRepository {
    private val mutex = Mutex()
    private val pacientes = mutableListOf<Paciente>()
    private var siguienteId = 1L

    override suspend fun registrar(paciente: Paciente): Paciente {
        if (delayMs > 0) delay(delayMs)
        return mutex.withLock {
            val nuevoPaciente = paciente.copy(id = siguienteId++)
            pacientes.add(nuevoPaciente)
            nuevoPaciente
        }
    }

    override suspend fun listar(): List<Paciente> {
        if (delayMs > 0) delay(delayMs)
        return mutex.withLock {
            pacientes.toList()
        }
    }
}
