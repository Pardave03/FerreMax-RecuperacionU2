package pe.edu.upeu.clinicamobil.fakes

import pe.edu.upeu.clinicamobil.domain.model.Paciente
import pe.edu.upeu.clinicamobil.domain.repository.PacienteRepository

/**
 * Doble de prueba (Fake) sin retardos para pruebas unitarias deterministas del padrón de pacientes.
 */
class FakePacienteRepository : PacienteRepository {
    private val pacientes = mutableListOf<Paciente>()
    private var siguienteId = 1L

    var debeFallar: Boolean = false
    var excepcionAFallar: Throwable = RuntimeException("Error simulado en FakePacienteRepository")

    override suspend fun registrar(paciente: Paciente): Paciente {
        if (debeFallar) throw excepcionAFallar
        val registrado = paciente.copy(id = siguienteId++)
        pacientes.add(registrado)
        return registrado
    }

    override suspend fun listar(): List<Paciente> {
        if (debeFallar) throw excepcionAFallar
        return pacientes.toList()
    }

    fun limpiar() {
        pacientes.clear()
        siguienteId = 1L
        debeFallar = false
    }
}
