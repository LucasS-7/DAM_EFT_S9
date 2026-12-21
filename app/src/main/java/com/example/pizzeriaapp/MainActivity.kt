package com.example.pizzeriaapp

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pizzeriaapp.model.Rol
import com.example.pizzeriaapp.ui.theme.PizzeriaAppTheme
import com.example.pizzeriaapp.util.Notificaciones
import com.example.pizzeriaapp.view.BarraSuperior
import com.example.pizzeriaapp.view.PantallaClientes
import com.example.pizzeriaapp.view.PantallaFormularioCliente
import com.example.pizzeriaapp.view.PantallaFormularioPedido
import com.example.pizzeriaapp.view.PantallaHistorial
import com.example.pizzeriaapp.view.PantallaInicio
import com.example.pizzeriaapp.view.PantallaLogin
import com.example.pizzeriaapp.view.PantallaPedidos
import com.example.pizzeriaapp.view.PantallaPromociones
import com.example.pizzeriaapp.view.PantallaRecuperar
import com.example.pizzeriaapp.view.PantallaRepartidores
import com.example.pizzeriaapp.view.opcionesCliente
import com.example.pizzeriaapp.view.opcionesPersonal
import com.example.pizzeriaapp.viewmodel.AppViewModel
import com.example.pizzeriaapp.viewmodel.Pantalla
import com.example.pizzeriaapp.viewmodel.appViewModelFactory
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PizzeriaAppTheme {
                AppRaiz()
            }
        }
    }
}

// Inicia el servicio de notificaciones (seguimiento de entrega o recordatorio)
private fun iniciarServicio(contexto: Context, idPedido: Int, tipo: String) {
    val intent = Intent(contexto, SeguimientoService::class.java)
        .putExtra(SeguimientoService.EXTRA_PEDIDO_ID, idPedido)
        .putExtra(SeguimientoService.EXTRA_TIPO, tipo)
    contexto.startForegroundService(intent)
}

@Composable
private fun AppRaiz(appViewModel: AppViewModel = viewModel(factory = appViewModelFactory)) {
    val contexto = LocalContext.current

    val usuario by appViewModel.usuario.observeAsState(null)
    val pantalla by appViewModel.pantalla.observeAsState(Pantalla.LOGIN)
    val cargando by appViewModel.cargando.observeAsState(false)
    val mensaje by appViewModel.mensaje.observeAsState(null)
    val pedidos by appViewModel.pedidos.observeAsState(emptyList())
    val clientes by appViewModel.clientes.observeAsState(emptyList())
    val repartidores by appViewModel.repartidores.observeAsState(emptyList())
    val eventos by appViewModel.eventos.observeAsState(emptyList())
    val promociones by appViewModel.promociones.observeAsState(emptyList())
    val pedidoEdicionId by appViewModel.pedidoEnEdicion.observeAsState(null)
    val clienteEdicionId by appViewModel.clienteEnEdicion.observeAsState(null)

    // En Android 13 o superior hay que pedir permiso para mostrar notificaciones
    val pedirPermiso = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    LaunchedEffect(Unit) {
        val sinPermiso = ContextCompat.checkSelfPermission(
            contexto,
            Manifest.permission.POST_NOTIFICATIONS
        ) != PackageManager.PERMISSION_GRANTED
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && sinPermiso) {
            pedirPermiso.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    // Los mensajes del ViewModel se muestran como aviso y luego se borran
    LaunchedEffect(mensaje) {
        val texto = mensaje
        if (texto != null) {
            Toast.makeText(contexto, texto, Toast.LENGTH_LONG).show()
            appViewModel.limpiarMensaje()
        }
    }

    // Control de acceso: sin sesión solo se ve el login, y el cliente solo ve sus pantallas
    val actual = usuario
    val destino = when {
        actual == null -> if (pantalla == Pantalla.RECUPERAR) Pantalla.RECUPERAR else Pantalla.LOGIN
        actual.rol == Rol.CLIENTE && pantalla != Pantalla.INICIO &&
            pantalla != Pantalla.PEDIDOS && pantalla != Pantalla.PROMOCIONES -> Pantalla.INICIO
        pantalla == Pantalla.LOGIN || pantalla == Pantalla.RECUPERAR -> Pantalla.INICIO
        else -> pantalla
    }

    // Fade Out de la pantalla actual, cambio de pantalla y Fade In de la nueva
    var mostrada by remember { mutableStateOf(destino) }
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(destino) {
        if (destino != mostrada) {
            visible = false
            delay(250)
            mostrada = destino
        }
        visible = true
    }

    // Cada cliente solo ve sus pedidos y su historial
    val esCliente = actual != null && actual.rol == Rol.CLIENTE
    val misPedidos = if (esCliente) pedidos.filter { it.clienteId == actual?.clienteId } else pedidos
    val misEventos = if (esCliente) {
        eventos.filter { evento -> misPedidos.any { it.id == evento.pedidoId } }
    } else {
        eventos
    }

    val titulo = if (mostrada == Pantalla.PEDIDOS && esCliente) "Mis pedidos" else mostrada.titulo

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            if (actual != null && mostrada != Pantalla.LOGIN && mostrada != Pantalla.RECUPERAR) {
                BarraSuperior(
                    titulo = titulo,
                    opciones = if (esCliente) opcionesCliente else opcionesPersonal,
                    alElegir = appViewModel::irA,
                    alCerrarSesion = appViewModel::cerrarSesion
                )
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            AnimatedVisibility(
                visible = visible,
                enter = fadeIn(animationSpec = tween(400)),
                exit = fadeOut(animationSpec = tween(250))
            ) {
                when (mostrada) {
                    Pantalla.LOGIN -> PantallaLogin(
                        cargando = cargando,
                        alIniciar = appViewModel::iniciarSesion,
                        alRecuperar = { appViewModel.irA(Pantalla.RECUPERAR) }
                    )

                    Pantalla.RECUPERAR -> PantallaRecuperar(
                        alSolicitarCodigo = { correo ->
                            val codigo = appViewModel.solicitarCodigo(correo)
                            if (codigo != null) {
                                // El código llega como notificación (simula el envío por correo)
                                if (Notificaciones.estanActivadas(contexto)) {
                                    Notificaciones.mostrar(
                                        contexto, 400, "Código de recuperación",
                                        "Tu código es $codigo. Vale por 5 minutos."
                                    )
                                } else {
                                    Toast.makeText(
                                        contexto,
                                        "Las notificaciones están desactivadas. Código de prueba: $codigo",
                                        Toast.LENGTH_LONG
                                    ).show()
                                }
                            }
                        },
                        alRestablecer = appViewModel::restablecerClave,
                        alVolver = { appViewModel.irA(Pantalla.LOGIN) }
                    )

                    Pantalla.INICIO -> if (actual != null) {
                        PantallaInicio(
                            usuario = actual,
                            pedidos = misPedidos,
                            totalClientes = clientes.size,
                            promociones = promociones,
                            alEnviarPromocion = { texto ->
                                appViewModel.enviarPromocion(texto)
                                Notificaciones.mostrar(contexto, 410, "Promoción de Luigi's Pizza", texto)
                            }
                        )
                    }

                    Pantalla.PEDIDOS -> PantallaPedidos(
                        pedidos = misPedidos,
                        clientes = clientes,
                        repartidores = repartidores,
                        eventos = misEventos,
                        puedeEditar = !esCliente,
                        alNuevo = appViewModel::nuevoPedido,
                        alEditar = { pedido -> appViewModel.editarPedido(pedido.id) },
                        alEliminar = { pedido -> appViewModel.eliminarPedido(pedido.id) },
                        alAsignar = { pedido, idRepartidor ->
                            appViewModel.asignarRepartidor(pedido.id, idRepartidor)
                        },
                        alIniciarEntrega = { pedido ->
                            if (appViewModel.iniciarEntrega(pedido.id)) {
                                iniciarServicio(contexto, pedido.id, SeguimientoService.TIPO_SEGUIMIENTO)
                            }
                        },
                        alMarcarEntregado = { pedido -> appViewModel.marcarEntregado(pedido.id) }
                    )

                    Pantalla.FORM_PEDIDO -> PantallaFormularioPedido(
                        clientes = clientes,
                        menu = appViewModel.menu,
                        extras = appViewModel.extras,
                        pedidoEdicion = pedidos.find { it.id == pedidoEdicionId },
                        alGuardar = { idCliente, pizza, tamano, extrasElegidos, preferencias, direccion ->
                            val idNuevo = appViewModel.guardarPedido(
                                idCliente, pizza, tamano, extrasElegidos, preferencias, direccion
                            )
                            if (idNuevo != null) {
                                iniciarServicio(contexto, idNuevo, SeguimientoService.TIPO_RECORDATORIO)
                            }
                        },
                        alCancelar = { appViewModel.irA(Pantalla.PEDIDOS) }
                    )

                    Pantalla.CLIENTES -> PantallaClientes(
                        clientes = clientes,
                        pedidos = pedidos,
                        alNuevo = appViewModel::nuevoCliente,
                        alEditar = { cliente -> appViewModel.editarCliente(cliente.id) },
                        alEliminar = { cliente -> appViewModel.eliminarCliente(cliente.id) }
                    )

                    Pantalla.FORM_CLIENTE -> PantallaFormularioCliente(
                        cliente = clientes.find { it.id == clienteEdicionId },
                        alGuardar = appViewModel::guardarCliente,
                        alCancelar = { appViewModel.irA(Pantalla.CLIENTES) }
                    )

                    Pantalla.REPARTIDORES -> PantallaRepartidores(
                        repartidores = repartidores,
                        pedidos = pedidos,
                        clientes = clientes
                    )

                    Pantalla.HISTORIAL -> PantallaHistorial(eventos = eventos)

                    Pantalla.PROMOCIONES -> PantallaPromociones(promociones = promociones)
                }
            }
        }
    }
}
