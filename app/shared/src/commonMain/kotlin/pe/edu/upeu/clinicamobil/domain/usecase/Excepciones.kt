package pe.edu.upeu.clinicamobil.domain.usecase

/**
 * Excepción lanzada cuando los datos suministrados para un paciente no cumplen las reglas de negocio.
 */
class PacienteInvalidoException(message: String) : IllegalArgumentException(message)

/**
 * Excepción lanzada cuando los datos suministrados para un médico no cumplen las reglas de negocio.
 */
class MedicoInvalidoException(message: String) : IllegalArgumentException(message)
