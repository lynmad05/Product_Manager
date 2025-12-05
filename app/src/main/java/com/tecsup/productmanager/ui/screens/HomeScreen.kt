package com.tecsup.productmanager.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.google.firebase.auth.FirebaseAuth
import com.tecsup.productmanager.viewmodel.ProductoViewModel
import com.tecsup.productmanager.model.Producto // Asegúrate de tener esta importación

@Composable
fun HomeScreen(
    viewModel: ProductoViewModel,
    onLogout: () -> Unit,
    onAddProducto: () -> Unit,
    onEditProducto: () -> Unit
) {
    val auth = FirebaseAuth.getInstance()
    val email = auth.currentUser?.email ?: "Usuario"
    val listaProductos = viewModel.listaProductos

    LaunchedEffect(Unit) {
        viewModel.obtenerProductos()
    }

    Scaffold(
        topBar = { ProductListTopBar(email, onLogout) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    viewModel.limpiarFormulario()
                    onAddProducto()
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Agregar Producto")
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Text(
                "Inventario",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(16.dp))

            if (listaProductos.isEmpty()) {
                EmptyStateMessage()
            } else {
                ProductList(listaProductos, viewModel, onEditProducto)
            }
        }
    }
}

// --- Componente para la Top Bar ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductListTopBar(email: String, onLogout: () -> Unit) {
    TopAppBar(
        title = {
            Text(
                text = "Bienvenido, ${email.split("@").firstOrNull() ?: "Usuario"}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
        },
        actions = {
            IconButton(onClick = onLogout) {
                Icon(
                    Icons.AutoMirrored.Filled.ExitToApp,
                    contentDescription = "Cerrar sesión",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    )
}

// --- Componente para la lista ---
@Composable
fun ProductList(
    listaProductos: List<Producto>,
    viewModel: ProductoViewModel,
    onEditProducto: () -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(bottom = 80.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(listaProductos, key = { it.id }) { producto ->
            ProductCardItem(producto, viewModel, onEditProducto)
        }
    }
}

// --- Componente para cada producto (Card) ---
@Composable
fun ProductCardItem(
    producto: Producto,
    viewModel: ProductoViewModel,
    onEditProducto: () -> Unit
) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Título y Estado (Fila Superior)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Título principal (Descripción)
                Text(
                    text = producto.descripcion,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )

                // Estado (Etiqueta resaltada)
                val estadoColor = if (producto.estado) Color(0xFF388E3C) else Color(0xFFD32F2F)
                val estadoTexto = if (producto.estado) "ACTIVO" else "INACTIVO"

                Text(
                    text = estadoTexto,
                    color = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier
                        .background(color = estadoColor, shape = MaterialTheme.shapes.extraSmall)
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(Modifier.height(12.dp))
            Divider() // Separador visual para los detalles
            Spacer(Modifier.height(12.dp))

            // Detalles (Organizados para la presentación)
            Row(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.weight(1f)) {
                    DetailText("Código:", producto.codigo)
                    Spacer(Modifier.height(4.dp))
                    DetailText("Cantidad:", producto.cantidad)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Precio Unitario",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "S/. ${producto.precio}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.error // Resaltar el precio
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            // --- BOTONES DE ACCIÓN (Solicitado) ---
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                // Botón Editar
                TextButton(
                    onClick = {
                        viewModel.prepararEdicion(producto)
                        onEditProducto()
                    },
                    modifier = Modifier.padding(end = 8.dp)
                ) {
                    Text("EDITAR", color = MaterialTheme.colorScheme.secondary)
                }

                // Botón Eliminar
                TextButton(
                    onClick = { viewModel.eliminarProducto(producto.id) }
                ) {
                    Text("ELIMINAR", color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

// --- Componente auxiliar para texto de detalles ---
@Composable
fun DetailText(label: String, value: String) {
    Row {
        Text(
            text = "$label ",
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

// --- Componente de estado vacío ---
@Composable
fun EmptyStateMessage() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                Icons.Default.Add,
                contentDescription = null,
                modifier = Modifier.size(48.dp),
                tint = Color.Gray
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "No hay productos. Usa el botón '+' para agregar el primero.",
                style = MaterialTheme.typography.bodyLarge,
                color = Color.Gray
            )
        }
    }
}