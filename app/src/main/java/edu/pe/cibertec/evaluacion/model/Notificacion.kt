package edu.pe.cibertec.evaluacion.model

data class Notificacion(
    val mensaje:String,
    val tipo: TipoNotificacion,
    val visible: Boolean = false
)