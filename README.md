# Zaror Vecinos

## 1. Nombre del proyecto

**Zaror Vecinos**: aplicación Android para gestionar el arriendo de la sede vecinal y registrar los movimientos financieros (ficticios) de la Junta de Vecinos de la población Zaror.

## 2. Integrantes

| Nombre | Usuario GitHub |
|---|---|
| _(completar)_ | _(completar)_ |
| _(completar)_ | _(completar)_ |

## 3. Funcionalidades

- **Inicio de sesión por perfil:** el usuario y su contraseña se validan en el servidor (cifrada con BCrypt), y hay cierre de sesión. Cada perfil ve y puede hacer cosas distintas:

| Perfil | Qué puede hacer |
|---|---|
| Vecino/a | Solicitar la sede vecinal, editar o cancelar sus solicitudes y consultar las finanzas. |
| Directiva | Aprobar, rechazar o eliminar solicitudes, y consultar las finanzas. |
| Tesorería | Registrar, editar y eliminar ingresos y gastos. |

  El backend vuelve a validar cada permiso.

- **Reservas de la sede vecinal (CRUD):** cada solicitud parte como *Solicitada* y la directiva la deja *Aprobada* o *Rechazada*; el vecino también puede *Cancelarla*. El servidor rechaza los horarios que se cruzan con otra reserva vigente.
- **Calendario:** se usa el `DatePicker` de Material 3. Al elegir un día se muestran los horarios ocupados de la sede.
- **Finanzas (CRUD):** ingresos y gastos, con el resumen de ingresos, gastos y saldo, que todos los perfiles pueden consultar.
- **Aviso al vecino:** cuando su reserva es aprobada o rechazada, recibe una notificación.
- **Borradores:** los formularios nuevos se guardan automáticamente en el dispositivo (Room) y se pueden retomar o descartar.
- **Sincronización:** los datos se envían al microservicio y se descargan al entrar y al cambiar de sección. Room guarda una copia local de los últimos datos recibidos.
- **Clima del sector:** la pantalla de inicio muestra la temperatura y el viento actuales, consumidos desde la API externa Open-Meteo con Retrofit.
- **Recursos nativos:** foto como comprobante (cámara) y notificaciones locales.
- **Validaciones** de formularios y de login, con mensajes de error en pantalla.

**Tecnologías:** Kotlin + Jetpack Compose (MVVM), Room, Retrofit + Gson; consume el microservicio REST (Spring Boot + MySQL) del repositorio `zaror-vecinos-backend`.

## 4. Endpoints utilizados

### Microservicio propio (repositorio `zaror-vecinos-backend`)

El backend está en un repositorio separado, donde se documentan todos sus endpoints. URL base desde el emulador: `http://10.0.2.2:8080/`. Todas las peticiones, salvo el login, llevan el header `X-Usuario-Id`.

### API externa

| Método | Endpoint | Descripción |
|---|---|---|
| GET | `https://api.open-meteo.com/v1/forecast?latitude=-33.4489&longitude=-70.6693&current=temperature_2m,wind_speed_10m` | Clima actual de Santiago (Open-Meteo, sin API key). |

## 5. Pasos para ejecutar

### Requisitos

- Backend en ejecución (ver `zaror-vecinos-backend`)
- Android Studio con un emulador Android (API 24 o superior)

### 1) Levantar el microservicio y la base de datos

Clonar el repositorio `zaror-vecinos-backend` y seguir su README (`docker compose up --build -d`). Queda en `http://localhost:8080` con los usuarios de prueba (`vecino@zaror.test`, `directiva@zaror.test`, `tesoreria@zaror.test`; contraseña `zaror2026`).

### 2) Ejecutar la app

1. Abrir la carpeta raíz de este repositorio en Android Studio y esperar la sincronización de Gradle.
2. Ejecutar la configuración `app` en un emulador.
3. Iniciar sesión con alguno de los usuarios de prueba.

> En un teléfono físico, cambiar `BASE_URL` en `app/src/main/java/com/example/zarorvecinos/network/BackendRetrofitClient.kt` por la IP local del computador que ejecuta el backend (por ejemplo `http://192.168.1.10:8080/`). El teléfono y el computador deben estar en la misma red.

### 3) Pruebas unitarias

```bash
./gradlew testDebugUnitTest createDebugUnitTestCoverageReport
```

Hay 86 pruebas (JUnit, MockK y kotlinx-coroutines-test) sobre los ViewModel, los Repository y las validaciones. Cobertura de líneas: ViewModel 97,8 %, Repository 95,2 %, Validación 100 %.

El reporte queda en `app/build/reports/coverage/test/debug/index.html`.

### 4) APK firmado

```bash
./gradlew assembleRelease
```

El APK queda en `app/build/outputs/apk/release/app-release.apk`. La copia entregada está en `app/release/app-release.apk`.

## 6. APK firmado y llave (.jks)

- **Llave:** `app/zaror-vecinos.jks`, alias `zaror`. Clave del almacén y de la llave: `ZarorVecinos2026`.
- **Configuración:** bloque `signingConfigs` en `app/build.gradle.kts`.
- **APK firmado:** `app/release/app-release.apk`.

Verificación de la firma (`apksigner verify --print-certs app/release/app-release.apk`):

```
Verified using v2 scheme (APK Signature Scheme v2): true
Number of signers: 1
V2 Signer: certificate DN: CN=Zaror Vecinos, OU=Desarrollo, O=Zaror Vecinos, L=Santiago, C=CL
V2 Signer: certificate SHA-256 digest: 7b6cf518bda387fd5166e02cf77e5c1fd5bf91d6277117478986098cee438ebd
```

_(Agregar aquí las capturas de pantalla del APK firmado y del archivo .jks.)_
