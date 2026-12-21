package com.example.pizzeriaapp.util

// Cada función devuelve el mensaje de error, o null si el dato está bien

fun errorNombre(nombre: String): String? {
    return when {
        nombre.isBlank() -> "Escribe el nombre"
        nombre.trim().length < 3 -> "Debe tener al menos 3 letras"
        nombre.any { it.isDigit() } -> "No puede tener números"
        else -> null
    }
}

fun errorCorreo(correo: String): String? {
    val limpio = correo.trim()
    return when {
        limpio.isBlank() -> "Escribe el correo"
        limpio.contains(" ") -> "No puede tener espacios"
        limpio.indexOf("@") < 1 -> "Debe tener algo antes de la @"
        !limpio.substringAfter("@").contains(".") -> "Debe tener un dominio, por ejemplo correo.cl"
        else -> null
    }
}

fun errorTelefono(telefono: String): String? {
    val digitos = telefono.filter { it.isDigit() }
    return when {
        telefono.isBlank() -> "Escribe el teléfono"
        telefono.any { it.isLetter() } -> "Solo se permiten números"
        digitos.length != 9 -> "Debe tener 9 dígitos, por ejemplo 942817356"
        !digitos.startsWith("9") -> "Debe empezar con 9"
        else -> null
    }
}

fun errorDireccion(direccion: String): String? {
    return when {
        direccion.isBlank() -> "Escribe la dirección"
        direccion.trim().length < 5 -> "Debe tener al menos 5 caracteres"
        else -> null
    }
}

// La contraseña debe tener 8 caracteres o más, con letras y números
fun errorClave(clave: String): String? {
    return when {
        clave.length < 8 -> "Debe tener al menos 8 caracteres"
        !clave.any { it.isLetter() } -> "Debe tener al menos una letra"
        !clave.any { it.isDigit() } -> "Debe tener al menos un número"
        else -> null
    }
}

fun errorCodigo(codigo: String): String? {
    return if (codigo.length == 6 && codigo.all { it.isDigit() }) null else "Son 6 números"
}

// 942817356 queda como +56 9 4281 7356
fun formatearTelefono(telefono: String): String {
    val d = telefono.filter { it.isDigit() }
    return "+56 ${d[0]} ${d.substring(1, 5)} ${d.substring(5)}"
}

fun formatoPesos(monto: Int): String {
    return "\$" + "%,d".format(monto)
}
