package pe.edu.upeu.clinicamobil.domain.repository

import pe.edu.upeu.clinicamobil.domain.model.Medico

/**
 * Contrato del repositorio para la administración del cuerpo médico de la institución.
 */
interface MedicoRepository {
    /**
     * Registra un nuevo profesional de la salud en el cuerpo médico activo de la clínica.
     *
     * @param medico Datos del profesional a dar de alta en el cuerpo médico.
     * @return Médico registrado con su identificador institucional asignado.
     */
    suspend fun registrar(medico: Medico): Medico

    /**
     * Obtiene el listado completo de los profesionales pertenecientes al cuerpo médico.
     *
     * @return Lista de médicos activos en la institución.
     */
    suspend fun listar(): List<Medico>
}
