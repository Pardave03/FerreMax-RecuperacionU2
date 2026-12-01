package pe.edu.upeu.clinicamobil.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import pe.edu.upeu.clinicamobil.presentation.theme.ClinicaOnSuccessContainer
import pe.edu.upeu.clinicamobil.presentation.theme.ClinicaSuccessColor
import pe.edu.upeu.clinicamobil.presentation.theme.ClinicaSuccessContainer
import pe.edu.upeu.clinicamobil.presentation.theme.Dimens

/**
 * Componente que muestra una alerta o banner de confirmación exitosa.
 */
@Composable
fun MensajeExito(
    mensaje: String,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(Dimens.buttonCornerRadius),
        colors = CardDefaults.cardColors(
            containerColor = ClinicaSuccessContainer,
            contentColor = ClinicaOnSuccessContainer
        ),
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = Dimens.spaceSmall)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Dimens.spaceSmall),
            modifier = Modifier.padding(Dimens.spaceMedium)
        ) {
            Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = null,
                tint = ClinicaSuccessColor
            )
            Text(
                text = mensaje,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}
