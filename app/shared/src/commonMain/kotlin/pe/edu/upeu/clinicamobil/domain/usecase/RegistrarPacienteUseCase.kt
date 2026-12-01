package pe.edu.upeu.clinicamobil.domain.usecase

import pe.edu.upeu.clinicamobil.domain.model.Paciente
import pe.edu.upeu.clinicamobil.domain.repository.PacienteRepository

/**
 * Caso de uso para validar y registrar un paciente en el padrón de la clínica.
 * Aplica las reglas del Anexo A.1 y delega la persistencia al [PacienteRepository].
 */
class RegistrarPacienteUseCase(
    private val repository: PacienteRepository
) {
    suspend operator fun invoke(
        nombre: String,
        dni: String,
        edad: String,
        peso: String
    ): Result<Paciente> = resultadoDe {
        val nombreTrim = nombre.trim()
        if (nombreTrim.isBlank()) {
            throw PacienteInvalidoException("El nombre es obligatorio")
        }

        val dniTrim = dni.trim()
        if (dniTrim.isBlank()) {
            throw PacienteInvalidoException("El DNI es obligatorio")
        }
        if (!dniTrim.matches(Regex("^[0-9]{8}$"))) {
            throw PacienteInvalidoException("El DNI debe tener 8 dígitos")
        }

        val edadTrim = edad.trim()
        if (edadTrim.isBlank()) {
            throw PacienteInvalidoException("La edad es obligatoria")
        }
        val edadInt = edadTrim.toIntOrNull()
            ?: throw PacienteInvalidoException("La edad debe ser un número entero")
        if (edadInt !in 0..Paciente.EDAD_MAXIMA) {
            throw PacienteInvalidoException("La edad debe estar entre 0 y 120")
        }

        val pesoTrim = peso.trim()
        if (pesoTrim.isBlank()) {
            throw PacienteInvalidoException("El peso es obligatorio")
        }
        val pesoDouble = pesoTrim.toDoubleOrNull()
            ?: throw PacienteInvalidoException("El peso debe ser un número válido")
        if (pesoDouble.isNaN() || pesoDouble.isInfinite()) {
            throw PacienteInvalidoException("El peso debe ser un número válido")
        }
        if (pesoDouble <= 0.0) {
            throw PacienteInvalidoException("El peso debe ser mayor a 0")
        }

        val paciente = Paciente(
            id = 0L,
            nombre = nombreTrim,
            dni = dniTrim,
            edad = edadInt,
            peso = pesoDouble
        )
        repository.registrar(paciente)
    }
}
