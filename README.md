# Mini Blog (Prueba Técnica) - Requisito opcional

API REST en **Java + Spring Boot** para el mini-blog de la prueba técnica. Implementación complementaria al proyecto principal en Laravel https://github.com/RodrigoArDiaz/mini-blog-prueba-tecnica-tsgroup. 
Ver [endpoints implementados](#endpoints).

## Stack

- Java 21
- Spring Boot 4.1
- Spring Data JPA
- Spring Security + personal access tokens (Sanctum-compatible)
- Flyway (migraciones de esquema)
- PostgreSQL 16
- Maven

## Requisitos

- [Docker](https://docs.docker.com/get-docker/) y Docker Compose
- Java 21 (solo si querés correr la app o los tests fuera de Docker)


## Levantar el proyecto

Desde un clone limpio:

1. Clonar el repositorio e ingresar al directorio:
   ```bash
   git clone <url-del-repo>
   cd mini-blog-api
   ```

2. Copiar variables de entorno:
   ```bash
   cp .env.example .env
   ```
   (Opcional) Personalizar credenciales o puertos

3. Levantar la app y PostgreSQL:
   ```bash
   docker compose up --build
   ```

4. La API queda disponible en `http://localhost:8080`.

### Detener los servicios

5. Detener contenedores (conserva los datos de PostgreSQL):
   ```bash
   docker compose down
   ```

6. Detener contenedores y eliminar el volumen de la base:
   ```bash
   docker compose down -v
   ```

## Variables de entorno

| Variable | Default | Descripción |
|----------|---------|-------------|
| `POSTGRES_DB` | `miniblog` | Nombre de la base de datos |
| `POSTGRES_USER` | `miniblog` | Usuario de PostgreSQL |
| `POSTGRES_PASSWORD` | `miniblog` | Contraseña de PostgreSQL |
| `POSTGRES_PORT` | `5432` | Puerto expuesto de PostgreSQL |
| `APP_PORT` | `8000` | Puerto expuesto de la API |
| `APP_URL` | `http://localhost:8000` | Base URL para `type` en errores RFC 9457 |

## Endpoints

Endpoints de autenticación (compatibles con API desarrollada en Laravel):

```bash
# Registro
curl -s -X POST http://localhost:8000/api/register \
  -H "Content-Type: application/json" \
  -d '{"name":"Jane Doe","email":"jane@example.com","password":"Password1@","password_confirmation":"Password1@"}'

# Login
curl -s -X POST http://localhost:8000/api/login \
  -H "Content-Type: application/json" \
  -d '{"email":"jane@example.com","password":"Password1@"}'

# Usuario autenticado (requiere Bearer token)
curl -s http://localhost:8000/api/me \
  -H "Authorization: Bearer 1|tu-token-aqui"

# Logout (revoca el token actual)
curl -s -X POST http://localhost:8000/api/logout \
  -H "Authorization: Bearer 1|tu-token-aqui"
```

Adicionalmente, para tests manuales, se puede utilizar la misma colección de Postman documentada en API de Laravel https://github.com/RodrigoArDiaz/mini-blog-prueba-tecnica-tsgroup/blob/develop/public/docs/collection.json

## Tests

Los tests usan H2 en memoria (perfil `test`) y no requieren PostgreSQL ni Java instalado localmente:

```bash
docker compose --profile test run --rm test
```

Para reconstruir la imagen de test tras cambiar dependencias:

```bash
docker compose --profile test run --rm --build test
```
