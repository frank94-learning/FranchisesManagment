# Franchise Management API

API REST reactiva para la gestión de franquicias, sucursales y productos, desarrollada con **Spring Boot 4.2**, **WebFlux**, **Spring Data R2DBC**, **PostgreSQL (Supabase)** y **Arquitectura Hexagonal**.

---

## Stack Tecnológico

- **Java 21** & **Maven Wrapper (`mvnw`)**
- **Spring Boot 4.2.0** (Spring WebFlux + Netty)
- **Spring Data R2DBC** (`r2dbc-postgresql`) para persistencia reactiva no bloqueante
- **Flyway** (con driver JDBC de PostgreSQL) para migraciones versionadas de esquema
- **PostgreSQL** en la nube con **Supabase** (Session pooler)
- **Springdoc OpenAPI 3.2.1** (Swagger UI)
- **JUnit 5, Mockito, Reactor `StepVerifier`, `WebTestClient` y Testcontainers**
- **Docker** (multi-stage build)

---

## Arquitectura y Decisiones de Diseño

El proyecto sigue una **Arquitectura Hexagonal (Ports & Adapters)** donde el núcleo de negocio (`domain` y `application`) no depende de frameworks ni de infraestructura:

```text
src/main/java/com/franchise/management
├── domain
│   ├── model           # Franchise, Branch, Product, TopStockProduct (Java records)
│   ├── exception       # ResourceNotFoundException, DuplicateResourceException, BusinessRuleException
│   └── port
│       ├── in          # Casos de uso (interfaces)
│       └── out         # Puertos de repositorio (interfaces)
├── application
│   └── usecase         # Implementación reactiva de los casos de uso (sin anotaciones Spring)
└── infrastructure
    ├── config          # UseCaseConfig (inyección de beans)
    ├── entrypoint/rest # Controladores WebFlux, DTOs, mappers y GlobalErrorHandler
    └── persistence/r2dbc # Entidades @Table, repositorios R2DBC y adaptadores
```

## Requisitos Previos

- **Java 21+** (si se ejecuta sin Docker)
- **Docker** (para ejecutar en contenedor o correr los tests de integración con Testcontainers)
- Una base de datos **PostgreSQL** (Supabase o local)

---

## Configuración de Entorno (Supabase)

1. Copiar la plantilla de variables de entorno:
   ```bash
   cp .env.example .env
   ```
2. En el proyecto de Supabase, ir a **Project Settings → Database → Connect → Session pooler** y completar `.env`:
   ```properties
   DB_HOST=aws-0-<region>.pooler.supabase.com
   DB_PORT=5432
   DB_NAME=postgres
   DB_USER=postgres.<project-ref>
   DB_PASSWORD=<tu-password>
   DB_SSL_MODE=REQUIRE
   DB_JDBC_SSL_MODE=require
   DB_POOL_MAX_SIZE=5
   ```

---

## Cómo Ejecutar en Local

### Con Maven Wrapper

```bash
# Windows (PowerShell)
.\mvnw.cmd spring-boot:run

# Linux / macOS
./mvnw spring-boot:run
```

Al iniciar, Flyway aplicará automáticamente la migración [V1\_\_init_schema.sql](src/main/resources/db/migration/V1__init_schema.sql).

### Con Docker

```bash
# Usando .env (conectado a Supabase)
docker compose up --build
```

Si desea levantar la aplicación junto con un PostgreSQL local en lugar de Supabase, ajustar `.env` con `DB_HOST=postgres`, `DB_USER=postgres`, `DB_PASSWORD=postgres`, `DB_SSL_MODE=DISABLE`, `DB_JDBC_SSL_MODE=disable` y ejecutar:

```bash
docker compose --profile local-db up --build
```

### Datos de prueba (opcional)

Una vez creadas las tablas, puedes ejecutar el script [scripts/seed.sql](scripts/seed.sql) en el **SQL Editor** de Supabase para insertar franquicias, sucursales y productos de ejemplo.

---

## Despliegue en la Nube (Render)

La aplicación se encuentra desplegada en **Render** usando el [Dockerfile](Dockerfile):

- **URL base:** `https://franchisesmanagment.onrender.com`
- **Swagger UI:** `https://franchisesmanagment.onrender.com/swagger-ui.html`
- **Health Check:** `https://franchisesmanagment.onrender.com/actuator/health`

El repositorio también incluye [.github/workflows/ci.yml](.github/workflows/ci.yml) para ejecutar `mvnw test` automáticamente en cada push o pull request.

---

## Documentación de la API

Con la aplicación en ejecución:

- **Swagger UI:** `http://localhost:8080/swagger-ui.html`
- **OpenAPI JSON:** `http://localhost:8080/v3/api-docs`
- **Health Check:** `http://localhost:8080/actuator/health`

### Endpoints

| Método   | Ruta                                                  | Descripción                                             | Código OK |
| -------- | ----------------------------------------------------- | ------------------------------------------------------- | --------- |
| `GET`    | `/api/v1/franchises`                                  | Listar todas las franquicias                            | `200`     |
| `POST`   | `/api/v1/franchises`                                  | Crear una franquicia                                    | `201`     |
| `PATCH`  | `/api/v1/franchises/{franchiseId}/name`               | Actualizar el nombre de una franquicia                  | `200`     |
| `POST`   | `/api/v1/franchises/{franchiseId}/branches`           | Agregar una sucursal a una franquicia                   | `201`     |
| `GET`    | `/api/v1/franchises/{franchiseId}/top-stock-products` | Producto con mayor stock por sucursal de una franquicia | `200`     |
| `PATCH`  | `/api/v1/branches/{branchId}/name`                    | Actualizar el nombre de una sucursal                    | `200`     |
| `POST`   | `/api/v1/branches/{branchId}/products`                | Agregar un producto a una sucursal                      | `201`     |
| `DELETE` | `/api/v1/branches/{branchId}/products/{productId}`    | Eliminar un producto de una sucursal                    | `204`     |
| `PATCH`  | `/api/v1/products/{productId}/stock`                  | Modificar el stock de un producto                       | `200`     |
| `PATCH`  | `/api/v1/products/{productId}/name`                   | Actualizar el nombre de un producto                     | `200`     |

### Ejemplos `curl`

```bash
# 1. Crear franquicia
curl -X POST http://localhost:8080/api/v1/franchises \
  -H "Content-Type: application/json" \
  -d '{"name": "Burger King"}'

# 2. Agregar sucursal a franquicia
curl -X POST http://localhost:8080/api/v1/franchises/<FRANCHISE_ID>/branches \
  -H "Content-Type: application/json" \
  -d '{"name": "Sucursal Centro"}'

# 3. Agregar producto a sucursal
curl -X POST http://localhost:8080/api/v1/branches/<BRANCH_ID>/products \
  -H "Content-Type: application/json" \
  -d '{"name": "Whopper", "stock": 45}'

# 4. Modificar stock de producto
curl -X PATCH http://localhost:8080/api/v1/products/<PRODUCT_ID>/stock \
  -H "Content-Type: application/json" \
  -d '{"stock": 80}'

# 5. Producto con más stock por sucursal
curl http://localhost:8080/api/v1/franchises/<FRANCHISE_ID>/top-stock-products

# 6. Eliminar producto de sucursal
curl -X DELETE http://localhost:8080/api/v1/branches/<BRANCH_ID>/products/<PRODUCT_ID>

# 7. Renombrar franquicia / sucursal / producto
curl -X PATCH http://localhost:8080/api/v1/franchises/<FRANCHISE_ID>/name \
  -H "Content-Type: application/json" -d '{"name": "BK Colombia"}'

curl -X PATCH http://localhost:8080/api/v1/branches/<BRANCH_ID>/name \
  -H "Content-Type: application/json" -d '{"name": "Sede Norte"}'

curl -X PATCH http://localhost:8080/api/v1/products/<PRODUCT_ID>/name \
  -H "Content-Type: application/json" -d '{"name": "Double Whopper"}'
```
