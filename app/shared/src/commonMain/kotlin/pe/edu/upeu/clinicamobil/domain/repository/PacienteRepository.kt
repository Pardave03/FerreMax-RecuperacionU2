package pe.edu.upeu.clinicamobil.domain.repository

import pe.edu.upeu.clinicamobil.domain.model.Paciente

/**
 * Contrato del repositorio para la administración del padrón de pacientes de la clínica.
 */
interface PacienteRepository {
    /**
     * Incorpora y registra a un nuevo paciente en el padrón oficial de la clínica.
     *
     * @param paciente Datos del paciente a incorporar al padrón.
     * @return Paciente registrado con su identificador correlativo asignado.
     */
    suspend fun registrar(paciente: Paciente): Paciente

    /**
     * Consulta y recupera la totalidad de pacientes registrados en el padrón.
     *
     * @return Lista cronológica de pacientes adscritos al padrón.
     */
    suspend fun listar(): List<Paciente>
}
