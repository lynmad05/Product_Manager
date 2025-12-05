package com.tecsup.productmanager.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.google.firebase.auth.FirebaseAuth
import com.tecsup.productmanager.viewmodel.ProductoViewModel
import androidx.compose.runtime.collectAsState // Si el ViewModel usara Flow/StateFlow, aunque no es el caso aquí

// ¡LÍNEA ERRÓNEA ELIMINADA!

@Composable
fun HomeScreen(
    viewModel: ProductoViewModel, // Inyectamos el ViewModel
    onLogout: () -> Unit,
    onAddProducto: () -> Unit,
    onEditProducto: () -> Unit
) {
    val auth = FirebaseAuth.getInstance()
    // Asegúrate de que email no sea null antes de usarlo si es posible
    val email = auth.currentUser?.email ?: "Usuario"

    // Obtener la lista de productos del ViewModel
    val listaProductos = viewModel.listaProductos // Es un State, se recompone automáticamente

    // Cargar productos al entrar a la pantalla
    LaunchedEffect(Unit) {
        viewModel.obtenerProductos()
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = {
                viewModel.limpiarFormulario() // Limpiamos para uno nuevo
                onAddProducto()
            }) {
                Icon(Icons.Default.Add, contentDescription = "Agregar")
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp) // Usar horizontal para consistencia
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Título de bienvenida
                Text(
                    text = "Hola, $email",
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.weight(1f) // Ocupa espacio disponible
                )
                // Botón de Salir
                Button(onClick = {
                    auth.signOut()
                    onLogout()
                }) {
                    Text("Salir")
                }
            }

            Spacer(Modifier.height(16.dp))
            Text("Mis Productos", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(8.dp))

            // --- Contenido de la Lista ---
            if (listaProductos.isEmpty()) {
                // Mensaje cuando no hay productos
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No tienes productos registrados.", style = MaterialTheme.typography.bodyLarge)
                }
            } else {
                // Lista de Productos
                LazyColumn {
                    items(listaProductos, key = { it.id }) { producto -> // Usar key para optimización
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            elevation = CardDefaults.cardElevation(4.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = producto.descripcion,
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(text = "Código: ${producto.codigo}")
                                Text(text = "Precio: S/. ${producto.precio} - Cant: ${producto.cantidad}")
                                Text(
                                    text = if (producto.estado) "ACTIVO" else "INACTIVO",
                                    color = if (producto.estado) Color.Green else Color.Red,
                                    style = MaterialTheme.typography.bodySmall
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                                    horizontalArrangement = Arrangement.End // Mueve los iconos a la derecha
                                ) {
                                    // Botón de Edición
                                    IconButton(onClick = {
                                        viewModel.prepararEdicion(producto)
                                        onEditProducto()
                                    }) {
                                        Icon(
                                            Icons.Default.Edit,
                                            contentDescription = "Editar",
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    // Botón de Eliminación
                                    IconButton(onClick = { viewModel.eliminarProducto(producto.id) }) {
                                        Icon(
                                            Icons.Default.Delete,
                                            contentDescription = "Eliminar",
                                            tint = Color.Red
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
            // --- Fin Contenido de la Lista ---
        }
    }
}