package pe.edu.upeu.clinicamobil.presentation.paciente

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChildCare
import androidx.compose.material.icons.filled.PeopleOutline
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.SuggestionChipDefaults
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
 * Pantalla de registro y consulta de pacientes (RF-03).
 * Exhaustiva en el manejo de fases de carga y sin estado de negocio local.
 */
@Composable
fun PacienteScreen(
    viewModel: PacienteViewModel,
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
                text = "Padrón de Pacientes",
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
                        text = "Registrar Nuevo Paciente",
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
                        value = uiState.formulario.dni,
                        onValueChange = viewModel::onDniChange,
                        label = "DNI (8 dígitos)",
                        error = uiState.formulario.errorDni,
                        keyboardType = KeyboardType.Number,
                        enabled = !uiState.registrando,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(Dimens.spaceSmall)
                    ) {
                        ValidatedTextField(
                            value = uiState.formulario.edad,
                            onValueChange = viewModel::onEdadChange,
                            label = "Edad",
                            error = uiState.formulario.errorEdad,
                            keyboardType = KeyboardType.Number,
                            enabled = !uiState.registrando,
                            modifier = Modifier.weight(1f)
                        )

                        ValidatedTextField(
                            value = uiState.formulario.peso,
                            onValueChange = viewModel::onPesoChange,
                            label = "Peso (kg)",
                            error = uiState.formulario.errorPeso,
                            keyboardType = KeyboardType.Decimal,
                            enabled = !uiState.registrando,
                            modifier = Modifier.weight(1f)
                        )
                    }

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
                text = "Pacientes Registrados",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(top = Dimens.spaceSmall)
            )
        }

        // Manejo exhaustivo de la fase
        when (val fase = uiState.fase) {
            is PacienteUiState.Fase.Cargando -> {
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

            is PacienteUiState.Fase.SinPacientes -> {
                item {
                    EstadoVacio(
                        icono = Icons.Default.PeopleOutline,
                        titulo = "No hay pacientes registrados",
                        mensaje = "Complete el formulario superior para incorporar al primer paciente."
                    )
                }
            }

            is PacienteUiState.Fase.ConPacientes -> {
                items(fase.pacientes, key = { it.id }) { paciente ->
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
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = paciente.nombre,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (paciente.esPediatrico) {
                                    SuggestionChip(
                                        onClick = {},
                                        label = { Text("Pediátrico") },
                                        icon = {
                                            Icon(
                                                imageVector = Icons.Default.ChildCare,
                                                contentDescription = null
                                            )
                                        },
                                        colors = SuggestionChipDefaults.suggestionChipColors(
                                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                                            labelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    )
                                }
                            }
                            Text(
                                text = "DNI: ${paciente.dni}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = paciente.lineaSecundaria,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            is PacienteUiState.Fase.Error -> {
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
                            OutlinedButton(onClick = viewModel::cargarPacientes) {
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
