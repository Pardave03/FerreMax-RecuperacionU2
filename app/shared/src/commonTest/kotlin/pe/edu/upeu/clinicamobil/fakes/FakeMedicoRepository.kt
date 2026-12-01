package pe.edu.upeu.clinicamobil.fakes

import pe.edu.upeu.clinicamobil.domain.model.Medico
import pe.edu.upeu.clinicamobil.domain.repository.MedicoRepository

/**
 * Doble de prueba (Fake) sin retardos para pruebas unitarias deterministas del cuerpo médico.
 */
class FakeMedicoRepository : MedicoRepository {
    private val medicos = mutableListOf<Medico>()
    private var siguienteId = 1L

    var debeFallar: Boolean = false
    var excepcionAFallar: Throwable = RuntimeException("Error simulado en FakeMedicoRepository")

    override suspend fun registrar(medico: Medico): Medico {
        if (debeFallar) throw excepcionAFallar
        val registrado = medico.copy(id = siguienteId++)
        medicos.add(registrado)
        return registrado
    }

    override suspend fun listar(): List<Medico> {
        if (debeFallar) throw excepcionAFallar
        return medicos.toList()
    }

    fun limpiar() {
        medicos.clear()
        siguienteId = 1L
        debeFallar = false
    }
}
