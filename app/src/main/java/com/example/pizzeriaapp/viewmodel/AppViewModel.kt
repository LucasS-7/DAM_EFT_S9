package com.example.pizzeriaapp.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.pizzeriaapp.data.RepositorioPizzeria
import com.example.pizzeriaapp.data.RepositorioUsuarios
import com.example.pizzeriaapp.data.ResultadoEntrega
import com.example.pizzeriaapp.model.Cliente
import com.example.pizzeriaapp.model.Evento
import com.example.pizzeriaapp.model.Pedido
import com.example.pizzeriaapp.model.PizzaMenu
import com.example.pizzeriaapp.model.Repartidor
import com.example.pizzeriaapp.model.Tamano
import com.example.pizzeriaapp.model.Usuario
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

enum class Pantalla(val titulo: String) {
    LOGIN("Iniciar sesión"),
    RECUPERAR("Recuperar contraseña"),
    INICIO("Luigi's Pizza"),
    PEDIDOS("Pedidos"),
    FORM_PEDIDO("Pedido"),
    CLIENTES("Clientes"),
    FORM_CLIENTE("Cliente"),
    REPARTIDORES("Repartidores"),
    HISTORIAL("Historial"),
    PROMOCIONES("Promociones")
}

class AppViewModel(
    private val repositorio: RepositorioPizzeria,
    private val usuarios: RepositorioUsuarios
) : ViewModel() {

    val pedidos: LiveData<List<Pedido>> = repositorio.pedidos
    val clientes: LiveData<List<Cliente>> = repositorio.clientes
    val repartidores: LiveData<List<Repartidor>> = repositorio.repartidores
    val eventos: LiveData<List<Evento>> = repositorio.eventos
    val promociones: LiveData<List<String>> = repositorio.promociones

    val menu: List<PizzaMenu> = repositorio.menu
    val extras: List<String> = repositorio.extras

    private val _usuario = MutableLiveData<Usuario?>(null)
    val usuario: LiveData<Usuario?> = _usuario

    private val _pantalla = MutableLiveData(Pantalla.LOGIN)
    val pantalla: LiveData<Pantalla> = _pantalla

    private val _cargando = MutableLiveData(false)
    val cargando: LiveData<Boolean> = _cargando

    private val _mensaje = MutableLiveData<String?>(null)
    val mensaje: LiveData<String?> = _mensaje

    private val _pedidoEnEdicion = MutableLiveData<Int?>(null)
    val pedidoEnEdicion: LiveData<Int?> = _pedidoEnEdicion

    private val _clienteEnEdicion = MutableLiveData<Int?>(null)
    val clienteEnEdicion: LiveData<Int?> = _clienteEnEdicion

    private fun avisar(texto: String) {
        _mensaje.value = texto
    }

    fun limpiarMensaje() {
        _mensaje.value = null
    }

    fun irA(pantalla: Pantalla) {
        _pantalla.value = pantalla
    }

    // Autenticación

    fun iniciarSesion(correo: String, clave: String) {
        if (correo.isBlank() || clave.isBlank()) {
            avisar("Escribe el correo y la contraseña")
            return
        }

        _cargando.value = true
        viewModelScope.launch {
            // Pausa corta para que se vea el indicador de progreso
            delay(600)
            val resultado = usuarios.iniciarSesion(correo, clave)
            _cargando.value = false

            val ingresado = resultado.usuario
            if (ingresado == null) {
                avisar(resultado.mensaje)
            } else {
                _usuario.value = ingresado
                repositorio.registrarEvento(null, "Inicio de sesión de ${ingresado.nombre}")
                _pantalla.value = Pantalla.INICIO
            }
        }
    }

    fun cerrarSesion() {
        val actual = _usuario.value
        if (actual != null) {
            repositorio.registrarEvento(null, "Cierre de sesión de ${actual.nombre}")
        }
        _usuario.value = null
        _pantalla.value = Pantalla.LOGIN
    }

    fun solicitarCodigo(correo: String): String? {
        return usuarios.solicitarCodigo(correo)
    }

    fun restablecerClave(correo: String, codigo: String, nuevaClave: String) {
        val error = usuarios.restablecerClave(correo, codigo, nuevaClave)
        if (error == null) {
            avisar("Contraseña actualizada. Ya puedes iniciar sesión")
            _pantalla.value = Pantalla.LOGIN
        } else {
            avisar(error)
        }
    }

    // Pedidos

    fun nuevoPedido() {
        _pedidoEnEdicion.value = null
        _pantalla.value = Pantalla.FORM_PEDIDO
    }

    fun editarPedido(id: Int) {
        _pedidoEnEdicion.value = id
        _pantalla.value = Pantalla.FORM_PEDIDO
    }

    // Devuelve el id si se creó un pedido nuevo, o null si se editó uno existente
    fun guardarPedido(
        clienteId: Int,
        pizza: PizzaMenu,
        tamano: Tamano,
        extrasElegidos: List<String>,
        preferencias: String,
        direccion: String
    ): Int? {
        val editando = _pedidoEnEdicion.value
        var idCreado: Int? = null

        if (editando == null) {
            val pedido = repositorio.crearPedido(clienteId, pizza, tamano, extrasElegidos, preferencias, direccion)
            idCreado = pedido.id
            avisar("Pedido #${pedido.id} creado")
        } else if (repositorio.actualizarPedido(editando, pizza, tamano, extrasElegidos, preferencias, direccion)) {
            avisar("Pedido #$editando actualizado")
        } else {
            avisar("Este pedido ya no se puede modificar")
        }

        _pedidoEnEdicion.value = null
        _pantalla.value = Pantalla.PEDIDOS
        return idCreado
    }

    fun eliminarPedido(id: Int) {
        if (repositorio.eliminarPedido(id)) {
            avisar("Pedido #$id eliminado")
        } else {
            avisar("No se puede eliminar un pedido que va en camino")
        }
    }

    fun asignarRepartidor(pedidoId: Int, repartidorId: Int) {
        if (repositorio.asignarRepartidor(pedidoId, repartidorId)) {
            avisar("Repartidor asignado al pedido #$pedidoId")
        } else {
            avisar("No se pudo asignar el repartidor")
        }
    }

    fun iniciarEntrega(id: Int): Boolean {
        return when (repositorio.iniciarEntrega(id)) {
            ResultadoEntrega.OK -> {
                avisar("Pedido #$id en camino")
                true
            }
            ResultadoEntrega.SIN_REPARTIDOR -> {
                avisar("Primero asigna un repartidor al pedido")
                false
            }
            ResultadoEntrega.NO_APLICA -> {
                avisar("Este pedido ya no se puede despachar")
                false
            }
        }
    }

    fun marcarEntregado(id: Int) {
        if (repositorio.marcarEntregado(id)) {
            avisar("Pedido #$id entregado")
        } else {
            avisar("El pedido no está en camino")
        }
    }

    // Clientes

    fun nuevoCliente() {
        _clienteEnEdicion.value = null
        _pantalla.value = Pantalla.FORM_CLIENTE
    }

    fun editarCliente(id: Int) {
        _clienteEnEdicion.value = id
        _pantalla.value = Pantalla.FORM_CLIENTE
    }

    fun guardarCliente(nombre: String, telefono: String, direccion: String, preferencias: String) {
        val editando = _clienteEnEdicion.value
        if (editando == null) {
            repositorio.crearCliente(nombre, telefono, direccion, preferencias)
            avisar("Cliente registrado")
        } else {
            repositorio.actualizarCliente(Cliente(editando, nombre, telefono, direccion, preferencias))
            avisar("Cliente actualizado")
        }
        _clienteEnEdicion.value = null
        _pantalla.value = Pantalla.CLIENTES
    }

    fun eliminarCliente(id: Int) {
        if (repositorio.eliminarCliente(id)) {
            avisar("Cliente eliminado")
        } else {
            avisar("No se puede eliminar un cliente que tiene pedidos")
        }
    }

    // Promociones

    fun enviarPromocion(texto: String) {
        repositorio.agregarPromocion(texto.trim())
    }
}

val appViewModelFactory = viewModelFactory {
    initializer {
        AppViewModel(RepositorioPizzeria, RepositorioUsuarios)
    }
}
