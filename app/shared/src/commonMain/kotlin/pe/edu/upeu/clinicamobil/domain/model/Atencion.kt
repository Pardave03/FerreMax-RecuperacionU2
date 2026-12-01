package pe.edu.upeu.clinicamobil.domain.model

/**
 * Representa una atención médica realizada a un paciente.
 *
 * Invariantes del modelo:
 * - El diagnóstico no puede estar en blanco.
 * - La duración en minutos debe estar comprendida entre 1 y [DURACION_MAXIMA].
 */
data class Atencion(
    val medico: Medico,
    val diagnostico: String,
    val duracionMinutos: Int
) {
    init {
        require(diagnostico.isNotBlank()) { "El diagnóstico no puede estar en blanco" }
        require(duracionMinutos in 1..DURACION_MAXIMA) {
            "La duración debe estar entre 1 y $DURACION_MAXIMA minutos"
        }
    }

    /**
     * Calcula el costo total de la atención según la tarifa por minuto establecida.
     */
    fun costo(): Double = duracionMinutos * TARIFA_POR_MINUTO

    companion object {
        const val DURACION_MAXIMA = 120
        const val TARIFA_POR_MINUTO = 2.50
    }
}
