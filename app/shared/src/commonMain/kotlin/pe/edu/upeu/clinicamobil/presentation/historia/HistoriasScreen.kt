package pe.edu.upeu.clinicamobil.presentation.historia

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import pe.edu.upeu.clinicamobil.presentation.components.EstadoVacio
import pe.edu.upeu.clinicamobil.presentation.theme.Dimens

/**
 * Pantalla provisional para historias clínicas (RF-05).
 */
@Composable
fun HistoriasScreen(
    modifier: Modifier = Modifier
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxSize()
            .padding(Dimens.spaceMedium)
    ) {
        EstadoVacio(
            icono = Icons.AutoMirrored.Filled.Assignment,
            titulo = "Historias clínicas en construcción",
            mensaje = "El módulo de trazabilidad y gestión clínica estará disponible en la próxima versión del sistema."
        )
    }
}
