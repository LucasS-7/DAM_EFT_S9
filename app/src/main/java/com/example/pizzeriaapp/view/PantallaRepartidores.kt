package com.example.pizzeriaapp.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import com.example.pizzeriaapp.model.Cliente
import com.example.pizzeriaapp.model.EstadoPedido
import com.example.pizzeriaapp.model.Evento
import com.example.pizzeriaapp.model.Pedido
import com.example.pizzeriaapp.model.Repartidor

// El estado de cada repartidor se calcula con los pedidos, así se actualiza solo
@Composable
fun PantallaRepartidores(
    repartidores: List<Repartidor>,
    pedidos: List<Pedido>,
    clientes: List<Cliente>,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(repartidores, key = { it.id }) { repartidor ->
            val pedido = pedidos.find {
                it.repartidorId == repartidor.id && it.estado != EstadoPedido.ENTREGADO
            }
            val estado = if (pedido == null) {
                "Disponible"
            } else {
                val cliente = clientes.find { it.id == pedido.clienteId }?.nombre ?: "cliente"
                "Pedido #${pedido.id} para $cliente (${pedido.estado.texto})"
            }

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(text = repartidor.nombre, style = MaterialTheme.typography.titleMedium)
                    Text(text = "Teléfono: ${repartidor.telefono}")
                    Text(text = "Estado: $estado")
                }
            }
        }
    }
}

@Composable
fun PantallaHistorial(eventos: List<Evento>, modifier: Modifier = Modifier) {
    var filtro by remember { mutableStateOf("") }

    // Se puede filtrar escribiendo el texto del evento o el número del pedido
    val visibles = eventos
        .filter {
            filtro.isBlank() ||
                it.descripcion.contains(filtro, ignoreCase = true) ||
                it.pedidoId?.toString() == filtro.trim()
        }
        .sortedByDescending { it.id }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            OutlinedTextField(
                value = filtro,
                onValueChange = { filtro = it },
                label = { Text("Filtrar (texto o número de pedido)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }
        if (visibles.isEmpty()) {
            item {
                Text(text = "No hay actividad para mostrar.")
            }
        }
        items(visibles, key = { it.id }) { evento ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(text = evento.hora, style = MaterialTheme.typography.labelMedium)
                    Text(text = evento.descripcion)
                }
            }
        }
    }
}
