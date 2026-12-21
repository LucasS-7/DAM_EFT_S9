package com.example.pizzeriaapp.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.pizzeriaapp.R
import com.example.pizzeriaapp.util.errorClave
import com.example.pizzeriaapp.util.errorCodigo
import com.example.pizzeriaapp.util.errorCorreo

@Composable
fun PantallaLogin(
    cargando: Boolean,
    alIniciar: (String, String) -> Unit,
    alRecuperar: () -> Unit,
    modifier: Modifier = Modifier
) {
    var correo by remember { mutableStateOf("") }
    var clave by remember { mutableStateOf("") }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(
            modifier = Modifier
                .widthIn(max = 420.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Image(
                painter = painterResource(R.drawable.logo_pizza),
                contentDescription = "Logotipo de Luigi's Pizza",
                modifier = Modifier.size(120.dp)
            )
            Text(text = "Luigi's Pizza", style = MaterialTheme.typography.headlineMedium)
            Text(text = "Inicia sesión para continuar")

            CampoValidado(correo, { correo = it }, "Correo", errorCorreo(correo), KeyboardType.Email)
            CampoValidado(clave, { clave = it }, "Contraseña", null, KeyboardType.Password, oculto = true)

            if (cargando) {
                CircularProgressIndicator()
                Text(text = "Verificando credenciales...")
            } else {
                Button(onClick = { alIniciar(correo, clave) }, modifier = Modifier.fillMaxWidth()) {
                    Text("Ingresar")
                }
                TextButton(onClick = alRecuperar) {
                    Text("¿Olvidaste tu contraseña?")
                }
            }
        }
    }
}

@Composable
fun PantallaRecuperar(
    alSolicitarCodigo: (String) -> Unit,
    alRestablecer: (String, String, String) -> Unit,
    alVolver: () -> Unit,
    modifier: Modifier = Modifier
) {
    var correo by remember { mutableStateOf("") }
    var paso by remember { mutableStateOf(1) }
    var codigo by remember { mutableStateOf("") }
    var clave by remember { mutableStateOf("") }
    var repetir by remember { mutableStateOf("") }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(
            modifier = Modifier
                .widthIn(max = 420.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(text = "Recuperar contraseña", style = MaterialTheme.typography.headlineSmall)

            // Paso 1: pedir el código al correo
            CampoValidado(
                correo, { correo = it }, "Correo", errorCorreo(correo), KeyboardType.Email,
                habilitado = paso == 1
            )

            if (paso == 1) {
                Button(
                    onClick = {
                        alSolicitarCodigo(correo)
                        paso = 2
                    },
                    enabled = errorCorreo(correo) == null,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Enviar código")
                }
            } else {
                // Paso 2: escribir el código y la contraseña nueva
                Text(text = "Si el correo está registrado, llegará una notificación con un código de 6 números. Vale por 5 minutos.")
                CampoValidado(codigo, { codigo = it }, "Código", errorCodigo(codigo), KeyboardType.Number)
                CampoValidado(clave, { clave = it }, "Contraseña nueva", errorClave(clave), KeyboardType.Password, oculto = true)
                CampoValidado(
                    repetir, { repetir = it }, "Repite la contraseña",
                    if (repetir != clave) "Las contraseñas no coinciden" else null,
                    KeyboardType.Password, oculto = true
                )
                Button(
                    onClick = { alRestablecer(correo, codigo, clave) },
                    enabled = errorCodigo(codigo) == null && errorClave(clave) == null && repetir == clave,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Cambiar contraseña")
                }
            }

            TextButton(onClick = alVolver) {
                Text("Volver al inicio de sesión")
            }
        }
    }
}
