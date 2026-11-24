# CORPALIV · Alba Lab — Backend

Backend de microservicios de la plataforma **CORPALIV / Alba Lab**: autenticación con JWT, catálogo de contenidos, solicitudes de colaboración y gestión de estados.

**Stack:** Java 17 · Spring Boot 3.5.3 · Spring Cloud Gateway · MySQL 8.4 · Docker.

### Estructura del proyecto

```
backend/
├── api-gateway/       # Rutas, JWT y CORS (puerto 9090)
├── ms-admin/          # Usuarios y autenticación (puerto 9091)
├── ms-contenidos/     # Catálogo (puerto 9092)
├── ms-vinculacion/    # Solicitudes y estados (puerto 9093)
├── db/init/           # Creación de las bases de datos
├── docker-compose.yml
└── .env
```

---

## 1. Nombre del proyecto

**CORPALIV · Alba Lab** — plataforma de vinculación entre la fundación, las empresas y las personas que quieren colaborar.

## 2. Integrantes

- Mateo Nogueira
- Rodrigo Baez

## 3. Funcionalidades

- **Autenticación:** login, registro público de colaboradores y consulta del perfil con JWT.
- **Usuarios y roles:** administración de cuentas con roles `ADMIN`, `GESTOR` y `COLABORADOR`.
- **Catálogo:** programas, productos, historias, indicadores y categorías; el público solo ve lo publicado.
- **Solicitudes:** alta pública con código de seguimiento y consulta de estado por código.
- **Mis solicitudes:** cada usuario autenticado ve las solicitudes hechas con su email y puede cancelarlas mientras no haya sido contactado.
- **Gestión:** listado y filtro de solicitudes, resumen por estado, cambio de estado e historial.
- **Gateway:** un único punto de entrada (`:9090`) que enruta, valida el JWT y aplica CORS.

## 4. Endpoints utilizados

Todo se consume por el gateway en `http://localhost:9090`.

| Módulo | Método | Ruta | Acceso |
|---|---|---|---|
| `ms-admin` | `POST` | `/api/auth/login` | Público |
| `ms-admin` | `POST` | `/api/auth/registro` | Público |
| `ms-admin` | `GET` | `/api/auth/me` | Autenticado |
| `ms-admin` | `GET/POST/PUT/PATCH/DELETE` | `/api/usuarios/**` | `ADMIN` |
| `ms-contenidos` | `GET` | `/api/programas`, `/api/productos`, `/api/historias`, `/api/indicadores`, `/api/categorias` | Público (solo publicado) |
| `ms-contenidos` | `POST/PUT/DELETE` | mismos recursos | `ADMIN` |
| `ms-vinculacion` | `GET` | `/api/tipos-colaboracion` | Público |
| `ms-vinculacion` | `POST` | `/api/solicitudes` | Público |
| `ms-vinculacion` | `GET` | `/api/solicitudes/seguimiento/{codigo}` | Público |
| `ms-vinculacion` | `GET` | `/api/solicitudes/mias` | Autenticado |
| `ms-vinculacion` | `PATCH` | `/api/solicitudes/{id}/cancelar` | Autenticado (dueño) |
| `ms-vinculacion` | `GET` | `/api/solicitudes` (`?estado=`) | `GESTOR` / `ADMIN` |
| `ms-vinculacion` | `GET` | `/api/solicitudes/resumen` | `GESTOR` / `ADMIN` |
| `ms-vinculacion` | `PATCH` | `/api/solicitudes/{id}/estado` | `GESTOR` / `ADMIN` |
| `ms-vinculacion` | `GET` | `/api/solicitudes/{id}/historial` | `GESTOR` / `ADMIN` |

Las rutas privadas usan `Authorization: Bearer <token>`.

## 5. Pasos para ejecutar

### Requisitos

- Docker Desktop (recomendado) o JDK 17 + MySQL 8.
- Verificar: `java -version`, `docker --version`, `docker compose version`.

### Arranque con Docker

El archivo `.env` ya viene incluido con un secreto de desarrollo válido: no hay que editar nada.
Si falta (por ejemplo al clonar el repositorio), cópialo de `.env.example`.

```powershell
cd corpaliv2\backend
docker compose up --build -d
curl.exe http://localhost:9090/actuator/health
```

Debe responder `{"status":"UP"}`. La primera vez tarda varios minutos porque construye las 4 imágenes.

### Credenciales de prueba

| Rol | Correo | Contraseña |
|---|---|---|
| ADMIN | `admin@corpaliv.cl` | `Admin123!` |
| GESTOR | `gestor@corpaliv.cl` | `Gestor123!` |

Las cuentas nuevas del registro público se crean siempre como `COLABORADOR`.

### Comandos útiles

```powershell
docker compose ps                     # estado
docker compose logs -f api-gateway    # logs
docker compose down                   # detener (conserva datos)
docker compose down -v                # reinicio limpio
```
