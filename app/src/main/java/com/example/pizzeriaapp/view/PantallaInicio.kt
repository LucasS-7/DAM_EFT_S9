package com.example.pizzeriaapp.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.pizzeriaapp.model.EstadoPedido
import com.example.pizzeriaapp.model.Pedido
import com.example.pizzeriaapp.model.Rol
import com.example.pizzeriaapp.model.Usuario

@Composable
fun PantallaInicio(
    usuario: Usuario,
    pedidos: List<Pedido>,
    totalClientes: Int,
    promociones: List<String>,
    alEnviarPromocion: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var textoPromocion by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(text = "Hola, ${usuario.nombre}", style = MaterialTheme.typography.headlineSmall)

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                if (usuario.rol == Rol.PERSONAL) {
                    Text(text = "Resumen del día", style = MaterialTheme.typography.titleMedium)
                    Text(text = "Clientes registrados: $totalClientes")
                } else {
                    Text(text = "Tus pedidos", style = MaterialTheme.typography.titleMedium)
                }
                Text(text = "Pedidos: ${pedidos.size}")
                Text(text = "En preparación: ${pedidos.count { it.estado == EstadoPedido.EN_PREPARACION }}")
                Text(text = "En camino: ${pedidos.count { it.estado == EstadoPedido.EN_CAMINO }}")
                Text(text = "Entregados: ${pedidos.count { it.estado == EstadoPedido.ENTREGADO }}")
            }
        }

        if (usuario.rol == Rol.PERSONAL) {
            Text(text = "Enviar promoción a los clientes", style = MaterialTheme.typography.titleMedium)
            OutlinedTextField(
                value = textoPromocion,
                onValueChange = { textoPromocion = it },
                label = { Text("Texto de la promoción") },
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = {
                    alEnviarPromocion(textoPromocion)
                    textoPromocion = ""
                },
                enabled = textoPromocion.trim().length >= 5,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Enviar promoción")
            }
        } else {
            Text(text = "Última promoción", style = MaterialTheme.typography.titleMedium)
            Text(text = promociones.firstOrNull() ?: "Por ahora no hay promociones")
        }
    }
}

@Composable
fun PantallaPromociones(promociones: List<String>, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(text = "Promociones especiales", style = MaterialTheme.typography.titleLarge)
        if (promociones.isEmpty()) {
            Text(text = "Por ahora no hay promociones.")
        }
        for (promocion in promociones) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Text(text = promocion, modifier = Modifier.padding(16.dp))
            }
        }
    }
}
