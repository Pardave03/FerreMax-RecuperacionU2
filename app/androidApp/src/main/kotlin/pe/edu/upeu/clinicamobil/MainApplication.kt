package pe.edu.upeu.clinicamobil

import android.app.Application
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin
import pe.edu.upeu.clinicamobil.di.appModules

/**
 * Clase de aplicación Android registrada en AndroidManifest.xml.
 * Inicializa el contenedor de inyección de dependencias Koin con el contexto de aplicación.
 */
class MainApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidLogger()
            androidContext(this@MainApplication)
            modules(appModules())
        }
    }
}
