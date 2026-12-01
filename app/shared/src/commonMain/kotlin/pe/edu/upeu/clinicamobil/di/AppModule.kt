package pe.edu.upeu.clinicamobil.di

import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import pe.edu.upeu.clinicamobil.data.remote.DespachoApi
import pe.edu.upeu.clinicamobil.data.remote.crearClienteHttp
import pe.edu.upeu.clinicamobil.data.repository.DespachoLocalRepository
import pe.edu.upeu.clinicamobil.data.repository.MedicoRepositorioEnMemoria
import pe.edu.upeu.clinicamobil.data.repository.PacienteRepositorioEnMemoria
import pe.edu.upeu.clinicamobil.domain.repository.DespachoRepository
import pe.edu.upeu.clinicamobil.domain.repository.MedicoRepository
import pe.edu.upeu.clinicamobil.domain.repository.PacienteRepository
import pe.edu.upeu.clinicamobil.domain.usecase.ListarMedicosUseCase
import pe.edu.upeu.clinicamobil.domain.usecase.ListarPacientesUseCase
import pe.edu.upeu.clinicamobil.domain.usecase.RegistrarMedicoUseCase
import pe.edu.upeu.clinicamobil.domain.usecase.RegistrarPacienteUseCase
import pe.edu.upeu.clinicamobil.presentation.despacho.DespachoViewModel
import pe.edu.upeu.clinicamobil.presentation.medico.MedicoViewModel
import pe.edu.upeu.clinicamobil.presentation.paciente.PacienteViewModel

/**
 * Módulo de capa de datos: Registra las implementaciones en memoria bajo sus respectivas interfaces como singletons.
 */
val dataModule = module {
    single<PacienteRepository> { PacienteRepositorioEnMemoria() }
    single<MedicoRepository> { MedicoRepositorioEnMemoria() }
}

/**
 * Módulo de capa de dominio: Registra los casos de uso como factories sin estado interno retenido.
 */
val domainModule = module {
    factory { RegistrarPacienteUseCase(get()) }
    factory { RegistrarMedicoUseCase(get()) }
    factory { ListarPacientesUseCase(get()) }
    factory { ListarMedicosUseCase(get()) }
}

/**
 * Módulo de capa de presentación: Registra los ViewModels con alcance de ciclo de vida.
 */
val presentationModule = module {
    viewModel { PacienteViewModel(get(), get()) }
    viewModel { MedicoViewModel(get(), get()) }
}

/**
 * Agregador de todos los módulos de la aplicación para el arranque de Koin.
 */
/** Módulo de despachos: cliente HTTP único, repositorio remoto y ViewModel. */
val despachoModule = module {
    single { crearClienteHttp() }
    single { DespachoApi(get()) }
    single<DespachoRepository> { DespachoLocalRepository(get(), get()) }
    viewModel { DespachoViewModel(get()) }
}

fun appModules(): List<Module> = listOf(
    platformModule,
    dataModule,
    domainModule,
    presentationModule,
    despachoModule
)
