package pe.edu.upeu.clinicamobil.domain.usecase

import kotlinx.coroutines.test.runTest
import pe.edu.upeu.clinicamobil.fakes.FakeMedicoRepository
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class RegistrarMedicoUseCaseTest {

    private lateinit var fakeRepository: FakeMedicoRepository
    private lateinit var useCase: RegistrarMedicoUseCase

    @BeforeTest
    fun setUp() {
        fakeRepository = FakeMedicoRepository()
        useCase = RegistrarMedicoUseCase(fakeRepository)
    }

    @Test
    fun registrarMedicoExitosoConEspecialidad() = runTest {
        val resultado = useCase(
            nombre = "  Dra. Sofia Mendez  ",
            colegiatura = "  123456  ",
            especialidad = "  Cardiología  "
        )
        assertTrue(resultado.isSuccess)
        val medico = resultado.getOrThrow()
        assertEquals("Dra. Sofia Mendez", medico.nombre)
        assertEquals("123456", medico.colegiatura)
        assertEquals("Cardiología", medico.especialidad)
        assertEquals(1L, medico.id)
    }

    @Test
    fun registrarMedicoExitosoConEspecialidadNulaOBlanco() = runTest {
        val conNull = useCase("Dr. Gomez", "54321", null)
        assertTrue(conNull.isSuccess)
        assertNull(conNull.getOrThrow().especialidad)

        val conBlanco = useCase("Dr. Torres", "65432", "    ")
        assertTrue(conBlanco.isSuccess)
        assertNull(conBlanco.getOrThrow().especialidad)
    }

    @Test
    fun fallaCuandoNombreEstaVacio() = runTest {
        val resultado = useCase("   ", "12345", "Pediatría")
        assertTrue(resultado.isFailure)
        val excepcion = resultado.exceptionOrNull()
        assertTrue(excepcion is MedicoInvalidoException)
        assertEquals("El nombre es obligatorio", excepcion.message)
    }

    @Test
    fun fallaCuandoColegiaturaEstaVacia() = runTest {
        val resultado = useCase("Dr. Perez", "", "Pediatría")
        assertTrue(resultado.isFailure)
        assertEquals("La colegiatura es obligatoria", resultado.exceptionOrNull()?.message)
    }

    @Test
    fun fallaCuandoColegiaturaNoTieneCincoOSeisDigitos() = runTest {
        val menos = useCase("Dr. Perez", "1234", "Pediatría")
        assertTrue(menos.isFailure)
        assertEquals("La colegiatura debe tener entre 5 y 6 dígitos", menos.exceptionOrNull()?.message)

        val mas = useCase("Dr. Perez", "1234567", "Pediatría")
        assertTrue(mas.isFailure)
        assertEquals("La colegiatura debe tener entre 5 y 6 dígitos", mas.exceptionOrNull()?.message)

        val conLetras = useCase("Dr. Perez", "1234A", "Pediatría")
        assertTrue(conLetras.isFailure)
        assertEquals("La colegiatura debe tener entre 5 y 6 dígitos", conLetras.exceptionOrNull()?.message)
    }

    @Test
    fun fallaCuandoEspecialidadTieneMenosDeTresCaracteres() = runTest {
        val resultado = useCase("Dr. Perez", "12345", "ab")
        assertTrue(resultado.isFailure)
        assertEquals("La especialidad debe tener al menos 3 caracteres", resultado.exceptionOrNull()?.message)
    }
}
