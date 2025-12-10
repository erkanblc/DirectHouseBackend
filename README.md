# Houses Backend – Spring Boot REST API

This project is a simple user management system built with Spring Boot.  
It provides user login and full CRUD operations through RESTful API endpoints.

---

## 🚀 Technologies Used

- Java 21
- Spring Boot
- Spring Web
- Spring Data JPA
- MySQL
- Maven

---

## 👤 Default Users

When the application starts for the first time, the following users are automatically created:

| Username | Password | Role |
|----------|----------|------|
| **admin** | admin | 1 (ADMIN) |
| **user**  | user  | 2 (USER)  |

---

## 📌 API Endpoints

| HTTP   | Endpoint          | Description                 |
|--------|-------------------|-----------------------------|
| POST   | `/api/auth/login` | User login                  |
| GET    | `/api/users`      | Get all users               |
| GET    | `/api/users/{id}` | Get a user by ID            |
| POST   | `/api/users`      | Create a new user           |
| PUT    | `/api/users/{id}` | Update a user               |
| DELETE | `/api/users/{id}` | Delete a user               |

---

## 🔐 Login Examples

### Admin Login Request
```json
POST /api/auth/login
{
  "username": "admin",
  "password": "admin"
}





# Houses Backend – Spring Boot REST API

Bu proje, Spring Boot kullanılarak geliştirilmiş basit bir kullanıcı yönetim sistemidir.  
API üzerinden kullanıcı girişi ve kullanıcı CRUD işlemleri yapılabilir.

---

## 🚀 Kullanılan Teknolojiler

- Java 21
- Spring Boot
- Spring Web
- Spring Data JPA
- MySQL
- Maven

---

## 👤 Varsayılan Kullanıcılar

Uygulama ilk kez çalıştığında aşağıdaki kullanıcılar otomatik olarak oluşturulur:

| Kullanıcı Adı | Şifre | Rol  |
|---------------|-------|------|
| **admin**     | admin | 1 (ADMIN) |
| **user**      | user  | 2 (USER)  |

---

## 📌 API Endpointleri

| HTTP   | Endpoint          | Açıklama                  |
| ------ | ----------------- | ------------------------- |
| POST   | `/api/auth/login` | Kullanıcı girişi          |
| GET    | `/api/users`      | Tüm kullanıcıları listele |
| GET    | `/api/users/{id}` | ID ile kullanıcı getir    |
| POST   | `/api/users`      | Yeni kullanıcı oluştur    |
| PUT    | `/api/users/{id}` | Kullanıcı güncelle        |
| DELETE | `/api/users/{id}` | Kullanıcı sil             |

---

## 🔐 Login Örneği

### Request
```json
POST /api/auth/login
{
  "username": "admin",
  "password": "admin"
}
