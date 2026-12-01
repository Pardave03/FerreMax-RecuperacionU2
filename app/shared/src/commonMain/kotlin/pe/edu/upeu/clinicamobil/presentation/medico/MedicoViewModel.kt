package pe.edu.upeu.clinicamobil.presentation.medico

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import pe.edu.upeu.clinicamobil.domain.usecase.ListarMedicosUseCase
import pe.edu.upeu.clinicamobil.domain.usecase.MedicoInvalidoException
import pe.edu.upeu.clinicamobil.domain.usecase.RegistrarMedicoUseCase

/**
 * ViewModel del módulo de gestión del cuerpo médico.
 * Administra el estado reactivo, la validación y el listado de médicos.
 */
class MedicoViewModel(
    private val listarMedicosUseCase: ListarMedicosUseCase,
    private val registrarMedicoUseCase: RegistrarMedicoUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(MedicoUiState())
    val uiState: StateFlow<MedicoUiState> = _uiState.asStateFlow()

    init {
        cargarMedicos()
    }

    fun cargarMedicos() {
        _uiState.update { it.copy(fase = MedicoUiState.Fase.Cargando) }
        viewModelScope.launch {
            listarMedicosUseCase()
                .onSuccess { lista ->
                    val fase = if (lista.isEmpty()) {
                        MedicoUiState.Fase.SinMedicos
                    } else {
                        MedicoUiState.Fase.ConMedicos(lista.map { it.aUi() })
                    }
                    _uiState.update { it.copy(fase = fase) }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            fase = MedicoUiState.Fase.Error(
                                error.message ?: "Error al cargar el cuerpo médico"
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

    fun onColegiaturaChange(valor: String) {
        _uiState.update {
            it.copy(
                formulario = it.formulario.copy(
                    colegiatura = valor,
                    errorColegiatura = null
                ),
                mensajeExito = null
            )
        }
    }

    fun onEspecialidadChange(valor: String) {
        _uiState.update {
            it.copy(
                formulario = it.formulario.copy(
                    especialidad = valor,
                    errorEspecialidad = null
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
            val resultado = registrarMedicoUseCase(
                nombre = form.nombre,
                colegiatura = form.colegiatura,
                especialidad = form.especialidad.ifBlank { null }
            )

            resultado.onSuccess {
                _uiState.update { estado ->
                    estado.copy(
                        registrando = false,
                        formulario = FormularioMedico(),
                        mensajeExito = "Médico registrado con éxito"
                    )
                }
                cargarMedicos()
            }.onFailure { error ->
                if (error is MedicoInvalidoException) {
                    val msg = error.message ?: ""
                    _uiState.update { estado ->
                        val f = estado.formulario
                        val fActualizado = when {
                            msg.contains("nombre", ignoreCase = true) ->
                                f.copy(errorNombre = msg)
                            msg.contains("colegiatura", ignoreCase = true) ->
                                f.copy(errorColegiatura = msg)
                            msg.contains("especialidad", ignoreCase = true) ->
                                f.copy(errorEspecialidad = msg)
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
                            fase = MedicoUiState.Fase.Error(
                                error.message ?: "Error al registrar el médico"
                            )
                        )
                    }
                }
            }
        }
    }
}
