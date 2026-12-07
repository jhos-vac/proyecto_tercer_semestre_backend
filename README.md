# proyecto_tercer_semestre_backend

Backend del proyecto *piensa*: gestiona proyectos, las habilidades que piden y los usuarios que las tienen.

**Stack:** Kotlin 2.0 · Spring Boot 3.5 · Java 21 · PostgreSQL · Flyway · Maven

## Cómo ejecutarlo

1. Crea una base vacía en PostgreSQL llamada `piensa`.
2. Define las variables de entorno (en IntelliJ: *Run → Edit Configurations → Environment variables*):

   | Variable | Obligatoria | Valor por defecto |
   |---|---|---|
   | `DB_PASSWORD` | Sí | — |
   | `DB_USERNAME` | No | `postgres` |
   | `DB_URL` | No | `jdbc:postgresql://localhost:5432/piensa` |
   | `CORS_ALLOWED_ORIGINS` | No | `http://localhost:3000` |

3. Ejecuta la app. Flyway crea las tablas solo y la API queda en `http://localhost:8081`.

## Tests

```
mvnw verify
```

Los tests usan H2 en memoria, así que no necesitan PostgreSQL.

## Endpoints

| Método | Ruta | Respuesta |
|---|---|---|
| GET | `/skills`, `/projects`, `/users` | 200 |
| GET | `/skills/{id}`, `/projects/{id}`, `/users/{id}` | 200 · 404 |
| POST | `/skills`, `/projects`, `/users` | 201 · 400 · 404 · 409 |
| PUT | `/skills/{id}`, `/projects/{id}`, `/users/{id}` | 200 · 400 · 404 · 409 |
| PATCH | `/skills/{id}`, `/projects/{id}`, `/users/{id}` | 200 · 400 · 404 · 409 |
| DELETE | `/skills/{id}`, `/projects/{id}`, `/users/{id}` | 204 · 404 |
| GET | `/projects/{id}/candidates` | 200 · 404 |

Ejemplo de cuerpo para `POST /projects`:

```json
{
  "title": "API de pagos",
  "budget": 1500.50,
  "deadline": "2026-12-15",
  "workLevel": "Intermedio",
  "workType": "Remoto",
  "skillIds": [1, 2]
}
```

Las correcciones hechas al proyecto original están en [CORRECCIONES.md](CORRECCIONES.md).
