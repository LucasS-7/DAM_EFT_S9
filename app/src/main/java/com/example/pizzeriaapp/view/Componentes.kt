package com.example.pizzeriaapp.view

import androidx.compose.foundation.layout.Box
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import com.example.pizzeriaapp.viewmodel.Pantalla

// Campo de texto que valida mientras se escribe
@Composable
fun CampoValidado(
    valor: String,
    alCambiar: (String) -> Unit,
    etiqueta: String,
    error: String?,
    teclado: KeyboardType = KeyboardType.Text,
    oculto: Boolean = false,
    habilitado: Boolean = true
) {
    OutlinedTextField(
        value = valor,
        onValueChange = alCambiar,
        label = { Text(etiqueta) },
        singleLine = true,
        enabled = habilitado,
        isError = valor.isNotEmpty() && error != null,
        supportingText = {
            if (valor.isNotEmpty() && error != null) {
                Text(error)
            }
        },
        visualTransformation = if (oculto) PasswordVisualTransformation() else VisualTransformation.None,
        keyboardOptions = KeyboardOptions(keyboardType = teclado),
        modifier = Modifier.fillMaxWidth()
    )
}

// destino null significa cerrar sesión
class OpcionMenu(val texto: String, val icono: Int, val destino: Pantalla?)

val opcionesPersonal = listOf(
    OpcionMenu("Inicio", android.R.drawable.ic_menu_view, Pantalla.INICIO),
    OpcionMenu("Pedidos", android.R.drawable.ic_menu_edit, Pantalla.PEDIDOS),
    OpcionMenu("Clientes", android.R.drawable.ic_menu_agenda, Pantalla.CLIENTES),
    OpcionMenu("Repartidores", android.R.drawable.ic_menu_directions, Pantalla.REPARTIDORES),
    OpcionMenu("Historial", android.R.drawable.ic_menu_recent_history, Pantalla.HISTORIAL),
    OpcionMenu("Cerrar sesión", android.R.drawable.ic_lock_power_off, null)
)

val opcionesCliente = listOf(
    OpcionMenu("Inicio", android.R.drawable.ic_menu_view, Pantalla.INICIO),
    OpcionMenu("Mis pedidos", android.R.drawable.ic_menu_edit, Pantalla.PEDIDOS),
    OpcionMenu("Promociones", android.R.drawable.ic_menu_my_calendar, Pantalla.PROMOCIONES),
    OpcionMenu("Cerrar sesión", android.R.drawable.ic_lock_power_off, null)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BarraSuperior(
    titulo: String,
    opciones: List<OpcionMenu>,
    alElegir: (Pantalla) -> Unit,
    alCerrarSesion: () -> Unit
) {
    var menuAbierto by remember { mutableStateOf(false) }

    TopAppBar(
        title = { Text(titulo) },
        actions = {
            Box {
                IconButton(onClick = { menuAbierto = true }) {
                    Icon(
                        painter = painterResource(android.R.drawable.ic_menu_more),
                        contentDescription = "Abrir menú"
                    )
                }
                DropdownMenu(expanded = menuAbierto, onDismissRequest = { menuAbierto = false }) {
                    for (opcion in opciones) {
                        DropdownMenuItem(
                            text = { Text(opcion.texto) },
                            leadingIcon = {
                                Icon(painter = painterResource(opcion.icono), contentDescription = null)
                            },
                            onClick = {
                                menuAbierto = false
                                val destino = opcion.destino
                                if (destino == null) alCerrarSesion() else alElegir(destino)
                            }
                        )
                    }
                }
            }
        }
    )
}
