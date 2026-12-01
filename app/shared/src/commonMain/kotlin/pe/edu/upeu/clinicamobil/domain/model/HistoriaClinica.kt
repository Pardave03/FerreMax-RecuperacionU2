package pe.edu.upeu.clinicamobil.domain.model

/**
 * Representa la historia clínica de un paciente, consolidando sus atenciones y estado actual.
 */
data class HistoriaClinica(
    val id: Long = 0L,
    val paciente: Paciente,
    val atenciones: List<Atencion> = emptyList(),
    val estado: EstadoHistoria = EstadoHistoria.Abierta
)
