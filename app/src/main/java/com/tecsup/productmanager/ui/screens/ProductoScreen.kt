package com.tecsup.productmanager.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.tecsup.productmanager.viewmodel.ProductoViewModel

@Composable
fun ProductoScreen(
    viewModel: ProductoViewModel,
    onNavigateBack: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Gestionar Producto",
                    style = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                // CAMPOS
                OutlinedTextField(
                    value = viewModel.productoActual.codigo,
                    onValueChange = { viewModel.onCodigoChange(it) },
                    label = { Text("Código") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = viewModel.productoActual.descripcion,
                    onValueChange = { viewModel.onDescChange(it) },
                    label = { Text("Descripción") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = viewModel.productoActual.precio,
                    onValueChange = { viewModel.onPrecioChange(it) },
                    label = { Text("Precio") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = viewModel.productoActual.cantidad,
                    onValueChange = { viewModel.onCantChange(it) },
                    label = { Text("Cantidad") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(Modifier.height(16.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Estado (Activo): ", modifier = Modifier.weight(1f))
                    Switch(
                        checked = viewModel.productoActual.estado,
                        onCheckedChange = { viewModel.onEstadoChange(it) }
                    )
                }

                Spacer(Modifier.height(24.dp))

                // BOTÓN GUARDAR
                Button(
                    onClick = {
                        viewModel.guardarProducto {
                            onNavigateBack()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF1565C0),
                        contentColor = Color.White
                    )
                ) {
                    Text("Guardar")
                }

                Spacer(Modifier.height(8.dp))

                TextButton(
                    onClick = onNavigateBack
                ) {
                    Text("Cancelar", color = Color.Gray)
                }
            }
        }
    }
}
