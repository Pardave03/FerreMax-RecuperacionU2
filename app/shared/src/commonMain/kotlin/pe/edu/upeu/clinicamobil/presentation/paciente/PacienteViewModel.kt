package pe.edu.upeu.clinicamobil.presentation.paciente

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import pe.edu.upeu.clinicamobil.domain.usecase.ListarPacientesUseCase
import pe.edu.upeu.clinicamobil.domain.usecase.PacienteInvalidoException
import pe.edu.upeu.clinicamobil.domain.usecase.RegistrarPacienteUseCase

/**
 * ViewModel del módulo de gestión de pacientes.
 * Gestiona el formulario reactivo, la validación y el ciclo de vida de la lista de pacientes.
 */
class PacienteViewModel(
    private val listarPacientesUseCase: ListarPacientesUseCase,
    private val registrarPacienteUseCase: RegistrarPacienteUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(PacienteUiState())
    val uiState: StateFlow<PacienteUiState> = _uiState.asStateFlow()

    init {
        cargarPacientes()
    }

    fun cargarPacientes() {
        _uiState.update { it.copy(fase = PacienteUiState.Fase.Cargando) }
        viewModelScope.launch {
            listarPacientesUseCase()
                .onSuccess { lista ->
                    val fase = if (lista.isEmpty()) {
                        PacienteUiState.Fase.SinPacientes
                    } else {
                        PacienteUiState.Fase.ConPacientes(lista.map { it.aUi() })
                    }
                    _uiState.update { it.copy(fase = fase) }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            fase = PacienteUiState.Fase.Error(
                                error.message ?: "Error desconocido al cargar pacientes"
                            )
                        )
                    }
                }
        }
    }

    fun onNombreChange(valor: String) {
        _uiState.update {
            it.copy(
                formulario = it.formulario.copy(
                    nombre = valor,
                    errorNombre = null
                ),
                mensajeExito = null
            )
        }
    }

    fun onDniChange(valor: String) {
        _uiState.update {
            it.copy(
                formulario = it.formulario.copy(
                    dni = valor,
                    errorDni = null
                ),
                mensajeExito = null
            )
        }
    }

    fun onEdadChange(valor: String) {
        _uiState.update {
            it.copy(
                formulario = it.formulario.copy(
                    edad = valor,
                    errorEdad = null
                ),
                mensajeExito = null
            )
        }
    }

    fun onPesoChange(valor: String) {
        _uiState.update {
            it.copy(
                formulario = it.formulario.copy(
                    peso = valor,
                    errorPeso = null
                ),
                mensajeExito = null
            )
        }
    }

    fun registrar() {
        if (_uiState.value.registrando) return

        val form = _uiState.value.formulario
        _uiState.update { it.copy(registrando = true, mensajeExito = null) }

        viewModelScope.launch {
            val resultado = registrarPacienteUseCase(
                nombre = form.nombre,
                dni = form.dni,
                edad = form.edad,
                peso = form.peso
            )

            resultado.onSuccess {
                _uiState.update { estado ->
                    estado.copy(
                        registrando = false,
                        formulario = FormularioPaciente(),
                        mensajeExito = "Paciente registrado con éxito"
                    )
                }
                cargarPacientes()
            }.onFailure { error ->
                if (error is PacienteInvalidoException) {
                    val msg = error.message ?: ""
                    _uiState.update { estado ->
                        val f = estado.formulario
                        val fActualizado = when {
                            msg.contains("nombre", ignoreCase = true) ->
                                f.copy(errorNombre = msg)
                            msg.contains("DNI", ignoreCase = true) ->
                                f.copy(errorDni = msg)
                            msg.contains("edad", ignoreCase = true) ->
                                f.copy(errorEdad = msg)
                            msg.contains("peso", ignoreCase = true) ->
                                f.copy(errorPeso = msg)
                            else -> f
                        }
                        estado.copy(
                            registrando = false,
                            formulario = fActualizado
                        )
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            registrando = false,
                            fase = PacienteUiState.Fase.Error(
                                error.message ?: "Error al registrar el paciente"
                            )
                        )
                    }
                }
            }
        }
    }
}
