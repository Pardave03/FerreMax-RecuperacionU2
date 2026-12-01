package pe.edu.upeu.clinicamobil.domain.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class AtencionTest {

    private val medicoValido = Medico(
        id = 1L,
        nombre = "Dra. Ramos",
        colegiatura = "12345",
        especialidad = "Pediatría"
    )

    @Test
    fun crearAtencionValidaYCostoCorrecto() {
        val atencion = Atencion(
            medico = medicoValido,
            diagnostico = "Faringitis aguda",
            duracionMinutos = 30
        )
        assertEquals(30, atencion.duracionMinutos)
        assertEquals(75.0, atencion.costo()) // 30 * 2.50 = 75.0
    }

    @Test
    fun fallaSiDiagnosticoEstaEnBlanco() {
        assertFailsWith<IllegalArgumentException> {
            Atencion(
                medico = medicoValido,
                diagnostico = "   ",
                duracionMinutos = 20
            )
        }
    }

    @Test
    fun fallaSiDuracionEsMenorAUno() {
        assertFailsWith<IllegalArgumentException> {
            Atencion(
                medico = medicoValido,
                diagnostico = "Chequeo",
                duracionMinutos = 0
            )
        }
        assertFailsWith<IllegalArgumentException> {
            Atencion(
                medico = medicoValido,
                diagnostico = "Chequeo",
                duracionMinutos = -10
            )
        }
    }

    @Test
    fun fallaSiDuracionSuperaMaximo() {
        assertFailsWith<IllegalArgumentException> {
            Atencion(
                medico = medicoValido,
                diagnostico = "Cirugía menor",
                duracionMinutos = 121
            )
        }
    }

    @Test
    fun costoEnLimitesDuracion() {
        val atencionMin = Atencion(medicoValido, "Consulta rápida", 1)
        val atencionMax = Atencion(medicoValido, "Consulta exhaustiva", 120)
        assertEquals(2.50, atencionMin.costo())
        assertEquals(300.0, atencionMax.costo()) // 120 * 2.50 = 300.0
    }
}
