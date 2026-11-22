# CORPALIV · Backend

Backend de la plataforma **CORPALIV / Alba Lab**, construido como microservicios con
**Spring Boot 3.5.3**, **Spring Cloud Gateway**, **JWT (HS256)**, **MySQL 8.4** y **Docker**.

El sistema expone un único punto de entrada en el puerto **9090**. El gateway enruta las
peticiones, valida el token y aplica CORS; cada microservicio vuelve a validar el token y
sus propios permisos antes de responder.

---

## 1. Estado

| Fase | Alcance | Estado |
|---|---|---|
| 0 | Estructura, poms, Dockerfiles, compose y base de datos | ✅ |
| 1 | `ms-admin`: usuarios, login y JWT | ✅ |
| 2 | `ms-contenidos`: catálogo, publicación y CRUD | ✅ |
| 3 | `ms-vinculacion`: solicitudes, estados e historial | ✅ |
| 4 | `api-gateway`: rutas, JWT y CORS | ✅ |
| 5 | Docker completo con MySQL | ✅ |
| 6 | Integración Android | ⏳ |
| 7 | Swagger, Postman y README | 🟡 (Swagger y este README) |
| 8 | Ensayo de defensa | ⏳ |

Las fases 0–5 están verificadas con **36 pruebas unitarias** y una batería de
**78 comprobaciones E2E** contra el gateway.

El diseño detallado, las decisiones y las tablas de verificación están en
[`PLAN_BACKEND.md`](PLAN_BACKEND.md).

---

## 2. Stack

| Componente | Versión |
|---|---|
| Java | 17 |
| Spring Boot | 3.5.3 |
| Spring Cloud | 2025.0.3 |
| Spring Security | incluido en Boot 3.5 |
| JWT | jjwt 0.12.7 / Nimbus (gateway) |
| OpenAPI | springdoc 2.8.17 |
| MySQL | 8.4 |
| Maven | 3.9 (wrapper incluido) |

---

## 3. Arquitectura

```
        App móvil / Postman / navegador
                     │
                     │  HTTP :9090
                     ▼
            ┌──────────────────┐
            │   api-gateway    │  rutas + JWT + CORS
            │      :9090       │  sin lógica de negocio
            └────────┬─────────┘
          ┌──────────┼───────────┐
          ▼          ▼           ▼
   ┌───────────┐ ┌────────────┐ ┌───────────────┐
   │ ms-admin  │ │ms-contenidos│ │ ms-vinculacion│
   │  :9091    │ │   :9092     │ │    :9093      │
   └─────┬─────┘ └──────┬──────┘ └───────┬───────┘
         │              │                │
         ▼              ▼                ▼
   corpaliv_admin  corpaliv_contenidos  corpaliv_vinculacion
         └──────────────┴────────────────┘
                        │
                 MySQL 8.4 :3306
                 (host: :3307)
```

### Responsabilidades

| Módulo | Puerto | Base de datos | Responsabilidad |
|---|---|---|---|
| `api-gateway` | 9090 | — | Enrutar, validar JWT, CORS, health |
| `ms-admin` | 9091 | `corpaliv_admin` | Usuarios, roles, login, emisión del JWT |
| `ms-contenidos` | 9092 | `corpaliv_contenidos` | Programas, historias, indicadores, productos, categorías |
| `ms-vinculacion` | 9093 | `corpaliv_vinculacion` | Solicitudes de colaboración, estados e historial |

**Principios del diseño**

- Cada microservicio es independiente: su propia base de datos, su propio `SecurityConfig`
  y su propia validación del token.
- El gateway **no reescribe rutas** (`StripPrefix` desactivado): una petición a
  `/api/programas` llega igual al servicio, así que el mismo endpoint funciona por 9090
  o directo por 9092.
- `programaId` y `productoId` en una solicitud son **referencias lógicas** a
  `ms-contenidos`; no hay claves foráneas entre bases.
- No hay llamadas síncronas entre microservicios en esta versión.
- Las lecturas públicas solo muestran contenido publicado; un ADMIN autenticado ve todo.

### Estructura de cada módulo

```
ms-xxx/
├── Dockerfile
├── mvnw / mvnw.cmd
├── pom.xml
└── src/
    ├── main/java/cl/corpaliv/xxx/
    │   ├── MsXxxApplication.java
    │   ├── config/        # SecurityConfig, OpenApiConfig
    │   ├── controller/
    │   ├── dto/
    │   ├── exception/     # GlobalExceptionHandler, RecursoNoEncontradoException
    │   ├── model/
    │   ├── repository/
    │   ├── security/      # JwtAuthenticationFilter, JwtService
    │   └── service/
    └── test/java/...
```

---

## 4. Cómo funciona una petición

```
1. La app hace POST /api/auth/login con email y contraseña.
2. ms-admin valida la contraseña con BCrypt y firma un JWT HS256 (8 horas).
3. La app guarda el token y lo envía en cada petición privada:
      Authorization: Bearer <token>
4. El gateway valida firma, expiración y emisor (iss = corpaliv-ms-admin).
5. El microservicio destino vuelve a validar el token y comprueba el rol.
6. Responde JSON con el código HTTP correspondiente (200, 201, 204, 400, 401, 403, 404, 409).
```

### Claims del token

| Claim | Contenido |
|---|---|
| `sub` | Email del usuario |
| `uid` | ID del usuario |
| `nombre` | Nombre completo |
| `roles` | Lista: `ADMIN` o `GESTOR` |
| `iss` | `corpaliv-ms-admin` |
| `iat` / `exp` | Emisión y expiración (8 h) |

### Formato de error

```json
{
  "timestamp": "2026-11-21T22:23:04Z",
  "status": 409,
  "message": "No se puede pasar de CONTACTADO a EN_REVISION",
  "path": "/api/solicitudes/8/estado"
}
```

| Código | Significado |
|---|---|
| `400` | Datos inválidos o regla de entrada incumplida |
| `401` | Falta el token, está vencido o la firma no es válida |
| `403` | Token válido, pero el rol no alcanza |
| `404` | Recurso inexistente o no visible para el público |
| `409` | Conflicto de negocio (duplicado, transición inválida, categoría en uso) |

---

## 5. Requisitos

- **Docker Desktop** (recomendado), o
- **JDK 17** + **MySQL 8** si se levanta sin contenedores.

Verificar:

```powershell
java -version
docker --version
docker compose version
```

---

## 6. Arranque rápido con Docker (recomendado)

```powershell
cd corpaliv2\backend

# 1. Crear el archivo de variables
Copy-Item .env.example .env

# 2. Generar un secreto Base64 de 48 bytes y pegarlo en .env
$rng = [Security.Cryptography.RandomNumberGenerator]::Create()
$bytes = New-Object byte[] 48
$rng.GetBytes($bytes)
[Convert]::ToBase64String($bytes)
```

En Linux/macOS/Git Bash:

```bash
cp .env.example .env
openssl rand -base64 48
```

`backend/.env`:

```env
JWT_SECRET=<secreto Base64 de al menos 32 bytes>
MYSQL_ROOT_PASSWORD=corpaliv_dev_2026
```

> El valor de ejemplo de `.env.example` no es un Base64 válido: reemplázalo siempre por el
> secreto generado. Si `JWT_SECRET` no decodifica al menos 32 bytes, los servicios no arrancan.

Levantar la pila:

```powershell
docker compose up --build -d
docker compose ps
```

La primera vez tarda varios minutos porque construye las 4 imágenes Maven.

### Comprobar que está arriba

```powershell
curl.exe http://localhost:9090/actuator/health
curl.exe http://localhost:9091/actuator/health
curl.exe http://localhost:9092/actuator/health
curl.exe http://localhost:9093/actuator/health
```

Todos deben responder `{"status":"UP"}`.

### Operación

```powershell
docker compose logs -f api-gateway    # logs de un servicio
docker compose restart api-gateway    # reiniciar solo el gateway
docker compose down                   # detener (conserva la base)
docker compose down -v                # detener y borrar la base (reinicio limpio)
docker compose up -d                  # volver a levantar
```

> En la defensa: `docker compose up -d` **sin** `--build`, con las imágenes ya construidas.

---

## 7. Arranque local sin Docker

Solo se necesita MySQL en el puerto **3307**. La forma más simple es levantar únicamente
el contenedor de base de datos:

```powershell
cd corpaliv2\backend
docker compose up -d mysql
```

Luego, en **cuatro terminales** (una por módulo), definir el secreto **en cada una** y arrancar
en orden:

```powershell
$env:JWT_SECRET = '<mismo secreto Base64>'
```

```powershell
# Terminal 1
cd ms-admin
.\mvnw.cmd spring-boot:run

# Terminal 2
cd ms-contenidos
.\mvnw.cmd spring-boot:run

# Terminal 3
cd ms-vinculacion
.\mvnw.cmd spring-boot:run

# Terminal 4
cd api-gateway
.\mvnw.cmd spring-boot:run
```

Los valores por defecto ya apuntan a `localhost:3307`, usuario `root` y contraseña
`corpaliv_dev_2026`. Se pueden sobreescribir con:

```powershell
$env:SPRING_DATASOURCE_URL      = 'jdbc:mysql://localhost:3307/corpaliv_admin?serverTimezone=UTC'
$env:SPRING_DATASOURCE_USERNAME = 'root'
$env:SPRING_DATASOURCE_PASSWORD = 'corpaliv_dev_2026'
```

Para compilar todo de una vez:

```powershell
.\build-all.bat
```

---

## 8. Variables de entorno

| Variable | Usado por | Descripción |
|---|---|---|
| `JWT_SECRET` | todos | Secreto **Base64** de al menos 32 bytes. HS256 |
| `MYSQL_ROOT_PASSWORD` | Docker | Contraseña de MySQL |
| `SPRING_DATASOURCE_URL` | servicios | JDBC de la base correspondiente |
| `SPRING_DATASOURCE_USERNAME` | servicios | Usuario de MySQL |
| `SPRING_DATASOURCE_PASSWORD` | servicios | Contraseña de MySQL |
| `MS_ADMIN_URL` | gateway | `http://ms-admin:9091` (Docker) o `http://localhost:9091` |
| `MS_CONTENIDOS_URL` | gateway | `http://ms-contenidos:9092` o `http://localhost:9092` |
| `MS_VINCULACION_URL` | gateway | `http://ms-vinculacion:9093` o `http://localhost:9093` |

`jwt.issuer` está fijado en `corpaliv-ms-admin` y el gateway lo exige.

---

## 9. Datos semilla

Se insertan solos al arrancar y son **idempotentes**: si las tablas ya tienen datos, no
se duplican.

### Usuarios (`ms-admin`)

| Email | Contraseña | Rol |
|---|---|---|
| `admin@corpaliv.cl` | `Admin123!` | `ADMIN` |
| `gestor@corpaliv.cl` | `Gestor123!` | `GESTOR` |

### Contenidos (`ms-contenidos`, `data.sql`)

- 5 categorías (3 de programa, 2 de producto).
- 4 programas: 3 publicados y 1 borrador.
- 3 historias: 2 publicadas y 1 borrador.
- 4 indicadores: 3 publicados y 1 no publicado.
- 4 productos: 3 publicados (uno de ellos no disponible) y 1 sin publicar.

### Vinculación (`ms-vinculacion`, `DataInitializer`)

- 6 tipos de colaboración.
- 3 solicitudes: `RECIBIDA`, `CONTACTADO` (con historial) y `DESCARTADO`.

---

## 10. API

Todo se puede consumir por el gateway en `http://localhost:9090`.

### Autenticación y usuarios (`ms-admin`)

| Método | Ruta | Acceso |
|---|---|---|
| `POST` | `/api/auth/login` | Público |
| `GET` | `/api/auth/me` | Autenticado |
| `GET` | `/api/usuarios` | `ADMIN` |
| `GET` | `/api/usuarios/{id}` | `ADMIN` |
| `POST` | `/api/usuarios` | `ADMIN` |
| `PUT` | `/api/usuarios/{id}` | `ADMIN` |
| `PATCH` | `/api/usuarios/{id}/estado?activo=true\|false` | `ADMIN` |
| `DELETE` | `/api/usuarios/{id}` | `ADMIN` |

No existe registro público: las cuentas las crea un `ADMIN`.

### Contenidos (`ms-contenidos`)

| Recurso | Lectura pública | Escritura |
|---|---|---|
| `/api/programas` (`?categoriaId=`) | `GET` lista y detalle | `POST` / `PUT` / `DELETE` solo `ADMIN` |
| `/api/historias` | `GET` lista y detalle | `POST` / `PUT` / `DELETE` solo `ADMIN` |
| `/api/indicadores` | `GET` lista y detalle | `POST` / `PUT` / `DELETE` solo `ADMIN` |
| `/api/productos` (`?categoriaId=`) | `GET` lista y detalle | `POST` / `PUT` / `DELETE` solo `ADMIN` |
| `/api/categorias` (`?tipo=PROGRAMA\|PRODUCTO`) | `GET` lista y detalle | `POST` / `PUT` / `DELETE` solo `ADMIN` |

Reglas:

- El público solo ve contenido publicado (`PUBLICADO` / `publicado=true`).
- Un `ADMIN` autenticado ve también borradores y archivados.
- En productos, `disponible` es un dato informativo: no se usa para ocultar el registro.
- No se puede publicar una historia sin `autorizada=true` → `409`.
- No se puede borrar una categoría con contenido asociado → `409`.

### Solicitudes (`ms-vinculacion`)

| Método | Ruta | Acceso |
|---|---|---|
| `POST` | `/api/solicitudes` | Público |
| `GET` | `/api/solicitudes/seguimiento/{codigo}` | Público |
| `GET` | `/api/tipos-colaboracion` | Público |
| `GET` | `/api/solicitudes?estado=RECIBIDA` | `GESTOR` / `ADMIN` |
| `GET` | `/api/solicitudes/{id}` | `GESTOR` / `ADMIN` |
| `PATCH` | `/api/solicitudes/{id}/estado` | `GESTOR` / `ADMIN` |
| `GET` | `/api/solicitudes/{id}/historial` | `GESTOR` / `ADMIN` |
| `GET` | `/api/solicitudes/resumen` | `GESTOR` / `ADMIN` |

Reglas:

- Email o teléfono es obligatorio.
- `aceptaPrivacidad` debe ser `true`.
- Estado inicial: `RECIBIDA`, con código UUID de seguimiento.
- Cada cambio de estado guarda historial con el email del token.

```
RECIBIDA → EN_REVISION → CONTACTADO → CONCRETADO
    └──────────┴─────────────┴──────→ DESCARTADO
```

### Rutas del gateway

| Prefijo | Destino |
|---|---|
| `/api/auth/**`, `/api/usuarios/**` | `ms-admin:9091` |
| `/api/programas/**`, `/api/historias/**`, `/api/indicadores/**`, `/api/categorias/**`, `/api/productos/**` | `ms-contenidos:9092` |
| `/api/solicitudes/**`, `/api/tipos-colaboracion/**` | `ms-vinculacion:9093` |

---

## 11. Ejemplos de uso

### Login

```bash
curl -X POST http://localhost:9090/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"admin@corpaliv.cl","password":"Admin123!"}'
```

```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiJ9...",
  "tokenType": "Bearer",
  "expiresIn": 28800,
  "usuario": {
    "id": 1,
    "nombre": "Administrador CORPALIV",
    "email": "admin@corpaliv.cl",
    "rol": "ADMIN",
    "activo": true
  }
}
```

### Usar el token

```bash
TOKEN="eyJhbGciOiJIUzI1NiJ9..."

curl -H "Authorization: Bearer $TOKEN" http://localhost:9090/api/auth/me
curl -H "Authorization: Bearer $TOKEN" http://localhost:9090/api/solicitudes
```

### Crear una cuenta (ADMIN)

```bash
curl -X POST http://localhost:9090/api/usuarios \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{"nombre":"María Pérez","email":"maria@corpaliv.cl","password":"ClaveSegura123!","rol":"GESTOR"}'
```

### Enviar una solicitud (público)

```bash
curl -X POST http://localhost:9090/api/solicitudes \
  -H "Content-Type: application/json" \
  -d '{
    "nombreContacto":"Camila Rojas",
    "organizacion":"Fundación El Roble",
    "email":"camila@elroble.cl",
    "tipoColaboracionId":1,
    "mensaje":"Queremos colaborar",
    "aceptaPrivacidad":true
  }'
```

### Cambiar el estado (GESTOR)

```bash
curl -X PATCH http://localhost:9090/api/solicitudes/1/estado \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{"estadoNuevo":"EN_REVISION","observacionInterna":"Se llamó al contacto"}'
```

### Versión PowerShell

```powershell
$login = Invoke-RestMethod -Method Post `
  -Uri http://localhost:9090/api/auth/login `
  -ContentType 'application/json' `
  -Body '{"email":"admin@corpaliv.cl","password":"Admin123!"}'

$token = $login.accessToken

Invoke-RestMethod -Uri http://localhost:9090/api/auth/me `
  -Headers @{ Authorization = "Bearer $token" }
```

---

## 12. Pruebas

Cada módulo tiene sus pruebas unitarias:

```powershell
cd ms-admin;        .\mvnw.cmd test   # 12 pruebas
cd ms-contenidos;   .\mvnw.cmd test   # 11 pruebas
cd ms-vinculacion;  .\mvnw.cmd test   #  8 pruebas
cd api-gateway;     .\mvnw.cmd test   #  5 pruebas
```

Total: **36 pruebas**, sin necesidad de MySQL ni contexto Spring en la mayoría.

Verificación E2E realizada contra el gateway: **78 comprobaciones, 0 fallos**
(login, roles, CRUD, visibilidad, reglas 409, solicitudes, historial, CORS).

---

## 13. Swagger

Cada microservicio expone su propia documentación:

| Módulo | Swagger UI | OpenAPI JSON |
|---|---|---|
| `ms-admin` | http://localhost:9091/swagger-ui.html | http://localhost:9091/v3/api-docs |
| `ms-contenidos` | http://localhost:9092/swagger-ui.html | http://localhost:9092/v3/api-docs |
| `ms-vinculacion` | http://localhost:9093/swagger-ui.html | http://localhost:9093/v3/api-docs |

El gateway no proxya Swagger; se entra directo al puerto de cada servicio.

---

## 14. Solución de problemas

| Síntoma | Causa probable | Solución |
|---|---|---|
| `401` en una ruta que debería ser pública | Falta la ruta en la lista blanca del gateway o del servicio | Revisar `SecurityConfig` |
| `403` con token válido | El rol no alcanza | Usar `ADMIN` para usuarios/contenidos; `GESTOR` o `ADMIN` para solicitudes |
| `500` en el gateway tras recrear la red Docker | Caché DNS con IPs anteriores | `docker compose restart api-gateway` |
| El gateway no conecta a los servicios | Servicios aún arrancando | Esperar el health de 9091/9092/9093 y reintentar |
| `JWT_SECRET` inválido al arrancar | No es Base64 o tiene menos de 32 bytes | Generar uno nuevo con el comando de la sección 6 |
| MySQL no responde en 3307 | Contenedor detenido | `docker compose up -d mysql` |
| Puerto ocupado | Otro proceso usa 9090–9093 | Detenerlo o cambiar el puerto |
| Docker Desktop se detuvo | El daemon no está corriendo | Abrir Docker Desktop y esperar |
| Los acentos se ven mal en consola | Codificación de PowerShell | La base y el JSON están en UTF-8; verificar con `curl.exe` |

Para un reinicio limpio con solo los datos semilla:

```powershell
docker compose down -v
docker compose up -d
```

---

## 15. Estructura del repositorio

```
corpaliv2/backend/
├── README.md
├── PLAN_BACKEND.md
├── docker-compose.yml
├── .env.example
├── build-all.bat
├── db/
│   └── init/01-databases.sql
├── api-gateway/     # 9090
├── ms-admin/        # 9091
├── ms-contenidos/   # 9092
└── ms-vinculacion/  # 9093
```

---

## 16. Alcance y limitaciones

- No hay **registro público** de usuarios: las cuentas las crea un `ADMIN`.
- No hay **refresh token**: el JWT dura 8 horas y luego se debe volver a iniciar sesión.
- `programaId` y `productoId` son referencias lógicas; no se valida contra
  `ms-contenidos` en el alta de la solicitud.
- CORS está abierto (`*`) para desarrollo; en producción debe restringirse.
- No incluye HTTPS, rate limiting ni auditoría avanzada; es un MVP académico.
- La app Android (Fase 6) y el ensayo de defensa (Fase 8) están pendientes.
