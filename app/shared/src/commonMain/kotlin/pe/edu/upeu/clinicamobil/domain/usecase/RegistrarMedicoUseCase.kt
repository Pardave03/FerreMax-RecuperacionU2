package pe.edu.upeu.clinicamobil.domain.usecase

import pe.edu.upeu.clinicamobil.domain.model.Medico
import pe.edu.upeu.clinicamobil.domain.repository.MedicoRepository

/**
 * Caso de uso para validar y registrar un médico en el cuerpo médico de la clínica.
 * Aplica las reglas del Anexo A.2 y delega la persistencia al [MedicoRepository].
 */
class RegistrarMedicoUseCase(
    private val repository: MedicoRepository
) {
    suspend operator fun invoke(
        nombre: String,
        colegiatura: String,
        especialidad: String?
    ): Result<Medico> = resultadoDe {
        val nombreTrim = nombre.trim()
        if (nombreTrim.isBlank()) {
            throw MedicoInvalidoException("El nombre es obligatorio")
        }

        val colegiaturaTrim = colegiatura.trim()
        if (colegiaturaTrim.isBlank()) {
            throw MedicoInvalidoException("La colegiatura es obligatoria")
        }
        if (!colegiaturaTrim.matches(Regex("^[0-9]{5,6}$"))) {
            throw MedicoInvalidoException("La colegiatura debe tener entre 5 y 6 dígitos")
        }

        val especialidadNormalizada = especialidad?.trim()?.ifBlank { null }
        if (especialidadNormalizada != null && especialidadNormalizada.length < 3) {
            throw MedicoInvalidoException("La especialidad debe tener al menos 3 caracteres")
        }

        val medico = Medico(
            id = 0L,
            nombre = nombreTrim,
            colegiatura = colegiaturaTrim,
            especialidad = especialidadNormalizada
        )
        repository.registrar(medico)
    }
}
