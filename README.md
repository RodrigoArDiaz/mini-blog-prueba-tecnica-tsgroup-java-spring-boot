# mini-blog-api

API REST en **Java + Spring Boot** para el mini-blog de la prueba técnica. Implementación complementaria al proyecto principal en Laravel.

## Requisitos

- [Docker](https://docs.docker.com/get-docker/) y Docker Compose
- Java 21 (solo si querés correr la app o los tests fuera de Docker)

## Levantar el proyecto

Desde un clone limpio:

```bash
git clone <url-del-repo>
cd mini-blog-api

cp .env.example .env   # opcional: personalizar credenciales y puertos

docker compose up --build
```

La API queda disponible en `http://localhost:8080`.

Verificar que la app responde:

```bash
curl -s http://localhost:8080/health
# {"status":"ok"}
```

Para detener los servicios:

```bash
docker compose down        # conserva los datos de PostgreSQL
docker compose down -v     # elimina también el volumen de la base
```

## Variables de entorno

| Variable | Default | Descripción |
|----------|---------|-------------|
| `POSTGRES_DB` | `miniblog` | Nombre de la base de datos |
| `POSTGRES_USER` | `miniblog` | Usuario de PostgreSQL |
| `POSTGRES_PASSWORD` | `miniblog` | Contraseña de PostgreSQL |
| `POSTGRES_PORT` | `5432` | Puerto expuesto de PostgreSQL |
| `APP_PORT` | `8080` | Puerto expuesto de la API |
| `APP_URL` | `http://localhost:8000` | Base URL para `type` en errores RFC 9457 |

Copiá `.env.example` a `.env` para sobreescribir los valores por defecto. El archivo `.env` no se commitea.

## Autenticación

Endpoints compatibles con Sanctum (misma estructura JSON que Laravel):

```bash
# Registro
curl -s -X POST http://localhost:8080/api/register \
  -H "Content-Type: application/json" \
  -d '{"name":"Jane Doe","email":"jane@example.com","password":"Password1@","password_confirmation":"Password1@"}'

# Login
curl -s -X POST http://localhost:8080/api/login \
  -H "Content-Type: application/json" \
  -d '{"email":"jane@example.com","password":"Password1@"}'

# Usuario autenticado (requiere Bearer token)
curl -s http://localhost:8080/api/me \
  -H "Authorization: Bearer 1|tu-token-aqui"

# Logout (revoca el token actual)
curl -s -X POST http://localhost:8080/api/logout \
  -H "Authorization: Bearer 1|tu-token-aqui"
```

Respuesta exitosa:

```json
{
  "data": {
    "user": { "id": 1, "name": "...", "email": "...", "created_at": "...", "updated_at": "..." },
    "token": "1|..."
  }
}
```

## Stack

- Java 21
- Spring Boot 4.1
- Spring Data JPA
- Spring Security + personal access tokens (Sanctum-compatible)
- Flyway (migraciones de esquema)
- PostgreSQL 16
- Maven

## Base de datos

Migraciones Flyway en `src/main/resources/db/migration/`:

| Migración | Tabla |
|-----------|-------|
| `V1__create_users_table.sql` | `users` |
| `V2__create_posts_table.sql` | `posts` |
| `V3__create_personal_access_tokens_table.sql` | `personal_access_tokens` |

## Estado actual

- [x] Docker Compose (app + PostgreSQL)
- [x] Migraciones Flyway
- [x] `GET /health`
- [x] `POST /api/register` y `POST /api/login` (Sanctum-like)
- [x] `POST /api/logout` y `GET /api/me` (rutas protegidas)
- [ ] Endpoints de posts (pendiente)
