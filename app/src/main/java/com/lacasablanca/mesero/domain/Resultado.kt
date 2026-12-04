package com.lacasablanca.mesero.domain

/** Resultado de una operacion de datos, con errores tipados para la UI. */
sealed interface Resultado<out T> {
    data class Exito<out T>(val datos: T) : Resultado<T>
    data class Fallo(val error: ErrorApp) : Resultado<Nothing>
}

/** Errores que la UI sabe traducir a un mensaje en espanol. */
enum class ErrorApp {
    CREDENCIALES,
    RED,
    SESION_EXPIRADA,
    ROL_NO_PERMITIDO,

    /** 409 generico (por ejemplo, abrir una mesa que ya fue tomada). */
    CONFLICTO,

    /** 409 al enviar un pedido: la mesa ya fue tomada por otro mesero. */
    CONFLICTO_MESA,

    /** 409 al cobrar: la cuenta ya fue pagada. */
    CONFLICTO_COBRO,

    /** 409 al anular un plato: ya fue servido y no se puede quitar (PRB-77). */
    PLATO_YA_SERVIDO,

    /** 423 Locked: la mesa/cuenta esta bloqueada temporalmente. */
    BLOQUEADO,
    VALIDACION,

    /** 400 al autenticar: el terminal configurado no existe o esta inactivo (PRB-46/H9). */
    TERMINAL_INVALIDO,
    NO_ENCONTRADO,
    SERVIDOR,
    DESCONOCIDO
}

/** Traduce un codigo HTTP a un error de dominio (401 y 403 = sesion expirada, D9). */
fun errorDesdeCodigoHttp(codigo: Int): ErrorApp = when (codigo) {
    400 -> ErrorApp.VALIDACION
    401, 403 -> ErrorApp.SESION_EXPIRADA
    404 -> ErrorApp.NO_ENCONTRADO
    409 -> ErrorApp.CONFLICTO
    423 -> ErrorApp.BLOQUEADO
    in 500..599 -> ErrorApp.SERVIDOR
    else -> ErrorApp.DESCONOCIDO
}
