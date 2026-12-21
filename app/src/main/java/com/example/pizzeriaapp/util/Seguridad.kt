package com.example.pizzeriaapp.util

import java.security.MessageDigest
import java.security.SecureRandom

// Las contraseñas no se guardan en texto: se guarda el hash SHA-256 junto con una sal
fun hashClave(clave: String, sal: String): String {
    val resumen = MessageDigest.getInstance("SHA-256").digest((sal + clave).toByteArray(Charsets.UTF_8))
    return resumen.joinToString("") { "%02x".format(it) }
}

fun generarSal(): String {
    val bytes = ByteArray(16)
    SecureRandom().nextBytes(bytes)
    return bytes.joinToString("") { "%02x".format(it) }
}

// Código de 6 dígitos para recuperar la contraseña
fun generarCodigo(): String {
    return (100000 + SecureRandom().nextInt(900000)).toString()
}
