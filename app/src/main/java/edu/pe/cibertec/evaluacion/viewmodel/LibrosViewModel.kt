package edu.pe.cibertec.evaluacion.viewmodel

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import edu.pe.cibertec.evaluacion.model.*

class LibrosViewModel : ViewModel() {
    var libros by mutableStateOf<List<Libro>>(emptyList())
        private set
    
    var notificacion by mutableStateOf<Notificacion?>(null)
        private set
    
    var tituloLibro by mutableStateOf("")
        private set
    var precioLibro by mutableStateOf("")
        private set
    var cantidadLibro by mutableStateOf("")
        private set
    var categoriaSeleccionada by mutableStateOf(CategoriaLibro.FICCION)
        private set
    
    var compraLibros by mutableStateOf<CompraLibros?>(null)
        private set
    
    var mostrarDialogoValidacion by mutableStateOf(false)
        private set
    var mensajeDialogo by mutableStateOf("")
        private set
    var mostrarDialogoConfirmacionLimpiar by mutableStateOf(false)
        private set
    var mostrarDialogoConfirmacionEliminar by mutableStateOf(false)
        private set
    var libroAEliminar by mutableStateOf<Libro?>(null)
        private set
    
    var habilitarFAB by mutableStateOf(false)
        private set
    
    fun actualizarTitulo(nuevo: String) {
        tituloLibro = nuevo
    }
    
    fun actualizarPrecio(nuevo: String) {
        precioLibro = nuevo
    }
    
    fun actualizarCantidad(nuevo: String) {
        cantidadLibro = nuevo
    }
    
    fun actualizarCategoria(nueva: CategoriaLibro) {
        categoriaSeleccionada = nueva
    }
    
    fun agregarLibro() {
        if (tituloLibro.isBlank()) {
            mostrarDialogo("Error: Debe ingresar el título del libro")
            return
        }
        
        val precio = precioLibro.toDoubleOrNull()
        if (precio == null || precio <= 0) {
            mostrarDialogo("Error: El precio debe ser mayor a 0")
            return
        }
        
        val cantidad = cantidadLibro.toIntOrNull()
        if (cantidad == null || cantidad <= 0) {
            mostrarDialogo("Error: La cantidad debe ser mayor a 0")
            return
        }
        
        val nuevoLibro = Libro(
            id = libros.size + 1,
            titulo = tituloLibro.trim(),
            precio = precio,
            cantidad = cantidad,
            categoria = categoriaSeleccionada
        )
        
        libros = libros + nuevoLibro
        
        tituloLibro = ""
        precioLibro = ""
        cantidadLibro = ""
        
        mostrarNotificacion("Libro agregado al carrito", TipoNotificacion.EXITO)
    }
    
    fun calcularTotal() {
        if (libros.isEmpty()) {
            mostrarDialogo("Error: No hay libros en el carrito")
            return
        }
        
        val subtotal = libros.sumOf { it.calcularSubtotal() }
        val cantidadTotal = libros.sumOf { it.cantidad }
        
        val porcentaje = when (cantidadTotal) {
            in 1..2 -> 0
            in 3..5 -> 10
            in 6..10 -> 15
            else -> 20
        }
        
        val descuento = subtotal * porcentaje / 100.0
        val total = subtotal - descuento
        
        compraLibros = CompraLibros(
            subtotal = subtotal,
            descuento = descuento,
            porcentajeDescuento = porcentaje,
            total = total,
            cantidadTotalLibros = cantidadTotal
        )
        
        when (porcentaje) {
            0 -> mostrarNotificacion("No hay descuento aplicado", TipoNotificacion.INFO)
            10 -> mostrarNotificacion("¡Genial! Ahorraste S/. ${String.format("%.2f", descuento)}", TipoNotificacion.EXITO)
            15 -> mostrarNotificacion("¡Excelente! Ahorraste S/. ${String.format("%.2f", descuento)}", TipoNotificacion.INFO)
            20 -> mostrarNotificacion("¡Increíble! Ahorraste S/. ${String.format("%.2f", descuento)}", TipoNotificacion.ADVERTENCIA)
        }
        
        habilitarFAB = true
    }
    
    fun mostrarDialogoLimpiar() {
        mostrarDialogoConfirmacionLimpiar = true
    }
    
    fun confirmarLimpiar() {
        libros = emptyList()
        tituloLibro = ""
        precioLibro = ""
        cantidadLibro = ""
        categoriaSeleccionada = CategoriaLibro.FICCION
        compraLibros = null
        habilitarFAB = false
        mostrarDialogoConfirmacionLimpiar = false
        mostrarNotificacion("Carrito limpiado", TipoNotificacion.INFO)
    }
    
    fun cancelarLimpiar() {
        mostrarDialogoConfirmacionLimpiar = false
    }
    
    fun mostrarDialogoEliminar(libro: Libro) {
        libroAEliminar = libro
        mostrarDialogoConfirmacionEliminar = true
    }
    
    fun confirmarEliminar() {
        libroAEliminar?.let { libro ->
            libros = libros.filter { it.id != libro.id }
            mostrarNotificacion("Libro eliminado del carrito", TipoNotificacion.ADVERTENCIA)
            
            if (libros.isNotEmpty() && compraLibros != null) {
                calcularTotal()
            } else {
                compraLibros = null
                habilitarFAB = false
            }
        }
        mostrarDialogoConfirmacionEliminar = false
        libroAEliminar = null
    }
    
    fun cancelarEliminar() {
        mostrarDialogoConfirmacionEliminar = false
        libroAEliminar = null
    }
    
    fun mostrarDialogo(mensaje: String) {
        mensajeDialogo = mensaje
        mostrarDialogoValidacion = true
    }
    
    fun cerrarDialogo() {
        mostrarDialogoValidacion = false
    }
    
    fun mostrarNotificacion(mensaje: String, tipo: TipoNotificacion) {
        notificacion = Notificacion(mensaje, tipo, true)
    }
    
    fun ocultarNotificacion() {
        notificacion = notificacion?.copy(visible = false)
    }
}

