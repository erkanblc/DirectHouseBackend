# DirectHouse Backend

Spring Boot REST-API für Benutzerauthentifizierung und Benutzerverwaltung. Entwickelt als Backend-Service der DirectHouse-Plattform.

> Andere Sprachen: [English](./README.md) · [Türkçe](./README_TR.md)

---

## Überblick

Dieser Service stellt RESTful-Endpunkte bereit für:

- Benutzer-Login (authentifizierung anhand von Anmeldedaten)
- Vollständige CRUD-Operationen für Benutzer

Die Anwendung folgt einer Schichtenarchitektur (Controller → Service → Repository) und speichert Daten mit Spring Data JPA und MySQL.

---

## Technologie-Stack

| Technologie | Version / Hinweise |
|---|---|
| Java | 21 |
| Spring Boot | 4.0.0 |
| Spring Web | REST-Controller |
| Spring Data JPA | Hibernate ORM |
| MySQL | Relationale Datenbank |
| Maven | Build- und Abhängigkeitsverwaltung |

---

## Projektstruktur

```
src/main/java/com/housesbackend/housesbackend/
├── HousesbackendApplication.java   # Einstiegspunkt & Seed-Daten
├── controller/
│   ├── AuthController.java         # POST /api/auth/login
│   └── UserController.java         # /api/users CRUD
├── service/
│   └── UserService.java            # Geschäftslogik
├── repository/
│   └── UserRepository.java         # JPA-Datenzugriff
├── model/
│   └── User.java                   # Entity
└── dto/
    └── UserLoginResponse.java      # Login-Antwort-DTO
```

UML-Diagramme (Klasse, Komponente, Sequenz, ER) siehe [architecture-uml.md](./architecture-uml.md).

---

## Voraussetzungen

- JDK 21+
- Maven 3.9+ (oder den mitgelieferten Maven Wrapper)
- Lokal laufendes MySQL 8.x
- Eine Datenbank mit dem Namen `db_userlogin_restapi`

Datenbank anlegen, falls noch nicht vorhanden:

```sql
CREATE DATABASE db_userlogin_restapi;
```

---

## Konfiguration

Datenbank- und Server-Einstellungen befinden sich in `src/main/resources/application.properties`:

| Eigenschaft | Standard |
|---|---|
| `server.port` | `8090` |
| `spring.datasource.url` | `jdbc:mysql://localhost:3306/db_userlogin_restapi` |
| `spring.datasource.username` | `root` |
| `spring.datasource.password` | `12345` |
| `spring.jpa.hibernate.ddl-auto` | `update` |

Passen Sie die Zugangsdaten vor dem Start an Ihre lokale MySQL-Installation an.

---

## Erste Schritte

### 1. Repository klonen

```bash
git clone <repository-url>
cd DirectHouseBackend
```

### 2. MySQL starten und sicherstellen, dass die Datenbank existiert

### 3. Anwendung starten

```bash
./mvnw spring-boot:run
```

Unter Windows:

```bash
mvnw.cmd spring-boot:run
```

Die API ist unter `http://localhost:8090` erreichbar.

---

## Standardbenutzer

Beim ersten Start legt die Anwendung zwei Benutzer an, sofern sie noch nicht existieren:

| Benutzername | Passwort | E-Mail | Rolle |
|---|---|---|---|
| `admin` | `admin` | admin@example.com | `1` (ADMIN) |
| `user` | `user` | user@example.com | `2` (USER) |

> **Hinweis:** Passwörter werden nur zu Demonstrationszwecken im Klartext gespeichert. Verwenden Sie diesen Ansatz nicht in der Produktion.

---

## API-Referenz

Basis-URL: `http://localhost:8090`

### Authentifizierung

#### Login

```http
POST /api/auth/login
Content-Type: application/json
```

**Request-Body**

```json
{
  "username": "admin",
  "password": "admin"
}
```

**Erfolgreiche Antwort** — `200 OK`

```json
{
  "id": 1,
  "username": "admin",
  "role": 1,
  "email": "admin@example.com"
}
```

**Fehlerantworten**

| Status | Bedingung |
|---|---|
| `400 Bad Request` | Fehlendes `username` oder `password` |
| `401 Unauthorized` | Ungültige Anmeldedaten |

---

### Benutzer

| Methode | Endpunkt | Beschreibung | Erfolg |
|---|---|---|---|
| `GET` | `/api/users` | Alle Benutzer auflisten | `200` |
| `GET` | `/api/users/{id}` | Benutzer per ID abrufen | `200` / `404` |
| `POST` | `/api/users` | Benutzer anlegen | `201` |
| `PUT` | `/api/users/{id}` | Benutzer aktualisieren | `200` / `404` |
| `DELETE` | `/api/users/{id}` | Benutzer löschen | `204` / `404` |

#### Beispiel: Benutzer anlegen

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

#### Beispiel: Benutzer aktualisieren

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

CORS ist auf beiden Controllern für alle Origins (`*`) aktiviert.

---

## Datenmodell

### User

| Feld | Typ | Einschränkungen |
|---|---|---|
| `id` | `Long` | Primärschlüssel, automatisch generiert |
| `username` | `String` | Pflichtfeld, eindeutig |
| `email` | `String` | Pflichtfeld, eindeutig |
| `password` | `String` | Pflichtfeld |
| `role` | `Integer` | Pflichtfeld — `1` = ADMIN, `2` = USER |

---

## Architektur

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
│   MySQL Database  │  Tabelle users
└───────────────────┘
```

Detaillierte UML-Diagramme finden Sie in [architecture-uml.md](./architecture-uml.md).

---

## Build

```bash
./mvnw clean package
```

Ausführbare JAR:

```bash
java -jar target/housesbackend-0.0.1-SNAPSHOT.jar
```

---

## Lizenz

Dieses Projekt dient Bildungs- / Demonstrationszwecken.
