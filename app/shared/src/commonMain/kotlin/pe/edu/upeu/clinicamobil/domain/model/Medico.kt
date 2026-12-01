package pe.edu.upeu.clinicamobil.domain.model

/**
 * Representa a un médico adscrito a la clínica.
 *
 * Invariantes del modelo:
 * - El nombre no puede estar en blanco.
 * - La colegiatura debe constar de 5 o 6 dígitos numéricos.
 * - La especialidad es opcional; si se proporciona, no puede estar en blanco y debe tener al menos 3 caracteres.
 */
data class Medico(
    val id: Long = 0L,
    val nombre: String,
    val colegiatura: String,
    val especialidad: String? = null
) {
    init {
        require(nombre.isNotBlank()) { "El nombre no puede estar vacío" }
        require(colegiatura.isNotBlank()) { "La colegiatura no puede estar vacía" }
        require(colegiatura.matches(Regex("^[0-9]{5,6}$"))) { "La colegiatura debe tener entre 5 y 6 dígitos" }
        require(especialidad == null || (especialidad.isNotBlank() && especialidad.length >= 3)) {
            "La especialidad debe tener al menos 3 caracteres"
        }
    }
}
