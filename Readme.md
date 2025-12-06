# 🟦 Tenpo Challenge – Backend
### Reto Técnico Backend 2025 — Spring Boot + PostgreSQL + Docker

Este proyecto implementa un **servicio backend REST** para la gestión de transacciones**, aplicando buenas prácticas, arquitectura limpia (Hexagonal), validaciones, persistencia con PostgreSQL y despliegue mediante Docker.

---

# 🚀 Tecnologías utilizadas

- **Java 21**
- **Spring Boot 3**
- **Maven**
- **PostgreSQL 16**
- **JPA / Hibernate**
- **Docker & Docker Compose**
- **Swagger / Springdoc OpenAPI**
- **JUnit 5 + Mockito** para testing
- **Arquitectura Hexagonal (Ports & Adapters)**

---

# 📁 Estructura del proyecto

```
backend/
 ├── src/
 │   ├── main/
 │   │   ├── java/com/tenpo/challenge/
 │   │   │   ├── application/          → Servicios (caso de uso)
 │   │   │   ├── domain/               → Modelo y puertos
 │   │   │   ├── infrastructure/
 │   │   │   │   ├── persistence/      → Adaptador JPA + Entity
 │   │   │   │   ├── web/              → Controlador + DTO + Mapper
 │   │   │   │   ├── config/           → Manejador global de errores
 │   │   ├── resources/
 │   │       ├── application.yml
 │   │       ├── application-docker.yml
 │   ├── test/                         → Tests unitarios y web layer
 ├── Dockerfile
 ├── docker-compose.yml (fuera: en la raíz del monorepo)
 └── pom.xml
```

---

# 📌 Endpoints

### **POST /api/v1/transactions**
Crea una nueva transacción.

**Body ejemplo:**
```json
{
  "transactionId": 10,
  "amount": 200,
  "merchant": "Supermercado",
  "tenpistaName": "Manuel",
  "transactionDate": "2025-12-01T10:20:00"
}
```

### **GET /api/v1/transactions**
Lista todas las transacciones almacenadas.

---

# 🧪 Tests incluidos

El proyecto incluye tests para:

✔ **Dominio**  
✔ **Servicio de aplicación**  
✔ **Adaptador de persistencia**  
✔ **Controlador REST (WebMvcTest)**  
✔ Validaciones y manejo de errores

---

# 🗄️ Configuración de Base de Datos

### **application.yml (modo local)**

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/tenpo
    username: tenpo
    password: tenpo

  jpa:
    hibernate:
      ddl-auto: update
    properties:
      hibernate:
        show_sql: true
        format_sql: true
```

### **application-docker.yml (modo Docker)**

```yaml
spring:
  datasource:
    url: jdbc:postgresql://db:5432/tenpo
    username: tenpo
    password: tenpo
  jpa:
    hibernate:
      ddl-auto: update
```

---

# 🐳 Docker

Este backend está preparado para ejecutarse dentro de Docker, junto con la base de datos y el frontend.

## ✅ Dockerfile

```dockerfile
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app

COPY pom.xml .
COPY src ./src

RUN mvn -q -DskipTests package

FROM eclipse-temurin:21-jre
WORKDIR /app

COPY --from=build /app/target/*.jar app.jar

ENV SPRING_PROFILES_ACTIVE=docker

EXPOSE 8080

ENTRYPOINT ["java","-jar","/app/app.jar"]
```

---

## 🧩 docker-compose.yml

```yaml
services:
  db:
    image: postgres:16
    container_name: tenpo-postgres
    environment:
      POSTGRES_DB: tenpo
      POSTGRES_USER: tenpo
      POSTGRES_PASSWORD: tenpo
    ports:
      - "5433:5432"
    volumes:
      - postgres_data:/var/lib/postgresql/data
    healthcheck:
      test: ["CMD-SHELL", "pg_isready -U tenpo -d tenpo"]
      interval: 10s
      timeout: 5s
      retries: 5

  backend:
    build:
      context: ./backend
    depends_on:
      db:
        condition: service_healthy
    environment:
      SPRING_PROFILES_ACTIVE: docker
    ports:
      - "8080:8080"

volumes:
  postgres_data:
```

---

# ▶️ Cómo ejecutar con Docker

Desde la raíz del repositorio:

### 1. Apagar contenedores previos (opcional)
```sh
docker compose down -v
```

### 2. Levantar todo
```sh
docker compose up --build
```

### 3. Acceder al backend

- API REST → http://localhost:8080/api/v1/transactions
- Swagger UI → http://localhost:8080/swagger-ui.html
- Base de datos (local) → localhost:5433

---

# 🧩 Consideraciones importantes

- El backend usa **Java 21**, y el Dockerfile usa **Temurin 21**, totalmente compatible.
- `SPRING_PROFILES_ACTIVE=docker` asegura que use `application-docker.yml`.
- PostgreSQL se levanta primero gracias al healthcheck.
- El backend se conecta al servicio `db` por hostname interno Docker.

---

# 🙌 Autor
**Manuel Vilchez**  
Reto Técnico Tenpo — 2025

---