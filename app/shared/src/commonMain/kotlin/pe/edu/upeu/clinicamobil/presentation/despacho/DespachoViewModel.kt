package pe.edu.upeu.clinicamobil.presentation.despacho

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn
import pe.edu.upeu.clinicamobil.domain.model.Despacho
import pe.edu.upeu.clinicamobil.domain.model.ErrorDespacho
import pe.edu.upeu.clinicamobil.domain.model.NuevoDespacho
import pe.edu.upeu.clinicamobil.domain.model.TipoError
import pe.edu.upeu.clinicamobil.domain.repository.DespachoRepository

/**
 * ViewModel de despachos. La lista siempre sale de la base local; la sincronización
 * con el servicio solo actualiza esa base.
 */
class DespachoViewModel(
    private val repositorio: DespachoRepository,
) : ViewModel() {

    private val _fecha = MutableStateFlow(hoy())
    val fecha: StateFlow<String> = _fecha.asStateFlow()

    private val _sincronizacion = MutableStateFlow<Sincronizacion>(Sincronizacion.Inactiva)

    private val _avisoLista = MutableStateFlow<String?>(null)
    val avisoLista: StateFlow<String?> = _avisoLista.asStateFlow()

    private val _formulario = MutableStateFlow(FormularioDespacho())
    val formulario: StateFlow<FormularioDespacho> = _formulario.asStateFlow()

    private val _pendienteEliminar = MutableStateFlow<Despacho?>(null)
    val pendienteEliminar: StateFlow<Despacho?> = _pendienteEliminar.asStateFlow()

    /** Combina la base local de la fecha con el resultado de la última sincronización. */
    val estado: StateFlow<DespachoUiState> = combine(
        _fecha.flatMapLatest { repositorio.observar(it) },
        _sincronizacion,
    ) { lista, sync ->
        when {
            lista.isNotEmpty() -> DespachoUiState.ConDatos(
                despachos = lista,
                aviso = (sync as? Sincronizacion.Fallida)?.mensaje,
            )
            sync is Sincronizacion.Fallida -> DespachoUiState.Error(sync.mensaje)
            sync is Sincronizacion.Correcta -> DespachoUiState.SinDatos
            else -> DespachoUiState.Cargando
        }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, DespachoUiState.Cargando)

    init {
        sincronizar()
    }

    /** Pide al servicio la fecha actual y envía los pendientes. */
    fun sincronizar() {
        viewModelScope.launch {
            _sincronizacion.value = Sincronizacion.EnCurso
            _sincronizacion.value = try {
                repositorio.sincronizar(_fecha.value)
                Sincronizacion.Correcta
            } catch (e: ErrorDespacho) {
                Sincronizacion.Fallida(e.message ?: "Error al sincronizar")
            }
        }
    }

    /** Cambia la fecha consultada y sincroniza esa fecha. */
    fun cambiarFecha(nueva: String) {
        _fecha.value = nueva
        sincronizar()
    }

    /** Cambia un campo del formulario y limpia su error y el aviso anterior. */
    fun cambiarCampo(transformar: (FormularioDespacho) -> FormularioDespacho) {
        _formulario.update { transformar(it).copy(exito = null, aviso = null) }
    }

    /** Carga un despacho en el formulario para editarlo. Los pendientes no se editan. */
    fun iniciarEdicion(despacho: Despacho) {
        val id = despacho.id ?: return
        _formulario.value = FormularioDespacho(
            producto = despacho.producto,
            cantidad = despacho.cantidad.toString(),
            almacen = despacho.almacen,
            fecha = despacho.fechaDespacho,
            destinatario = despacho.destinatario,
            idEditando = id,
        )
    }

    fun cancelarEdicion() {
        _formulario.value = FormularioDespacho()
    }

    /** Registra o edita, según haya [FormularioDespacho.idEditando]. Ignora pulsaciones repetidas. */
    fun guardar() {
        val f = _formulario.value
        if (f.guardando) return
        if (listOf(f.producto, f.almacen, f.fecha, f.destinatario).any { it.isBlank() }) {
            _formulario.update { it.copy(aviso = "Completa producto, almacén, fecha y destinatario") }
            return
        }
        _formulario.update { it.copy(guardando = true, errorCantidad = null, aviso = null, exito = null) }

        val nuevo = NuevoDespacho(
            producto = f.producto,
            // Un texto no numérico se envía como 0: el servicio lo rechaza con 400.
            cantidad = f.cantidad.toIntOrNull() ?: 0,
            almacen = f.almacen,
            fechaDespacho = f.fecha,
            destinatario = f.destinatario,
        )

        viewModelScope.launch {
            try {
                val id = f.idEditando
                if (id == null) {
                    val creado = repositorio.registrar(nuevo)
                    if (creado.pendiente) {
                        // Sin red: la lista pasa a mostrar datos no sincronizados hasta la próxima sincronización.
                        _sincronizacion.value = Sincronizacion.Fallida(
                            "Sin conexión con el servidor. Mostrando datos de la última sincronización."
                        )
                    }
                    _formulario.value = FormularioDespacho(
                        exito = if (creado.pendiente) {
                            "Guardado sin conexión: se enviará al recuperar la red"
                        } else {
                            "Despacho registrado"
                        },
                    )
                } else {
                    repositorio.actualizar(id, nuevo)
                    _formulario.value = FormularioDespacho(exito = "Despacho actualizado")
                }
            } catch (e: ErrorDespacho) {
                _formulario.update { actual ->
                    if (e.tipo == TipoError.VALIDACION && e.campo == "cantidad") {
                        // Rechazo del servicio en cantidad: el mensaje va junto al campo.
                        actual.copy(guardando = false, errorCantidad = e.message)
                    } else {
                        // 404, 409, red o servidor: aviso general con su propio mensaje.
                        actual.copy(guardando = false, aviso = e.message)
                    }
                }
            }
        }
    }

    /** Pide confirmación antes de eliminar. */
    fun pedirEliminar(despacho: Despacho) {
        _pendienteEliminar.value = despacho
    }

    fun cancelarEliminar() {
        _pendienteEliminar.value = null
    }

    /** Elimina tras confirmar. La fila desaparece sola cuando la base local se actualiza. */
    fun confirmarEliminar() {
        val despacho = _pendienteEliminar.value ?: return
        _pendienteEliminar.value = null
        val id = despacho.id ?: return
        viewModelScope.launch {
            try {
                repositorio.eliminar(id)
                _avisoLista.value = null
            } catch (e: ErrorDespacho) {
                // 409: la fila se queda y el mensaje explica por qué. 404 y red tienen mensajes propios.
                _avisoLista.value = e.message
            }
        }
    }

    private companion object {
        fun hoy(): String = Clock.System.todayIn(TimeZone.currentSystemDefault()).toString()
    }
}
