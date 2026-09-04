# Architecture & UML Diagrams

Visual architecture documentation for **DirectHouse Backend** (Spring Boot REST API).

Diagrams use [Mermaid](https://mermaid.js.org/) and render natively on GitHub, GitLab, and most modern Markdown viewers.

---

## 1. System Context

High-level view of actors and external systems interacting with the backend.

```mermaid
C4Context
    title System Context — DirectHouse Backend

    Person(client, "Client", "Web / mobile frontend or API consumer")
    System(backend, "DirectHouse Backend", "Spring Boot REST API for auth and user management")
    SystemDb(mysql, "MySQL", "Persists user accounts")

    Rel(client, backend, "HTTPS / JSON", "REST")
    Rel(backend, mysql, "JDBC", "Read / Write")
```

```mermaid
flowchart LR
    Client["Client Application"]
    API["DirectHouse Backend<br/>:8090"]
    DB[("MySQL<br/>db_userlogin_restapi")]

    Client -->|"HTTP JSON"| API
    API -->|"JDBC / JPA"| DB
```

---

## 2. Component Diagram

Layered package structure and dependencies between components.

```mermaid
flowchart TB
    subgraph Presentation["Presentation Layer"]
        AC["AuthController<br/>/api/auth"]
        UC["UserController<br/>/api/users"]
    end

    subgraph Application["Application Layer"]
        US["UserService"]
        DTO["UserLoginResponse"]
    end

    subgraph Persistence["Persistence Layer"]
        UR["UserRepository"]
        UE["User Entity"]
    end

    subgraph Infrastructure["Infrastructure"]
        APP["HousesbackendApplication<br/>+ CommandLineRunner seed"]
        MYSQL[("MySQL")]
    end

    AC -->|"findByUsernameAndPassword"| UR
    AC --> DTO
    UC --> US
    US --> UR
    UR --> UE
    UR --> MYSQL
    APP --> UR
```

---

## 3. Class Diagram

Domain model, DTOs, controllers, services, and repository relationships.

```mermaid
classDiagram
    direction TB

    class HousesbackendApplication {
        +main(String[] args) void
        +init(UserRepository) CommandLineRunner
    }

    class AuthController {
        -UserRepository userRepository
        +login(Map~String,String~ body) ResponseEntity~
    }

    class UserController {
        -UserService userService
        +getAll() List~User~
        +getById(Long id) ResponseEntity~User~
        +create(User user) ResponseEntity~User~
        +update(Long id, User user) ResponseEntity~User~
        +delete(Long id) ResponseEntity~Void~
    }

    class UserService {
        -UserRepository userRepository
        +getAll() List~User~
        +getById(Long id) Optional~User~
        +create(User user) User
        +update(Long id, User updated) Optional~User~
        +delete(Long id) boolean
    }

    class UserRepository {
        <<interface>>
        +findByUsername(String username) Optional~User~
        +findByUsernameAndPassword(String, String) Optional~User~
    }

    class User {
        -Long id
        -String username
        -String password
        -Integer role
        -String email
        +getId() Long
        +getUsername() String
        +getPassword() String
        +getRole() Integer
        +getEmail() String
        +setUsername(String) void
        +setPassword(String) void
        +setRole(Integer) void
        +setEmail(String) void
    }

    class UserLoginResponse {
        -Long id
        -String username
        -Integer role
        -String email
        +getId() Long
        +getUsername() String
        +getRole() Integer
        +getEmail() String
    }

    HousesbackendApplication ..> UserRepository : seeds data
    AuthController --> UserRepository : uses
    AuthController ..> UserLoginResponse : creates
    UserController --> UserService : uses
    UserService --> UserRepository : uses
    UserRepository ..> User : manages
    UserRepository --|> JpaRepository : extends

    class JpaRepository {
        <<interface>>
        +findAll()
        +findById(ID)
        +save(T)
        +delete(T)
    }

    note for User "role: 1 = ADMIN, 2 = USER\nTable: users"
```

---

## 4. Package Diagram

```mermaid
flowchart TB
    subgraph com.housesbackend.housesbackend
        root["HousesbackendApplication"]

        subgraph controller
            AuthController
            UserController
        end

        subgraph service
            UserService
        end

        subgraph repository
            UserRepository
        end

        subgraph model
            User
        end

        subgraph dto
            UserLoginResponse
        end
    end

    controller --> service
    controller --> repository
    controller --> dto
    service --> repository
    repository --> model
    root --> repository
```

---

## 5. Sequence Diagrams

### 5.1 Login Flow

```mermaid
sequenceDiagram
    autonumber
    actor Client
    participant AC as AuthController
    participant UR as UserRepository
    participant DB as MySQL

    Client->>AC: POST /api/auth/login<br/>{username, password}
    alt missing username or password
        AC-->>Client: 400 Bad Request
    else credentials provided
        AC->>UR: findByUsernameAndPassword(username, password)
        UR->>DB: SELECT ... FROM users
        DB-->>UR: row / empty
        UR-->>AC: Optional&lt;User&gt;
        alt user not found
            AC-->>Client: 401 Unauthorized
        else user found
            AC->>AC: map to UserLoginResponse
            AC-->>Client: 200 OK<br/>{id, username, role, email}
        end
    end
```

### 5.2 Create User Flow

```mermaid
sequenceDiagram
    autonumber
    actor Client
    participant UC as UserController
    participant US as UserService
    participant UR as UserRepository
    participant DB as MySQL

    Client->>UC: POST /api/users<br/>{username, email, password, role}
    UC->>US: create(user)
    US->>UR: save(user)
    UR->>DB: INSERT INTO users
    DB-->>UR: persisted User
    UR-->>US: User
    US-->>UC: User
    UC-->>Client: 201 Created
```

### 5.3 Update User Flow

```mermaid
sequenceDiagram
    autonumber
    actor Client
    participant UC as UserController
    participant US as UserService
    participant UR as UserRepository
    participant DB as MySQL

    Client->>UC: PUT /api/users/{id}
    UC->>US: update(id, user)
    US->>UR: findById(id)
    UR->>DB: SELECT
    DB-->>UR: existing / empty

    alt user not found
        US-->>UC: Optional.empty()
        UC-->>Client: 404 Not Found
    else user found
        US->>US: copy username, email, password
        US->>UR: save(existing)
        UR->>DB: UPDATE
        DB-->>UR: updated User
        UR-->>US: User
        US-->>UC: Optional&lt;User&gt;
        UC-->>Client: 200 OK
    end
```

### 5.4 Delete User Flow

```mermaid
sequenceDiagram
    autonumber
    actor Client
    participant UC as UserController
    participant US as UserService
    participant UR as UserRepository
    participant DB as MySQL

    Client->>UC: DELETE /api/users/{id}
    UC->>US: delete(id)
    US->>UR: findById(id)

    alt user not found
        US-->>UC: false
        UC-->>Client: 404 Not Found
    else user found
        US->>UR: delete(user)
        UR->>DB: DELETE
        US-->>UC: true
        UC-->>Client: 204 No Content
    end
```

---

## 6. Entity-Relationship Diagram

```mermaid
erDiagram
    USERS {
        BIGINT id PK "AUTO_INCREMENT"
        VARCHAR username UK "NOT NULL"
        VARCHAR password "NOT NULL"
        INT role "1=ADMIN, 2=USER"
        VARCHAR email UK "NOT NULL"
    }
```

---

## 7. Deployment View

```mermaid
flowchart LR
    subgraph Host["Local / Server Host"]
        JVM["JVM — Spring Boot App<br/>housesbackend :8090"]
        MYSQL[("MySQL Server<br/>:3306")]
    end

    Browser["Client / Browser"] -->|"REST :8090"| JVM
    JVM -->|"JDBC"| MYSQL
```

---

## 8. Request Routing Overview

```mermaid
flowchart TD
    REQ["Incoming HTTP Request"]

    REQ --> AUTH{"Path starts with<br/>/api/auth ?"}
    AUTH -->|Yes| LOGIN["AuthController<br/>POST /login"]
    AUTH -->|No| USERS{"Path starts with<br/>/api/users ?"}

    USERS -->|GET /| LIST["getAll()"]
    USERS -->|GET /id| GET["getById()"]
    USERS -->|POST /| CREATE["create()"]
    USERS -->|PUT /id| UPDATE["update()"]
    USERS -->|DELETE /id| DELETE["delete()"]

    LOGIN --> REPO["UserRepository"]
    LIST --> SVC["UserService"]
    GET --> SVC
    CREATE --> SVC
    UPDATE --> SVC
    DELETE --> SVC
    SVC --> REPO
    REPO --> DB[("MySQL users")]
```

---

## Notes

| Topic | Detail |
|---|---|
| Architecture style | Layered (Controller → Service → Repository) |
| Auth mechanism | Credential lookup via username + password (no JWT / session yet) |
| CORS | Enabled for all origins on auth and user controllers |
| Schema management | Hibernate `ddl-auto=update` |
| Seed data | `CommandLineRunner` in `HousesbackendApplication` inserts default admin/user |
| Role encoding | Integer: `1` = ADMIN, `2` = USER |
