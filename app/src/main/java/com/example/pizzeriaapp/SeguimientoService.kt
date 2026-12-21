package com.example.pizzeriaapp

import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.IBinder
import android.util.Log
import androidx.core.app.ServiceCompat
import com.example.pizzeriaapp.data.RepositorioPizzeria
import com.example.pizzeriaapp.model.EstadoPedido
import com.example.pizzeriaapp.util.Notificaciones
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// Servicio en primer plano: envía las notificaciones automáticas aunque la app esté en segundo plano
class SeguimientoService : Service() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var tareasActivas = 0
    private var contadorAvisos = 0

    override fun onCreate() {
        super.onCreate()
        Notificaciones.crearCanal(this)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val idPedido = intent?.getIntExtra(EXTRA_PEDIDO_ID, -1) ?: -1
        val tipo = intent?.getStringExtra(EXTRA_TIPO) ?: TIPO_SEGUIMIENTO

        val fija = Notificaciones.construir(
            this,
            "Luigi's Pizza",
            "Enviando avisos automáticos de los pedidos",
            android.R.drawable.stat_sys_download
        )
        ServiceCompat.startForeground(this, ID_SERVICIO, fija, ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC)

        tareasActivas++
        scope.launch {
            try {
                if (tipo == TIPO_RECORDATORIO) {
                    recordar(idPedido)
                } else {
                    seguirEntrega(idPedido)
                }
            } catch (error: Exception) {
                Log.e(TAG, "Error en el servicio", error)
            } finally {
                tareasActivas--
                if (tareasActivas == 0) {
                    stopForeground(STOP_FOREGROUND_REMOVE)
                    stopSelf()
                }
            }
        }
        return START_NOT_STICKY
    }

    // Avisos al cliente: va en camino, está por llegar y llegó
    private suspend fun seguirEntrega(idPedido: Int) {
        val pedido = RepositorioPizzeria.buscarPedido(idPedido) ?: return
        val cliente = RepositorioPizzeria.buscarCliente(pedido.clienteId)?.nombre ?: "cliente"
        val repartidor = pedido.repartidorId
            ?.let { RepositorioPizzeria.buscarRepartidor(it) }?.nombre ?: "tu repartidor"

        avisar(idPedido, "Tu pedido #$idPedido va en camino", "Hola $cliente, $repartidor va hacia ${pedido.direccion}")

        delay(10_000)
        if (RepositorioPizzeria.buscarPedido(idPedido)?.estado != EstadoPedido.EN_CAMINO) return
        avisar(idPedido, "Tu pedido #$idPedido está por llegar", "$repartidor está a pocos minutos de tu dirección")

        delay(10_000)
        if (RepositorioPizzeria.marcarEntregado(idPedido)) {
            avisar(idPedido, "Tu pedido #$idPedido ha llegado", "Que lo disfrutes, $cliente")
            avisar(idPedido, "Promoción para ti", "Gracias por tu compra, $cliente. Usa el código LUIGI15 y obtén 15% en tu próxima pizza familiar")
        }
    }

    // Alerta para el personal si el pedido sigue en preparación pasado un tiempo
    private suspend fun recordar(idPedido: Int) {
        delay(30_000)
        val pedido = RepositorioPizzeria.buscarPedido(idPedido) ?: return
        if (pedido.estado == EstadoPedido.EN_PREPARACION) {
            val detalle = if (pedido.repartidorId == null) {
                "Todavía no tiene repartidor asignado"
            } else {
                "Ya tiene repartidor, falta despacharlo"
            }
            avisar(idPedido, "Recordatorio: pedido #$idPedido en preparación", detalle)
        }
    }

    private fun avisar(idPedido: Int, titulo: String, texto: String) {
        Notificaciones.mostrar(this, ID_AVISO + contadorAvisos, titulo, texto)
        contadorAvisos++
        RepositorioPizzeria.registrarEvento(idPedido, "Notificación enviada: $titulo")
        Log.i(TAG, "$titulo - $texto")
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }

    companion object {
        const val EXTRA_PEDIDO_ID = "com.example.pizzeriaapp.extra.PEDIDO_ID"
        const val EXTRA_TIPO = "com.example.pizzeriaapp.extra.TIPO"
        const val TIPO_SEGUIMIENTO = "seguimiento"
        const val TIPO_RECORDATORIO = "recordatorio"
        private const val ID_SERVICIO = 1
        private const val ID_AVISO = 100
        private const val TAG = "SeguimientoService"
    }
}
