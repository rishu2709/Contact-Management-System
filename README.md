# Contact Management System Backend

A clean, beginner-friendly RESTful backend API for managing contacts, built with **Java 25**, **Spring Boot**, **Spring Data JPA**, and **PostgreSQL**. It follows a layered architecture, validates all inputs, handles errors globally with consistent JSON responses, and includes interactive **Swagger UI** documentation.

---

## Features

- Create a new contact with validation and unique email enforcement
- Retrieve all contacts or fetch a single contact by ID
- Update an existing contact (prevents email conflicts with other contacts)
- Delete a contact by ID
- Search contacts by name (case-insensitive partial match)
- Search contacts by email (case-insensitive partial match)
- Automatic `createdAt` and `updatedAt` timestamps
- Consistent `ApiResponse<T>` JSON structure across all success and error responses
- Global exception handling with proper HTTP status codes (`200`, `201`, `400`, `404`, `409`, `500`)
- Interactive OpenAPI / Swagger UI documentation

---

## Technologies Used

| Technology | Version / Purpose |
| :--- | :--- |
| Java | 25 |
| Spring Boot | 4.1.0 (Web MVC, Data JPA, Validation) |
| PostgreSQL | Relational database |
| Spring Data JPA / Hibernate | ORM & database queries |
| Maven | Build & dependency management |
| Bean Validation (Jakarta Validation) | Request validation |
| Springdoc OpenAPI (Swagger UI) | 3.0.2 — Interactive API docs |
| JUnit 5, Mockito, MockMvc | Unit & web-layer testing |

---

## Project Architecture

The application follows a clean layered architecture:

```text
ContactManagementSystem/
├── pom.xml
├── .gitignore
├── README.md
└── src/
    ├── main/
    │   ├── java/com/contactmanagement/
    │   │   ├── ContactManagementApplication.java   # Application entry point
    │   │   ├── config/
    │   │   │   └── OpenApiConfig.java              # Swagger/OpenAPI metadata
    │   │   ├── controller/
    │   │   │   └── ContactController.java          # REST API endpoints
    │   │   ├── dto/
    │   │   │   ├── ApiResponse.java                # Standard JSON response wrapper
    │   │   │   ├── ContactRequest.java             # Validated request body DTO
    │   │   │   └── ContactResponse.java            # Immutable response DTO (record)
    │   │   ├── entity/
    │   │   │   └── Contact.java                    # JPA entity mapped to contacts table
    │   │   ├── exception/
    │   │   │   ├── DuplicateResourceException.java # 409 Conflict exception
    │   │   │   ├── GlobalExceptionHandler.java     # Centralized @RestControllerAdvice
    │   │   │   └── ResourceNotFoundException.java  # 404 Not Found exception
    │   │   ├── repository/
    │   │   │   └── ContactRepository.java          # Spring Data JPA repository
    │   │   └── service/
    │   │       ├── ContactService.java             # Service interface
    │   │       └── ContactServiceImpl.java         # Business logic implementation
    │   └── resources/
    │       ├── application.properties              # App & env-based DB config
    │       └── application.properties.example      # Example config with placeholders
    └── test/java/com/contactmanagement/
        ├── controller/ContactControllerTest.java   # Web-layer MockMvc tests
        └── service/ContactServiceImplTest.java     # Service-layer unit tests
```

### Request Flow

```text
Client (Postman / Swagger UI)
  → ContactController    (HTTP routing, validation, response wrapper)
  → ContactServiceImpl   (business logic, duplicate checks, DTO mapping)
  → ContactRepository    (Spring Data JPA queries)
  → PostgreSQL           (contacts table)
```

---

## Database Configuration

Database credentials are loaded from **environment variables** so passwords are never hardcoded in source control.

| Environment Variable | Default | Description |
| :--- | :--- | :--- |
| `SERVER_PORT` | `8080` | Port on which the server runs |
| `DB_URL` | `jdbc:postgresql://localhost:5432/contact_db` | PostgreSQL JDBC URL |
| `DB_USERNAME` | `postgres` | PostgreSQL username |
| `DB_PASSWORD` | *(required — no default)* | PostgreSQL password |

See [src/main/resources/application.properties.example](src/main/resources/application.properties.example) for a complete template.

### 1. Create the Database

Open `psql` or **pgAdmin** and run:

```sql
CREATE DATABASE contact_db;
```

Hibernate automatically creates and updates the `contacts` table on startup (`spring.jpa.hibernate.ddl-auto=update`).

---

## Installation & Setup

### Prerequisites

- **JDK 25** installed and configured
- **Maven** (or IntelliJ IDEA with bundled Maven)
- **PostgreSQL** running locally or remotely

### Steps

1. **Clone the repository:**
   ```bash
   git clone https://github.com/<your-username>/<your-repo-name>.git
   cd <your-repo-name>
   ```

2. **Set your database environment variables:**

   **Windows (PowerShell):**
   ```powershell
   $env:DB_URL = "jdbc:postgresql://localhost:5432/contact_db"
   $env:DB_USERNAME = "postgres"
   $env:DB_PASSWORD = "your_postgres_password"
   ```

   **macOS / Linux (Bash/Zsh):**
   ```bash
   export DB_URL="jdbc:postgresql://localhost:5432/contact_db"
   export DB_USERNAME="postgres"
   export DB_PASSWORD="your_postgres_password"
   ```

   *(In **IntelliJ IDEA**, go to **Run → Edit Configurations → Environment variables** and add `DB_PASSWORD=your_postgres_password`.)*

3. **Run the tests:**
   ```bash
   mvn test
   ```

4. **Start the application:**
   ```bash
   mvn spring-boot:run
   ```
   Or open the project in IntelliJ IDEA and run `ContactManagementApplication`.

The backend starts at `http://localhost:8080`.

---

## Swagger UI

Once the application is running, explore and test all endpoints interactively in your browser:

- **Swagger UI:** http://localhost:8080/swagger-ui.html
- **OpenAPI JSON:** http://localhost:8080/v3/api-docs

---

## REST API Endpoints

Base URL: `http://localhost:8080/api/contacts`

| Operation | Method | Endpoint | Success Status |
| :--- | :--- | :--- | :--- |
| Add a new contact | `POST` | `/api/contacts` | `201 Created` |
| Get all contacts | `GET` | `/api/contacts` | `200 OK` |
| Get a contact by ID | `GET` | `/api/contacts/{id}` | `200 OK` |
| Update an existing contact | `PUT` | `/api/contacts/{id}` | `200 OK` |
| Delete a contact | `DELETE` | `/api/contacts/{id}` | `200 OK` |
| Search contacts by name | `GET` | `/api/contacts/search/name?name={text}` | `200 OK` |
| Search contacts by email | `GET` | `/api/contacts/search/email?email={text}` | `200 OK` |

### Validation Rules

- **name:** Required, non-blank, max 100 characters
- **email:** Required, non-blank, valid email format, unique, max 150 characters
- **phone:** Required, non-blank, valid phone format (7–20 characters, optional leading `+`)
- **address:** Optional, max 255 characters

---

## Sample API Requests & Responses

### Create Contact (`POST /api/contacts`)

**Request Body:**
```json
{
  "name": "Aarav Sharma",
  "email": "aarav.sharma@example.com",
  "phone": "+91-9876543210",
  "address": "42 MG Road, Bengaluru"
}
```

**Response (`201 Created`):**
```json
{
  "success": true,
  "status": 201,
  "message": "Contact created successfully",
  "data": {
    "id": 1,
    "name": "Aarav Sharma",
    "email": "aarav.sharma@example.com",
    "phone": "+91-9876543210",
    "address": "42 MG Road, Bengaluru",
    "createdAt": "2026-12-31T11:30:00.123456",
    "updatedAt": "2026-12-31T11:30:00.123456"
  },
  "timestamp": "2026-12-31T11:30:00.123456"
}
```

### Get All Contacts (`GET /api/contacts`)

**Response (`200 OK`):**
```json
{
  "success": true,
  "status": 200,
  "message": "Contacts retrieved successfully",
  "data": [
    {
      "id": 1,
      "name": "Aarav Sharma",
      "email": "aarav.sharma@example.com",
      "phone": "+91-9876543210",
      "address": "42 MG Road, Bengaluru",
      "createdAt": "2026-12-31T11:30:00.123456",
      "updatedAt": "2026-12-31T11:30:00.123456"
    }
  ],
  "timestamp": "2026-12-31T11:31:00.000000"
}
```

### Update Contact (`PUT /api/contacts/1`)

**Request Body:**
```json
{
  "name": "Aarav Sharma",
  "email": "aarav.sharma@example.com",
  "phone": "+91-9988776655",
  "address": "10 Indiranagar, Bengaluru"
}
```

**Response (`200 OK`):**
```json
{
  "success": true,
  "status": 200,
  "message": "Contact updated successfully",
  "data": {
    "id": 1,
    "name": "Aarav Sharma",
    "email": "aarav.sharma@example.com",
    "phone": "+91-9988776655",
    "address": "10 Indiranagar, Bengaluru",
    "createdAt": "2026-12-31T11:30:00.123456",
    "updatedAt": "2026-12-31T11:34:00.000000"
  },
  "timestamp": "2026-12-31T11:34:00.000000"
}
```

### Delete Contact (`DELETE /api/contacts/1`)

**Response (`200 OK`):**
```json
{
  "success": true,
  "status": 200,
  "message": "Contact deleted successfully",
  "data": null,
  "timestamp": "2026-12-31T11:35:00.000000"
}
```

### Validation Error (`400 Bad Request`)

```json
{
  "success": false,
  "status": 400,
  "message": "Validation failed",
  "data": {
    "name": "Name is required and cannot be empty",
    "email": "Please provide a valid email address",
    "phone": "Please provide a valid phone number (7 to 20 digits/characters, optional leading +)"
  },
  "timestamp": "2026-12-31T11:36:00.000000"
}
```

### Not Found (`404 Not Found`)

```json
{
  "success": false,
  "status": 404,
  "message": "Contact not found with id: 99",
  "data": null,
  "timestamp": "2026-12-31T11:37:00.000000"
}
```

### Duplicate Email (`409 Conflict`)

```json
{
  "success": false,
  "status": 409,
  "message": "A contact with email 'aarav.sharma@example.com' already exists",
  "data": null,
  "timestamp": "2026-12-31T11:38:00.000000"
}
```

---

## Testing with Postman

1. Start the Spring Boot backend on `http://localhost:8080`.
2. Open **Postman** and create a new collection named **Contact Management System**.
3. Test each endpoint:
   - **POST** `http://localhost:8080/api/contacts` → Select **Body → raw → JSON**, paste a valid contact, and verify `201 Created`.
   - **GET** `http://localhost:8080/api/contacts` → Verify `200 OK` and your created contact in the list.
   - **GET** `http://localhost:8080/api/contacts/1` → Verify `200 OK` (try `/999` for `404 Not Found`).
   - **PUT** `http://localhost:8080/api/contacts/1` → Select **Body → raw → JSON**, update fields, verify `200 OK`.
   - **GET** `http://localhost:8080/api/contacts/search/name?name=aarav` → Verify case-insensitive name search.
   - **GET** `http://localhost:8080/api/contacts/search/email?email=example.com` → Verify case-insensitive email search.
   - **DELETE** `http://localhost:8080/api/contacts/1` → Verify `200 OK` and `"Contact deleted successfully"`.
4. Test error handling:
   - Send invalid email/empty name on `POST` → `400 Bad Request`.
   - Send a duplicate email on `POST` → `409 Conflict`.
   - Send non-numeric ID like `GET /api/contacts/abc` → `400 Bad Request`.
