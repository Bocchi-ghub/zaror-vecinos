# Instrucciones para correr todo en el notebook (paso a paso)

Probado en el PC el 17-12-2026: con esto el login con `vecino@zaror.test` funcionó.

La app necesita **2 cosas corriendo**: el **backend** (en Docker) y la **app** (en el emulador de Android Studio).
**Siempre se levanta primero el backend.**

---

## 0. Qué llevar al notebook

Copiar estas dos carpetas (pendrive, OneDrive, etc.):

| Carpeta | Contenido |
|---|---|
| `C:\Users\sebas\StudioProjects\ultima-entrega-work` | La app (con el front nuevo) |
| `C:\Users\sebas\StudioProjects\ultima-entrega-backend\backend` | El backend |

Opcional: no hace falta copiar `build/`, `.gradle/`, `.kotlin/`, `.idea/` ni `app_extracted/`; se regeneran o sobran.

## 1. Instalar lo necesario (solo una vez)

1. **Docker Desktop** → https://www.docker.com/products/docker-desktop/ (reiniciar el notebook si lo pide; si pide WSL2, aceptar).
2. **Android Studio** → https://developer.android.com/studio
   - Al abrirlo por primera vez, dejar que instale el **Android SDK** (siguiente, siguiente).
3. **Internet** durante la primera vez (Gradle y Docker descargan bastante).

> No necesitas instalar Java ni MySQL: el backend corre dentro de Docker y Android Studio trae su propio JDK.

## 2. Levantar el backend

1. Abrir **Docker Desktop** y esperar a que diga "Engine running" (ícono verde, abajo a la izquierda).
2. Abrir PowerShell y ejecutar:
   ```powershell
   cd RUTA\DEL\BACKEND
   docker compose up --build -d
   ```
   (reemplazar `RUTA\DEL\BACKEND` por donde pegaste la carpeta `backend`). La primera vez tarda unos minutos.
3. **Verificar** que quedó arriba (esperar ~20 segundos después del paso anterior):
   ```powershell
   docker ps
   ```
   Deben aparecer **2 contenedores**: `zaror-eft-db-1` (healthy) y `zaror-eft-backend-1` (Up). Si `backend-1` no aparece, ver "Problemas" abajo.
4. **Probar el login** (opcional pero recomendado):
   ```powershell
   curl.exe -X POST http://localhost:8080/api/usuarios/login -H "Content-Type: application/json" -d "{\"email\":\"vecino@zaror.test\",\"password\":\"zaror2026\"}"
   ```
   Debe responder algo como `{"id":1,"nombre":"Vecina Demo",...,"rol":"VECINO"}`.

> ⚠️ El puerto **8080** tiene que estar libre. Si tienes otro programa usándolo (ej. un servidor de IA local), ciérralo antes.

## 3. Abrir la app en Android Studio

1. `File > Open` → elegir la carpeta `ultima-entrega-work` (la que tiene `settings.gradle.kts`).
2. Esperar a que termine **Gradle Sync** (barra de progreso abajo; la primera vez puede tardar varios minutos).
   - Si pregunta por confiar en el proyecto: **Trust Project**.
   - Si falla pidiendo un JDK: `File > Settings > Build, Execution, Deployment > Build Tools > Gradle` → **Gradle JDK** = `jbr-21` (o el que traiga Android Studio) → Apply → sincronizar de nuevo.
   - El archivo `local.properties` (ruta del SDK) lo regenera Android Studio solo; si hay uno con la ruta del otro PC, bórralo y re-sincroniza.

## 4. Crear/elegir el emulador

1. `Tools > Device Manager`.
2. Si no hay ninguno: **Create Device** → *Pixel / Medium Phone* → una imagen del sistema reciente (API 34 o superior; descargarla si hace falta) → Finish.
3. Elegirlo en la barra superior (al lado del botón verde).

## 5. Ejecutar

1. Presionar ▶ **Run 'app'**.
2. Cuando abra la app, iniciar sesión (contraseña de todos: `zaror2026`):

| Perfil | Correo |
|---|---|
| Vecino/a | `vecino@zaror.test` |
| Directiva | `directiva@zaror.test` |
| Tesorería | `tesoreria@zaror.test` |

La app detecta el emulador y se conecta sola a `http://10.0.2.2:8080` (el "localhost" del notebook). **No hay que cambiar nada.**

---

## Problemas y soluciones

| Síntoma | Solución |
|---|---|
| App dice *"No se pudo conectar con el servidor"* | El backend no está arriba. Correr `docker ps`: si no aparece `zaror-eft-backend-1`, ver siguiente fila. Si aparece, revisar que nada más use el puerto 8080. |
| `zaror-eft-backend-1` no aparece o se cae | Ver el motivo: `docker logs zaror-eft-backend-1 --tail 40`. |
| En los logs sale `Unknown database 'zaror_vecinos'` | Crear la base y reiniciar:<br>`docker exec zaror-eft-db-1 mysql -uroot -proot -e "CREATE DATABASE IF NOT EXISTS zaror_vecinos;"`<br>`docker compose up -d` (esto pasa solo si el volumen de MySQL es de una versión antigua; en un notebook limpio no debería ocurrir). |
| Aparece el aviso *"orphan containers"* | Es inofensivo. |
| Error de Docker "daemon is not running" / "pipe ... not found" | Docker Desktop no está abierto. Abrirlo y esperar a que esté verde. |
| Gradle falla descargando algo | Revisar internet y reintentar sincronizar (`File > Sync Project with Gradle Files`). El proyecto puede intentar descargar un JDK automáticamente (configuración `foojay`); necesita internet. |
| La app muestra datos viejos o raros | Desinstalar la app del emulador (mantener presionado el ícono > Desinstalar) y volver a ▶ Run. |
| Quiero empezar con la base de datos limpia | `docker compose down -v` (⚠️ borra todos los datos) y luego `docker compose up --build -d`. |

## Si quieres probar en un teléfono real (en vez del emulador)

1. Notebook y teléfono en la **misma red WiFi**.
2. Ver la IP del notebook: `ipconfig` → "Dirección IPv4".
3. En `app/src/main/java/com/example/zarorvecinos/network/BackendRetrofitClient.kt` cambiar la IP de la línea `BASE_URL` (la que está después del `else`, hoy `192.168.1.90`) por la del notebook.
4. Permitir el puerto 8080 en el Firewall de Windows si no conecta.
5. Activar *Depuración USB* en el teléfono, conectarlo y elegirlo en Android Studio.

## Apagar todo al terminar

```powershell
cd RUTA\DEL\BACKEND
docker compose down
```
(los datos se mantienen para la próxima vez).

## Checklist rápido (para el día de la presentación)

- [ ] Docker Desktop abierto y verde
- [ ] `docker compose up --build -d` en la carpeta del backend
- [ ] `docker ps` muestra db y backend
- [ ] Nada más usando el puerto 8080
- [ ] Android Studio con `ultima-entrega-work` sincronizado
- [ ] Emulador elegido → ▶ Run
- [ ] Login con `vecino@zaror.test` / `zaror2026`

> Tip: haz todo esto **con anticipación** (la noche anterior si puedes) para que las descargas grandes ya estén hechas.
