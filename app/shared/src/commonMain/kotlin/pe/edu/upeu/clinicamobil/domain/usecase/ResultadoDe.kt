package pe.edu.upeu.clinicamobil.domain.usecase

import kotlinx.coroutines.CancellationException

/**
 * Ejecuta el bloque de código encapsulando la respuesta en una instancia de [Result].
 * Si se produce una excepción de tipo [CancellationException], se relanza para garantizar
 * el comportamiento correcto de la cancelación cooperativa en Kotlin Coroutines.
 */
inline fun <T> resultadoDe(bloque: () -> T): Result<T> {
    return try {
        Result.success(bloque())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Throwable) {
        Result.failure(e)
    }
}
