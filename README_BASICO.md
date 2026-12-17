# Zaror Vecinos (versión simple del README)

App Android (Kotlin + Jetpack Compose) para la Junta de Vecinos de la población Zaror.
Sirve para **arrendar la sede vecinal** y **llevar ingresos y gastos** (ficticios).

La app **no funciona sola**: necesita un **backend** (servidor) que guarda los datos.
Son dos proyectos separados:

| Proyecto | Carpeta | Para qué sirve |
|---|---|---|
| App Android (esta) | `C:\Users\sebas\StudioProjects\ultima-entrega-work` | Lo que se ve en el teléfono/emulador |
| Backend (Spring Boot + MySQL) | `C:\Users\sebas\StudioProjects\ultima-entrega-backend\backend` | Guarda usuarios, reservas y movimientos |

## Qué hace la app

- **Login** con 3 perfiles (cada uno puede hacer cosas distintas).
- **Reservas** de la sede: pedir, editar, cancelar, aprobar o rechazar.
- **Calendario** con los horarios ocupados.
- **Finanzas**: ingresos, gastos y saldo.
- **Borradores**: si dejas un formulario a medias, se guarda solo.
- **Clima** en la pantalla de inicio (API externa Open-Meteo).
- **Cámara** (foto de comprobante) y **notificaciones** (cuando te aprueban/rechazan una reserva).

### Usuarios de prueba (contraseña de todos: `zaror2026`)

| Perfil | Correo | Puede |
|---|---|---|
| Vecino/a | `vecino@zaror.test` | Pedir/editar/cancelar reservas, ver finanzas |
| Directiva | `directiva@zaror.test` | Aprobar/rechazar/eliminar reservas, ver finanzas |
| Tesorería | `tesoreria@zaror.test` | Crear/editar/eliminar ingresos y gastos |

## Cómo correrlo (resumen)

Necesitas: **Docker Desktop** y **Android Studio** (con un emulador).

1. **Levantar el backend** (abrir Docker Desktop primero):
   ```powershell
   cd C:\Users\sebas\StudioProjects\ultima-entrega-backend\backend
   docker compose up --build -d
   ```
   Queda en `http://localhost:8080`. La primera vez tarda unos minutos.
2. **Abrir la app** en Android Studio: `File > Open` → carpeta `ultima-entrega-work`. Esperar que Gradle termine de sincronizar.
3. **Elegir el emulador** (arriba, ej. `Medium_Phone`) y presionar ▶ **Run 'app'**.
4. Entrar con alguno de los usuarios de prueba.

> ⚠️ **El puerto 8080 debe estar libre.** Si tienes otro programa usando el 8080 (por ejemplo un servidor de modelos de IA local), el backend no podrá arrancar bien o la app hablará con el programa equivocado. Ciérralo antes de levantar el backend.

Para apagar el backend: `docker compose down` (los datos se mantienen).

### Probar en un teléfono físico

Cambiar la IP en `app/src/main/java/com/example/zarorvecinos/network/BackendRetrofitClient.kt`
(la que está después de `else`) por la IP de tu PC (`ipconfig` → IPv4). El PC y el teléfono deben estar en la misma red WiFi.
El emulador usa `10.0.2.2`, que es su forma de decir "el localhost de mi PC".

## Pruebas unitarias

```powershell
.\gradlew testDebugUnitTest
```

## Generar el APK firmado

```powershell
.\gradlew assembleRelease
```
Queda en `app/build/outputs/apk/release/app-release.apk`. La llave de firma es `app/zaror-vecinos.jks` (alias `zaror`, clave `ZarorVecinos2026`).

## Tecnologías

Kotlin · Jetpack Compose (Material 3) · MVVM · Room (base de datos local) · Retrofit + Gson (llamadas al servidor) · Notificaciones y cámara nativas.

Más detalle de dónde está cada cosa: ver `GUIA_DEL_PROYECTO.md`.
