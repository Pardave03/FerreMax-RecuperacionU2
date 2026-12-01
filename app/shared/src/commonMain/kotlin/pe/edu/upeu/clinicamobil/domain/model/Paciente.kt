package pe.edu.upeu.clinicamobil.domain.model

/**
 * Representa a un paciente registrado en la clínica.
 *
 * Invariantes del modelo:
 * - El nombre no puede estar en blanco.
 * - El DNI debe contener exactamente 8 dígitos numéricos.
 * - La edad debe estar comprendida entre 0 y [EDAD_MAXIMA].
 * - El peso debe ser un número finito, positivo y mayor a 0.
 */
data class Paciente(
    val id: Long = 0L,
    val nombre: String,
    val dni: String,
    val edad: Int,
    val peso: Double
) {
    init {
        require(nombre.isNotBlank()) { "El nombre no puede estar vacío" }
        require(dni.matches(Regex("^[0-9]{8}$"))) { "El DNI debe tener exactamente 8 dígitos" }
        require(edad in 0..EDAD_MAXIMA) { "La edad debe estar entre 0 y $EDAD_MAXIMA" }
        require(!peso.isNaN() && !peso.isInfinite() && peso > 0.0) { "El peso debe ser mayor a 0" }
    }

    /**
     * Determina si el paciente está clasificado como pediátrico según la edad de adulto establecida.
     */
    val esPediatrico: Boolean
        get() = edad < EDAD_ADULTO

    companion object {
        const val EDAD_ADULTO = 18
        const val EDAD_MAXIMA = 120
    }
}
