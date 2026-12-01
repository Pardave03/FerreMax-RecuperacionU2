package pe.edu.upeu.clinicamobil.presentation.paciente

import pe.edu.upeu.clinicamobil.domain.model.Paciente
import kotlin.math.abs
import kotlin.math.round

/**
 * Representación del paciente optimizada para la capa de presentación.
 */
data class PacienteUi(
    val id: Long,
    val nombre: String,
    val dni: String,
    val lineaSecundaria: String,
    val esPediatrico: Boolean
)

/**
 * Formatea un número decimal con exactamente un decimal sin utilizar String.format.
 */
fun Double.formatoUnDecimal(): String {
    val redondeado = round(this * 10.0).toLong()
    val entero = redondeado / 10
    val decimal = abs(redondeado % 10)
    return "$entero.$decimal"
}

/**
 * Mapea la entidad de dominio [Paciente] a su modelo visual [PacienteUi].
 * Formato línea secundaria (Anexo B): "<edad> años <peso> kg" (singular: "1 año <peso> kg").
 */
fun Paciente.aUi(): PacienteUi {
    val textoEdad = if (edad == 1) "1 año" else "$edad años"
    val linea = "$textoEdad ${peso.formatoUnDecimal()} kg"
    return PacienteUi(
        id = id,
        nombre = nombre,
        dni = dni,
        lineaSecundaria = linea,
        esPediatrico = esPediatrico
    )
}

/**
 * Estado de los campos del formulario de registro de paciente y sus mensajes de error.
 */
data class FormularioPaciente(
    val nombre: String = "",
    val errorNombre: String? = null,
    val dni: String = "",
    val errorDni: String? = null,
    val edad: String = "",
    val errorEdad: String? = null,
    val peso: String = "",
    val errorPeso: String? = null
) {
    fun tieneErrores(): Boolean =
        errorNombre != null || errorDni != null || errorEdad != null || errorPeso != null
}

/**
 * Estado inmutable de la pantalla de pacientes.
 */
data class PacienteUiState(
    val fase: Fase = Fase.Cargando,
    val formulario: FormularioPaciente = FormularioPaciente(),
    val registrando: Boolean = false,
    val mensajeExito: String? = null
) {
    /**
     * Fases exhaustivas de visualización del listado de pacientes.
     */
    sealed interface Fase {
        data object Cargando : Fase
        data object SinPacientes : Fase
        data class ConPacientes(val pacientes: List<PacienteUi>) : Fase
        data class Error(val mensaje: String) : Fase
    }
}
