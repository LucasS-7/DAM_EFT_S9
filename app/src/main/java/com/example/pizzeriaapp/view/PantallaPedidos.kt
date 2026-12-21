package com.example.pizzeriaapp.view

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.example.pizzeriaapp.util.formatoPesos

enum class OrdenPedidos(val texto: String) {
    RECIENTES("Más recientes"),
    TOTAL("Mayor total"),
    CLIENTE("Cliente A-Z")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaPedidos(
    pedidos: List<Pedido>,
    clientes: List<Cliente>,
    repartidores: List<Repartidor>,
    eventos: List<Evento>,
    puedeEditar: Boolean,
    alNuevo: () -> Unit,
    alEditar: (Pedido) -> Unit,
    alEliminar: (Pedido) -> Unit,
    alAsignar: (Pedido, Int) -> Unit,
    alIniciarEntrega: (Pedido) -> Unit,
    alMarcarEntregado: (Pedido) -> Unit,
    modifier: Modifier = Modifier
) {
    var busqueda by remember { mutableStateOf("") }
    var estadoFiltro by remember { mutableStateOf<EstadoPedido?>(null) }
    var orden by remember { mutableStateOf(OrdenPedidos.RECIENTES) }

    var pedidoAEliminar by remember { mutableStateOf<Pedido?>(null) }
    var pedidoAAsignar by remember { mutableStateOf<Pedido?>(null) }
    var pedidoHistorial by remember { mutableStateOf<Pedido?>(null) }

    fun nombreCliente(pedido: Pedido): String {
        return clientes.find { it.id == pedido.clienteId }?.nombre ?: "Cliente eliminado"
    }

    // Primero se filtra por estado y texto, después se ordena
    val filtrados = pedidos
        .filter { estadoFiltro == null || it.estado == estadoFiltro }
        .filter {
            busqueda.isBlank() ||
                nombreCliente(it).contains(busqueda, ignoreCase = true) ||
                it.pizza.contains(busqueda, ignoreCase = true)
        }
    val visibles = when (orden) {
        OrdenPedidos.RECIENTES -> filtrados.sortedByDescending { it.id }
        OrdenPedidos.TOTAL -> filtrados.sortedByDescending { it.total }
        OrdenPedidos.CLIENTE -> filtrados.sortedBy { nombreCliente(it) }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (puedeEditar) {
                    Button(onClick = alNuevo, modifier = Modifier.fillMaxWidth()) {
                        Text("Nuevo pedido")
                    }
                }
                OutlinedTextField(
                    value = busqueda,
                    onValueChange = { busqueda = it },
                    label = { Text("Buscar por cliente o pizza") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = estadoFiltro == null,
                        onClick = { estadoFiltro = null },
                        label = { Text("Todos") }
                    )
                    for (estado in EstadoPedido.values()) {
                        FilterChip(
                            selected = estadoFiltro == estado,
                            onClick = { estadoFiltro = estado },
                            label = { Text(estado.texto) }
                        )
                    }
                }
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    for (opcion in OrdenPedidos.values()) {
                        FilterChip(
                            selected = orden == opcion,
                            onClick = { orden = opcion },
                            label = { Text(opcion.texto) }
                        )
                    }
                }
            }
        }

        if (visibles.isEmpty()) {
            item {
                Text(text = "No hay pedidos para mostrar.")
            }
        }

        items(visibles, key = { it.id }) { pedido ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "#${pedido.id} - ${nombreCliente(pedido)}",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(text = "Pizza ${pedido.pizza} (${pedido.tamano.texto})")
                    if (pedido.extras.isNotEmpty()) {
                        Text(text = "Extras: ${pedido.extras.joinToString(", ")}")
                    }
                    Text(text = "Entrega: ${pedido.direccion}")
                    if (pedido.preferenciasEntrega.isNotBlank()) {
                        Text(text = "Preferencia: ${pedido.preferenciasEntrega}")
                    }
                    Text(text = "Estado: ${pedido.estado.texto}")
                    val repartidor = repartidores.find { it.id == pedido.repartidorId }
                    if (repartidor != null) {
                        Text(text = "Repartidor: ${repartidor.nombre}")
                    }
                    Text(text = "Total: ${formatoPesos(pedido.total)}")

                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        if (puedeEditar) {
                            OutlinedButton(
                                onClick = { alEditar(pedido) },
                                enabled = pedido.estado == EstadoPedido.EN_PREPARACION
                            ) {
                                Text("Editar")
                            }
                            OutlinedButton(
                                onClick = { pedidoAEliminar = pedido },
                                enabled = pedido.estado != EstadoPedido.EN_CAMINO
                            ) {
                                Text("Eliminar")
                            }
                        }
                        TextButton(onClick = { pedidoHistorial = pedido }) {
                            Text("Historial")
                        }
                    }

                    if (puedeEditar && pedido.estado == EstadoPedido.EN_PREPARACION) {
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            OutlinedButton(onClick = { pedidoAAsignar = pedido }) {
                                Text("Asignar repartidor")
                            }
                            Button(
                                onClick = { alIniciarEntrega(pedido) },
                                enabled = pedido.repartidorId != null
                            ) {
                                Text("Despachar")
                            }
                        }
                    }
                    if (puedeEditar && pedido.estado == EstadoPedido.EN_CAMINO) {
                        Button(onClick = { alMarcarEntregado(pedido) }) {
                            Text("Marcar entregado")
                        }
                    }
                }
            }
        }
    }

    // Confirmación antes de eliminar
    pedidoAEliminar?.let { pedido ->
        AlertDialog(
            onDismissRequest = { pedidoAEliminar = null },
            title = { Text("Eliminar pedido") },
            text = { Text("¿Seguro que quieres eliminar el pedido #${pedido.id}?") },
            confirmButton = {
                TextButton(onClick = {
                    alEliminar(pedido)
                    pedidoAEliminar = null
                }) {
                    Text("Eliminar")
                }
            },
            dismissButton = {
                TextButton(onClick = { pedidoAEliminar = null }) {
                    Text("Cancelar")
                }
            }
        )
    }

    // Lista de repartidores para asignar. Los ocupados aparecen desactivados
    pedidoAAsignar?.let { pedido ->
        AlertDialog(
            onDismissRequest = { pedidoAAsignar = null },
            title = { Text("Asignar repartidor al pedido #${pedido.id}") },
            text = {
                Column {
                    for (repartidor in repartidores) {
                        val ocupado = pedidos.any {
                            it.repartidorId == repartidor.id && it.estado != EstadoPedido.ENTREGADO
                        }
                        val etiqueta = if (ocupado) "${repartidor.nombre} (ocupado)" else repartidor.nombre
                        TextButton(
                            onClick = {
                                alAsignar(pedido, repartidor.id)
                                pedidoAAsignar = null
                            },
                            enabled = !ocupado
                        ) {
                            Text(etiqueta)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { pedidoAAsignar = null }) {
                    Text("Cerrar")
                }
            }
        )
    }

    // Historial de actividades del pedido
    pedidoHistorial?.let { pedido ->
        val delPedido = eventos.filter { it.pedidoId == pedido.id }
        AlertDialog(
            onDismissRequest = { pedidoHistorial = null },
            title = { Text("Historial del pedido #${pedido.id}") },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    if (delPedido.isEmpty()) {
                        Text(text = "Sin actividad registrada.")
                    }
                    for (evento in delPedido) {
                        Text(text = "${evento.hora} - ${evento.descripcion}")
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { pedidoHistorial = null }) {
                    Text("Cerrar")
                }
            }
        )
    }
}
