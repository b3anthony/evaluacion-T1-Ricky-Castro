package edu.pe.cibertec.evaluacion.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import edu.pe.cibertec.evaluacion.model.CategoriaLibro
import edu.pe.cibertec.evaluacion.ui.components.*
import edu.pe.cibertec.evaluacion.viewmodel.LibrosViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaLibros(
    viewModel: LibrosViewModel = viewModel()
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        "LibroMundo - Carrito de Compras",
                        style = MaterialTheme.typography.headlineSmall
                    ) 
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        floatingActionButton = {
            if (viewModel.habilitarFAB) {
                FloatingActionButton(
                    onClick = {},
                    containerColor = MaterialTheme.colorScheme.primary
                ) {
                    Icon(
                        imageVector = Icons.Default.Receipt,
                        contentDescription = "Mostrar resumen"
                    )
                }
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
            ) {
                FormularioAgregarLibro(viewModel)
                
                Divider(modifier = Modifier.padding(vertical = 8.dp))
                
                Text(
                    text = "Libros en el Carrito",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
                
                if (viewModel.libros.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No hay libros en el carrito",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    Column {
                        viewModel.libros.forEach { libro ->
                            TarjetaLibro(
                                libro = libro,
                                onEliminar = { viewModel.mostrarDialogoEliminar(libro) }
                            )
                        }
                    }
                }
                
                ResumenCompra(viewModel)
                
                Spacer(modifier = Modifier.height(80.dp))
            }
            
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 16.dp),
                contentAlignment = Alignment.BottomCenter
            ) {
                BarraNotificacion(
                    notificacion = viewModel.notificacion,
                    onDismiss = { viewModel.ocultarNotificacion() }
                )
            }
        }
        
        if (viewModel.mostrarDialogoValidacion) {
            DialogoValidacion(
                mensaje = viewModel.mensajeDialogo,
                onDismiss = { viewModel.cerrarDialogo() }
            )
        }
        
        if (viewModel.mostrarDialogoConfirmacionLimpiar) {
            DialogoConfirmacionLibro(
                titulo = "Confirmar",
                mensaje = "¿Está seguro de limpiar el carrito?",
                onConfirmar = { viewModel.confirmarLimpiar() },
                onDismiss = { viewModel.cancelarLimpiar() }
            )
        }
        
        if (viewModel.mostrarDialogoConfirmacionEliminar) {
            viewModel.libroAEliminar?.let { libro ->
                DialogoConfirmacionLibro(
                    titulo = "Eliminar libro",
                    mensaje = "¿Eliminar '${libro.titulo}' del carrito?",
                    onConfirmar = { viewModel.confirmarEliminar() },
                    onDismiss = { viewModel.cancelarEliminar() }
                )
            }
        }
    }
}

@Composable
fun FormularioAgregarLibro(viewModel: LibrosViewModel) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "Agregar Libro",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 16.dp)
            )
            
            OutlinedTextField(
                value = viewModel.tituloLibro,
                onValueChange = { viewModel.actualizarTitulo(it) },
                label = { Text("Título del Libro") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            OutlinedTextField(
                value = viewModel.precioLibro,
                onValueChange = { viewModel.actualizarPrecio(it) },
                label = { Text("Precio Unitario (S/.)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            OutlinedTextField(
                value = viewModel.cantidadLibro,
                onValueChange = { viewModel.actualizarCantidad(it) },
                label = { Text("Cantidad") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = "Categoría:",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Column {
                CategoriaLibro.values().forEach { categoria ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .selectable(
                                selected = viewModel.categoriaSeleccionada == categoria,
                                onClick = { viewModel.actualizarCategoria(categoria) }
                            )
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = viewModel.categoriaSeleccionada == categoria,
                            onClick = { viewModel.actualizarCategoria(categoria) }
                        )
                        Text(
                            text = categoria.texto,
                            modifier = Modifier.padding(start = 8.dp)
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Button(
                onClick = { viewModel.agregarLibro() },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Agregar Libro")
            }
        }
    }
}

@Composable
fun ResumenCompra(viewModel: LibrosViewModel) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            viewModel.compraLibros?.let { compra ->
                Text(
                    text = "Subtotal: S/. ${String.format("%.2f", compra.subtotal)}",
                    style = MaterialTheme.typography.bodyLarge
                )
                Text(
                    text = "Descuento (${compra.porcentajeDescuento}%): -S/. ${String.format("%.2f", compra.descuento)}",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.error
                )
                Text(
                    text = "Total: S/. ${String.format("%.2f", compra.total)}",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                
                Spacer(modifier = Modifier.height(8.dp))
            }
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { viewModel.mostrarDialogoLimpiar() },
                    modifier = Modifier.weight(1f),
                    enabled = viewModel.libros.isNotEmpty()
                ) {
                    Text("Limpiar")
                }
                
                Button(
                    onClick = { viewModel.calcularTotal() },
                    modifier = Modifier.weight(1f),
                    enabled = viewModel.libros.isNotEmpty()
                ) {
                    Text("Calcular")
                }
            }
        }
    }
}

