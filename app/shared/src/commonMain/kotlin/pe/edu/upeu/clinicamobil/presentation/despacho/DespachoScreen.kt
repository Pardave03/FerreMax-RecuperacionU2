package pe.edu.upeu.clinicamobil.presentation.despacho

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.koin.compose.viewmodel.koinViewModel
import pe.edu.upeu.clinicamobil.domain.model.Despacho

/**
 * Pantalla de despachos: formulario de registro o edición, lista de la fecha y eliminación con confirmación.
 */
@Composable
fun DespachoScreen(viewModel: DespachoViewModel = koinViewModel()) {
    val estado by viewModel.estado.collectAsState()
    val form by viewModel.formulario.collectAsState()
    val fecha by viewModel.fecha.collectAsState()
    val avisoLista by viewModel.avisoLista.collectAsState()
    val pendienteEliminar by viewModel.pendienteEliminar.collectAsState()
    val editando = form.idEditando != null

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text("Despachos", style = MaterialTheme.typography.headlineSmall)

        Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
            OutlinedTextField(
                value = fecha,
                onValueChange = { viewModel.cambiarFecha(it) },
                label = { Text("Fecha consultada (AAAA-MM-DD)") },
                modifier = Modifier.fillMaxWidth(),
            )
        }
        OutlinedButton(onClick = { viewModel.sincronizar() }) { Text("Sincronizar") }

        HorizontalDivider()
        Text(if (editando) "Editar despacho" else "Nuevo despacho", style = MaterialTheme.typography.titleMedium)

        OutlinedTextField(
            value = form.producto,
            onValueChange = { v -> viewModel.cambiarCampo { it.copy(producto = v) } },
            label = { Text("Producto") },
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = form.cantidad,
            onValueChange = { v -> viewModel.cambiarCampo { it.copy(cantidad = v) } },
            label = { Text("Cantidad") },
            isError = form.errorCantidad != null,
            supportingText = { form.errorCantidad?.let { Text(it) } },
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = form.almacen,
            onValueChange = { v -> viewModel.cambiarCampo { it.copy(almacen = v) } },
            label = { Text("Almacén") },
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = form.fecha,
            onValueChange = { v -> viewModel.cambiarCampo { it.copy(fecha = v) } },
            label = { Text("Fecha del despacho (AAAA-MM-DD)") },
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = form.destinatario,
            onValueChange = { v -> viewModel.cambiarCampo { it.copy(destinatario = v) } },
            label = { Text("Destinatario") },
            modifier = Modifier.fillMaxWidth(),
        )

        Button(
            onClick = { viewModel.guardar() },
            enabled = !form.guardando,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                when {
                    form.guardando -> "Guardando..."
                    editando -> "Guardar cambios"
                    else -> "Registrar despacho"
                }
            )
        }
        if (editando) {
            OutlinedButton(onClick = { viewModel.cancelarEdicion() }) { Text("Cancelar edición") }
        }

        form.exito?.let { Text(it, color = MaterialTheme.colorScheme.primary) }
        form.aviso?.let { Text(it, color = MaterialTheme.colorScheme.error) }

        HorizontalDivider()

        avisoLista?.let { Text(it, color = MaterialTheme.colorScheme.error) }

        when (val s = estado) {
            DespachoUiState.Cargando -> {
                CircularProgressIndicator()
                Text("Cargando despachos...")
            }
            DespachoUiState.SinDatos -> Text("No hay despachos para esta fecha.")
            is DespachoUiState.ConDatos -> {
                s.aviso?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                s.despachos.forEach { d -> FilaDespacho(d, viewModel::iniciarEdicion, viewModel::pedirEliminar) }
            }
            is DespachoUiState.Error -> {
                Text(s.mensaje, color = MaterialTheme.colorScheme.error)
                Button(onClick = { viewModel.sincronizar() }) { Text("Reintentar") }
            }
        }
    }

    pendienteEliminar?.let { d ->
        AlertDialog(
            onDismissRequest = { viewModel.cancelarEliminar() },
            title = { Text("Eliminar despacho") },
            text = { Text("¿Eliminar el despacho de ${d.producto}? Esta acción no se puede deshacer.") },
            confirmButton = { TextButton(onClick = { viewModel.confirmarEliminar() }) { Text("Eliminar") } },
            dismissButton = { TextButton(onClick = { viewModel.cancelarEliminar() }) { Text("Cancelar") } },
        )
    }
}

@Composable
private fun FilaDespacho(
    despacho: Despacho,
    onEditar: (Despacho) -> Unit,
    onEliminar: (Despacho) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text("${despacho.producto} · ${despacho.cantidad} · ${despacho.almacen} · ${despacho.estado}")
        Text(
            if (despacho.pendiente) "PENDIENTE DE ENVÍO · Destino: ${despacho.destinatario}"
            else "Destino: ${despacho.destinatario}",
            style = MaterialTheme.typography.bodySmall,
        )
        // Los pendientes aún no tienen id en el servicio, así que no se editan ni eliminan.
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = { onEditar(despacho) },
                enabled = !despacho.pendiente,
            ) { Text("Editar") }
            OutlinedButton(
                onClick = { onEliminar(despacho) },
                enabled = !despacho.pendiente,
            ) { Text("Eliminar") }
        }
        HorizontalDivider()
    }
}
