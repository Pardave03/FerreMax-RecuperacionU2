package pe.edu.upeu.clinicamobil.presentation.paciente

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import pe.edu.upeu.clinicamobil.domain.model.Paciente
import pe.edu.upeu.clinicamobil.domain.usecase.ListarPacientesUseCase
import pe.edu.upeu.clinicamobil.domain.usecase.RegistrarPacienteUseCase
import pe.edu.upeu.clinicamobil.fakes.FakePacienteRepository
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class PacienteViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var fakeRepository: FakePacienteRepository
    private lateinit var listarPacientesUseCase: ListarPacientesUseCase
    private lateinit var registrarPacienteUseCase: RegistrarPacienteUseCase
    private lateinit var viewModel: PacienteViewModel

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        fakeRepository = FakePacienteRepository()
        listarPacientesUseCase = ListarPacientesUseCase(fakeRepository)
        registrarPacienteUseCase = RegistrarPacienteUseCase(fakeRepository)
        viewModel = PacienteViewModel(listarPacientesUseCase, registrarPacienteUseCase)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun inicializacionCargaPacientesYEmiteSinPacientes() = runTest {
        testDispatcher.scheduler.advanceUntilIdle()
        val estado = viewModel.uiState.value
        assertTrue(estado.fase is PacienteUiState.Fase.SinPacientes)
        assertFalse(estado.registrando)
    }

    @Test
    fun inicializacionConPacientesEmiteConPacientes() = runTest {
        fakeRepository.registrar(
            Paciente(id = 0L, nombre = "Lucia", dni = "77665544", edad = 32, peso = 58.0)
        )
        val nuevoViewModel = PacienteViewModel(listarPacientesUseCase, registrarPacienteUseCase)
        testDispatcher.scheduler.advanceUntilIdle()

        val estado = nuevoViewModel.uiState.value
        assertTrue(estado.fase is PacienteUiState.Fase.ConPacientes)
        val lista = estado.fase.pacientes
        assertEquals(1, lista.size)
        assertEquals("Lucia", lista[0].nombre)
        assertEquals("32 años 58.0 kg", lista[0].lineaSecundaria)
    }

    @Test
    fun cambiosEnFormularioActualizanCamposYLimpianErrores() = runTest {
        viewModel.onNombreChange("Maria")
        viewModel.onDniChange("12345678")
        viewModel.onEdadChange("20")
        viewModel.onPesoChange("55.5")

        val form = viewModel.uiState.value.formulario
        assertEquals("Maria", form.nombre)
        assertEquals("12345678", form.dni)
        assertEquals("20", form.edad)
        assertEquals("55.5", form.peso)
        assertNull(form.errorNombre)
    }

    @Test
    fun registroExitosoLimpiaFormularioYMuestraMensajeExito() = runTest {
        viewModel.onNombreChange("Jorge Perez")
        viewModel.onDniChange("87654321")
        viewModel.onEdadChange("40")
        viewModel.onPesoChange("75.0")

        viewModel.registrar()
        testDispatcher.scheduler.advanceUntilIdle()

        val estado = viewModel.uiState.value
        assertFalse(estado.registrando)
        assertEquals("", estado.formulario.nombre)
        assertEquals("Paciente registrado con éxito", estado.mensajeExito)
        assertTrue(estado.fase is PacienteUiState.Fase.ConPacientes)
        val pacientes = estado.fase.pacientes
        assertEquals(1, pacientes.size)
        assertEquals("Jorge Perez", pacientes[0].nombre)
    }

    @Test
    fun registroConErrorDeNombreMuestraErrorEnCampo() = runTest {
        viewModel.onNombreChange("   ")
        viewModel.onDniChange("12345678")
        viewModel.onEdadChange("25")
        viewModel.onPesoChange("60.0")

        viewModel.registrar()
        testDispatcher.scheduler.advanceUntilIdle()

        val estado = viewModel.uiState.value
        assertFalse(estado.registrando)
        assertNotNull(estado.formulario.errorNombre)
        assertEquals("El nombre es obligatorio", estado.formulario.errorNombre)
    }

    @Test
    fun registroConErrorDeDniMuestraErrorEnCampoDni() = runTest {
        viewModel.onNombreChange("Laura")
        viewModel.onDniChange("123")
        viewModel.onEdadChange("25")
        viewModel.onPesoChange("60.0")

        viewModel.registrar()
        testDispatcher.scheduler.advanceUntilIdle()

        val estado = viewModel.uiState.value
        assertEquals("El DNI debe tener 8 dígitos", estado.formulario.errorDni)
    }

    @Test
    fun errorDelRepositorioEmiteFaseError() = runTest {
        fakeRepository.debeFallar = true
        viewModel.cargarPacientes()
        testDispatcher.scheduler.advanceUntilIdle()

        val estado = viewModel.uiState.value
        assertTrue(estado.fase is PacienteUiState.Fase.Error)
    }
}
