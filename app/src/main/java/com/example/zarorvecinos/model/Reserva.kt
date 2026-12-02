package com.example.zarorvecinos.model



data class Reserva(
    val id: Int = 0,
    val nombreSolicitante: String, val espacio: String, val fecha: String,
    val horaInicio: String, val horaTermino: String, val asistentes: Int,
    val observaciones: String, val estado: String = Estados.SOLICITADA, val usuarioId: Int? = null,
    val uriFoto: String? = null, val latitud: Double? = null, val longitud: Double? = null
)

/** Estados de una reserva: la directiva aprueba o rechaza las solicitudes. */
object Estados {
    const val SOLICITADA = "SOLICITADA"
    const val APROBADA = "APROBADA"
    const val RECHAZADA = "RECHAZADA"
    const val CANCELADA = "CANCELADA"
    fun etiqueta(estado: String) = when (estado) { SOLICITADA -> "Solicitada"; APROBADA -> "Aprobada"; RECHAZADA -> "Rechazada"; CANCELADA -> "Cancelada"; else -> estado }
    fun vigente(estado: String) = estado == SOLICITADA || estado == APROBADA
}
