package pe.edu.upeu.clinicamobil.presentation.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.People
import androidx.compose.runtime.saveable.Saver
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Destinos de navegación de la aplicación ClinicaMobil.
 */
sealed class Screen(
    val id: String,
    val titulo: String,
    val icono: ImageVector
) {
    data object Inicio : Screen(
        id = "inicio",
        titulo = "Inicio",
        icono = Icons.Default.Home
    )

    data object Pacientes : Screen(
        id = "pacientes",
        titulo = "Pacientes",
        icono = Icons.Default.People
    )

    data object Medicos : Screen(
        id = "medicos",
        titulo = "Cuerpo Médico",
        icono = Icons.Default.MedicalServices
    )

    data object Historias : Screen(
        id = "historias",
        titulo = "Historias Clínicas",
        icono = Icons.AutoMirrored.Filled.Assignment
    )

    companion object {
        val DESTINOS: List<Screen> = listOf(Inicio, Pacientes, Medicos, Historias)

        fun desdeId(id: String): Screen = when (id) {
            Inicio.id -> Inicio
            Pacientes.id -> Pacientes
            Medicos.id -> Medicos
            Historias.id -> Historias
            else -> Inicio
        }

        val Saver: Saver<Screen, String> = Saver(
            save = { it.id },
            restore = { desdeId(it) }
        )
    }
}
