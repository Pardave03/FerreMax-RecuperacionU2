package pe.edu.upeu.clinicamobil.domain.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class PacienteTest {

    @Test
    fun crearPacienteValido() {
        val paciente = Paciente(
            id = 1L,
            nombre = "Ana Quispe",
            dni = "72345678",
            edad = 25,
            peso = 58.5
        )
        assertEquals(1L, paciente.id)
        assertEquals("Ana Quispe", paciente.nombre)
        assertEquals("72345678", paciente.dni)
        assertEquals(25, paciente.edad)
        assertEquals(58.5, paciente.peso)
        assertFalse(paciente.esPediatrico)
    }

    @Test
    fun pacientePediatricoCalculoCorrecto() {
        val menor = Paciente(id = 1L, nombre = "Lucas", dni = "88889999", edad = 17, peso = 45.0)
        val adulto = Paciente(id = 2L, nombre = "Mario", dni = "11223344", edad = 18, peso = 70.0)
        assertTrue(menor.esPediatrico)
        assertFalse(adulto.esPediatrico)
    }

    @Test
    fun fallaSiNombreEstaEnBlanco() {
        assertFailsWith<IllegalArgumentException> {
            Paciente(nombre = "   ", dni = "12345678", edad = 20, peso = 60.0)
        }
    }

    @Test
    fun fallaSiDniTieneMenosDeOchoDigitos() {
        assertFailsWith<IllegalArgumentException> {
            Paciente(nombre = "Carlos", dni = "1234567", edad = 30, peso = 75.0)
        }
    }

    @Test
    fun fallaSiDniTieneMasDeOchoDigitos() {
        assertFailsWith<IllegalArgumentException> {
            Paciente(nombre = "Carlos", dni = "123456789", edad = 30, peso = 75.0)
        }
    }

    @Test
    fun fallaSiDniContieneLetras() {
        assertFailsWith<IllegalArgumentException> {
            Paciente(nombre = "Carlos", dni = "1234567A", edad = 30, peso = 75.0)
        }
    }

    @Test
    fun fallaSiEdadEsNegativa() {
        assertFailsWith<IllegalArgumentException> {
            Paciente(nombre = "Carlos", dni = "12345678", edad = -1, peso = 75.0)
        }
    }

    @Test
    fun fallaSiEdadSuperaMaximo() {
        assertFailsWith<IllegalArgumentException> {
            Paciente(nombre = "Carlos", dni = "12345678", edad = 121, peso = 75.0)
        }
    }

    @Test
    fun permiteEdadEnLimitesCeroYMaximo() {
        val recienNacido = Paciente(nombre = "Bebé", dni = "00000000", edad = 0, peso = 3.5)
        val longevo = Paciente(nombre = "Abuelo", dni = "99999999", edad = 120, peso = 55.0)
        assertEquals(0, recienNacido.edad)
        assertEquals(120, longevo.edad)
    }

    @Test
    fun fallaSiPesoEsCeroONegativo() {
        assertFailsWith<IllegalArgumentException> {
            Paciente(nombre = "Carlos", dni = "12345678", edad = 30, peso = 0.0)
        }
        assertFailsWith<IllegalArgumentException> {
            Paciente(nombre = "Carlos", dni = "12345678", edad = 30, peso = -5.0)
        }
    }

    @Test
    fun fallaSiPesoEsNanOInfinito() {
        assertFailsWith<IllegalArgumentException> {
            Paciente(nombre = "Carlos", dni = "12345678", edad = 30, peso = Double.NaN)
        }
        assertFailsWith<IllegalArgumentException> {
            Paciente(nombre = "Carlos", dni = "12345678", edad = 30, peso = Double.POSITIVE_INFINITY)
        }
    }
}
