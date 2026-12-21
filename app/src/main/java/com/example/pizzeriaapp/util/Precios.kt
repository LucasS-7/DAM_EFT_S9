package com.example.pizzeriaapp.util

import com.example.pizzeriaapp.model.PizzaMenu
import com.example.pizzeriaapp.model.Tamano

const val PRECIO_EXTRA = 1000

// Precio base según el tamaño, más cada ingrediente extra
fun calcularTotal(pizza: PizzaMenu, tamano: Tamano, extras: List<String>): Int {
    return pizza.precioBase * tamano.porcentaje / 100 + extras.size * PRECIO_EXTRA
}
