package pe.edu.upeu.clinicamobil.domain.usecase

import kotlinx.coroutines.test.runTest
import pe.edu.upeu.clinicamobil.fakes.FakePacienteRepository
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class RegistrarPacienteUseCaseTest {

    private lateinit var fakeRepository: FakePacienteRepository
    private lateinit var useCase: RegistrarPacienteUseCase

    @BeforeTest
    fun setUp() {
        fakeRepository = FakePacienteRepository()
        useCase = RegistrarPacienteUseCase(fakeRepository)
    }

    @Test
    fun registrarPacienteExitosoConTrim() = runTest {
        val resultado = useCase(
            nombre = "  Elena Rojas  ",
            dni = "  87654321  ",
            edad = "28",
            peso = "62.4"
        )
        assertTrue(resultado.isSuccess)
        val paciente = resultado.getOrThrow()
        assertEquals("Elena Rojas", paciente.nombre)
        assertEquals("87654321", paciente.dni)
        assertEquals(28, paciente.edad)
        assertEquals(62.4, paciente.peso)
        assertEquals(1L, paciente.id)
    }

    @Test
    fun fallaCuandoNombreEstaVacio() = runTest {
        val resultado = useCase("", "12345678", "25", "60.0")
        assertTrue(resultado.isFailure)
        val excepcion = resultado.exceptionOrNull()
        assertTrue(excepcion is PacienteInvalidoException)
        assertEquals("El nombre es obligatorio", excepcion.message)
    }

    @Test
    fun fallaCuandoDniEstaVacio() = runTest {
        val resultado = useCase("Juan", "   ", "25", "60.0")
        assertTrue(resultado.isFailure)
        val excepcion = resultado.exceptionOrNull()
        assertTrue(excepcion is PacienteInvalidoException)
        assertEquals("El DNI es obligatorio", excepcion.message)
    }

    @Test
    fun fallaCuandoDniNoTieneOchoDigitos() = runTest {
        val menosDigitos = useCase("Juan", "1234567", "25", "60.0")
        assertTrue(menosDigitos.isFailure)
        assertEquals("El DNI debe tener 8 dígitos", menosDigitos.exceptionOrNull()?.message)

        val conLetras = useCase("Juan", "1234567A", "25", "60.0")
        assertTrue(conLetras.isFailure)
        assertEquals("El DNI debe tener 8 dígitos", conLetras.exceptionOrNull()?.message)
    }

    @Test
    fun fallaCuandoEdadEstaVacia() = runTest {
        val resultado = useCase("Juan", "12345678", "  ", "60.0")
        assertTrue(resultado.isFailure)
        assertEquals("La edad es obligatoria", resultado.exceptionOrNull()?.message)
    }

    @Test
    fun fallaCuandoEdadNoEsEntero() = runTest {
        val resultado = useCase("Juan", "12345678", "veinte", "60.0")
        assertTrue(resultado.isFailure)
        assertEquals("La edad debe ser un número entero", resultado.exceptionOrNull()?.message)
    }

    @Test
    fun fallaCuandoEdadFueraDeRango() = runTest {
        val negativa = useCase("Juan", "12345678", "-1", "60.0")
        assertTrue(negativa.isFailure)
        assertEquals("La edad debe estar entre 0 y 120", negativa.exceptionOrNull()?.message)

        val mayor = useCase("Juan", "12345678", "121", "60.0")
        assertTrue(mayor.isFailure)
        assertEquals("La edad debe estar entre 0 y 120", mayor.exceptionOrNull()?.message)
    }

    @Test
    fun fallaCuandoPesoEstaVacio() = runTest {
        val resultado = useCase("Juan", "12345678", "30", "   ")
        assertTrue(resultado.isFailure)
        assertEquals("El peso es obligatorio", resultado.exceptionOrNull()?.message)
    }

    @Test
    fun fallaCuandoPesoNoEsNumeroValido() = runTest {
        val resultado = useCase("Juan", "12345678", "30", "setenta")
        assertTrue(resultado.isFailure)
        assertEquals("El peso debe ser un número válido", resultado.exceptionOrNull()?.message)
    }

    @Test
    fun fallaCuandoPesoEsCeroONegativo() = runTest {
        val cero = useCase("Juan", "12345678", "30", "0")
        assertTrue(cero.isFailure)
        assertEquals("El peso debe ser mayor a 0", cero.exceptionOrNull()?.message)

        val negativo = useCase("Juan", "12345678", "30", "-4.5")
        assertTrue(negativo.isFailure)
        assertEquals("El peso debe ser mayor a 0", negativo.exceptionOrNull()?.message)
    }
}
