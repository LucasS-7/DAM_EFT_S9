package com.example.pizzeriaapp.data

import com.example.pizzeriaapp.model.Rol
import com.example.pizzeriaapp.model.Usuario
import com.example.pizzeriaapp.util.errorClave
import com.example.pizzeriaapp.util.generarCodigo
import com.example.pizzeriaapp.util.generarSal
import com.example.pizzeriaapp.util.hashClave

class ResultadoLogin(val usuario: Usuario?, val mensaje: String)

// Usuarios autorizados. Las contraseñas se guardan como hash con sal
object RepositorioUsuarios {

    private const val MAX_INTENTOS = 3
    private const val BLOQUEO_MS = 30_000L
    private const val VIGENCIA_CODIGO_MS = 5 * 60 * 1000L

    private var usuarios = listOf(
        crearUsuario(1, "Luigi Rossi", "admin@luigis.cl", "Luigi2026", Rol.PERSONAL, null),
        crearUsuario(2, "Alex Muñoz", "alex.munoz@gmail.com", "Alex2026", Rol.CLIENTE, 1),
        crearUsuario(3, "Leticia Vidal", "leticia.vidal@outlook.com", "Leticia2026", Rol.CLIENTE, 2)
    )

    private val intentosFallidos = mutableMapOf<String, Int>()
    private val bloqueadosHasta = mutableMapOf<String, Long>()
    private val codigos = mutableMapOf<String, Pair<String, Long>>()

    private fun crearUsuario(
        id: Int,
        nombre: String,
        correo: String,
        clave: String,
        rol: Rol,
        clienteId: Int?
    ): Usuario {
        val sal = generarSal()
        return Usuario(id, nombre, correo, sal, hashClave(clave, sal), rol, clienteId)
    }

    @Synchronized
    fun iniciarSesion(correo: String, clave: String): ResultadoLogin {
        val correoLimpio = correo.trim().lowercase()
        val ahora = System.currentTimeMillis()

        val bloqueo = bloqueadosHasta[correoLimpio] ?: 0L
        if (ahora < bloqueo) {
            val segundos = (bloqueo - ahora) / 1000 + 1
            return ResultadoLogin(null, "Cuenta bloqueada por intentos fallidos. Intenta en $segundos segundos")
        }

        val usuario = usuarios.find { it.correo == correoLimpio }
        if (usuario != null && hashClave(clave, usuario.sal) == usuario.hashClave) {
            intentosFallidos.remove(correoLimpio)
            bloqueadosHasta.remove(correoLimpio)
            return ResultadoLogin(usuario, "")
        }

        // El mensaje es el mismo si el correo no existe o si la contraseña está mala
        val intentos = (intentosFallidos[correoLimpio] ?: 0) + 1
        if (intentos >= MAX_INTENTOS) {
            intentosFallidos.remove(correoLimpio)
            bloqueadosHasta[correoLimpio] = ahora + BLOQUEO_MS
            return ResultadoLogin(null, "Demasiados intentos. La cuenta queda bloqueada por 30 segundos")
        }
        intentosFallidos[correoLimpio] = intentos
        return ResultadoLogin(null, "Correo o contraseña incorrectos. Intentos restantes: ${MAX_INTENTOS - intentos}")
    }

    // Devuelve el código si el correo existe y null si no existe
    @Synchronized
    fun solicitarCodigo(correo: String): String? {
        val correoLimpio = correo.trim().lowercase()
        if (usuarios.none { it.correo == correoLimpio }) return null

        val codigo = generarCodigo()
        codigos[correoLimpio] = Pair(codigo, System.currentTimeMillis() + VIGENCIA_CODIGO_MS)
        return codigo
    }

    // Devuelve el mensaje de error, o null si se cambió la contraseña
    @Synchronized
    fun restablecerClave(correo: String, codigo: String, nuevaClave: String): String? {
        val correoLimpio = correo.trim().lowercase()
        val guardado = codigos[correoLimpio] ?: return "Primero solicita un código de recuperación"

        if (System.currentTimeMillis() > guardado.second) {
            codigos.remove(correoLimpio)
            return "El código venció, solicita uno nuevo"
        }
        if (codigo.trim() != guardado.first) {
            return "El código no es correcto"
        }
        val error = errorClave(nuevaClave)
        if (error != null) return "La contraseña nueva: $error"

        usuarios = usuarios.map {
            if (it.correo == correoLimpio) {
                val sal = generarSal()
                Usuario(it.id, it.nombre, it.correo, sal, hashClave(nuevaClave, sal), it.rol, it.clienteId)
            } else {
                it
            }
        }
        codigos.remove(correoLimpio)
        intentosFallidos.remove(correoLimpio)
        bloqueadosHasta.remove(correoLimpio)
        return null
    }
}
