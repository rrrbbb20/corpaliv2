# Plan de Backend — CORPALIV / Alba Lab

**Versión definitiva, con API Gateway.** Documento de diseño: no contiene implementación.
Es el contrato de trabajo para construir el backend y la referencia para la defensa de EP5.

Referencia: guía `Microservicios-Docker-Con-JWT` del profesor (Docker + JWT + `ResponseEntity`).

---

## 0. Decisiones cerradas

| Tema | Decisión |
|---|---|
| Microservicios | `ms-admin`, `ms-contenidos`, `ms-vinculacion` |
| API Gateway | **Sí**, `api-gateway` en el puerto 9090 |
| Persistencia | MySQL 8.4 en contenedor, un esquema por servicio |
| Seguridad | JWT HS256, validado en el gateway **y** en cada servicio |
| Contraseñas | BCrypt |
| Respuestas | DTOs + `ResponseEntity` con códigos explícitos |
| Migraciones | `ddl-auto=update`; semilla con `DataInitializer` (admin, vinculación) o `data.sql` (contenidos) |
| Java / Boot | Java 17, Spring Boot 3.5.3 |
| Spring Cloud | 2025.0.3 (solo el gateway) |
| Build | Maven Wrapper por módulo |
| Multi-modalidad | Una modalidad por solicitud (`tipo_colaboracion_id`); tabla puente como mejora futura |
| App Android | Un solo `baseUrl`: `http://10.0.2.2:9090/` |

---

## 1. Qué evalúa la rúbrica (y qué implica)

### EP4 — Encargo grupal (6% de la asignatura)

| IE | Criterio | Peso |
|---|---|---|
| 3.1.1 | App con todas las pantallas, formularios y flujos sin errores | 15% |
| 3.1.2 | Microservicios con base de datos operativa y endpoints funcionales | 15% |
| 3.1.3 | Integración app ↔ microservicios con CRUD real | 15% |
| 3.1.4 | API externa consumida vía Retrofit y visible en la interfaz | 15% |
| 3.2.1 | Pruebas unitarias que cubran ≥ 80% de la lógica | 15% |
| 3.3.1 | APK firmado + `.jks` en el repositorio | 10% |
| 3.3.2 | GitHub + Trello con commits por integrante | 15% |

### EP5 — Defensa individual (24%, 15 minutos)

| IE | Criterio | Peso |
|---|---|---|
| 3.1.1 | Demuestra la app funcionando, interfaz ↔ microservicios | 12% |
| 3.1.2 | Explica entidades, endpoints y persistencia | 12% |
| **3.1.3** | **Modificación en vivo** (app, microservicio o BD) | **40%** |
| 3.2.1 | Ejecuta una prueba unitaria en vivo | 12% |
| 3.2.2 | Explica cómo las pruebas dan confiabilidad | 8% |
| 3.3.1 | Explica la generación del APK firmado | 8% |
| 3.3.2 | Evidencia aportes en GitHub y Trello | 8% |

### Consecuencias

1. El 40% se juega modificando en vivo: el código debe ser simple y el cambio estar ensayado (§14.1).
2. "Base de datos operativa" exige MySQL real con filas visibles, no H2.
3. El 20% son pruebas: hace falta una prueba unitaria rápida y sin contexto Spring.
4. Si el proyecto no arranca en la defensa, **todo lo posterior vale cero**. El gateway es un
   contenedor más que debe levantar sí o sí.
5. No se permite IA en la defensa: cada integrante debe poder explicar cualquier archivo.

---

## 2. Arquitectura

```
                         ┌──────────────────────────────┐
   App Android           │         api-gateway           │
   (Retrofit)   ───────► │            :9090              │
   10.0.2.2:9090         │  rutas + JWT + CORS           │
                         └───────────┬──────────────────┘
                                     │
          ┌──────────────────────────┼──────────────────────────┐
          ▼                          ▼                          ▼
   ┌─────────────┐            ┌─────────────┐            ┌─────────────┐
   │  ms-admin   │            │ms-contenidos│            │ms-vinculación│
   │    :9091    │            │    :9092    │            │    :9093     │
   └──────┬──────┘            └──────┬──────┘            └──────┬───────┘
          ▼                          ▼                          ▼
   corpaliv_admin           corpaliv_contenidos       corpaliv_vinculacion
                          └────────── MySQL 8.4 ──────────┘
```

- El gateway no tiene base de datos ni lógica de negocio.
- Cada servicio valida el JWT por su cuenta: el gateway es la primera barrera, no la única.
- Los servicios no comparten tablas; se comunican por HTTP si hace falta.

### Puertos

| Componente | Host | Red interna Docker |
|---|---|---|
| api-gateway | 9090 | `api-gateway:9090` |
| ms-admin | 9091 | `ms-admin:9091` |
| ms-contenidos | 9092 | `ms-contenidos:9092` |
| ms-vinculacion | 9093 | `ms-vinculacion:9093` |
| MySQL | 3307 | `mysql:3306` |

---

## 3. Estructura de carpetas

```
corpaliv2/
├── app-movil/
└── backend/
    ├── docker-compose.yml
    ├── .env                  # no se versiona
    ├── .env.example
    ├── build-all.bat / build-all.sh
    ├── db/init/01-databases.sql
    ├── docs/
    │   ├── api.md
    │   └── postman_collection.json
    ├── api-gateway/          # 9090 — rutas, JWT, CORS
    ├── ms-admin/             # 9091
    ├── ms-contenidos/        # 9092
    └── ms-vinculacion/       # 9093
```

Cada módulo repite el patrón de la guía:

```
ms-xxx/
├── Dockerfile
├── mvnw / mvnw.cmd / .mvn/
├── pom.xml
└── src/main/
    ├── java/cl/corpaliv/xxx/
    │   ├── MsXxxApplication.java
    │   ├── config/
    │   │   ├── OpenApiConfig.java       # Swagger/OpenAPI
    │   │   └── SecurityConfig.java
    │   ├── controller/
    │   ├── dto/
    │   ├── exception/
    │   │   ├── GlobalExceptionHandler.java
    │   │   └── RecursoNoEncontradoException.java
    │   ├── model/                       # entidades JPA + enums
    │   ├── repository/
    │   ├── security/
    │   │   ├── JwtAuthenticationFilter.java
    │   │   └── JwtService.java
    │   └── service/
    └── resources/
        └── application.yml
```

No hay `application-local.yml`: la configuración local se pasa por variables de entorno
(`JWT_SECRET`, `SPRING_DATASOURCE_*`), igual que en Docker. Así no hay secretos en el repo.

Los datos semilla no van en un changelog: `ms-admin` usa un
`DataInitializer implements CommandLineRunner` (necesita BCrypt en ejecución) y `ms-contenidos`
usa `src/main/resources/data.sql` con `INSERT ... WHERE NOT EXISTS`.

Paquetes: `cl.corpaliv.admin`, `cl.corpaliv.contenidos`, `cl.corpaliv.vinculacion`,
`cl.corpaliv.gateway`.

El gateway no tiene `model`, `repository` ni `service`.

---

## 4. Versiones y compatibilidad

| Componente | Versión |
|---|---|
| Java | 17 (JDK local: Temurin 17.0.19) |
| Spring Boot (4 módulos) | 3.5.3 |
| Spring Cloud (solo gateway) | 2025.0.3 |
| Starter del gateway | `spring-cloud-starter-gateway-server-webflux` |
| jjwt (solo ms-admin) | 0.12.7 |
| springdoc OpenAPI (servicios) | 2.8.17 |
| MySQL | 8.4 |

### Tres trampas verificadas

1. **El starter cambió de nombre.** En Spring Cloud 2025.0 el artefacto clásico
   `spring-cloud-starter-gateway` fue reemplazado por
   `spring-cloud-starter-gateway-server-webflux`. Usar el nombre nuevo.
2. **Las propiedades cambiaron de ruta.** Ya no es `spring.cloud.gateway.routes`, sino
   `spring.cloud.gateway.server.webflux.routes`. Con el nombre viejo el gateway arranca pero
   **no enruta nada** (404 en todo), que es el peor error para una demo.
3. **jjwt elige el algoritmo por el tamaño de la clave.** Con un secreto de 48+ bytes,
   `signWith(key)` firma con **HS384**, mientras el gateway valida **HS256**: el login
   devuelve token y todo endpoint protegido responde **401**.
   Solución: firmar siempre con `signWith(key, Jwts.SIG.HS256)` y validar con HS256 en el
   gateway (`NimbusReactiveJwtDecoder...macAlgorithm(MacAlgorithm.HS256)`).
   La prueba `JwtServiceTest.firmaSiempreConHs256` lo cubre.

Regla de oro: la versión de Spring Cloud debe corresponder al minor de Boot. Boot 3.5.x ↔
Spring Cloud 2025.0.x.

### Mejoras respecto a la guía

| La guía hace | Nosotros hacemos | Por qué |
|---|---|---|
| SHA-1 | BCrypt | SHA-1 es rápido y sin sal |
| Secreto JWT en el código | `JWT_SECRET` por entorno | No se filtra en el repo |
| `Keys.hmacShaKeyFor(secret.getBytes())` | Base64 en firma y validación | Evita firmas que nunca validan |
| MySQL en el host | Contenedor con volumen y healthcheck | Funciona en cualquier PC |
| `Map<String,String>` como respuesta | DTOs + `ResponseEntity` | Contrato claro y testeable |
| Boot 4.0.5 en servicios y 3.3.5 en gateway | 3.5.x en todo | Una sola versión que mantener |
| Gateway con `.anyRequest().authenticated()` | Lista blanca explícita de endpoints públicos | No rompe catálogo ni login |

---

## 5. Convenciones comunes

### 5.1 `ResponseEntity`

Todo controlador devuelve `ResponseEntity<T>`. Nunca `Map` ni entidad JPA: siempre DTO.

| Situación | Código | Cuerpo |
|---|---|---|
| Consulta / listado | `200` | `List<DTO>` o DTO |
| Creación | `201` | DTO + header `Location` |
| Actualización / patch | `200` | DTO actualizado |
| Eliminación | `204` | — |
| Body inválido | `400` | error de Spring |
| Regla de negocio | `409` | error de Spring |
| Sin token / token inválido | `401` | error de Spring |
| Sin permiso | `403` | error de Spring |
| No existe | `404` | error de Spring |
| Error inesperado | `500` | error de Spring sin stacktrace |

```json
{ "timestamp": "2026-11-19T10:15:30Z", "status": 409, "error": "Conflict",
  "message": "Ya existe un usuario con ese email", "path": "/api/usuarios" }
```

Los servicios lanzan `ResponseStatusException(status, mensaje)`; Spring la traduce al código
correspondiente. `server.error.include-message: always` deja el mensaje en el cuerpo.
`@Valid` inválido → 400 automático. Sin clases de excepción propias ni `@RestControllerAdvice`.

### 5.2 DTOs

- `record` para request y response.
- Validación con `jakarta.validation`.
- Mapper estático `fromEntity` / `toEntity` dentro del DTO.
- Nunca exponer `passwordHash`.

### 5.3 Paginación

No hay paginación en el MVP: los listados devuelven `List<DTO>`. El volumen de Alba Lab
(categorías, programas, solicitudes) no la justifica. Si un listado crece, se usa `Page<T>`
de Spring directamente.

### 5.4 CORS

Solo necesario para navegador (Swagger, Postman web). La app Android no lo usa.
Se configura en el gateway con un bean `CorsConfigurationSource` y `http.cors(...)`.
En los servicios no se configura.

---

## 6. Seguridad JWT

### 6.1 Flujo con gateway

```
App ──► POST :9090/api/auth/login ──► gateway (ruta pública) ──► ms-admin
                                                                   │
                                            BCrypt.matches ────────┤
                                                                   ▼
                                                          JWT firmado HS256
App guarda el token y lo envía en cada request:
       Authorization: Bearer <token>
                    │
                    ▼
App ──► :9090/api/programas ──► gateway: valida firma+exp ──► ms-contenidos: valida otra vez
```

**Doble validación deliberada:** el gateway corta el tráfico no autenticado en el borde, y los
servicios siguen protegidos si alguien los llama directo (Postman, pruebas, otro contenedor).
Se explica en la defensa como *defense in depth*.

### 6.2 Parámetros

| Parámetro | Valor |
|---|---|
| Algoritmo | HS256 |
| Secreto | `JWT_SECRET` en `.env`, Base64 de 32+ bytes |
| Claims | `sub`=email, `uid`, `nombre`, `roles`, `iss`=`corpaliv-ms-admin`, `iat`, `exp` |
| Vigencia | 8 h |
| Header | `Authorization: Bearer <token>` |
| Authorities | `roles` → `ROLE_ADMIN` / `ROLE_GESTOR` |

Generar el secreto:

```bash
openssl rand -base64 48
```

### 6.3 Clave idéntica en los cuatro módulos

```java
// Firma (ms-admin) y validación (ms-contenidos, ms-vinculacion)
byte[] decoded = Decoders.BASE64.decode(secret);
if (decoded.length < 32) throw new IllegalStateException("jwt.secret debe tener 32+ bytes");
SecretKey key = Keys.hmacShaKeyFor(decoded);

// Firma: siempre HS256 explícito
Jwts.builder()...signWith(key, Jwts.SIG.HS256).compact();

// Validación en el filtro (ms-admin, ms-contenidos, ms-vinculacion)
Jwts.parser().verifyWith(key).requireIssuer(issuer).build()
        .parseSignedClaims(token).getPayload();
```

El gateway, al ser WebFlux, usa `NimbusReactiveJwtDecoder` con `MacAlgorithm.HS256` (§10.4).
Los servicios usan `JwtAuthenticationFilter` + jjwt, que es el patrón de la guía del profesor.

Si el secreto no es Base64 válido o decodifica menos de 32 bytes, el servicio debe fallar al
arrancar. Sin valores por defecto.

### 6.4 Matriz de acceso (idéntica en gateway y servicios)

| Endpoint | Anónimo | GESTOR | ADMIN |
|---|:--:|:--:|:--:|
| `POST /api/auth/login` | ✅ | ✅ | ✅ |
| `GET /api/auth/me` | ❌ | ✅ | ✅ |
| CRUD `/api/usuarios/**` | ❌ | ❌ | ✅ |
| `/v3/api-docs`, `/swagger-ui/**` | ✅ | ✅ | ✅ |
| `GET` programas / historias / indicadores / categorías / productos | ✅ | ✅ | ✅ |
| `PATCH /api/*/{id}/publicacion` | ❌ | ❌ | ✅ |
| `POST/PUT/DELETE` contenidos | ❌ | ❌ | ✅ |
| `POST /api/solicitudes` | ✅ | ✅ | ✅ |
| `GET /api/tipos-colaboracion` | ✅ | ✅ | ✅ |
| `GET /api/solicitudes/seguimiento/{codigo}` | ✅ | ✅ | ✅ |
| `GET/PATCH` `/api/solicitudes/**` | ❌ | ✅ | ✅ |
| `/actuator/health` | ✅ | ✅ | ✅ |

> Esta tabla se implementa **dos veces**: en `SecurityConfig` del gateway y en el de cada
> servicio. Si se agrega un endpoint público, hay que agregarlo en ambos o la demo fallará con
> 401 en el gateway. El smoke test de §13 lo detecta.

---

## 7. ms-admin — Identidad (9091)

### 7.1 Base de datos `corpaliv_admin`

**`Usuario`** → tabla `usuario_gestor`

| Campo | Tipo | Regla |
|---|---|---|
| `id` | BIGINT PK | auto |
| `nombre` | VARCHAR(120) | obligatorio |
| `email` | VARCHAR(160) | único, minúsculas |
| `password_hash` | VARCHAR(100) | BCrypt |
| `rol` | VARCHAR(20) | `ADMIN` \| `GESTOR` |
| `activo` | BOOLEAN | default `true` |
| `fecha_creacion` | TIMESTAMP | auto |

### 7.2 Componentes

`Usuario`, `Rol`, `UsuarioRepository`, `UsuarioService` (login + CRUD), `JwtService`,
`JwtAuthenticationFilter`, `DataInitializer`, `AuthController`, `UsuarioController`,
`SecurityConfig`, `OpenApiConfig`, `GlobalExceptionHandler`, `RecursoNoEncontradoException`,
`LoginRequest/Response`, `UsuarioRequest/Response`.

### 7.3 Endpoints

| Método | Ruta | Auth | Éxito | Errores |
|---|---|---|---|---|
| POST | `/api/auth/login` | público | 200 `LoginResponse` | 400, 401, 403 |
| GET | `/api/auth/me` | token | 200 | 401 |
| GET | `/api/usuarios` | ADMIN | 200 `List<UsuarioResponse>` | 401, 403 |
| GET | `/api/usuarios/{id}` | ADMIN | 200 | 404 |
| POST | `/api/usuarios` | ADMIN | 201 + `Location` | 400, 409 |
| PUT | `/api/usuarios/{id}` | ADMIN | 200 | 400, 404, 409 |
| PATCH | `/api/usuarios/{id}/estado?activo=` | ADMIN | 200 | 404, 409 |
| DELETE | `/api/usuarios/{id}` | ADMIN | 204 | 404, 409 |

`UsuarioRequest` sirve para POST y PUT; en el PUT la contraseña es opcional (`null` = conservar).
No hay `/password` aparte: un ADMIN la cambia con el mismo PUT.

Documentación interactiva: `GET /swagger-ui.html` y `GET /v3/api-docs` (públicos).

```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiJ9...",
  "tokenType": "Bearer",
  "expiresIn": 28800,
  "usuario": { "id": 1, "nombre": "Gestor Alba Lab", "email": "gestor@corpaliv.cl", "rol": "GESTOR" }
}
```

---

## 8. ms-contenidos — Catálogo (9092)

### 8.1 Base de datos `corpaliv_contenidos`

**`Programa`**: `id`, `nombre`, `resumen`, `descripcion`, `categoria_id`, `imagen_url`,
`estado_publicacion`, `fecha_creacion`, `fecha_actualizacion`.

**`HistoriaImpacto`**: `id`, `titulo`, `resumen`, `contenido`, `imagen_url`, `autorizada`,
`anonimizada`, `estado_publicacion`, `fecha_publicacion`.

**`IndicadorImpacto`**: `id`, `nombre`, `descripcion`, `valor` (DECIMAL), `unidad`, `periodo`,
`fuente`, `fecha_actualizacion`, `publicado`.

**`Categoria`**: `id`, `nombre`, `descripcion`, `tipo` (`PROGRAMA` | `PRODUCTO`).

**`ProductoServicio`**: `id`, `categoria_id`, `nombre`, `descripcion`, `imagen_url`,
`modalidad_consulta`, `disponible`, `publicado`.

Enums: `EstadoPublicacion { BORRADOR, PUBLICADO, ARCHIVADO }`, `TipoCategoria`.

Reglas:
- Anónimo solo ve `PUBLICADO` / `publicado = true`.
- No se publica una historia con `autorizada = false` → **409**.
- No se elimina una categoría en uso → **409**.

> Desviación: la propuesta lista `categoria` como texto en `programa`; usamos `categoria_id`
> porque también define la entidad `categoria`.

### 8.2 Endpoints

| Método | Ruta | Auth | Éxito |
|---|---|---|---|
| GET | `/api/programas?categoriaId` | público | 200 `List` |
| GET | `/api/programas/{id}` | público | 200 / 404 |
| POST · PUT · DELETE | `/api/programas` | ADMIN | 201 · 200 · 204 |
| GET | `/api/historias` · `/{id}` | público | 200 |
| POST · PUT · DELETE | `/api/historias` | ADMIN | 201 · 200 · 204 / 409 |
| GET | `/api/indicadores` | público | 200 |
| POST · PUT · DELETE | `/api/indicadores` | ADMIN | 201 · 200 · 204 |
| GET | `/api/categorias?tipo=` | público | 200 |
| POST · PUT · DELETE | `/api/categorias` | ADMIN | 201 · 200 · 204 / 409 |
| GET | `/api/productos?categoriaId` | público | 200 |
| GET | `/api/productos/{id}` | público | 200 / 404 |
| POST · PUT · DELETE | `/api/productos` | ADMIN | 201 · 200 · 204 |

El estado de publicación se cambia con el mismo `PUT` (`estadoPublicacion` en el cuerpo),
igual que `publicado` en indicadores y productos. No hay endpoints `PATCH` aparte.

### 8.3 Implementación

- Un `Request` por recurso (5 DTOs con `@Valid`); las respuestas son las entidades JPA.
  No hay `*Response` porque ninguna entidad expone campos sensibles.
- `@PreAuthorize("hasRole('ADMIN')")` en las escrituras; `SecurityConfig` deja públicas
  solo las lecturas.
- Semilla en `src/main/resources/data.sql` (SQL idempotente, no `DataSeeder`):
  `spring.sql.init.mode=always` + `defer-datasource-initialization=true`.
- 11 pruebas unitarias: reglas 409, visibilidad pública y borrador.

---

## 9. ms-vinculacion — Solicitudes (9093)

### 9.1 Base de datos `corpaliv_vinculacion`

**`TipoColaboracion`**: `id`, `codigo` (único), `nombre`, `descripcion`, `activo`.
Códigos: `DONACION`, `ALIANZA_RSE`, `VOLUNTARIADO`, `COMPRA`, `CAPACITACION`, `OTRO`.

**`SolicitudColaboracion`**: `id`, `codigo_seguimiento` (UUID único), `nombre_contacto`,
`organizacion`, `email`, `telefono`, `tipo_colaboracion_id`, `programa_id`, `producto_id`,
`mensaje`, `acepta_privacidad`, `estado`, `fecha_creacion`, `fecha_actualizacion`.

Reglas:
- Al menos `email` o `telefono` → si no, 400.
- `acepta_privacidad` debe ser `true` → si no, 400.
- Estado inicial `RECIBIDA`.
- `programa_id` y `producto_id` son referencias lógicas a ms-contenidos, sin FK.

**`HistorialSolicitud`**: `id`, `solicitud_id`, `estado_anterior`, `estado_nuevo`,
`observacion_interna`, `usuario_gestor` (email desde el claim `sub`), `fecha_cambio`.

### 9.2 Máquina de estados

```
RECIBIDA ──► EN_REVISION ──► CONTACTADO ──► CONCRETADO
   │              │              │
   └──────────────┴──────────────┴──────► DESCARTADO
```

| Desde | Permitidos |
|---|---|
| `RECIBIDA` | `EN_REVISION`, `DESCARTADO` |
| `EN_REVISION` | `CONTACTADO`, `DESCARTADO` |
| `CONTACTADO` | `CONCRETADO`, `DESCARTADO` |
| `CONCRETADO` | — terminal |
| `DESCARTADO` | — terminal |

Cada transición escribe historial en la misma transacción. Transición inválida → **409**.

### 9.3 Endpoints

| Método | Ruta | Auth | Éxito | Errores |
|---|---|---|---|---|
| POST | `/api/solicitudes` | público | 201 + `Location` + `codigoSeguimiento` | 400, 409 |
| GET | `/api/solicitudes/seguimiento/{codigo}` | público | 200 (sin datos internos) | 404 |
| GET | `/api/tipos-colaboracion` | público | 200 | — |
| GET | `/api/solicitudes?estado` | GESTOR | 200 `List` | 401, 403 |
| GET | `/api/solicitudes/{id}` | GESTOR | 200 | 404 |
| PATCH | `/api/solicitudes/{id}/estado` | GESTOR | 200 | 400, 404, 409 |
| GET | `/api/solicitudes/{id}/historial` | GESTOR | 200 | 404 |
| GET | `/api/solicitudes/resumen` | GESTOR | 200 | 401 |

```json
{ "estadoNuevo": "CONTACTADO", "observacionInterna": "Se llamó, pidió reunión." }
```

### 9.4 Validación cruzada (opcional)

Con `RestClient` hacia `http://ms-contenidos:9092/api/programas/{id}`. Si responde 404 → 400.
Si no responde, se acepta la solicitud y se registra warning. Se explica como comunicación
síncrona best-effort.

No implementada en la Fase 3: `programaId` y `productoId` se guardan como referencias lógicas.

### 9.5 Implementación

- 2 DTOs: `SolicitudRequest` (alta pública) y `EstadoRequest` (transición). Las respuestas son
  entidades; `HistorialSolicitud.solicitud` lleva `@JsonIgnore` para no anidar la solicitud.
- `EstadoSolicitud.permitePasarA(...)` concentra la máquina de estados; transición inválida → 409.
- El alta escribe el primer historial (`null → RECIBIDA`, usuario `sistema`). Cada transición
  guarda el historial en la misma transacción con el email del token (`Authentication.getName()`).
- `DataInitializer` siembra 6 tipos y 3 solicitudes (una en `RECIBIDA`, una en `CONTACTADO`
  pasando por `EN_REVISION`, una en `DESCARTADO`), solo si las tablas están vacías.
- 8 pruebas unitarias de reglas y transiciones.

---

## 10. api-gateway (9090)

### 10.1 Responsabilidades

1. Enrutar por prefijo de ruta.
2. Validar el JWT en el borde, con lista blanca de endpoints públicos.
3. Aplicar CORS (útil para Swagger y pruebas desde navegador).
4. Exponer `/actuator/health`.

**No** tiene lógica de negocio, base de datos ni entidades.

### 10.2 Dependencias

```xml
<dependency>
  <groupId>org.springframework.cloud</groupId>
  <artifactId>spring-cloud-starter-gateway-server-webflux</artifactId>
</dependency>
<dependency>
  <groupId>org.springframework.boot</groupId>
  <artifactId>spring-boot-starter-oauth2-resource-server</artifactId>
</dependency>
<dependency>
  <groupId>org.springframework.boot</groupId>
  <artifactId>spring-boot-starter-actuator</artifactId>
</dependency>
```

Y en `<dependencyManagement>`:

```xml
<dependency>
  <groupId>org.springframework.cloud</groupId>
  <artifactId>spring-cloud-dependencies</artifactId>
  <version>2025.0.3</version>
  <type>pom</type>
  <scope>import</scope>
</dependency>
```

### 10.3 `application.yml`

```yaml
server:
  port: 9090

spring:
  application:
    name: api-gateway
  cloud:
    gateway:
      server:
        webflux:
          routes:
            - id: ms-admin
              uri: ${MS_ADMIN_URL:http://localhost:9091}
              predicates:
                - Path=/api/auth/**,/api/usuarios/**
            - id: ms-contenidos
              uri: ${MS_CONTENIDOS_URL:http://localhost:9092}
              predicates:
                - Path=/api/programas/**,/api/historias/**,/api/indicadores/**,/api/categorias/**,/api/productos/**
            - id: ms-vinculacion
              uri: ${MS_VINCULACION_URL:http://localhost:9093}
              predicates:
                - Path=/api/solicitudes/**,/api/tipos-colaboracion/**

jwt:
  secret: ${JWT_SECRET}
  issuer: corpaliv-ms-admin

management:
  endpoints:
    web:
      exposure:
        include: health,info
```

Sin `StripPrefix`: la ruta llega igual al servicio, así que los controladores conservan
`/api/...` y el mismo endpoint funciona por 9090 o directo por 9091/9092/9093.

### 10.4 `SecurityConfig` (reactivo)

```java
@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {

    @Bean
    ReactiveJwtDecoder jwtDecoder(@Value("${jwt.secret}") String secret,
                                  @Value("${jwt.issuer:corpaliv-ms-admin}") String issuer) {
        return buildDecoder(secret, issuer);
    }

    static ReactiveJwtDecoder buildDecoder(String secret, String issuer) {
        byte[] decoded = Base64.getDecoder().decode(secret);      // falla si no es Base64
        if (decoded.length < 32) {
            throw new IllegalStateException("jwt.secret debe decodificar al menos 32 bytes (256 bits)");
        }
        SecretKey key = new SecretKeySpec(decoded, "HmacSHA256");
        NimbusReactiveJwtDecoder decoder = NimbusReactiveJwtDecoder.withSecretKey(key)
                .macAlgorithm(MacAlgorithm.HS256)
                .build();
        decoder.setJwtValidator(JwtValidators.createDefaultWithIssuer(issuer));
        return decoder;
    }

    @Bean
    SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http) {
        return http
            .csrf(ServerHttpSecurity.CsrfSpec::disable)
            .cors(Customizer.withDefaults())
            .authorizeExchange(ex -> ex
                .pathMatchers("/actuator/health", "/actuator/info").permitAll()
                .pathMatchers(HttpMethod.OPTIONS).permitAll()
                .pathMatchers(HttpMethod.POST, "/api/auth/login").permitAll()
                .pathMatchers(HttpMethod.GET,
                        "/api/programas/**", "/api/historias/**", "/api/indicadores/**",
                        "/api/categorias/**", "/api/productos/**",
                        "/api/tipos-colaboracion", "/api/solicitudes/seguimiento/**").permitAll()
                .pathMatchers(HttpMethod.POST, "/api/solicitudes").permitAll()
                .anyExchange().authenticated())
            .oauth2ResourceServer(oauth -> oauth.jwt(Customizer.withDefaults()))
            .build();
    }
}
```

El decoder fija `HS256` y exige `iss = corpaliv-ms-admin`: un token firmado con otro secreto u
otro emisor se rechaza con 401 en el borde. Las pruebas lo comprueban sin contexto Spring.

### 10.5 CORS

```java
@Bean
CorsConfigurationSource corsConfigurationSource() {
    CorsConfiguration cfg = new CorsConfiguration();
    cfg.setAllowedOriginPatterns(List.of("*"));
    cfg.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
    cfg.setAllowedHeaders(List.of("*"));
    cfg.setExposedHeaders(List.of("Location"));
    UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
    source.registerCorsConfiguration("/**", cfg);
    return source;
}
```

### 10.6 Verificación del gateway

```bash
curl -i http://localhost:9090/actuator/health                    # 200
curl -i http://localhost:9090/api/programas                      # 200 sin token
curl -i http://localhost:9090/api/solicitudes                    # 401 sin token
curl -i -H "Authorization: Bearer $TOKEN" http://localhost:9090/api/solicitudes   # 200
curl -i http://localhost:9090/api/no-existe                      # 404
```

Si `/api/programas` devuelve 404, casi siempre es la clave de rutas mal escrita
(`spring.cloud.gateway.routes` en vez de `spring.cloud.gateway.server.webflux.routes`).

### 10.7 Implementación

```
api-gateway/src/main/
├── java/cl/corpaliv/gateway/
│   ├── ApiGatewayApplication.java
│   └── config/SecurityConfig.java   # decoder HS256 + issuer, whitelist y CORS
└── resources/application.yml        # rutas, jwt.issuer, actuator
```

- No tiene controladores, entidades ni base de datos: solo enruta y autentica.
- 5 pruebas del decoder: firma válida, otro secreto, otro issuer, secreto no Base64 y secreto corto.
- El gateway no expone Swagger; cada servicio conserva el suyo en su puerto.

---

## 11. Docker

### 11.1 Dockerfile (idéntico en los 4 módulos)

```dockerfile
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /src
COPY pom.xml .
RUN mvn -B -q dependency:go-offline
COPY src ./src
RUN mvn -B -q clean package -DskipTests

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /src/target/*.jar app.jar
EXPOSE 9091
ENTRYPOINT ["java","-jar","/app/app.jar"]
```

### 11.2 `docker-compose.yml`

```yaml
x-jwt-env: &jwt-env
  JWT_SECRET: ${JWT_SECRET}

services:
  mysql:
    image: mysql:8.4
    command: --character-set-server=utf8mb4 --collation-server=utf8mb4_unicode_ci
    environment:
      MYSQL_ROOT_PASSWORD: ${MYSQL_ROOT_PASSWORD}
    ports:
      - "3307:3306"
    volumes:
      - mysql-data:/var/lib/mysql
      - ./db/init:/docker-entrypoint-initdb.d:ro
    healthcheck:
      test: ["CMD", "mysqladmin", "ping", "-h", "127.0.0.1", "-uroot", "-p${MYSQL_ROOT_PASSWORD}"]
      interval: 5s
      timeout: 5s
      retries: 20

  ms-admin:
    build: ./ms-admin
    ports: ["9091:9091"]
    environment:
      <<: *jwt-env
      SPRING_DATASOURCE_URL: jdbc:mysql://mysql:3306/corpaliv_admin?serverTimezone=UTC
      SPRING_DATASOURCE_USERNAME: root
      SPRING_DATASOURCE_PASSWORD: ${MYSQL_ROOT_PASSWORD}
    depends_on:
      mysql: { condition: service_healthy }

  ms-contenidos:
    build: ./ms-contenidos
    ports: ["9092:9092"]
    environment:
      <<: *jwt-env
      SPRING_DATASOURCE_URL: jdbc:mysql://mysql:3306/corpaliv_contenidos?serverTimezone=UTC
      SPRING_DATASOURCE_USERNAME: root
      SPRING_DATASOURCE_PASSWORD: ${MYSQL_ROOT_PASSWORD}
    depends_on:
      mysql: { condition: service_healthy }

  ms-vinculacion:
    build: ./ms-vinculacion
    ports: ["9093:9093"]
    environment:
      <<: *jwt-env
      SPRING_DATASOURCE_URL: jdbc:mysql://mysql:3306/corpaliv_vinculacion?serverTimezone=UTC
      SPRING_DATASOURCE_USERNAME: root
      SPRING_DATASOURCE_PASSWORD: ${MYSQL_ROOT_PASSWORD}
    depends_on:
      mysql: { condition: service_healthy }

  api-gateway:
    build: ./api-gateway
    ports: ["9090:9090"]
    environment:
      <<: *jwt-env
      MS_ADMIN_URL: http://ms-admin:9091
      MS_CONTENIDOS_URL: http://ms-contenidos:9092
      MS_VINCULACION_URL: http://ms-vinculacion:9093
    depends_on:
      - ms-admin
      - ms-contenidos
      - ms-vinculacion

volumes:
  mysql-data:
```

### 11.3 `.env.example`

```
JWT_SECRET=cambiar_por_openssl_rand_base64_48
MYSQL_ROOT_PASSWORD=corpaliv_dev_2026
```

### 11.4 `db/init/01-databases.sql`

```sql
CREATE DATABASE IF NOT EXISTS corpaliv_admin       CHARACTER SET utf8mb4;
CREATE DATABASE IF NOT EXISTS corpaliv_contenidos  CHARACTER SET utf8mb4;
CREATE DATABASE IF NOT EXISTS corpaliv_vinculacion CHARACTER SET utf8mb4;
```

### 11.5 Arranque

```bash
cp .env.example .env
docker compose up --build
docker compose ps
```

Cinco contenedores: `mysql`, `ms-admin`, `ms-contenidos`, `ms-vinculacion`, `api-gateway`.

El día de la defensa: `docker compose up` **sin** `--build`, con las imágenes ya construidas.

---

## 12. Datos semilla (idempotentes)

No se usa Liquibase en el MVP. Liquibase corre **antes** de que Hibernate cree las tablas
(`ddl-auto=update`), así que un changelog SQL fallaría al insertar en tablas inexistentes.

Hay dos mecanismos, ambos idempotentes al reiniciar:

- **`ms-admin` y `ms-vinculacion` → `DataInitializer`**: `CommandLineRunner` que inserta solo
  si la tabla está vacía. En admin necesita `PasswordEncoder` (BCrypt).
- **`ms-contenidos` → `data.sql`**: `spring.sql.init.mode=always` +
  `defer-datasource-initialization=true` ejecuta el script **después** del DDL de Hibernate.
  Cada fila usa `INSERT ... SELECT ... WHERE NOT EXISTS (id)`, así no duplica en cada arranque.

| Servicio | Datos |
|---|---|
| ms-admin | `admin@corpaliv.cl` / `Admin123!` (ADMIN), `gestor@corpaliv.cl` / `Gestor123!` (GESTOR) |
| ms-contenidos | 5 categorías, 4 programas (3 publicados), 3 historias (1 anonimizada), 4 indicadores, 4 productos |
| ms-vinculacion | 6 tipos de colaboración, 3 solicitudes en estados distintos |

En `ms-admin` las contraseñas se hashean con el mismo `PasswordEncoder` (BCrypt) en tiempo de
ejecución, así que no hay hashes pegados a mano. Las claves de prueba van en el README solo
para la demo.

> Mejora futura: Liquibase con `ddl-auto=validate` y un changelog que solo inserta datos,
> una vez que las tablas ya existen por migración.

---

## 13. Plan de pruebas

| Nivel | Herramienta | Qué cubre |
|---|---|---|
| Unitario | JUnit 5 + Mockito | `JwtService`, `UsuarioService`, matriz de estados, regla `autorizada` |
| Web | `@WebMvcTest` + MockMvc | `ResponseEntity`, 400, 401/403 por rol, 404, 409 |
| Integración | `@SpringBootTest` + Testcontainers MySQL | persistencia, unicidad de email, transacción de historial |
| **Gateway** | script `curl` | que cada ruta pública responda sin token y cada privada con 401 |
| Smoke | `.http` / script | login → token → endpoint protegido |
| Manual | Postman | colección en `docs/postman_collection.json` |
| App | Retrofit + MockWebServer | interceptor `Bearer`, 401 limpia sesión |

### Casos obligatorios

1. Login correcto → 200 + JWT; password mala → 401.
2. `GET /api/solicitudes` sin token → 401 (por el gateway); con GESTOR → 200; con rol insuficiente → 403.
3. `POST /api/solicitudes` sin `acepta_privacidad` → 400.
4. `CONCRETADO → EN_REVISION` → 409 y sin historial.
5. Publicar historia con `autorizada=false` → 409.
6. Token expirado → 401.
7. **Cada endpoint público responde por el puerto 9090 sin token.** Si alguno da 401, falta en la
   lista blanca del gateway.

### Prueba que se ejecuta en vivo (IE 3.2.1)

`SolicitudEstadoServiceTest` — JUnit puro, sin Spring ni MySQL, menos de 2 segundos:

- `RECIBIDA → EN_REVISION` permitido.
- `CONCRETADO → EN_REVISION` lanza `ResponseStatusException` con 409.
- `DESCARTADO` no admite transiciones.
- Cada transición válida genera exactamente un historial (repositorios mockeados).

Al explicarla: propósito (proteger la regla), implementación (qué se mockea) y validación
(el resultado de `mvn test`).

---

## 14. Fases de implementación

| Fase | Entregable | Cierre | Estado |
|---|---|---|---|
| 0 | 4 esqueletos + poms + `docker-compose` | los 4 módulos compilan | ✅ hecha |
| 1 | ms-admin + JWT + BCrypt + seeder | login real devuelve token | ✅ hecha |
| 2 | ms-contenidos + reglas de publicación | catálogo público sin token | ✅ hecha |
| 3 | ms-vinculacion + estados + historial | flujo solicitud → contacto → historial | ✅ hecha |
| 4 | api-gateway + rutas + JWT + CORS | los 4 `curl` de §10.6 pasan | ✅ hecha |
| 5 | Docker completo (5 contenedores) | `docker compose up` desde cero, todo operativo | ✅ hecha |
| 6 | Integración Android (Retrofit, interceptor, sesión) | app contra `10.0.2.2:9090` | ⏳ |
| 7 | Swagger, Postman, README, Trello | documentación reproducible | ⏳ |
| 8 | Ensayo + modificación en vivo | guion de 15 min sin fallos | ⏳ |

### 14.0 Verificación real de Fase 0 y Fase 1

| Comprobación | Resultado |
|---|---|
| `mvn package` en los 4 módulos | BUILD SUCCESS |
| `mvn test` en `ms-admin` | 12 pruebas, 0 fallos (`UsuarioServiceTest` 7, `JwtServiceTest` 5) |
| `docker compose up -d mysql` | contenedor `backend-mysql-1` healthy en 3307 |
| `GET /actuator/health` | 200 `{"status":"UP"}` |
| Login admin + `GET /api/auth/me` | 200 |
| `GET /api/usuarios` como ADMIN | 200 |
| Crear usuario | 201 + `Location` |
| Login GESTOR + `/me` | 200 |
| `GET /api/usuarios` como GESTOR | 403 |
| Sin token / token basura | 401 |
| Password incorrecta | 401 |
| Header del token | `eyJhbGciOiJIUzI1NiJ9` (HS256 confirmado) |
| `docker compose config --quiet` | sin errores |

### 14.0.1 Verificación real de Fase 2 y Fase 3

| Comprobación | Resultado |
|---|---|
| `mvn test` en `ms-contenidos` | 11 pruebas, 0 fallos |
| `mvn test` en `ms-vinculacion` | 8 pruebas, 0 fallos |
| Catálogo público (programas/historias/indicadores/productos) | solo `PUBLICADO` / `publicado=true` |
| Borrador por id como anónimo / ADMIN | 404 / 200 |
| Escrituras sin token / GESTOR / ADMIN | 401 / 403 / 201-200-204 |
| Publicar historia sin autorización | 409 |
| Eliminar categoría en uso | 409 |
| `data.sql` en base vacía | 5 categorías, 4 programas, 3 historias, 4 indicadores, 4 productos |
| Alta pública de solicitud | 201 + `codigoSeguimiento` UUID |
| Seguimiento público por código | 200; código inexistente 404 |
| Solicitud sin email/teléfono o sin privacidad | 400 |
| Gestión de solicitudes sin token / GESTOR | 401 / 200 |
| Transición válida / inválida | 200 + historial / 409 |
| `DataInitializer` tras reiniciar | sin duplicados (6 tipos, 3 solicitudes) |

### 14.0.2 Verificación real de Fase 4 (gateway en 9090)

| Comprobación | Resultado |
|---|---|
| `mvn test` en `api-gateway` | 5 pruebas, 0 fallos |
| `/actuator/health` por 9090 | 200 `UP` |
| `POST /api/auth/login` por el gateway | 200 (ADMIN y GESTOR) |
| Rutas públicas por 9090 (programas, historias, indicadores, productos, categorías, tipos) | 200 |
| `POST /api/solicitudes` público | 201 + estado `RECIBIDA` |
| `GET /api/solicitudes` sin token / con GESTOR | 401 / 200 |
| `GET /api/usuarios` ADMIN / GESTOR | 200 / 403 |
| `PATCH /api/solicitudes/{id}/estado` con GESTOR | 200 |
| Recurso inexistente (solicitud, programa, ruta) | 404 |
| Preflight `OPTIONS` con `Origin` | 200 + cabeceras CORS |

### 14.0.3 Verificación real de Fase 5 (Docker, 5 contenedores)

| Comprobación | Resultado |
|---|---|
| `docker compose build --parallel` | 4 imágenes construidas |
| `docker compose down -v` + `up -d` desde cero | MySQL sano y 4 servicios `Up` |
| `db/init/01-databases.sql` | crea las 3 bases al inicializar el volumen |
| Health por host 9090/9091/9092/9093 | 200 en los cuatro |
| Catálogo público por 9090 | programas, historias, indicadores, categorías, productos y tipos |
| Login ADMIN/GESTOR por 9090 | 200; contraseña incorrecta 401 |
| Alta pública de solicitud + seguimiento | 201 + 200 |
| Gestión de solicitudes (lista, PATCH, historial, resumen) | 200 con JWT de GESTOR |
| Contenidos: crear borrador, publicar, borrar | 201 / 200 / 204 |
| Visibilidad: borrador anónimo / ADMIN | 404 / 200 |
| `GET /api/usuarios` ADMIN / GESTOR | 200 / 403 |
| Reinicio de los servicios con el mismo volumen | conteos sin cambios (semillas idempotentes) |
| Batería E2E por 9090 | 78 comprobaciones, 0 fallos (auth, usuarios, contenidos y solicitudes) |

La batería recorre: login válido/incorrecto, `me`, CRUD de usuarios con roles, visibilidad de
borradores, CRUD de las 5 entidades de contenidos, reglas 409, alta y seguimiento de solicitudes,
máquina de estados, historial, resumen, 401/403/404 y preflight CORS.

### 14.1 Modificación en vivo ensayada (IE 3.1.3 — 40%)

| Opción | Cambios | Toca |
|---|---|---|
| **A. Campo `destacado` en programa** (recomendada) | columna + DTO + filtro `?destacado=true` + badge en la app | BD + microservicio + app |
| B. Endpoint de estadísticas | `GET /api/solicitudes/resumen` + tarjeta | microservicio + app |
| C. Nuevo estado `EN_ESPERA` | enum + matriz + test + chip | BD + microservicio + app |

Preparación:
- Rama `demo/modificacion` con el cambio resuelto, para mostrar el diff al cierre.
- Columna creada en una base de prueba, no en la de la demo.
- Comando de reinicio: `docker compose up -d --build ms-contenidos`.
- Un test que falla antes y pasa después.
- Ensayo cronometrado, dos veces.

---

## 15. Riesgos y mitigaciones

| Riesgo | Mitigación |
|---|---|
| Starter o clave de rutas del gateway mal escritos | Usar `spring-cloud-starter-gateway-server-webflux` y `spring.cloud.gateway.server.webflux.routes` (§10) |
| Lista blanca del gateway incompleta | Smoke test de §13 que recorre todos los endpoints públicos por 9090 |
| Spring Cloud incompatible con Boot | Boot 3.5.x ↔ Spring Cloud 2025.0.x |
| Firma y validación con claves distintas | Base64 en los 4 módulos + test con token real |
| Gateway no arranca en la defensa | Construir imágenes antes; `docker compose up` sin `--build` |
| Secreto filtrado en el repo | `.env` fuera de Git + `.env.example` |
| Mezclar versiones de Boot como la guía | 3.5.x en los 4 módulos |
| `ddl-auto=update` en producción | Aceptable en el MVP; Liquibase + `validate` como mejora |
| Liquibase falla antes de crear tablas | Semilla en `DataInitializer` (admin, vinculación) o `data.sql` (contenidos), no en changelog (§12) |
| jjwt firma HS384 y el decoder espera HS256 | `signWith(key, Jwts.SIG.HS256)` + test de regresión (§4) |
| Emulador no alcanza `localhost` | `10.0.2.2` en emulador, IP LAN en teléfono |
| `*.apk` / `*.jks` ignorados por Git | Agregar excepciones antes de EP4 (fuera del backend) |
| Modificación en vivo fallida | Ensayarla dos veces; rama con el cambio ya resuelto |

---

## 16. Guion de defensa (15 min)

| Min | IE | Qué mostrar |
|---|---|---|
| 0–2 | 3.1.1 | App: inicio → programas → detalle → solicitud → confirmación |
| 2–5 | 3.1.2 | Diagrama, entidades, endpoints y un `SELECT` en MySQL |
| 5–6 | — | Recorrido de una request: app → 9090 → servicio → BD |
| 6–10 | **3.1.3** | **Modificación en vivo** + reinicio del servicio |
| 10–12 | 3.2.1 | Ejecutar `SolicitudEstadoServiceTest` |
| 12–13 | 3.2.2 | Cómo ese test evita un estado inválido en producción |
| 13–14 | 3.3.1 | `keytool` + `signingConfig` + APK y `.jks` |
| 14–15 | 3.3.2 | GitHub (commits propios) y Trello (tarjetas) |

### Checklist técnico

1. `docker compose ps`: 5 contenedores arriba.
2. `POST /api/auth/login` por 9090 y token pegado en Postman.
3. Explicar stateless y la doble validación (gateway + servicio).
4. Demostrar 401 sin token y 403 con rol insuficiente.
5. Crear solicitud como visitante y mostrar el `codigoSeguimiento`.
6. Entrar como GESTOR, cambiar estado, mostrar historial.
7. Intentar una transición inválida → 409.
8. Mostrar `ResponseEntity` y `ResponseStatusException` en el código.
9. Justificar BCrypt sobre SHA-1 y el secreto por entorno.
10. Mostrar que cada servicio solo consulta sus tablas.
