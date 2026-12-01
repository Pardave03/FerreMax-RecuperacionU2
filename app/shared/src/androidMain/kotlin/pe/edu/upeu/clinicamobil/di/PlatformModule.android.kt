package pe.edu.upeu.clinicamobil.di

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.dsl.module
import pe.edu.upeu.clinicamobil.db.ClinicaDb

/** Base local SQLite de Android. Se usa para la lista sin conexión. */
actual val platformModule: Module = module {
    single<SqlDriver> { AndroidSqliteDriver(ClinicaDb.Schema, androidContext(), "clinica.db") }
    single { ClinicaDb(get()) }
}
