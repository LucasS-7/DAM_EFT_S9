# Luigi's Pizza - EFT

App Android de gestión de una pizzería, hecha con Kotlin, Jetpack Compose y Material 3.



Cómo ejecutarla

1. Abrir Android Studio y elegir File > Open.
2. Seleccionar la carpeta `PizzeriaApp` (la que tiene `settings.gradle.kts`).
3. Esperar a que termine la sincronización de Gradle.
4. Elegir un emulador con Android 12 (API 31) o superior y presionar Run.
5. Aceptar el permiso de notificaciones cuando la app lo pida.

Para generar el APK: Build > Build Bundle(s) / APK(s) > Build APK(s). El archivo queda en `app/build/outputs/apk/debug/app-debug.apk`.



## Usuarios de prueba

|Rol|Correo|Contraseña|
|-|-|-|
|Personal|admin@luigis.cl|Luigi2026|
|Cliente|alex.munoz@gmail.com|Alex2026|
|Cliente|leticia.vidal@outlook.com|Leticia2026|

## Qué incluye

* Inicio de sesión con correo y contraseña. Las contraseñas se guardan con hash SHA-256 y sal. Después de 3 intentos fallidos la cuenta se bloquea 30 segundos.
* Recuperación de contraseña: se pide un código de 6 números que llega como notificación y vale 5 minutos.
* Dos tipos de usuario. El personal administra todo. El cliente solo ve sus pedidos, el historial de cada uno y las promociones.
* Pedidos: crear, ver, editar y eliminar (con confirmación). Se elige pizza, tamaño, ingredientes extra, dirección y preferencias de entrega. Tiene búsqueda, filtro por estado y orden.
* Clientes: crear, ver, editar y eliminar (con confirmación). Tiene búsqueda y orden.
* Repartidores: se asignan a un pedido y se ve en tiempo real si están disponibles o entregando.
* Historial de actividades de cada pedido y del sistema.
* Notificaciones automáticas con un servicio en primer plano: pedido en camino, pedido por llegar, pedido entregado, recordatorio de pedido en preparación y promociones.
* Animaciones Fade In y Fade Out al cambiar de pantalla, menú desplegable con íconos e indicador de progreso.



## Cómo probar el flujo

1. Entrar como personal (admin@luigis.cl).
2. Menú > Pedidos > Nuevo pedido. Guardar.
3. En el pedido nuevo: Asignar repartidor y luego Despachar. Llegan las notificaciones y a los 20 segundos el pedido queda entregado.
4. Cerrar sesión y entrar como cliente (alex.munoz@gmail.com) para ver el estado de sus pedidos.
5. En el login, probar "¿Olvidaste tu contraseña?".



## Estructura

* `model`: clases de datos.
* `data`: repositorios (los datos viven en memoria y se reinician al cerrar la app).
* `viewmodel`: `AppViewModel` con LiveData.
* `view`: pantallas con Compose.
* `util`: validaciones, seguridad, precios y notificaciones.
* `SeguimientoService`: servicio de notificaciones.

## Pruebas

Las pruebas unitarias están en `app/src/test`. Para correrlas: clic derecho en la carpeta `test` > Run Tests.

