package com.example.pizzeriaapp

import com.example.pizzeriaapp.data.RepositorioUsuarios
import com.example.pizzeriaapp.util.generarSal
import com.example.pizzeriaapp.util.hashClave
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class AutenticacionTest {

    @Test
    fun hash_conLaMismaSalEsIgual_yConOtraSalCambia() {
        val sal = generarSal()
        assertEquals(hashClave("Luigi2026", sal), hashClave("Luigi2026", sal))
        assertNotEquals(hashClave("Luigi2026", sal), hashClave("Luigi2026", generarSal()))
    }

    @Test
    fun loginCorrecto_devuelveElUsuario() {
        val resultado = RepositorioUsuarios.iniciarSesion("admin@luigis.cl", "Luigi2026")
        assertNotNull(resultado.usuario)
    }

    @Test
    fun loginIncorrecto_noDevuelveUsuario() {
        val resultado = RepositorioUsuarios.iniciarSesion("correo.inexistente@luigis.cl", "Cualquiera1")
        assertNull(resultado.usuario)
    }

    @Test
    fun tresIntentosFallidos_bloqueanLaCuenta() {
        RepositorioUsuarios.iniciarSesion("leticia.vidal@outlook.com", "mala1")
        RepositorioUsuarios.iniciarSesion("leticia.vidal@outlook.com", "mala2")
        RepositorioUsuarios.iniciarSesion("leticia.vidal@outlook.com", "mala3")

        // Aunque ahora la contraseña sea correcta, la cuenta sigue bloqueada
        val resultado = RepositorioUsuarios.iniciarSesion("leticia.vidal@outlook.com", "Leticia2026")
        assertNull(resultado.usuario)
    }

    @Test
    fun recuperarClave_conElCodigoCorrecto() {
        val correo = "alex.munoz@gmail.com"
        assertNull(RepositorioUsuarios.solicitarCodigo("nadie@luigis.cl"))

        val codigo = RepositorioUsuarios.solicitarCodigo(correo)
        assertNotNull(codigo)
        assertEquals(6, codigo?.length)

        // Con un código malo no cambia
        assertNotNull(RepositorioUsuarios.restablecerClave(correo, "000000x", "Nueva2026"))

        // Con el código bueno cambia y se puede entrar con la contraseña nueva
        assertNull(RepositorioUsuarios.restablecerClave(correo, codigo ?: "", "Nueva2026"))
        assertNotNull(RepositorioUsuarios.iniciarSesion(correo, "Nueva2026").usuario)
    }
}
