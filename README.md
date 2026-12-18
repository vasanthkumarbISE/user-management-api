# User Management API

A RESTful user management application built with Java 17 and Spring Boot.

## Features

- Create, read, update, and soft-delete users
- Update user status
- Pagination and sorting
- Search users by name, email, or phone number
- Password encryption with BCrypt
- Request validation
- Consistent JSON API responses
- MySQL persistence with Spring Data JPA
- Separate 30-minute access and 7-day refresh JWTs
- Refresh-token persistence and logout cancellation
- Dynamic roles and permissions with backend authorization checks
- Static frontend for login, profile, users, and role administration

## Prerequisites

- Java 17
- Maven Wrapper (included)
- MySQL Server

## Database Configuration

Create or verify the MySQL database and credentials in `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/user_management?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=YOUR_MYSQL_PASSWORD
```

Do not commit real database passwords. For a shared or production environment, use environment variables or a secrets manager.

Configure JWT settings in `src/main/resources/application.properties`:

```properties
jwt.secret=YOUR_LONG_RANDOM_JWT_SECRET
jwt.expiration=86400000
jwt.refresh-secret=YOUR_DIFFERENT_LONG_RANDOM_REFRESH_SECRET
jwt.refresh-expiration=604800000
```

For deployment, set `JWT_SECRET`, `JWT_REFRESH_SECRET`, `JWT_EXPIRATION`, and
`JWT_REFRESH_EXPIRATION` environment variables instead of committing secret values.

## Run the Application

Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

The API runs at `http://localhost:8080` by default.
Open `http://localhost:8080/` in a browser for the frontend.

Default admin login: `admin@example.com` / `Admin123`. Change this password before deployment.

## API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/` | API health message |
| `POST` | `/api/users/signup` | Register a user |
| `POST` | `/api/auth/login` | Log in and receive access and refresh tokens |
| `POST` | `/api/auth/refresh` | Exchange a valid refresh token for an access token |
| `POST` | `/api/auth/logout` | Cancel the refresh token |
| `GET` | `/api/users/profile` | Get the authenticated user's profile |
| `POST` | `/api/users` | Create a user |
| `GET` | `/api/users` | Get users with pagination and search |
| `GET` | `/api/users/{id}` | Get a user by ID |
| `PUT` | `/api/users/{id}` | Update a user |
| `PATCH` | `/api/users/{id}/status` | Update user status |
| `DELETE` | `/api/users/{id}` | Soft-delete a user |
| `PUT` | `/api/users/profile` | Update the logged-in user's profile |
| `GET` | `/api/roles` | List roles (Admin) |
| `POST` | `/api/roles` | Create a role (Admin) |
| `PUT` | `/api/roles/{id}/permissions` | Update role permissions (Admin) |
| `DELETE` | `/api/roles/{id}` | Delete a role (Admin) |
| `PUT` | `/api/roles/users/{userId}` | Assign a role (Admin) |

## Example Create Request

```json
{
  "firstName": "Ananya",
  "lastName": "Sharma",
  "email": "ananya@example.com",
  "age": 24,
  "phoneNumber": "9876543210",
  "password": "TestPass@123",
  "role": "user",
  "status": "ACTIVE"
}
```

## Pagination and Search

Example:

```text
GET /api/users?search=Ananya&page=0&size=10&sortBy=id&sortDir=asc
```

## Postman

Import `User-Management-CRUD-APIs.postman_collection.json` from the project root into Postman.

## Screenshots

Module 2 test screenshots are stored separately in the `screenshots/module-2` directory.
