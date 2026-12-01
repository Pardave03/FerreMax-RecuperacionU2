package pe.edu.upeu.clinicamobil

import org.koin.core.context.startKoin
import pe.edu.upeu.clinicamobil.di.appModules

/**
 * Inicializador de Koin para el cliente iOS.
 */
fun initKoinIos() {
    startKoin {
        modules(appModules())
    }
}
