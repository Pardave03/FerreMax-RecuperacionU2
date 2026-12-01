package pe.edu.upeu.clinicamobil.presentation.medico

import pe.edu.upeu.clinicamobil.domain.model.Medico

/**
 * Representación del médico optimizada para la capa de presentación.
 */
data class MedicoUi(
    val id: Long,
    val nombre: String,
    val colegiatura: String,
    val especialidad: String,
    val lineaSecundaria: String
)

/**
 * Mapea la entidad de dominio [Medico] a su modelo visual [MedicoUi].
 * Formato línea secundaria (Anexo B): "CMP <colegiatura> <especialidad>".
 * Si la especialidad es null o ausente, muestra "Medicina general".
 */
fun Medico.aUi(): MedicoUi {
    val esp = especialidad?.takeIf { it.isNotBlank() } ?: "Medicina general"
    val linea = "CMP $colegiatura $esp"
    return MedicoUi(
        id = id,
        nombre = nombre,
        colegiatura = colegiatura,
        especialidad = esp,
        lineaSecundaria = linea
    )
}

/**
 * Estado de los campos del formulario de registro médico.
 */
data class FormularioMedico(
    val nombre: String = "",
    val errorNombre: String? = null,
    val colegiatura: String = "",
    val errorColegiatura: String? = null,
    val especialidad: String = "",
    val errorEspecialidad: String? = null
)

/**
 * Estado inmutable de la pantalla del cuerpo médico.
 */
data class MedicoUiState(
    val fase: Fase = Fase.Cargando,
    val formulario: FormularioMedico = FormularioMedico(),
    val registrando: Boolean = false,
    val mensajeExito: String? = null
) {
    /**
     * Fases exhaustivas de visualización de médicos.
     */
    sealed interface Fase {
        data object Cargando : Fase
        data object SinMedicos : Fase
        data class ConMedicos(val medicos: List<MedicoUi>) : Fase
        data class Error(val mensaje: String) : Fase
    }
}
