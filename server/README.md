
# 🌙 Bloodmoon Server

Backend application for **Bloodmoon**, an RPG game built with Java and Spring Boot.

## 📖 About the Project

Bloodmoon Server is the backend responsible for handling the game's core functionality, business logic, player data, and communication with the client application.

The project follows a **Modular Monolith** architecture, keeping individual game systems separated into independent functional modules while running within a single Spring Boot application.

## 🛠️ Tech Stack

- Java 25
- Spring Boot 4.2
- Spring Data JPA
- Spring Security
- Spring Validation
- PostgreSQL
- Maven
- JWT Authentication
- 

## 🏗️ Architecture

The application is organized into functional modules, each responsible for a specific part of the game.

```text
com.bloodmoon.server/
├── common/
│   ├── config/
│   ├── exception/
│   ├── response/
│   ├── validation/
│   └── util/
│
└── auth/
```

### Modules

| Module | Responsibility |
|---|---|
| `common` | Shared configuration, exceptions and utilities |
| `auth` | Authentication and authorization |

### Module Structure

Each functional module follows a consistent internal structure:

```text
character/
├── controller/
├── service/
├── repository/
├── entity/
├── mapper/
└── dto/
    ├── request/
    └── response/
```

## ⚙️ Requirements

Before running the application, make sure you have installed:

- Java 25 or later
- Maven
- PostgreSQL

## 🚀 Getting Started

### 1. Clone the repository

```bash
git clone <repository-url>
cd server
```

### 2. Configure Environment Variables

Create a `.env` file in the project root directory:

**Important:** Never commit your `.env` file or expose sensitive credentials.

### 3. Create the Database

Create a PostgreSQL database:

```sql
CREATE DATABASE bloodmoon;
```

### 4. Run the Application

Using Maven:

```bash
./mvnw spring-boot:run
```

The application will be available at:

```text
http://localhost:8080
```

## 🧪 Testing

Run the test suite using:

```bash
./mvnw test
```

### Swagger UI

Once the application is running, access the interactive API documentation at:

`http://localhost:8080/swagger-ui/index.html`

### OpenAPI Specification

The raw OpenAPI specification is available in JSON format at:

`http://localhost:8080/v3/api-docs`

## 📌 Development Philosophy

Bloodmoon Server is designed with the following principles:

- **Modularity** – clear separation of game systems.
- **Maintainability** – readable and organized code.
- **Scalability** – architecture that can evolve with the game.
- **Security** – protection of player data and game resources.
- **Consistency** – predictable conventions across all modules.

---

**Bloodmoon** – A world waiting to be explored.