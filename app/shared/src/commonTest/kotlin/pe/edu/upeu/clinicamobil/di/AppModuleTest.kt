package pe.edu.upeu.clinicamobil.di

import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.test.KoinTest
import org.koin.test.get
import pe.edu.upeu.clinicamobil.domain.repository.MedicoRepository
import pe.edu.upeu.clinicamobil.domain.repository.PacienteRepository
import pe.edu.upeu.clinicamobil.domain.usecase.ListarMedicosUseCase
import pe.edu.upeu.clinicamobil.domain.usecase.ListarPacientesUseCase
import pe.edu.upeu.clinicamobil.domain.usecase.RegistrarMedicoUseCase
import pe.edu.upeu.clinicamobil.domain.usecase.RegistrarPacienteUseCase
import pe.edu.upeu.clinicamobil.presentation.medico.MedicoViewModel
import pe.edu.upeu.clinicamobil.presentation.paciente.PacienteViewModel
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertNotNull
import kotlin.test.assertNotSame
import kotlin.test.assertSame
import kotlin.test.assertTrue

class AppModuleTest : KoinTest {

    @BeforeTest
    fun setUp() {
        startKoin {
            modules(appModules())
        }
    }

    @AfterTest
    fun tearDown() {
        stopKoin()
    }

    @Test
    fun verificarResolucionDeRepositoriosYCasosDeUso() {
        val pacienteRepo = get<PacienteRepository>()
        val medicoRepo = get<MedicoRepository>()
        assertNotNull(pacienteRepo)
        assertNotNull(medicoRepo)

        val regPacUseCase = get<RegistrarPacienteUseCase>()
        val regMedUseCase = get<RegistrarMedicoUseCase>()
        val listPacUseCase = get<ListarPacientesUseCase>()
        val listMedUseCase = get<ListarMedicosUseCase>()

        assertNotNull(regPacUseCase)
        assertNotNull(regMedUseCase)
        assertNotNull(listPacUseCase)
        assertNotNull(listMedUseCase)

        val pacienteVm = get<PacienteViewModel>()
        val medicoVm = get<MedicoViewModel>()
        assertNotNull(pacienteVm)
        assertNotNull(medicoVm)
    }

    @Test
    fun verificarQueRepositoriosSonSingletons() {
        val repo1 = get<PacienteRepository>()
        val repo2 = get<PacienteRepository>()
        assertSame(repo1, repo2, "PacienteRepository debe ser registrado como single")

        val med1 = get<MedicoRepository>()
        val med2 = get<MedicoRepository>()
        assertSame(med1, med2, "MedicoRepository debe ser registrado como single")
    }

    @Test
    fun verificarQueCasosDeUsoSonFactory() {
        val caso1 = get<RegistrarPacienteUseCase>()
        val caso2 = get<RegistrarPacienteUseCase>()
        assertNotSame(caso1, caso2, "Los casos de uso deben ser registrados como factory")
    }
}
