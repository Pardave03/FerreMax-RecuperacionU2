package pe.edu.upeu.clinicamobil.presentation.medico

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import pe.edu.upeu.clinicamobil.presentation.components.EstadoVacio
import pe.edu.upeu.clinicamobil.presentation.components.MensajeExito
import pe.edu.upeu.clinicamobil.presentation.components.ValidatedTextField
import pe.edu.upeu.clinicamobil.presentation.theme.Dimens

/**
 * Pantalla de registro y consulta de profesionales del cuerpo médico (RF-04).
 */
@Composable
fun MedicoScreen(
    viewModel: MedicoViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = Dimens.spaceMedium),
        verticalArrangement = Arrangement.spacedBy(Dimens.spaceMedium)
    ) {
        item {
            Spacer(modifier = Modifier.height(Dimens.spaceSmall))
            Text(
                text = "Cuerpo Médico",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.primary
            )
        }

        // Formulario de registro en tarjeta
        item {
            ElevatedCard(
                shape = RoundedCornerShape(Dimens.cardCornerRadius),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(Dimens.spaceMedium),
                    verticalArrangement = Arrangement.spacedBy(Dimens.spaceSmall)
                ) {
                    Text(
                        text = "Registrar Profesional Médico",
                        style = MaterialTheme.typography.titleLarge
                    )

                    uiState.mensajeExito?.let { mensaje ->
                        MensajeExito(mensaje = mensaje)
                    }

                    ValidatedTextField(
                        value = uiState.formulario.nombre,
                        onValueChange = viewModel::onNombreChange,
                        label = "Nombre completo",
                        error = uiState.formulario.errorNombre,
                        enabled = !uiState.registrando,
                        modifier = Modifier.fillMaxWidth()
                    )

                    ValidatedTextField(
                        value = uiState.formulario.colegiatura,
                        onValueChange = viewModel::onColegiaturaChange,
                        label = "Número de Colegiatura (5 o 6 dígitos)",
                        error = uiState.formulario.errorColegiatura,
                        keyboardType = KeyboardType.Number,
                        enabled = !uiState.registrando,
                        modifier = Modifier.fillMaxWidth()
                    )

                    ValidatedTextField(
                        value = uiState.formulario.especialidad,
                        onValueChange = viewModel::onEspecialidadChange,
                        label = "Especialidad (Opcional)",
                        placeholder = "Ej. Pediatría, Cardiología...",
                        error = uiState.formulario.errorEspecialidad,
                        enabled = !uiState.registrando,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(Dimens.spaceSmall))

                    Button(
                        onClick = viewModel::registrar,
                        enabled = !uiState.registrando,
                        shape = RoundedCornerShape(Dimens.buttonCornerRadius),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = if (uiState.registrando) "Registrando..." else "Registrar"
                        )
                    }
                }
            }
        }

        item {
            Text(
                text = "Médicos Registrados",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(top = Dimens.spaceSmall)
            )
        }

        // Fases de visualización
        when (val fase = uiState.fase) {
            is MedicoUiState.Fase.Cargando -> {
                item {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(Dimens.spaceExtraLarge)
                    ) {
                        CircularProgressIndicator()
                    }
                }
            }

            is MedicoUiState.Fase.SinMedicos -> {
                item {
                    EstadoVacio(
                        icono = Icons.Default.MedicalServices,
                        titulo = "No hay médicos registrados",
                        mensaje = "Utilice el formulario superior para incorporar al primer profesional."
                    )
                }
            }

            is MedicoUiState.Fase.ConMedicos -> {
                items(fase.medicos, key = { it.id }) { medico ->
                    Card(
                        shape = RoundedCornerShape(Dimens.cardCornerRadius),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(Dimens.spaceMedium),
                            verticalArrangement = Arrangement.spacedBy(Dimens.spaceExtraSmall)
                        ) {
                            Text(
                                text = medico.nombre,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = medico.lineaSecundaria,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            is MedicoUiState.Fase.Error -> {
                item {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer,
                            contentColor = MaterialTheme.colorScheme.onErrorContainer
                        ),
                        shape = RoundedCornerShape(Dimens.cardCornerRadius),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(Dimens.spaceMedium),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(Dimens.spaceSmall)
                        ) {
                            Text(
                                text = fase.mensaje,
                                style = MaterialTheme.typography.bodyMedium
                            )
                            OutlinedButton(onClick = viewModel::cargarMedicos) {
                                Text("Reintentar")
                            }
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(Dimens.spaceLarge))
        }
    }
}
