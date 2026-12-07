# Registro de correcciones

Cada fila es un error del proyecto original, cómo se corrigió y en qué commit está. El detalle de cada cambio se ve en el historial (`git log`).

## 1. Errores que impedían que funcionara

| # | Problema | Corrección | Commit |
|---|---|---|---|
| 1 | La base de datos era de ElephantSQL, un servicio que cerró en 2025: la app no arrancaba. | Conexión a un PostgreSQL configurable por variables de entorno. | `fix: quitar la contraseña…` |
| 2 | Usuario y contraseña de la base escritos en `application.yml` y subidos al repositorio. | Variables `DB_URL`, `DB_USERNAME` y `DB_PASSWORD`. | `fix: quitar la contraseña…` |
| 3 | `findByIdProject(Long)` y `findByIdSkill(Long)` consultaban campos `Int`: Hibernate 6 rechaza la consulta y `/projectSkills` fallaba. | Relaciones JPA reales y consultas derivadas con los tipos correctos. | `fix!: corregir los proyectos…` |
| 4 | `CorsConfig` sin `@Configuration`: Spring nunca la cargaba. Cada controller tenía además un `@CrossOrigin` abierto a cualquier origen. | Una sola configuración global y origen configurable. | `fix: hacer que CORS funcione` |
| 5 | El único test necesitaba la base real, así que siempre fallaba. | Tests con H2 en memoria y perfil `test`. | `test: agregar pruebas de la API` |

## 2. Base de datos

| # | Problema | Corrección |
|---|---|---|
| 6 | Una habilidad pertenecía a un solo proyecto (`skills.id_project`) y cada usuario tenía exactamente una habilidad (`users.id_skill NOT NULL`). | Relaciones muchos a muchos con `project_skill` y `user_skill`. |
| 7 | `estimate DECIMAL(10,5)` se guardaba en un `Int`, así que se perdían los decimales. Los `id` eran `SERIAL` (int) contra `Long` en Kotlin. | `budget NUMERIC(10,2)` + `BigDecimal`; los `id` pasan a `BIGINT`. |
| 8 | Nombres engañosos: `estimated_time` era una fecha, `states` un estado y `contact` un teléfono. | `deadline`, `status` (enum) y `phone`. |
| 9 | Ninguna restricción: todo aceptaba `NULL` y el email se podía repetir. | `NOT NULL`, `UNIQUE`, `CHECK` y `ON DELETE CASCADE`. |
| 10 | `baselineOnMigrate` + `baselineVersion: 1`: en una base con tablas, la V1 se habría marcado como aplicada sin ejecutarse. | Se usa la configuración por defecto de Flyway. |

Se reescribió la V1 en vez de crear una V2 porque la única base que la tenía aplicada ya no existe. En una base en uso, una migración aplicada nunca se edita.

## 3. Diseño REST y códigos HTTP

| # | Problema | Corrección |
|---|---|---|
| 11 | Rutas inconsistentes: `/project`, `/skills`, `/projectSkills`. | Sustantivos en plural: `/projects`, `/skills`, `/users`. |
| 12 | PUT y PATCH tomaban el `id` del body. | El `id` va en la URL: `PUT /projects/{id}`. |
| 13 | Los controllers recibían la entidad: un POST con `"id"` sobrescribía un registro existente. | DTO de entrada (`*Request`) y de salida (`*Response`). |
| 14 | POST respondía 200. | 201 Created; DELETE responde 204. |
| 15 | No había GET por id ni DELETE, y `/project` no tenía PATCH. | GET por id, PUT, PATCH y DELETE en los tres recursos. |

## 4. Servicios

| # | Problema | Corrección |
|---|---|---|
| 16 | `try/catch (Exception)` convertía cualquier error en 404, incluso una caída de la base. | Excepciones propias y `GlobalExceptionHandler` (400, 404, 409). |
| 17 | El PATCH copiaba `fullname` aunque llegara `null` (borraba el dato) e ignoraba los demás campos. | `*PatchRequest` en los tres recursos: solo cambia lo que llega. |
| 18 | Ningún `@Transactional`. | `@Transactional` en escrituras y `readOnly` en lecturas. |
| 19 | `/projectSkills` hacía una consulta por cada proyecto y otra por cada skill (problema N+1). | `@EntityGraph` y `GET /projects/{id}/candidates` con una consulta derivada. |
| 20 | `spring-boot-starter-validation` estaba instalado pero no se usaba. | `@Valid` y anotaciones de validación en los DTO. |

## 5. *Código limpio* y proyecto

| # | Problema | Corrección |
|---|---|---|
| 21 | Inyección por campo (`@Autowired lateinit var`). | Inyección por constructor. |
| 22 | Clases en plural (`Users`, `Skills`), métodos vagos (`updateData`), variables engañosas (`response` para una entidad), paquete `Dto` con mayúscula. | `User`, `Skill`, `patch`, nombres que dicen lo que son y paquete `dto`. |
| 23 | El mismo try/catch repetido en los tres services, con mensajes inconsistentes. | Un solo manejador de errores. |
| 24 | Código muerto: `jpa-named-queries.properties`, que además usaba SQL nativo donde se espera JPQL. | Eliminado. |
| 25 | Spring Boot 3.1 (sin soporte) y Kotlin 1.8. | Spring Boot 3.5.16, Kotlin 2.0.21 y Java 21. |
| 26 | Faltaba `flyway-database-postgresql`, obligatorio desde Flyway 10. | Agregado. |
| 27 | Workflow de Node.js en un proyecto Kotlin, más el demo de GitHub. | `ci.yml`: compila y corre los tests en cada push. |

## Fuera del alcance

Para no pasar a nivel avanzado, no se agregó autenticación (JWT y roles), paginación ni el cambio de nombre del paquete base.

## Evidencias

**Tests automáticos** (`mvnw verify`, en `src/test`): 201 al crear, 404 si no existe, 400 con detalle por campo, 409 por email repetido, 204 al eliminar, POST con `id` que ya no sobrescribe, PATCH que solo cambia lo enviado (proyectos y usuarios) y filtro de candidatos.

**Migración V1 probada en PostgreSQL 16:**

```
INSERT con email repetido   -> ERROR: duplicate key value violates unique constraint "users_email_key"
INSERT con budget -1        -> ERROR: violates check constraint "projects_budget_check"
INSERT con status 'RARO'    -> ERROR: violates check constraint "users_status_check"
INSERT de usuario sin status -> status = ACTIVE (valor por defecto)
DELETE de una habilidad     -> sus filas en project_skill y user_skill se borran en cascada
```
