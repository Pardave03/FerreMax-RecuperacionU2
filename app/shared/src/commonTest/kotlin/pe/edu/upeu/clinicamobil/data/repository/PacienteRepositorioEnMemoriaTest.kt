package pe.edu.upeu.clinicamobil.data.repository

import kotlinx.coroutines.test.runTest
import pe.edu.upeu.clinicamobil.domain.model.Paciente
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PacienteRepositorioEnMemoriaTest {

    private lateinit var repositorio: PacienteRepositorioEnMemoria

    @BeforeTest
    fun setUp() {
        repositorio = PacienteRepositorioEnMemoria(delayMs = 0L)
    }

    @Test
    fun asignaIdsCorrelativosComenzandoEnUno() = runTest {
        val p1 = Paciente(id = 0L, nombre = "Ana", dni = "12345678", edad = 20, peso = 55.0)
        val p2 = Paciente(id = 0L, nombre = "Beto", dni = "87654321", edad = 30, peso = 75.0)

        val registrado1 = repositorio.registrar(p1)
        val registrado2 = repositorio.registrar(p2)

        assertEquals(1L, registrado1.id)
        assertEquals(2L, registrado2.id)
    }

    @Test
    fun listarRetornaPacientesRegistrados() = runTest {
        assertTrue(repositorio.listar().isEmpty())

        repositorio.registrar(Paciente(id = 0L, nombre = "Carlos", dni = "11223344", edad = 40, peso = 80.0))
        repositorio.registrar(Paciente(id = 0L, nombre = "Diana", dni = "44332211", edad = 35, peso = 65.0))

        val lista = repositorio.listar()
        assertEquals(2, lista.size)
        assertEquals("Carlos", lista[0].nombre)
        assertEquals("Diana", lista[1].nombre)
    }
}
