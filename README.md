# Challenge Backend — Microservicios `customer` y `account`

Proyecto de backend **reactivo** basado en **Spring Boot 3**, **Java 17** y **R2DBC** con **PostgreSQL**. Consta de dos microservicios independientes:

- **customer**: Gestión de clientes (CRUD) expuesto bajo `/api`.
- **account**: Gestión de cuentas, movimientos y reporte de estados de cuenta, expuesto bajo `/api`.

Incluye **OpenAPI First** (contratos en `src/main/resources/*-openapi.yaml`), generación de modelos/controladores con **openapi-generator**, mapeos con **MapStruct**, y documentación de API con **springdoc-openapi** (Swagger UI).

---

## Tabla de contenidos

1. [Arquitectura y stack](#arquitectura-y-stack)
2. [Estructura del repositorio](#estructura-del-repositorio)
3. [Requisitos previos](#requisitos-previos)
4. [Configuración](#configuración)
5. [Ejecución con Docker Compose (recomendado)](#ejecución-con-docker-compose-recomendado)
6. [Ejecución local sin Docker](#ejecución-local-sin-docker)
7. [Endpoints y documentación](#endpoints-y-documentación)
8. [Pruebas](#pruebas)
9. [Solución de problemas](#solución-de-problemas)
10. [Licencia y autor](#licencia-y-autor)

---

## Arquitectura y stack

- **Lenguaje**: Java 17
- **Framework**: Spring Boot 3 (WebFlux, Validation, R2DBC)
- **Base de datos**: PostgreSQL (driver **io.r2dbc:r2dbc-postgresql**)
- **Build**: Gradle (wrapper incluido)
- **Contract-first**: OpenAPI 3 (con `openapi-generator`)
- **Documentación**: springdoc-openapi (Swagger UI)
- **Mapeo**: MapStruct (con Lombok bindings)
- **Reactividad**: Project Reactor (Mono/Flux)
- **Contenedores**: Docker y Docker Compose

> **Patrones**: hexagonal/puertos y adaptadores (capas `application`/`domain`/`infrastructure`), DTOs y mappers (MapStruct), validaciones declarativas (Bean Validation).

---

## Estructura del repositorio

```
Challenge-backend/
├─ BaseDatos.sql                         # Script de inicialización de PostgreSQL
├─ docker-compose.yml                    # Orquestación: PostgreSQL + microservicios
├─ customer/                             # Microservicio Customer
│  ├─ Dockerfile
│  ├─ build.gradle.kts
│  └─ src/main/resources/
│     ├─ application.yml                 # Config por defecto (R2DBC)
│     └─ customer-openapi.yaml           # Contrato OpenAPI (CRUD clientes)
└─ account/                              # Microservicio Account
   ├─ Dockerfile
   ├─ build.gradle.kts
   └─ src/main/resources/
      ├─ application.yml                 # Config por defecto (R2DBC)
      └─ account-openapi.yml             # Contrato OpenAPI (cuentas/movimientos/reportes)
```

---

## Requisitos previos

- **Docker** y **Docker Compose** (últimas versiones estables).
- **Java 17** (JDK) si vas a ejecutar sin Docker.
- **Gradle Wrapper** (incluido, no necesitas instalación global).
- **PostgreSQL** local solo si no usas Docker (ver sección de ejecución local).

---

## Configuración

Los microservicios usan R2DBC. Las propiedades por defecto (puedes sobrescribir por variables de entorno) son:

### `account/src/main/resources/application.yml` (extracto)
```yaml
spring:
  r2dbc:
    url: r2dbc:postgresql://localhost:5432/proof-bank
    username: postgres
    password: root
logging:
  level:
    com.account: DEBUG
springdoc:
  api-docs.path: /v3/api-docs
  swagger-ui.path: /swagger-ui.html
server:
  port: 8083
```

### `customer/src/main/resources/application.yml` (extracto)
```yaml
spring:
  r2dbc:
    url: r2dbc:postgresql://localhost:5432/bankdb
    username: bankuser
    password: bankpass
logging:
  level:
    com.customer: DEBUG
server:
  port: 8080
```

> En **Docker Compose**, estas credenciales se **inyectan por variables de entorno** y la base se inicializa automáticamente con `BaseDatos.sql`.

---

## Ejecución con Docker Compose (recomendado)

1. **Clona o descarga** este repositorio (ZIP) y ubícate en la raíz:
   ```bash
   cd Challenge-backend
   ```

2. **Levanta** toda la solución (DB + servicios) — construye imágenes y arranca en segundo plano:
   ```bash
   docker compose up -d --build
   ```

3. **Verifica** que todo está saludable:
   ```bash
   docker compose ps
   docker compose logs -f postgres
   docker compose logs -f customer
   docker compose logs -f account
   ```

4. **Puertos expuestos** (por defecto):
   - PostgreSQL: `5432`
   - Customer: `8080`
   - Account: `8083`

5. **Detener**:
   ```bash
   docker compose down
   ```

> El script `BaseDatos.sql` se monta y ejecuta automáticamente en el contenedor de PostgreSQL al primer arranque.

---

## Ejecución local **sin Docker**

> Útil para desarrollo rápido. Requiere Java 17 y una instancia de PostgreSQL accesible.

1. **Prepara la base** de datos y usuario:
   - Crea la base `proof-bank` (para `account`) y/o `bankdb` (para `customer`).
   - Crea credenciales o usa las que tengas y **ajusta** `SPRING_R2DBC_URL`, `SPRING_R2DBC_USERNAME`, `SPRING_R2DBC_PASSWORD`.
   - Ejecuta el SQL de inicialización si corresponde: `psql -f BaseDatos.sql`.

2. **Arranca `customer`** (en su carpeta):
   ```bash
   cd customer
   ./gradlew clean openApiGenerate bootJar
   java -jar build/libs/*.jar
   ```

3. **Arranca `account`** (en su carpeta, nueva terminal):
   ```bash
   cd account
   ./gradlew clean openApiGenerate bootJar
   java -jar build/libs/*.jar
   ```

4. **Variables de entorno** (ejemplo Linux/macOS):
   ```bash
   export SPRING_R2DBC_URL='r2dbc:postgresql://localhost:5432/proof-bank'
   export SPRING_R2DBC_USERNAME='postgres'
   export SPRING_R2DBC_PASSWORD='root'
   ```
   En Windows (PowerShell):
   ```powershell
   setx SPRING_R2DBC_URL "r2dbc:postgresql://localhost:5432/proof-bank"
   setx SPRING_R2DBC_USERNAME "postgres"
   setx SPRING_R2DBC_PASSWORD "root"
   ```

> Cada microservicio es un **proyecto Gradle independiente** con su propio wrapper. Puedes arrancarlos en paralelo.

---

## Endpoints y documentación

Una vez corriendo, accede a **Swagger UI**:

- **Customer**: <http://localhost:8080/swagger-ui.html>  
  API base: `http://localhost:8080/api`

- **Account**: <http://localhost:8083/swagger-ui.html>  
  API base: `http://localhost:8083/api`

Contratos **OpenAPI** en:
- `customer/src/main/resources/customer-openapi.yaml`
- `account/src/main/resources/account-openapi.yml`

> **OpenAPI First**: Los controladores y modelos se generan con `openapi-generator` durante el build (`./gradlew openApiGenerate`).

---

## Pruebas

Ejecuta los tests por servicio:
```bash
# En customer
cd customer
./gradlew clean test

# En account
cd ../account
./gradlew clean test
```

Puedes ver cobertura/configuración adicional en los reportes de Gradle (`build/reports/tests/test/index.html`).

---

## Solución de problemas

- **El contenedor de Postgres no queda healthy**  
  Revisa puertos en uso (`5432`), permisos de volúmenes y los logs:
  ```bash
  docker compose logs -f postgres
  ```

- **Credenciales o URL R2DBC incorrectas**  
  Ajusta `SPRING_R2DBC_URL`, `SPRING_R2DBC_USERNAME`, `SPRING_R2DBC_PASSWORD` para cada servicio. Ejemplo:
  - `r2dbc:postgresql://<host>:5432/proof-bank` (account)
  - `r2dbc:postgresql://<host>:5432/bankdb` (customer)

- **Generación OpenAPI**  
  Si cambias los contratos, ejecuta:
  ```bash
  ./gradlew clean openApiGenerate build
  ```

- **Swagger UI no carga**  
  Verifica que el servicio esté en el puerto correcto y que `springdoc` esté habilitado en `application.yml`.

---

## Licencia y autor

Este proyecto se proporciona con fines educativos y puede adaptarse según las necesidades de tu organización.

**Autor:** Jeremy David Torres
