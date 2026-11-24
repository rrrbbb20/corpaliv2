# CORPALIV · Alba Lab

Aplicación de vinculación social: difunde programas, productos e historias de CORPALIV y permite enviar solicitudes de colaboración, hacerles seguimiento y gestionarlas.

**Stack:** Spring Boot + MySQL (backend de microservicios) · Retrofit (red) · Kotlin + Jetpack Compose (app Android).

---

## 1. Nombre del proyecto

**CORPALIV · Alba Lab** — plataforma de vinculación entre la fundación, las empresas y las personas que quieren colaborar.

## 2. Integrantes

- Mateo Nogueira
- Rodrigo Baez

## 3. Funcionalidades

- **Inicio:** feriado próximo en Chile, indicadores de impacto, historias y accesos rápidos.
- **Explorar:** catálogo de programas, productos, historias e indicadores del backend.
- **Colaborar:** formulario público de solicitud de colaboración; al enviar entrega un **código de seguimiento** y permite consultar el estado.
- **Registro y login:** cuentas con JWT. Las cuentas nuevas se crean con rol `COLABORADOR`.
- **Perfil:** datos de la cuenta, foto desde cámara o galería y cierre de sesión.
- **Mis solicitudes:** el usuario autenticado ve las solicitudes hechas con su email y puede cancelarlas mientras no haya sido contactado.
- **Gestión (solo `GESTOR` / `ADMIN`):** lista de solicitudes, filtro por estado, resumen por estado, cambio de estado e historial de cambios.

## 4. Endpoints utilizados

Todo el tráfico de la app pasa por el **API Gateway** en `http://localhost:9090`.

### API externa

| API | Endpoint | Uso |
|---|---|---|
| Nager.Date | `GET https://date.nager.at/api/v3/NextPublicHolidays/CL` | Próximo feriado en Chile |

### Microservicios (vía gateway)

| Microservicio | Endpoint | Uso |
|---|---|---|
| `ms-admin` | `POST /api/auth/login` | Iniciar sesión |
| `ms-admin` | `POST /api/auth/registro` | Crear cuenta de colaborador |
| `ms-admin` | `GET /api/auth/me` | Recuperar el perfil con el token |
| `ms-contenidos` | `GET /api/programas` | Catálogo de programas |
| `ms-contenidos` | `GET /api/productos` | Catálogo de productos |
| `ms-contenidos` | `GET /api/historias` | Historias de impacto |
| `ms-contenidos` | `GET /api/indicadores` | Indicadores de impacto |
| `ms-vinculacion` | `GET /api/tipos-colaboracion` | Tipos de colaboración del formulario |
| `ms-vinculacion` | `POST /api/solicitudes` | Crear solicitud (público) |
| `ms-vinculacion` | `GET /api/solicitudes/seguimiento/{codigo}` | Seguimiento por código (público) |
| `ms-vinculacion` | `GET /api/solicitudes/mias` | Solicitudes del usuario autenticado |
| `ms-vinculacion` | `PATCH /api/solicitudes/{id}/cancelar` | Cancelar una solicitud propia |
| `ms-vinculacion` | `GET /api/solicitudes` | Listar solicitudes (`GESTOR` / `ADMIN`) |
| `ms-vinculacion` | `GET /api/solicitudes/resumen` | Totales por estado (`GESTOR` / `ADMIN`) |
| `ms-vinculacion` | `PATCH /api/solicitudes/{id}/estado` | Cambiar estado (`GESTOR` / `ADMIN`) |
| `ms-vinculacion` | `GET /api/solicitudes/{id}/historial` | Historial de cambios (`GESTOR` / `ADMIN`) |

Los endpoints privados requieren el header `Authorization: Bearer <token>`.

## 5. Pasos para ejecutar

### Requisitos

- Docker Desktop
- JDK 17 (solo si compilas el backend fuera de Docker)
- Android Studio con un emulador (API 26 o superior)

### Backend

```bash
cd backend
docker compose up -d --build
```

Espera unos 60 segundos y verifica:

```bash
curl http://localhost:9090/api/programas
```

### App Android

1. Abre la carpeta `app-movil` en Android Studio y espera el **Gradle Sync**.
2. Ejecuta la app en el emulador. La app apunta a `http://10.0.2.2:9090` (el PC visto desde el emulador).
3. Para un teléfono físico, conecta por USB y ejecuta:

```bash
adb reverse tcp:9090 tcp:9090
```

### Credenciales de prueba

| Rol | Correo | Contraseña |
|---|---|---|
| ADMIN | `admin@corpaliv.cl` | `Admin123!` |
| GESTOR | `gestor@corpaliv.cl` | `Gestor123!` |

El registro público crea siempre usuarios `COLABORADOR`.
