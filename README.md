# DirectHouse Backend

Spring Boot REST API for user authentication and user management. Built as the backend service for the DirectHouse platform.

> Other languages: [Türkçe](./README_TR.md) · [Deutsch](./README_DE.md)

---

## Overview

This service exposes RESTful endpoints for:

- User login (credential-based authentication)
- Full CRUD operations on users

It follows a layered architecture (Controller → Service → Repository) and persists data with Spring Data JPA and MySQL.

---

## Tech Stack

| Technology | Version / Notes |
|---|---|
| Java | 21 |
| Spring Boot | 4.0.0 |
| Spring Web | REST controllers |
| Spring Data JPA | Hibernate ORM |
| MySQL | Relational database |
| Maven | Build & dependency management |

---

## Project Structure

```
src/main/java/com/housesbackend/housesbackend/
├── HousesbackendApplication.java   # Entry point & seed data
├── controller/
│   ├── AuthController.java         # POST /api/auth/login
│   └── UserController.java         # /api/users CRUD
├── service/
│   └── UserService.java            # Business logic
├── repository/
│   └── UserRepository.java         # JPA data access
├── model/
│   └── User.java                   # Entity
└── dto/
    └── UserLoginResponse.java      # Login response DTO
```

For UML diagrams (class, component, sequence, ER), see [architecture-uml.md](./architecture-uml.md).

---

## Prerequisites

- JDK 21+
- Maven 3.9+ (or use the included Maven Wrapper)
- MySQL 8.x running locally
- A database named `db_userlogin_restapi`

Create the database if it does not exist:

```sql
CREATE DATABASE db_userlogin_restapi;
```

---

## Configuration

Database and server settings live in `src/main/resources/application.properties`:

| Property | Default |
|---|---|
| `server.port` | `8090` |
| `spring.datasource.url` | `jdbc:mysql://localhost:3306/db_userlogin_restapi` |
| `spring.datasource.username` | `root` |
| `spring.datasource.password` | `12345` |
| `spring.jpa.hibernate.ddl-auto` | `update` |

Update credentials to match your local MySQL setup before running.

---

## Getting Started

### 1. Clone the repository

```bash
git clone <repository-url>
cd DirectHouseBackend
```

### 2. Start MySQL and ensure the database exists

### 3. Run the application

```bash
./mvnw spring-boot:run
```

On Windows:

```bash
mvnw.cmd spring-boot:run
```

The API will be available at `http://localhost:8090`.

---

## Default Users

On first startup, the application seeds two users if they do not already exist:

| Username | Password | Email | Role |
|---|---|---|---|
| `admin` | `admin` | admin@example.com | `1` (ADMIN) |
| `user` | `user` | user@example.com | `2` (USER) |

> **Note:** Passwords are stored in plain text for demonstration purposes only. Do not use this approach in production.

---

## API Reference

Base URL: `http://localhost:8090`

### Authentication

#### Login

```http
POST /api/auth/login
Content-Type: application/json
```

**Request body**

```json
{
  "username": "admin",
  "password": "admin"
}
```

**Success response** — `200 OK`

```json
{
  "id": 1,
  "username": "admin",
  "role": 1,
  "email": "admin@example.com"
}
```

**Error responses**

| Status | Condition |
|---|---|
| `400 Bad Request` | Missing `username` or `password` |
| `401 Unauthorized` | Invalid credentials |

---

### Users

| Method | Endpoint | Description | Success |
|---|---|---|---|
| `GET` | `/api/users` | List all users | `200` |
| `GET` | `/api/users/{id}` | Get user by ID | `200` / `404` |
| `POST` | `/api/users` | Create a user | `201` |
| `PUT` | `/api/users/{id}` | Update a user | `200` / `404` |
| `DELETE` | `/api/users/{id}` | Delete a user | `204` / `404` |

#### Create user example

```http
POST /api/users
Content-Type: application/json
```

```json
{
  "username": "jane",
  "email": "jane@example.com",
  "password": "secret",
  "role": 2
}
```

#### Update user example

```http
PUT /api/users/1
Content-Type: application/json
```

```json
{
  "username": "jane.doe",
  "email": "jane.doe@example.com",
  "password": "newsecret"
}
```

CORS is enabled for all origins (`*`) on both controllers.

---

## Data Model

### User

| Field | Type | Constraints |
|---|---|---|
| `id` | `Long` | Primary key, auto-generated |
| `username` | `String` | Required, unique |
| `email` | `String` | Required, unique |
| `password` | `String` | Required |
| `role` | `Integer` | Required — `1` = ADMIN, `2` = USER |

---

## Architecture

```
Client (Frontend / HTTP)
        │
        ▼
┌───────────────────┐
│   Controllers     │  AuthController, UserController
└─────────┬─────────┘
          ▼
┌───────────────────┐
│   Services        │  UserService
└─────────┬─────────┘
          ▼
┌───────────────────┐
│   Repositories    │  UserRepository (Spring Data JPA)
└─────────┬─────────┘
          ▼
┌───────────────────┐
│   MySQL Database  │  users table
└───────────────────┘
```

Detailed UML diagrams are documented in [architecture-uml.md](./architecture-uml.md).

---

## Build

```bash
./mvnw clean package
```

Runnable JAR:

```bash
java -jar target/housesbackend-0.0.1-SNAPSHOT.jar
```

---

## License

This project is provided for educational / demonstration purposes.
