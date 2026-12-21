package com.example.pizzeriaapp.data

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.pizzeriaapp.model.Cliente
import com.example.pizzeriaapp.model.EstadoPedido
import com.example.pizzeriaapp.model.Evento
import com.example.pizzeriaapp.model.Pedido
import com.example.pizzeriaapp.model.PizzaMenu
import com.example.pizzeriaapp.model.Repartidor
import com.example.pizzeriaapp.model.Tamano
import com.example.pizzeriaapp.util.calcularTotal
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

enum class ResultadoEntrega { OK, SIN_REPARTIDOR, NO_APLICA }

// Datos de la pizzería en memoria. Los comparten las pantallas y el servicio de notificaciones
object RepositorioPizzeria {

    val menu = listOf(
        PizzaMenu("Margarita", listOf("Masa", "Salsa de tomate", "Queso mozzarella", "Albahaca"), 8990),
        PizzaMenu("Pepperoni", listOf("Masa", "Salsa de tomate", "Queso mozzarella", "Pepperoni"), 10990),
        PizzaMenu("Hawaiana", listOf("Masa", "Salsa de tomate", "Queso mozzarella", "Jamón", "Piña"), 10490),
        PizzaMenu("Cuatro Quesos", listOf("Masa", "Mozzarella", "Cheddar", "Parmesano", "Queso azul"), 11990)
    )

    val extras = listOf("Extra queso", "Champiñones", "Aceitunas", "Pepperoni", "Jamón", "Piña")

    private val formatoHora = DateTimeFormatter.ofPattern("dd/MM HH:mm:ss")

    private var clientesActuales = listOf(
        Cliente(1, "Alex Muñoz", "+56 9 4281 7356", "Av. Los Alerces 1540", "Prefiere masa delgada"),
        Cliente(2, "Leticia Vidal", "+56 9 6820 5473", "Pasaje Los Olmos 238", "Sin aceitunas")
    )

    private var repartidoresActuales = listOf(
        Repartidor(1, "Diego Araya", "+56 9 5137 2086"),
        Repartidor(2, "Paula Gómez", "+56 9 7392 4015"),
        Repartidor(3, "Ignacio Soto", "+56 9 8264 1730")
    )

    private var pedidosActuales = listOf(
        Pedido(
            1, 1, "Pepperoni", Tamano.MEDIANA, listOf("Extra queso"), "Tocar el timbre",
            "Av. Los Alerces 1540", EstadoPedido.EN_PREPARACION, null, "10/12 19:42:10", 16386
        ),
        Pedido(
            2, 2, "Margarita", Tamano.PERSONAL, emptyList(), "Dejar en conserjería",
            "Pasaje Los Olmos 238", EstadoPedido.ENTREGADO, 1, "10/12 18:15:03", 8990
        )
    )

    private var eventosActuales = listOf(
        Evento(1, "10/12 18:15:03", 2, "Pedido #2 creado"),
        Evento(2, "10/12 19:42:10", 1, "Pedido #1 creado")
    )

    private var promocionesActuales = listOf(
        "2x1 en pizzas Margarita todos los martes",
        "15% de descuento en tu próxima pizza familiar con el código LUIGI15"
    )

    private var siguientePedido = 3
    private var siguienteCliente = 3
    private var siguienteEvento = 3

    private val _pedidos = MutableLiveData(pedidosActuales)
    private val _clientes = MutableLiveData(clientesActuales)
    private val _eventos = MutableLiveData(eventosActuales)
    private val _promociones = MutableLiveData(promocionesActuales)
    private val _repartidores = MutableLiveData(repartidoresActuales)

    val pedidos: LiveData<List<Pedido>> = _pedidos
    val clientes: LiveData<List<Cliente>> = _clientes
    val eventos: LiveData<List<Evento>> = _eventos
    val promociones: LiveData<List<String>> = _promociones
    val repartidores: LiveData<List<Repartidor>> = _repartidores

    private fun ahora(): String {
        return LocalDateTime.now().format(formatoHora)
    }

    fun buscarPedido(id: Int): Pedido? {
        return pedidosActuales.find { it.id == id }
    }

    fun buscarCliente(id: Int): Cliente? {
        return clientesActuales.find { it.id == id }
    }

    fun buscarRepartidor(id: Int): Repartidor? {
        return repartidoresActuales.find { it.id == id }
    }

    fun repartidorOcupado(id: Int): Boolean {
        return pedidosActuales.any { it.repartidorId == id && it.estado != EstadoPedido.ENTREGADO }
    }

    private fun cambiarPedidos(lista: List<Pedido>) {
        pedidosActuales = lista
        _pedidos.postValue(lista)
    }

    @Synchronized
    fun registrarEvento(pedidoId: Int?, descripcion: String) {
        eventosActuales = eventosActuales + Evento(siguienteEvento, ahora(), pedidoId, descripcion)
        siguienteEvento++
        _eventos.postValue(eventosActuales)
    }

    // Clientes

    @Synchronized
    fun crearCliente(nombre: String, telefono: String, direccion: String, preferencias: String): Cliente {
        val cliente = Cliente(siguienteCliente, nombre, telefono, direccion, preferencias)
        siguienteCliente++
        clientesActuales = clientesActuales + cliente
        _clientes.postValue(clientesActuales)
        registrarEvento(null, "Cliente registrado: $nombre")
        return cliente
    }

    @Synchronized
    fun actualizarCliente(cliente: Cliente): Boolean {
        if (buscarCliente(cliente.id) == null) return false
        clientesActuales = clientesActuales.map { if (it.id == cliente.id) cliente else it }
        _clientes.postValue(clientesActuales)
        registrarEvento(null, "Cliente actualizado: ${cliente.nombre}")
        return true
    }

    // No se puede eliminar un cliente que tiene pedidos
    @Synchronized
    fun eliminarCliente(id: Int): Boolean {
        val cliente = buscarCliente(id) ?: return false
        if (pedidosActuales.any { it.clienteId == id }) return false
        clientesActuales = clientesActuales.filter { it.id != id }
        _clientes.postValue(clientesActuales)
        registrarEvento(null, "Cliente eliminado: ${cliente.nombre}")
        return true
    }

    // Pedidos

    @Synchronized
    fun crearPedido(
        clienteId: Int,
        pizza: PizzaMenu,
        tamano: Tamano,
        extrasElegidos: List<String>,
        preferencias: String,
        direccion: String
    ): Pedido {
        val pedido = Pedido(
            id = siguientePedido,
            clienteId = clienteId,
            pizza = pizza.nombre,
            tamano = tamano,
            extras = extrasElegidos,
            preferenciasEntrega = preferencias,
            direccion = direccion,
            creado = ahora(),
            total = calcularTotal(pizza, tamano, extrasElegidos)
        )
        siguientePedido++
        cambiarPedidos(pedidosActuales + pedido)
        registrarEvento(pedido.id, "Pedido #${pedido.id} creado")
        return pedido
    }

    // Solo se puede modificar un pedido que sigue en preparación
    @Synchronized
    fun actualizarPedido(
        id: Int,
        pizza: PizzaMenu,
        tamano: Tamano,
        extrasElegidos: List<String>,
        preferencias: String,
        direccion: String
    ): Boolean {
        val pedido = buscarPedido(id) ?: return false
        if (pedido.estado != EstadoPedido.EN_PREPARACION) return false

        val nuevo = pedido.copy(
            pizza = pizza.nombre,
            tamano = tamano,
            extras = extrasElegidos,
            preferenciasEntrega = preferencias,
            direccion = direccion,
            total = calcularTotal(pizza, tamano, extrasElegidos)
        )
        cambiarPedidos(pedidosActuales.map { if (it.id == id) nuevo else it })
        registrarEvento(id, "Pedido #$id actualizado")
        return true
    }

    // Un pedido que va en camino no se puede eliminar
    @Synchronized
    fun eliminarPedido(id: Int): Boolean {
        val pedido = buscarPedido(id) ?: return false
        if (pedido.estado == EstadoPedido.EN_CAMINO) return false

        cambiarPedidos(pedidosActuales.filter { it.id != id })
        registrarEvento(id, "Pedido #$id eliminado")
        return true
    }

    @Synchronized
    fun asignarRepartidor(pedidoId: Int, repartidorId: Int): Boolean {
        val pedido = buscarPedido(pedidoId) ?: return false
        val repartidor = buscarRepartidor(repartidorId) ?: return false
        if (pedido.estado != EstadoPedido.EN_PREPARACION) return false
        if (repartidorOcupado(repartidorId)) return false

        cambiarPedidos(pedidosActuales.map { if (it.id == pedidoId) it.copy(repartidorId = repartidorId) else it })
        registrarEvento(pedidoId, "Pedido #$pedidoId asignado a ${repartidor.nombre}")
        return true
    }

    @Synchronized
    fun iniciarEntrega(id: Int): ResultadoEntrega {
        val pedido = buscarPedido(id) ?: return ResultadoEntrega.NO_APLICA
        if (pedido.estado != EstadoPedido.EN_PREPARACION) return ResultadoEntrega.NO_APLICA
        if (pedido.repartidorId == null) return ResultadoEntrega.SIN_REPARTIDOR

        cambiarPedidos(pedidosActuales.map { if (it.id == id) it.copy(estado = EstadoPedido.EN_CAMINO) else it })
        registrarEvento(id, "Pedido #$id en camino")
        return ResultadoEntrega.OK
    }

    @Synchronized
    fun marcarEntregado(id: Int): Boolean {
        val pedido = buscarPedido(id) ?: return false
        if (pedido.estado != EstadoPedido.EN_CAMINO) return false

        cambiarPedidos(pedidosActuales.map { if (it.id == id) it.copy(estado = EstadoPedido.ENTREGADO) else it })
        registrarEvento(id, "Pedido #$id entregado")
        return true
    }

    @Synchronized
    fun agregarPromocion(texto: String) {
        promocionesActuales = listOf(texto) + promocionesActuales
        _promociones.postValue(promocionesActuales)
        registrarEvento(null, "Promoción enviada a los clientes: $texto")
    }
}
