package com.example.pizzeriaapp.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.pizzeriaapp.model.Cliente
import com.example.pizzeriaapp.model.Pedido
import com.example.pizzeriaapp.model.PizzaMenu
import com.example.pizzeriaapp.model.Tamano
import com.example.pizzeriaapp.util.calcularTotal
import com.example.pizzeriaapp.util.errorDireccion
import com.example.pizzeriaapp.util.formatoPesos

@Composable
fun PantallaFormularioPedido(
    clientes: List<Cliente>,
    menu: List<PizzaMenu>,
    extras: List<String>,
    pedidoEdicion: Pedido?,
    alGuardar: (Int, PizzaMenu, Tamano, List<String>, String, String) -> Unit,
    alCancelar: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Si se está editando, el formulario parte con los datos del pedido
    var clienteElegido by remember { mutableStateOf(clientes.find { it.id == pedidoEdicion?.clienteId }) }
    var pizzaElegida by remember { mutableStateOf(menu.find { it.nombre == pedidoEdicion?.pizza }) }
    var tamano by remember { mutableStateOf(pedidoEdicion?.tamano ?: Tamano.PERSONAL) }
    val extrasElegidos = remember { mutableStateListOf<String>().apply { addAll(pedidoEdicion?.extras ?: emptyList()) } }
    var direccion by remember { mutableStateOf(pedidoEdicion?.direccion ?: "") }
    var preferencias by remember { mutableStateOf(pedidoEdicion?.preferenciasEntrega ?: "") }

    val total = pizzaElegida?.let { calcularTotal(it, tamano, extrasElegidos.toList()) } ?: 0
    val valido = clienteElegido != null && pizzaElegida != null && errorDireccion(direccion) == null

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = if (pedidoEdicion == null) "Nuevo pedido" else "Editar pedido #${pedidoEdicion.id}",
            style = MaterialTheme.typography.titleLarge
        )

        Text(text = "Cliente", style = MaterialTheme.typography.titleMedium)
        for (cliente in clientes) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(
                    selected = clienteElegido == cliente,
                    onClick = {
                        if (pedidoEdicion == null) {
                            clienteElegido = cliente
                            direccion = cliente.direccion
                        }
                    }
                )
                Text(text = cliente.nombre)
            }
        }

        Text(text = "Pizza", style = MaterialTheme.typography.titleMedium)
        for (pizza in menu) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(selected = pizzaElegida == pizza, onClick = { pizzaElegida = pizza })
                Column {
                    Text(text = "${pizza.nombre} - ${formatoPesos(pizza.precioBase)}")
                    Text(text = pizza.ingredientes.joinToString(", "), style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        Text(text = "Tamaño", style = MaterialTheme.typography.titleMedium)
        for (opcion in Tamano.values()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(selected = tamano == opcion, onClick = { tamano = opcion })
                Text(text = opcion.texto)
            }
        }

        Text(text = "Ingredientes extra (+${formatoPesos(1000)} c/u)", style = MaterialTheme.typography.titleMedium)
        for (extra in extras) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    checked = extrasElegidos.contains(extra),
                    onCheckedChange = { marcado ->
                        if (marcado) extrasElegidos.add(extra) else extrasElegidos.remove(extra)
                    }
                )
                Text(text = extra)
            }
        }

        CampoValidado(direccion, { direccion = it }, "Dirección de entrega", errorDireccion(direccion))
        OutlinedTextField(
            value = preferencias,
            onValueChange = { preferencias = it },
            label = { Text("Preferencias de entrega (opcional)") },
            modifier = Modifier.fillMaxWidth()
        )

        Text(text = "Total: ${formatoPesos(total)}", style = MaterialTheme.typography.titleMedium)

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = {
                    val cliente = clienteElegido
                    val pizza = pizzaElegida
                    if (cliente != null && pizza != null) {
                        alGuardar(cliente.id, pizza, tamano, extrasElegidos.toList(), preferencias.trim(), direccion.trim())
                    }
                },
                enabled = valido
            ) {
                Text("Guardar")
            }
            OutlinedButton(onClick = alCancelar) {
                Text("Cancelar")
            }
        }
    }
}
