package com.example.pizzeriaapp

import com.example.pizzeriaapp.model.PizzaMenu
import com.example.pizzeriaapp.model.Tamano
import com.example.pizzeriaapp.util.calcularTotal
import com.example.pizzeriaapp.util.errorClave
import com.example.pizzeriaapp.util.errorCodigo
import com.example.pizzeriaapp.util.errorCorreo
import com.example.pizzeriaapp.util.errorDireccion
import com.example.pizzeriaapp.util.errorNombre
import com.example.pizzeriaapp.util.errorTelefono
import com.example.pizzeriaapp.util.formatearTelefono
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class ValidacionesTest {

    @Test
    fun nombreValido_noTieneError() {
        assertNull(errorNombre("Alex Muñoz"))
        assertNotNull(errorNombre("Al"))
        assertNotNull(errorNombre("Alex123"))
    }

    @Test
    fun correo_validaFormato() {
        assertNull(errorCorreo("admin@luigis.cl"))
        assertNotNull(errorCorreo("admin.luigis.cl"))
        assertNotNull(errorCorreo("admin@luigis"))
    }

    @Test
    fun telefono_debeTener9DigitosYEmpezarEn9() {
        assertNull(errorTelefono("942817356"))
        assertNotNull(errorTelefono("94281"))
        assertNotNull(errorTelefono("842817356"))
    }

    @Test
    fun direccionCorta_tieneError() {
        assertNotNull(errorDireccion("Av"))
        assertNull(errorDireccion("Av. Los Alerces 1540"))
    }

    @Test
    fun clave_pideLargoLetrasYNumeros() {
        assertNull(errorClave("Luigi2026"))
        assertNotNull(errorClave("Luigi1"))
        assertNotNull(errorClave("soloLetras"))
        assertNotNull(errorClave("12345678"))
    }

    @Test
    fun codigo_son6Numeros() {
        assertNull(errorCodigo("483920"))
        assertNotNull(errorCodigo("4839"))
        assertNotNull(errorCodigo("48392a"))
    }

    @Test
    fun telefonoSeFormateaConCodigoDePais() {
        assertEquals("+56 9 4281 7356", formatearTelefono("942817356"))
    }

    @Test
    fun total_sumaTamanoYExtras() {
        val pizza = PizzaMenu("Pepperoni", listOf("Masa"), 10990)
        assertEquals(10990, calcularTotal(pizza, Tamano.PERSONAL, emptyList()))
        assertEquals(10990 * 140 / 100 + 1000, calcularTotal(pizza, Tamano.MEDIANA, listOf("Extra queso")))
    }
}
