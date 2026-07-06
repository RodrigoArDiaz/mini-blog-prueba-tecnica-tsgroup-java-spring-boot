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

Copiá `.env.example` a `.env` para sobreescribir los valores por defecto. El archivo `.env` no se commitea.

## Desarrollo local (sin Docker para la app)

```bash
docker compose up db -d
./mvnw spring-boot:run
```

Spring Boot usa por defecto `jdbc:postgresql://localhost:5432/miniblog` con las credenciales de `.env.example`.

## Tests

Los tests usan H2 en memoria (perfil `test`) y no requieren PostgreSQL:

```bash
./mvnw test
```

## Stack

- Java 21
- Spring Boot 4.1
- Spring Data JPA
- Flyway (migraciones de esquema)
- PostgreSQL 16
- Maven

## Base de datos

Las tablas se crean con **Flyway** al arrancar la app. Migraciones en `src/main/resources/db/migration/`:

| Migración | Tabla | Columnas (alineadas con Laravel) |
|-----------|-------|----------------------------------|
| `V1__create_users_table.sql` | `users` | `id`, `name`, `email`, `email_verified_at`, `password`, `remember_token`, `created_at`, `updated_at` |
| `V2__create_posts_table.sql` | `posts` | `id`, `user_id`, `title`, `body`, `created_at`, `updated_at` |

Hibernate está en modo `validate` (no modifica el esquema; Flyway es la fuente de verdad).

## Estado actual

- [x] Docker Compose (app + PostgreSQL)
- [x] Configuración de base de datos
- [x] Migraciones Flyway (`users`, `posts`)
- [x] Test de contexto de Spring Boot
- [x] `GET /health` — chequeo básico de la API
- [ ] Endpoints de la API (pendiente)
