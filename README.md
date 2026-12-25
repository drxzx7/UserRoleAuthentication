# User Role Authentication API (`userRoleAuthentication`)

A Spring Boot RESTful backend application for **user authentication, role management, and role-based access control (RBAC)**. Built with **Spring Boot 4**, **Spring Security**, **Spring Data JPA**, **MySQL**, and **OpenAPI/Swagger**, the application exposes full `POST`, `GET`, `PUT`, and `DELETE` endpoints to register and authenticate users, create and manage roles, assign or revoke user roles, and protect routes by role (`USER` and `ADMIN`).

---

## Tech Stack

- **Java 17**
- **Spring Boot 4.0.8-SNAPSHOT** (`spring-boot-starter-webmvc`, `spring-boot-starter-security`, `spring-boot-starter-data-jpa`, `spring-boot-starter-validation`)
- **MySQL** (`mysql-connector-j`) for runtime persistence
- **H2 Database** (in-memory MySQL mode) for automated tests
- **BCrypt** password hashing (`BCryptPasswordEncoder`)
- **SpringDoc OpenAPI / Swagger UI** (`springdoc-openapi-starter-webmvc-ui`)

---

## Key Features

- **Database-Backed Authentication (`CustomUserDetailsService`)**: Authenticates users from MySQL using `BCrypt` hashed passwords and dynamically loads `ROLE_*` authorities.
- **Public Registration & Login (`/auth/register`, `/auth/login`)**: Self-service registration assigns the default `USER` role, enforces uniqueness, and validates inputs.
- **Role-Based Access Control (RBAC)**:
  - `/auth/register`, `/auth/login`, `/swagger-ui/**`, `/v3/api-docs/**` — publicly accessible.
  - `/user/**` — accessible to `USER` and `ADMIN`.
  - `/admin/**` — restricted to `ADMIN`.
  - `/users/**`, `/roles/**`, `/auth/me` — require authentication.
- **Complete User & Role CRUD**: Create, retrieve (by ID, username/name, paginated, sorted), update, and delete users and roles, plus assign/revoke roles in a many-to-many `user_role` mapping.
- **Account Management**: Profile retrieval, password change with current-password verification, and admin enable/disable controls.
- **Security & Error Handling**: Password hashes are never serialized in JSON responses (`JsonProperty.Access.WRITE_ONLY`), and `UserRoleGlobalExceptionHandler` returns structured JSON error responses (`400`, `401`, `403`, `404`, `409`).
- **Automatic Role & Bootstrap Admin Seeding**: Ensures `USER` and `ADMIN` roles exist at startup and optionally seeds a configurable bootstrap admin account.

---

## Project Structure

```text
src/
├── main/
│   ├── java/com/data/userRoleAuthentication/
│   │   ├── Config/
│   │   │   ├── CustomUserDetails.java
│   │   │   ├── CustomUserDetailsService.java
│   │   │   ├── DataInitializer.java
│   │   │   └── UserRoleConfig.java
│   │   ├── Controller/
│   │   │   ├── AuthController.java
│   │   │   ├── RoleAccessController.java
│   │   │   ├── RoleAuthenticationController.java
│   │   │   └── UserAuthenticationController.java
│   │   ├── Dto/
│   │   │   ├── ApiErrorResponse.java
│   │   │   ├── AuthResponse.java
│   │   │   ├── ChangePasswordRequest.java
│   │   │   ├── LoginRequest.java
│   │   │   ├── RegisterRequest.java
│   │   │   └── UserResponse.java
│   │   ├── Entity/
│   │   │   ├── RoleEntity.java
│   │   │   └── UserEntity.java
│   │   ├── ExceptionHandling/
│   │   │   ├── DuplicateResourceException.java
│   │   │   ├── RoleIdNotFoundException.java
│   │   │   ├── RoleNameNotFoundException.java
│   │   │   ├── UserIdNotFoundException.java
│   │   │   ├── UserNameNotFoundException.java
│   │   │   └── UserRoleGlobalExceptionHandler.java
│   │   ├── Repository/
│   │   │   ├── RoleRepository.java
│   │   │   └── UserRepository.java
│   │   ├── Service/
│   │   │   ├── RoleService.java
│   │   │   └── UserService.java
│   │   └── UserRoleAuthenticationApplication.java
│   └── resources/
│       └── application.properties
└── test/
    ├── java/com/data/userRoleAuthentication/
    │   └── UserRoleAuthenticationApplicationTests.java
    └── resources/
        └── application.properties
```

---

## Getting Started

### Prerequisites

- **JDK 17+**
- **MySQL 8+** (running locally or accessible via JDBC)
- **Maven** (or the included `./mvnw` / `mvnw.cmd` wrapper)

### Configuration

Configure environment variables (see [`.env.example`](.env.example)) or update `src/main/resources/application.properties`:

| Variable | Default | Description |
| --- | --- | --- |
| `SERVER_PORT` | `8383` | HTTP server port |
| `DB_URL` | `jdbc:mysql://localhost:3306/UserRoleAuthentication?createDatabaseIfNotExist=true` | MySQL JDBC URL |
| `DB_USERNAME` | `root` | MySQL username |
| `DB_PASSWORD` | *(empty)* | MySQL password |
| `BOOTSTRAP_ADMIN_ENABLED` | `true` | Seed initial `ADMIN` user if absent |
| `BOOTSTRAP_ADMIN_USERNAME` | `admin` | Bootstrap admin username |
| `BOOTSTRAP_ADMIN_PASSWORD` | `admin123` | Bootstrap admin password |
| `BOOTSTRAP_ADMIN_EMAIL` | `admin@example.com` | Bootstrap admin email |

### Run the Application

```bash
# Linux / macOS
DB_PASSWORD=your_mysql_password ./mvnw spring-boot:run

# Windows PowerShell
$env:DB_PASSWORD="your_mysql_password"
.\mvnw.cmd spring-boot:run
```

The server starts on `http://localhost:8383`.  
Swagger UI is available at `http://localhost:8383/swagger-ui.html`.

### Run Tests

Automated tests run against an in-memory H2 database (configured in `src/test/resources/application.properties`):

```bash
./mvnw test
```

---

## API Endpoints

### 1. Authentication (`/auth`)

| Method | Endpoint | Access | Description |
| --- | --- | --- | --- |
| `POST` | `/auth/register` | Public | Register a new user (assigns `USER` role) |
| `POST` | `/auth/login` | Public | Authenticate user credentials |
| `GET` | `/auth/me` | Authenticated | Get currently authenticated user profile |

### 2. Role-Protected Endpoints (`/user` & `/admin`)

| Method | Endpoint | Access | Description |
| --- | --- | --- | --- |
| `GET` | `/user/profile` | `USER`, `ADMIN` | Retrieve logged-in user's profile |
| `PUT` | `/user/change-password` | `USER`, `ADMIN` | Change logged-in user's password |
| `GET` | `/admin/dashboard` | `ADMIN` | Retrieve user/role summary and breakdown |
| `PUT` | `/admin/users/{userId}/status?enabled=true` | `ADMIN` | Enable or disable a user account |

### 3. User Management (`/users` — Authenticated)

| Method | Endpoint | Description |
| --- | --- | --- |
| `POST` | `/users/createlogincredentials` | Create a new user with BCrypt-encoded password |
| `GET` | `/users/getalllogincredentials` | Retrieve all users |
| `GET` | `/users/getlogincredentialsbyid/{id}` | Retrieve a user by ID |
| `GET` | `/users/getlogincredentialsbyname/{username}` | Retrieve a user by username |
| `GET` | `/users/getuserinfo/{page}/{size}` | Retrieve paginated users |
| `GET` | `/users/sortinfobyid` | Retrieve users sorted by ID |
| `GET` | `/users/sortinfobyusername` | Retrieve users sorted by username |
| `PUT` | `/users/updatebyid/{id}` | Update user details by ID |
| `PUT` | `/users/updatebyusername/{username}` | Update user details by username |
| `DELETE` | `/users/deletealllogininfo` | Delete all users |
| `DELETE` | `/users/deletelogininfobyid/{id}` | Delete a user by ID |
| `DELETE` | `/users/deletelogininfobyusername/{username}` | Delete a user by username |
| `POST` | `/users/{userId}/user/{roleId}` | Assign a role to a user |
| `DELETE` | `/users/{userId}/user/{roleId}` | Remove a role from a user |

### 4. Role Management (`/roles` — Authenticated)

| Method | Endpoint | Description |
| --- | --- | --- |
| `POST` | `/roles/createroleinfo` | Create a new role |
| `GET` | `/roles/getallroleinfo` | Retrieve all roles |
| `GET` | `/roles/getroleinfobyid/{id}` | Retrieve a role by ID |
| `GET` | `/roles/getroleinfobyname/{name}` | Retrieve a role by name |
| `PUT` | `/roles/updateinfobyid/{id}` | Update a role by ID |
| `PUT` | `/roles/updateinfobyname/{name}` | Update a role by name |
| `DELETE` | `/roles/deleteallroleinfo` | Delete all roles |
| `DELETE` | `/roles/deleteroleinfobyid/{id}` | Delete a role by ID |
| `DELETE` | `/roles/deleteinfobyname/{name}` | Delete a role by name |

---

## Example Requests

### Register a User

```bash
curl -X POST http://localhost:8383/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "alice",
    "password": "Password123",
    "email": "alice@example.com"
  }'
```

### Login

```bash
curl -X POST http://localhost:8383/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "alice",
    "password": "Password123"
  }'
```

### Access Protected Endpoint with HTTP Basic Auth

```bash
curl -u alice:Password123 http://localhost:8383/user/profile
```

### Access Admin Dashboard

```bash
curl -u admin:admin123 http://localhost:8383/admin/dashboard
```
