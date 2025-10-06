package edu.pe.cibertec.evaluacion.model

data class Libro(
    val id: Int,
    val titulo: String,
    val precio: Double,
    val cantidad: Int,
    val categoria: CategoriaLibro
) {
    fun calcularSubtotal(): Double {
        return precio * cantidad
    }
}

