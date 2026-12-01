package pe.edu.upeu.clinicamobil

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import org.koin.compose.viewmodel.koinViewModel
import pe.edu.upeu.clinicamobil.presentation.historia.HistoriasScreen
import pe.edu.upeu.clinicamobil.presentation.inicio.InicioScreen
import pe.edu.upeu.clinicamobil.presentation.medico.MedicoScreen
import pe.edu.upeu.clinicamobil.presentation.medico.MedicoViewModel
import pe.edu.upeu.clinicamobil.presentation.navigation.Screen
import pe.edu.upeu.clinicamobil.presentation.paciente.PacienteScreen
import pe.edu.upeu.clinicamobil.presentation.paciente.PacienteViewModel
import pe.edu.upeu.clinicamobil.presentation.theme.ClinicaMobilTheme
import pe.edu.upeu.clinicamobil.presentation.theme.Dimens

/**
 * Raíz composable de ClinicaMobil con navegación por drawer,
 * barra superior dinámica y selector de tema oscuro/claro persistente.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun App() {
    val temaDelSistema = isSystemInDarkTheme()
    var modoOscuro by rememberSaveable { mutableStateOf(temaDelSistema) }

    var pantallaActual by rememberSaveable(stateSaver = Screen.Saver) {
        mutableStateOf(Screen.Inicio)
    }

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val coroutineScope = rememberCoroutineScope()

    ClinicaMobilTheme(darkTheme = modoOscuro) {
        ModalNavigationDrawer(
            drawerState = drawerState,
            drawerContent = {
                ModalDrawerSheet {
                    Spacer(modifier = Modifier.height(Dimens.spaceMedium))
                    Text(
                        text = "ClinicaMobil",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = Dimens.spaceMedium)
                    )
                    Text(
                        text = "Menú Asistencial",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = Dimens.spaceMedium)
                    )
                    Spacer(modifier = Modifier.height(Dimens.spaceMedium))
                    HorizontalDivider()
                    Spacer(modifier = Modifier.height(Dimens.spaceSmall))

                    // Navegación alimentada por una sola lista DESTINOS
                    Screen.DESTINOS.forEach { destino ->
                        NavigationDrawerItem(
                            icon = { Icon(destino.icono, contentDescription = null) },
                            label = { Text(destino.titulo) },
                            selected = pantallaActual == destino,
                            onClick = {
                                pantallaActual = destino
                                coroutineScope.launch { drawerState.close() }
                            },
                            modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                        )
                    }

                    Spacer(modifier = Modifier.weight(1f))
                    HorizontalDivider()

                    // Interruptor de modo oscuro al pie del menú lateral
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(Dimens.spaceMedium)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(Dimens.spaceSmall)
                        ) {
                            Icon(
                                imageVector = if (modoOscuro) Icons.Default.DarkMode else Icons.Default.LightMode,
                                contentDescription = "Modo Oscuro",
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Modo oscuro",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                        Switch(
                            checked = modoOscuro,
                            onCheckedChange = { modoOscuro = it }
                        )
                    }
                }
            }
        ) {
            Scaffold(
                topBar = {
                    TopAppBar(
                        title = { Text(pantallaActual.titulo) },
                        navigationIcon = {
                            IconButton(
                                onClick = {
                                    coroutineScope.launch {
                                        if (drawerState.isClosed) drawerState.open() else drawerState.close()
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Menu,
                                    contentDescription = "Abrir menú"
                                )
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                            titleContentColor = MaterialTheme.colorScheme.onSurface
                        )
                    )
                }
            ) { paddingValues ->
                val modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)

                when (pantallaActual) {
                    is Screen.Inicio -> {
                        InicioScreen(
                            onNavegar = { destino -> pantallaActual = destino },
                            modifier = modifier
                        )
                    }

                    is Screen.Pacientes -> {
                        val pacienteViewModel = koinViewModel<PacienteViewModel>()
                        PacienteScreen(
                            viewModel = pacienteViewModel,
                            modifier = modifier
                        )
                    }

                    is Screen.Medicos -> {
                        val medicoViewModel = koinViewModel<MedicoViewModel>()
                        MedicoScreen(
                            viewModel = medicoViewModel,
                            modifier = modifier
                        )
                    }

                    is Screen.Historias -> {
                        HistoriasScreen(modifier = modifier)
                    }
                }
            }
        }
    }
}
