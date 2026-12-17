# Guía del proyecto: dónde está cada cosa

Explicación básica y general. Todo el código está en:

```
app/src/main/java/com/example/zarorvecinos/
```

## La idea general (MVVM)

```
Pantalla (ui)  →  ViewModel  →  Repository  →  Servidor (Retrofit)
   se ve           lógica         decide de dónde        + copia local (Room)
                  y estado        salen los datos
```

1. El usuario toca algo en una **pantalla**.
2. La pantalla le avisa al **ViewModel**.
3. El ViewModel le pide el trabajo al **Repository**.
4. El Repository habla con el **servidor** (y guarda una copia en el celular con **Room**).
5. El resultado vuelve al ViewModel, que actualiza el estado y la pantalla se redibuja sola.

> **Si cambiaste solo el front, casi todo tu trabajo está en la carpeta `ui/`** (y `external/WeatherBannerCard.kt`). El resto es la lógica y no debería tocarse.

## Carpetas

| Carpeta | Qué hay | Notas |
|---|---|---|
| `MainActivity.kt` | Punto de entrada. Si no hay sesión muestra el Login; si hay, muestra la app. | |
| `ui/ZarorApp.kt` | Estructura principal: barra superior, menú inferior, mensajes. | Aquí se arma la app una vez logueado. |
| `ui/theme/Color.kt`, `Type.kt`, `Theme.kt` | **Colores, tipografía (Poppins) y tema.** | Para cambiar el look global. |
| `ui/theme/screens/` | **Una pantalla por archivo** (ver tabla abajo). | |
| `ui/theme/components/` | Piezas reutilizables: campos de formulario, insignias, animaciones, formato de moneda, selector de reserva, vista de foto. | |
| `navigation/ZarorNavHost.kt` | Decide qué pantalla mostrar según la sección elegida. | No usa NavController; usa un estado `seccion`. |
| `viewmodel/` | `LoginViewModel` (login/sesión), `ZarorViewModel` (todo lo demás), `ZarorUiState` (el "estado" de la pantalla). | La lógica de la app. |
| `repository/` | Intermediarios entre ViewModel, servidor y base local. `AuthRepository`, `ReservaRepository`, `FinanzasRepository`, `BorradorRepository`, `ZarorRepository` (los une). | |
| `network/` | `BackendApiService` (lista de endpoints) y `BackendRetrofitClient` (**la URL del servidor**). | Aquí se cambia la IP. |
| `local/` | **Room**: base de datos del celular. Entities (tablas) y DAOs (consultas). | Guarda copia de reservas, movimientos y borradores. |
| `model/` | Clases de datos: `Reserva`, `Movimiento`, `Usuario`, `Borrador`, `Formulario`. | |
| `validation/Validacion.kt` | Reglas de los formularios (campos vacíos, formatos, etc.). | |
| `external/` | Clima desde la API Open-Meteo (Retrofit, ViewModel y la tarjeta `WeatherBannerCard`). | |
| `native/` | `FotoManager` (cámara) y `NotificacionesManager` (notificaciones). | |

## Las pantallas (`ui/theme/screens/`)

| Archivo | Qué es |
|---|---|
| `LoginScreen` | Ingreso con correo y contraseña. |
| `InicioScreen` | Pantalla de inicio: resumen, clima y accesos rápidos. |
| `ArriendosScreen` | Lista de reservas; según el perfil, botones de editar/cancelar/aprobar/rechazar/eliminar. |
| `NuevaReservaScreen` | Formulario para pedir o editar una reserva. |
| `CalendarioScreen` | Calendario y horarios ocupados del día elegido. |
| `FinanzasScreen` | Lista de ingresos/gastos y saldo. |
| `NuevoMovimientoScreen` | Formulario para crear/editar un ingreso o gasto (solo Tesorería). |
| `BorradoresScreen` | Formularios a medias guardados en el celular. |
| `FormularioScreen` | Base común de los formularios. |

## Otros archivos importantes (fuera del código)

| Archivo | Para qué |
|---|---|
| `app/build.gradle.kts` | Configuración de la app: versión, dependencias, firma del APK. |
| `gradle/libs.versions.toml` | Versiones de las librerías. |
| `app/src/main/AndroidManifest.xml` | Permisos (internet, notificaciones, cámara) y actividad principal. |
| `app/src/main/res/` | Recursos: íconos, fuentes Poppins (`font/`), textos (`values/strings.xml`). |
| `app/src/test/` | Pruebas unitarias. |
| `app/zaror-vecinos.jks` | Llave para firmar el APK. |
| `app/release/app-release.apk` | APK firmado ya generado (de la entrega anterior). |
| `local.properties` | Ruta de tu Android SDK (la crea Android Studio; no se sube a git). |
| `app_extracted/` | Copia extraída de la app, sobrante. Se puede ignorar. |

## Cómo funcionan las cosas importantes

**Login.** `LoginScreen` → `LoginViewModel` → `AuthRepository` → `POST /api/usuarios/login`. El servidor devuelve el usuario con su rol (`VECINO`, `DIRECTIVA`, `TESORERIA`). Su id se guarda en `SesionActual` y se manda en el header `X-Usuario-Id` en cada petición.

**Permisos por perfil.** La app esconde/muestra botones según el rol (ver `ZarorNavHost.kt`), pero el **backend vuelve a validar**; si pides algo que no puedes, responde 403.

**Reservas.** Estados: *Solicitada → Aprobada / Rechazada / Cancelada*. El servidor rechaza (409) horarios que se cruzan. Cuando la directiva aprueba o rechaza, el vecino recibe una notificación (`avisarCambios` en `ZarorViewModel`).

**Formularios y borradores.** Al escribir en un formulario nuevo, `ZarorViewModel` lo guarda solo en Room (tabla `borradores`). Se puede retomar desde la pantalla Borradores o descartar.

**Sincronización.** Al entrar y al cambiar de sección, `sincronizar()` descarga todo del servidor y lo copia a Room.

**Clima.** `external/` llama a Open-Meteo (sin API key) y `WeatherBannerCard` lo muestra en Inicio.

**Cámara.** `FotoManager` abre la cámara para sacar la foto del comprobante; se guarda vía `FileProvider` (configurado en el manifest).

## El backend (proyecto aparte)

Carpeta: `C:\Users\sebas\StudioProjects\ultima-entrega-backend\backend`

- Spring Boot + MySQL, se levanta con Docker (`docker compose up --build -d`).
- Código en `src/main/java/...` (controllers = endpoints, repositories/entities = base de datos).
- Su propio `README.md` lista todos los endpoints.

## Problemas comunes

| Síntoma | Causa probable | Solución |
|---|---|---|
| Login dice error de conexión | Backend apagado | `docker compose up -d` en la carpeta del backend |
| Nada conecta aunque el backend esté arriba | Otro programa usa el puerto 8080 | Cerrarlo y reiniciar el backend |
| Funciona en emulador pero no en celular físico | IP incorrecta | Cambiar la IP en `BackendRetrofitClient.kt` |
| Gradle falla al sincronizar | Falta JDK o internet | En Android Studio: Settings > Build > Gradle > Gradle JDK = *jbr* (el de Android Studio) |
| La app muestra datos viejos | Copia local de Room | Desinstalar la app del emulador y volver a correr |
