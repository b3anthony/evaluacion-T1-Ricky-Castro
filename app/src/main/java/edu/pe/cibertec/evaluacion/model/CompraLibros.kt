package edu.pe.cibertec.evaluacion.model

data class CompraLibros(
    val subtotal: Double,
    val descuento: Double,
    val porcentajeDescuento: Int,
    val total: Double,
    val cantidadTotalLibros: Int
)

