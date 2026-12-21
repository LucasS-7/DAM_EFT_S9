package com.example.pizzeriaapp.model

enum class Rol { PERSONAL, CLIENTE }

class Usuario(
    val id: Int,
    val nombre: String,
    val correo: String,
    val sal: String,
    val hashClave: String,
    val rol: Rol,
    val clienteId: Int? = null
)

enum class EstadoPedido(val texto: String) {
    EN_PREPARACION("En preparación"),
    EN_CAMINO("En camino"),
    ENTREGADO("Entregado")
}

enum class Tamano(val texto: String, val porcentaje: Int) {
    PERSONAL("Personal", 100),
    MEDIANA("Mediana", 140),
    FAMILIAR("Familiar", 180)
}

data class PizzaMenu(val nombre: String, val ingredientes: List<String>, val precioBase: Int)

data class Cliente(
    val id: Int,
    val nombre: String,
    val telefono: String,
    val direccion: String,
    val preferencias: String
)

data class Repartidor(val id: Int, val nombre: String, val telefono: String)

data class Pedido(
    val id: Int,
    val clienteId: Int,
    val pizza: String,
    val tamano: Tamano,
    val extras: List<String>,
    val preferenciasEntrega: String,
    val direccion: String,
    val estado: EstadoPedido = EstadoPedido.EN_PREPARACION,
    val repartidorId: Int? = null,
    val creado: String,
    val total: Int
)

data class Evento(val id: Int, val hora: String, val pedidoId: Int?, val descripcion: String)
