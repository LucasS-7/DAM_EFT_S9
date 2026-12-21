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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.pizzeriaapp.model.Cliente
import com.example.pizzeriaapp.model.Pedido
import com.example.pizzeriaapp.util.errorDireccion
import com.example.pizzeriaapp.util.errorNombre
import com.example.pizzeriaapp.util.errorTelefono
import com.example.pizzeriaapp.util.formatearTelefono

enum class OrdenClientes(val texto: String) {
    NOMBRE("Nombre A-Z"),
    PEDIDOS("Más pedidos")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaClientes(
    clientes: List<Cliente>,
    pedidos: List<Pedido>,
    alNuevo: () -> Unit,
    alEditar: (Cliente) -> Unit,
    alEliminar: (Cliente) -> Unit,
    modifier: Modifier = Modifier
) {
    var busqueda by remember { mutableStateOf("") }
    var orden by remember { mutableStateOf(OrdenClientes.NOMBRE) }
    var clienteAEliminar by remember { mutableStateOf<Cliente?>(null) }

    val filtrados = clientes.filter {
        busqueda.isBlank() ||
            it.nombre.contains(busqueda, ignoreCase = true) ||
            it.telefono.contains(busqueda)
    }
    val visibles = when (orden) {
        OrdenClientes.NOMBRE -> filtrados.sortedBy { it.nombre }
        OrdenClientes.PEDIDOS -> filtrados.sortedByDescending { cliente ->
            pedidos.count { it.clienteId == cliente.id }
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = alNuevo, modifier = Modifier.fillMaxWidth()) {
                    Text("Nuevo cliente")
                }
                OutlinedTextField(
                    value = busqueda,
                    onValueChange = { busqueda = it },
                    label = { Text("Buscar por nombre o teléfono") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    for (opcion in OrdenClientes.values()) {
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
                Text(text = "No hay clientes para mostrar.")
            }
        }

        items(visibles, key = { it.id }) { cliente ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(text = cliente.nombre, style = MaterialTheme.typography.titleMedium)
                    Text(text = "Teléfono: ${cliente.telefono}")
                    Text(text = "Dirección: ${cliente.direccion}")
                    if (cliente.preferencias.isNotBlank()) {
                        Text(text = "Preferencias: ${cliente.preferencias}")
                    }
                    Text(text = "Pedidos: ${pedidos.count { it.clienteId == cliente.id }}")
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        OutlinedButton(onClick = { alEditar(cliente) }) {
                            Text("Editar")
                        }
                        OutlinedButton(onClick = { clienteAEliminar = cliente }) {
                            Text("Eliminar")
                        }
                    }
                }
            }
        }
    }

    clienteAEliminar?.let { cliente ->
        AlertDialog(
            onDismissRequest = { clienteAEliminar = null },
            title = { Text("Eliminar cliente") },
            text = { Text("¿Seguro que quieres eliminar a ${cliente.nombre}?") },
            confirmButton = {
                TextButton(onClick = {
                    alEliminar(cliente)
                    clienteAEliminar = null
                }) {
                    Text("Eliminar")
                }
            },
            dismissButton = {
                TextButton(onClick = { clienteAEliminar = null }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
fun PantallaFormularioCliente(
    cliente: Cliente?,
    alGuardar: (String, String, String, String) -> Unit,
    alCancelar: () -> Unit,
    modifier: Modifier = Modifier
) {
    var nombre by remember { mutableStateOf(cliente?.nombre ?: "") }
    var telefono by remember { mutableStateOf(cliente?.telefono ?: "") }
    var direccion by remember { mutableStateOf(cliente?.direccion ?: "") }
    var preferencias by remember { mutableStateOf(cliente?.preferencias ?: "") }

    val valido = errorNombre(nombre) == null &&
        errorTelefono(telefono) == null &&
        errorDireccion(direccion) == null

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = if (cliente == null) "Nuevo cliente" else "Editar cliente",
            style = MaterialTheme.typography.titleLarge
        )
        CampoValidado(nombre, { nombre = it }, "Nombre", errorNombre(nombre))
        CampoValidado(telefono, { telefono = it }, "Teléfono (9 dígitos)", errorTelefono(telefono), KeyboardType.Phone)
        CampoValidado(direccion, { direccion = it }, "Dirección", errorDireccion(direccion))
        OutlinedTextField(
            value = preferencias,
            onValueChange = { preferencias = it },
            label = { Text("Preferencias de compra (opcional)") },
            modifier = Modifier.fillMaxWidth()
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = {
                    // Si el teléfono ya viene formateado (+56 ...) se deja igual
                    val telefonoFinal = if (telefono.startsWith("+56")) telefono else formatearTelefono(telefono)
                    alGuardar(nombre.trim(), telefonoFinal, direccion.trim(), preferencias.trim())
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
