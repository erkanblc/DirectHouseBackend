# DirectHouse Backend

Kullanıcı kimlik doğrulama ve kullanıcı yönetimi için Spring Boot REST API. DirectHouse platformunun backend servisi olarak geliştirilmiştir.

> Diğer diller: [English](./README.md) · [Deutsch](./README_DE.md)

---

## Genel Bakış

Bu servis aşağıdaki RESTful uç noktaları sunar:

- Kullanıcı girişi (kimlik bilgisine dayalı kimlik doğrulama)
- Kullanıcılar üzerinde tam CRUD işlemleri

Katmanlı mimari (Controller → Service → Repository) izler ve veriyi Spring Data JPA ile MySQL üzerinde saklar.

---

## Teknoloji Yığını

| Teknoloji | Sürüm / Notlar |
|---|---|
| Java | 21 |
| Spring Boot | 4.0.0 |
| Spring Web | REST controller'lar |
| Spring Data JPA | Hibernate ORM |
| MySQL | İlişkisel veritabanı |
| Maven | Derleme ve bağımlılık yönetimi |

---

## Proje Yapısı

```
src/main/java/com/housesbackend/housesbackend/
├── HousesbackendApplication.java   # Giriş noktası ve örnek veri
├── controller/
│   ├── AuthController.java         # POST /api/auth/login
│   └── UserController.java         # /api/users CRUD
├── service/
│   └── UserService.java            # İş mantığı
├── repository/
│   └── UserRepository.java         # JPA veri erişimi
├── model/
│   └── User.java                   # Entity
└── dto/
    └── UserLoginResponse.java      # Login yanıt DTO'su
```

UML diyagramları (sınıf, bileşen, sıra, ER) için bkz. [architecture-uml.md](./architecture-uml.md).

---

## Ön Koşullar

- JDK 21+
- Maven 3.9+ (veya dahil edilen Maven Wrapper)
- Yerelde çalışan MySQL 8.x
- `db_userlogin_restapi` adında bir veritabanı

Yoksa veritabanını oluşturun:

```sql
CREATE DATABASE db_userlogin_restapi;
```

---

## Yapılandırma

Veritabanı ve sunucu ayarları `src/main/resources/application.properties` dosyasındadır:

| Özellik | Varsayılan |
|---|---|
| `server.port` | `8090` |
| `spring.datasource.url` | `jdbc:mysql://localhost:3306/db_userlogin_restapi` |
| `spring.datasource.username` | `root` |
| `spring.datasource.password` | `12345` |
| `spring.jpa.hibernate.ddl-auto` | `update` |

Çalıştırmadan önce kimlik bilgilerini yerel MySQL kurulumunuza göre güncelleyin.

---

## Başlangıç

### 1. Depoyu klonlayın

```bash
git clone <repository-url>
cd DirectHouseBackend
```

### 2. MySQL'i başlatın ve veritabanının var olduğundan emin olun

### 3. Uygulamayı çalıştırın

```bash
./mvnw spring-boot:run
```

Windows'ta:

```bash
mvnw.cmd spring-boot:run
```

API şu adreste kullanılabilir: `http://localhost:8090`.

---

## Varsayılan Kullanıcılar

İlk başlatmada, henüz yoksa uygulama iki kullanıcı oluşturur:

| Kullanıcı adı | Şifre | E-posta | Rol |
|---|---|---|---|
| `admin` | `admin` | admin@example.com | `1` (ADMIN) |
| `user` | `user` | user@example.com | `2` (USER) |

> **Not:** Şifreler yalnızca demo amaçlı düz metin olarak saklanır. Üretim ortamında bu yaklaşımı kullanmayın.

---

## API Referansı

Temel URL: `http://localhost:8090`

### Kimlik Doğrulama

#### Giriş

```http
POST /api/auth/login
Content-Type: application/json
```

**İstek gövdesi**

```json
{
  "username": "admin",
  "password": "admin"
}
```

**Başarılı yanıt** — `200 OK`

```json
{
  "id": 1,
  "username": "admin",
  "role": 1,
  "email": "admin@example.com"
}
```

**Hata yanıtları**

| Durum | Koşul |
|---|---|
| `400 Bad Request` | `username` veya `password` eksik |
| `401 Unauthorized` | Geçersiz kimlik bilgileri |

---

### Kullanıcılar

| Metod | Uç nokta | Açıklama | Başarı |
|---|---|---|---|
| `GET` | `/api/users` | Tüm kullanıcıları listele | `200` |
| `GET` | `/api/users/{id}` | ID ile kullanıcı getir | `200` / `404` |
| `POST` | `/api/users` | Yeni kullanıcı oluştur | `201` |
| `PUT` | `/api/users/{id}` | Kullanıcı güncelle | `200` / `404` |
| `DELETE` | `/api/users/{id}` | Kullanıcı sil | `204` / `404` |

#### Kullanıcı oluşturma örneği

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

#### Kullanıcı güncelleme örneği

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

Her iki controller'da da tüm origin'ler (`*`) için CORS açıktır.

---

## Veri Modeli

### User

| Alan | Tip | Kısıtlar |
|---|---|---|
| `id` | `Long` | Birincil anahtar, otomatik üretilir |
| `username` | `String` | Zorunlu, benzersiz |
| `email` | `String` | Zorunlu, benzersiz |
| `password` | `String` | Zorunlu |
| `role` | `Integer` | Zorunlu — `1` = ADMIN, `2` = USER |

---

## Mimari

```
İstemci (Frontend / HTTP)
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
│   MySQL Database  │  users tablosu
└───────────────────┘
```

Detaylı UML diyagramları [architecture-uml.md](./architecture-uml.md) dosyasındadır.

---

## Derleme

```bash
./mvnw clean package
```

Çalıştırılabilir JAR:

```bash
java -jar target/housesbackend-0.0.1-SNAPSHOT.jar
```

---

## Lisans

Bu proje eğitim / demo amaçlıdır.
