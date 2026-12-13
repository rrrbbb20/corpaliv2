# CORPALIV · Alba Lab — App Android

Aplicación móvil de la plataforma **CORPALIV / Alba Lab**, en **Kotlin + Jetpack Compose** (minSdk 26, target 35, compileSdk 36).

**Stack:** Kotlin 2.0.21 · Compose · Retrofit 2.11 + Gson · Android Gradle Plugin 8.12.3.

### Estructura del proyecto

```
app-movil/
├── app/src/main/java/cl/corpaliv/albalab/
│   ├── data/
│   │   ├── model/      # Contenido, Solicitud, Usuario
│   │   ├── local/      # Sesion (token y foto en SharedPreferences)
│   │   └── remote/     # ApiService, RetrofitInstance, ApiExterna
│   ├── repository/     # Contenidos, Solicitudes, Auth
│   ├── viewmodel/      # Contenidos, Solicitud, Auth, Gestión
│   ├── ui/             # AppCorpaliv, pantallas, componentes y tema
│   └── util/           # Validaciones e imágenes
└── gradle/             # Catálogo de versiones
```

---

## 1. Nombre del proyecto

**CORPALIV · Alba Lab** — plataforma de vinculación entre la fundación, las empresas y las personas que quieren colaborar.

## 2. Integrantes

- Mateo Nogueira
- Rodrigo Baez

## 3. Funcionalidades

| Pantalla | Qué hace |
|---|---|
| **Inicio** | Próximo feriado en Chile (API externa), indicadores de impacto, historia y accesos rápidos. |
| **Explorar** | Catálogo real de programas y productos del backend, con búsqueda. |
| **Colaborar** | Formulario público de solicitud; entrega un **código de seguimiento** y permite consultar el estado. |
| **Registro** | Crea una cuenta nueva; el servidor la asigna siempre como `COLABORADOR`. |
| **Login** | Inicia sesión con JWT y recupera el perfil con `/api/auth/me`. |
| **Perfil** | Datos de la cuenta, rol, foto desde cámara o galería y cierre de sesión. |
| **Mis solicitudes** | Usuario autenticado: lista las solicitudes hechas con su email y permite **cancelarlas** mientras no haya sido contactado. |
| **Gestión** | Solo `GESTOR`/`ADMIN`: lista, filtro por estado, resumen, cambio de estado e historial. |

La pestaña **Gestión** se oculta a los colaboradores y el backend también rechaza sus peticiones.

## 4. Endpoints utilizados

### API externa

| API | Endpoint | Uso |
|---|---|---|
| Nager.Date | `GET https://date.nager.at/api/v3/NextPublicHolidays/CL` | Próximo feriado en Chile |

### Backend (vía gateway `http://10.0.2.2:9090`)

| Método | Endpoint | Uso |
|---|---|---|
| `GET` | `/api/programas`, `/api/productos`, `/api/historias`, `/api/indicadores` | Catálogo |
| `GET` | `/api/tipos-colaboracion` | Tipos del formulario |
| `POST` | `/api/solicitudes` | Crear solicitud |
| `GET` | `/api/solicitudes/seguimiento/{codigo}` | Seguimiento por código |
| `GET` | `/api/solicitudes/mias` | Solicitudes del usuario autenticado |
| `PATCH` | `/api/solicitudes/{id}/cancelar` | Cancelar una solicitud propia |
| `POST` | `/api/auth/login` | Iniciar sesión |
| `POST` | `/api/auth/registro` | Crear cuenta |
| `GET` | `/api/auth/me` | Recuperar perfil con el token |
| `GET` | `/api/solicitudes` (`?estado=`) | Listar solicitudes (`GESTOR`/`ADMIN`) |
| `GET` | `/api/solicitudes/resumen` | Totales por estado |
| `PATCH` | `/api/solicitudes/{id}/estado` | Cambiar estado |
| `GET` | `/api/solicitudes/{id}/historial` | Historial de cambios |

Las rutas privadas envían `Authorization: Bearer <token>`.

## 5. Pasos para ejecutar

### Requisitos

- Android Studio con JDK 17 o 21.
- SDK Android API 36.
- Emulador o teléfono con Android 8.0 (API 26) o superior.
- Backend encendido.

### 1. Levantar el backend

```powershell
cd corpaliv2\backend
docker compose up -d --build
curl.exe http://localhost:9090/actuator/health
```

Debe responder `{"status":"UP"}`.

### 2. Abrir la app

1. En Android Studio: **File > Open** y elegir la carpeta `app-movil`.
2. Esperar **Gradle Sync**.
3. Elegir un emulador o teléfono API 26+ y ejecutar.

### 3. URL del backend

`RetrofitInstance` usa `http://10.0.2.2:9090` (el PC visto desde el emulador).

| Escenario | Acción |
|---|---|
| Emulador | Funciona tal cual |
| Teléfono por USB | Cambiar a `http://127.0.0.1:9090` y ejecutar `adb reverse tcp:9090 tcp:9090` |
| Teléfono por Wi-Fi | Cambiar por `http://IP_DEL_PC:9090` y abrir el puerto en el firewall |

El HTTP en claro se permite solo en debug (`app/src/debug/AndroidManifest.xml`).

### 4. Credenciales de prueba

| Rol | Correo | Contraseña |
|---|---|---|
| ADMIN | `admin@corpaliv.cl` | `Admin123!` |
| GESTOR | `gestor@corpaliv.cl` | `Gestor123!` |

### 5. Ejecutar las pruebas

Las pruebas son **unitarias JVM**: no necesitan emulador ni el backend encendido.

**Requisitos**

- JDK 17 (el que incluye Android Studio sirve).
- SDK Android API 36 (Android Studio lo instala al abrir el proyecto).

Desde la carpeta `app-movil`:

```powershell
# Ejecuta todas las pruebas unitarias
.\gradlew.bat testDebugUnitTest

# Ejecuta las pruebas y genera el reporte de cobertura
.\gradlew.bat jacocoTestReport
```

La primera ejecución descarga dependencias y puede tardar unos minutos.

**Resultados**

| Qué | Dónde verlo |
|---|---|
| Resultado de las pruebas | `app/build/reports/tests/testDebugUnitTest/index.html` |
| Cobertura de código | `app/build/reports/jacoco/jacocoTestReport/html/index.html` |

Si `testDebugUnitTest` termina en `BUILD SUCCESSFUL`, todas las pruebas pasaron. El reporte de cobertura solo se genera cuando las pruebas terminan correctamente.

Desde Android Studio también puedes ejecutar `app/src/test` con clic derecho → **Run 'Tests in ...'**.

Para generar el APK de debug:

```powershell
.\gradlew.bat assembleDebug
```

Salida: `app/build/outputs/apk/debug/app-debug.apk`.
