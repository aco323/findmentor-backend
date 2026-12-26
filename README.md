# FindMentor – Backend API

FindMentor is a RESTful backend application for a mentor discovery platform. It allows registered users to publish mentoring advertisements, find mentors, communicate with other users, and share feedback through comments and reviews.

The application is built with Spring Boot and PostgreSQL, with JWT-based authentication and role-based access control.

## Features

### Authentication and Users
- User registration and login.
- JWT-based authentication.
- Secure password hashing with BCrypt.
- User profile retrieval and updates.
- Password changes.
- Role-based authorization.

### Advertisements
- Create, update, retrieve, and delete advertisements.
- Browse advertisements by category or user.
- Search advertisements.
- Pagination and sorting.
- Ownership-based access control.

### Categories
- Retrieve available categories.
- Create, update, and delete categories.
- Administrative category management.

### User Interaction
- Add and remove advertisements from favorites.
- Post, edit, and delete comments.
- Create and manage user reviews.
- View review summaries.
- Send messages and retrieve conversations.
- Track unread messages.

### Moderation and Notifications
- Report advertisements.
- Review and manage reports through administrative endpoints.
- Block and unblock users.
- Retrieve and manage notifications.

### Image Upload
- Upload images for advertisements.
- Retrieve image metadata and image content.
- Delete uploaded images.
- Supported formats: JPEG, PNG, and WebP.
- Maximum image size: 5 MB.
- Maximum of 10 images per advertisement.

## Tech Stack

- **Java 25**
- **Spring Boot 4.2.0**
- Spring Web MVC
- Spring Data JPA
- Spring Security
- OAuth2 Resource Server
- JWT (RSA)
- BCrypt
- PostgreSQL
- Flyway
- Bean Validation
- Springdoc OpenAPI / Swagger UI
- Maven

## Architecture

The application follows a layered architecture with separation of responsibilities:

- **Controller** – handles HTTP requests and responses.
- **Service** – contains business logic and application rules.
- **Repository** – handles database operations using Spring Data JPA.
- **Entity** – represents database entities.
- **DTO** – defines request and response objects.
- **Configuration** – contains application and security configuration.
- **Exception handling** – provides centralized API error handling.

Database schema changes are managed through Flyway migrations. Hibernate is configured to validate the database schema rather than modify it automatically.

## API Overview

| Module | Base endpoint | Description |
|---|---|---|
| Authentication | `/api/auth` | Registration and login |
| Users | `/api/users` | User profiles and account management |
| Advertisements | `/api/ads` | Advertisement management and search |
| Categories | `/api/categories` | Category management |
| Favorites | `/api/favorites` | Favorite advertisements |
| Comments | `/api/ads/{adId}/comments` | Advertisement comments |
| Reviews | `/api/users/{userId}/reviews` | User reviews |
| Messages | `/api/users/{userId}/messages` | Messaging |
| Reports | `/api/admin/reports` | Advertisement moderation |
| Blocking | `/api/users/{userId}/block` | User blocking |
| Notifications | `/api/notifications` | User notifications |
| Images | `/api/ads/{adId}/images` | Advertisement image uploads |

## API Documentation

FindMentor uses OpenAPI and Swagger UI for interactive API documentation.

After starting the application, open:

`http://localhost:8080/swagger-ui/index.html`

The Swagger interface allows you to:
- Explore available API endpoints.
- Inspect request and response schemas.
- Execute API requests.
- Authorize requests using a JWT access token.

## Getting Started

### Prerequisites

Make sure you have installed:

- Java 25 or later.
- Maven.
- PostgreSQL.

### 1. Clone the repository

```bash
git clone https://github.com/aco323/findmentor-backend.git
cd findmentor-backend
```

### 2. Create the database

Create a PostgreSQL database:

```sql
CREATE DATABASE findmentor_db;
```

Flyway automatically applies the database migrations when the application starts.

### 3. Configure environment variables

The application uses environment variables for database credentials and JWT configuration.

| Variable | Description |
|---|---|
| `DB_URL` | PostgreSQL connection URL |
| `DB_USERNAME` | PostgreSQL username |
| `DB_PASSWORD` | PostgreSQL password |
| `JWT_KEYSTORE_LOCATION` | Path to the JWT keystore |
| `JWT_KEYSTORE_PASSWORD` | JWT keystore password |

Default database URL:

```text
jdbc:postgresql://localhost:5432/findmentor_db
```

### 4. Generate the JWT keystore

Create the `secrets` directory in the project root and generate a PKCS12 keystore:

```bash
keytool -genkeypair \
  -alias findmentor-jwt \
  -keyalg RSA \
  -keysize 2048 \
  -validity 3650 \
  -keystore secrets/findmentor-jwt.p12 \
  -storetype PKCS12 \
  -dname "CN=FindMentor JWT"
```

Keytool will prompt you to enter a keystore password. Use that password as the value of `JWT_KEYSTORE_PASSWORD`.

Make sure the keystore path and password match your application configuration.

### 5. Configure image storage

The application stores uploaded images in:

```text
uploads/images
```

Make sure the application has permission to create and write to this directory.

### 6. Run the application

Set the required environment variables and start the application:

```bash
mvn spring-boot:run
```

The API will be available at:

```text
http://localhost:8080
```

## Security

- Stateless authentication using JWT.
- RSA-signed access tokens.
- Passwords hashed with BCrypt.
- Role-based authorization.
- Resource ownership checks.
- Protected endpoints for authenticated users.
- Administrative access restrictions.
- Validation of incoming request data.

## Database Management

Flyway manages database schema changes through versioned SQL migration scripts.

Hibernate uses:

```properties
spring.jpa.hibernate.ddl-auto=validate
```

This ensures that the application validates the existing database schema instead of automatically changing it.

## Configuration

Application configuration is managed through `application.properties` and environment variables.

Sensitive information, including database passwords and JWT keystore credentials, should never be committed to version control.

The JWT keystore and uploaded images are stored locally and should not be uploaded to the public repository.

## Project Status

The backend includes authentication, advertisement management, user interaction, messaging, moderation, notifications, and image upload functionality.

API documentation is available through Swagger UI.

---

**FindMentor – A REST API for connecting mentors and learners.**