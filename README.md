# Spring Boot Demo Project

A production-ready Spring Boot microservice with user authentication, PostgreSQL/Flyway, and Kafka-based event publishing. The app is containerized and can run locally via Docker Compose or be deployed to Google Cloud Run.

## 🚀 Getting Started

### Environment & Secrets
Do not commit real secrets. Use `.env.example` as a template and create your local `.env` (already ignored by git):

```bash
cp .env.example .env
```

The app reads configuration from environment variables (Cloud Run / Docker Compose). The `application-prod.properties` contains no hard-coded secrets.

### Option A: Docker Compose (recommended)

```bash
# from project root
docker-compose up -d
# app: http://localhost:9000 (maps to 8080 in container)
# postgres: localhost:15432
```

### Option B: Local development (Maven)

Requirements: Java 21+, Maven 3.6+, PostgreSQL 15+, Kafka (optional)

```bash
./mvnw spring-boot:run
```

## 📋 Features
- JWT authentication
- User management endpoints
- PostgreSQL + JPA + Flyway migrations
- Kafka integration
- Spring Security
- Bean Validation
- Docker support
- Health checks (Actuator)

## 🛠️ Tech Stack
- Spring Boot 3.5.5, Java 21
- Spring Data JPA, Hibernate, Flyway
- Spring Security + JWT
- Apache Kafka
- SpringDoc OpenAPI
- Docker & Docker Compose
- Maven

## 📚 API

### Auth
| Method | Path | Description | Auth |
|-------|------|-------------|------|
| POST | `/api/auth/register` | Register | No |
| POST | `/api/auth/login` | Login | No |

### Users
| Method | Path | Description | Auth |
|-------|------|-------------|------|
| GET | `/api/users/profile` | Get profile | Yes |
| PUT | `/api/users/profile` | Update profile | Yes |

### Examples

```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "email": "test@example.com",
    "password": "password123"
  }'
```

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "password": "password123"
  }'