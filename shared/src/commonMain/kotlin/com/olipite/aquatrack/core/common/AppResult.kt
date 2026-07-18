package com.olipite.aquatrack.core.common

/**
 * Resultado de una operación que puede fallar. Modela los errores como valores
 * (ver rules.md §2.3) en lugar de usar excepciones para el control de flujo.
 *
 * Se llama [AppResult] para no colisionar con [kotlin.Result] de la stdlib.
 */
sealed interface AppResult<out T> {

    /** Operación completada con éxito; contiene el valor [data]. */
    data class Success<out T>(val data: T) : AppResult<T>

    /** Operación fallida; contiene el [error] de dominio que la causó. */
    data class Failure(val error: DomainError) : AppResult<Nothing>
}

/** true si este resultado es [AppResult.Success]. */
val AppResult<*>.isSuccess: Boolean
    get() = this is AppResult.Success

/** Devuelve el valor si es [AppResult.Success], o `null` si es [AppResult.Failure]. */
fun <T> AppResult<T>.getOrNull(): T? = when (this) {
    is AppResult.Success -> data
    is AppResult.Failure -> null
}

/**
 * Transforma el valor de un [AppResult.Success] preservando el [AppResult.Failure].
 */
inline fun <T, R> AppResult<T>.map(transform: (T) -> R): AppResult<R> = when (this) {
    is AppResult.Success -> AppResult.Success(transform(data))
    is AppResult.Failure -> this
}
