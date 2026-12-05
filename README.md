
# Library Management API

A RESTful library management backend built with Java 21 and Spring Boot 4.2.0.

This project demonstrates the design and implementation of a library management system, including book catalogue management, physical book copies, library members, and borrowing and returning workflows.

Developed as a junior developer portfolio project, with an emphasis on clean architecture, object-oriented design, REST API development, data modelling, input validation, and automated testing.

## Features

- **Book catalogue management** – Create, retrieve, update, and delete books.
- **Author relationships** – Model the many-to-many relationship between books and authors.
- **Physical book copies** – Manage individual copies of books independently of catalogue records.
- **Member management** – Register, retrieve, update, and delete library members.
- **Loan management** – Borrow and return physical book copies.
- **Availability tracking** – Prevent borrowing copies that are already on loan.
- **Business rule enforcement** – Prevent duplicate member email addresses and returning already-returned loans.
- **Request validation** – Validate incoming requests using Jakarta Validation.
- **Centralized exception handling** – Return consistent JSON error responses.
- **Automated testing** – Test service logic and REST controller behaviour.

## Technology Stack

| Technology | Purpose |
|---|---|
| Java 21 | Programming language |
| Spring Boot 4.2.0 | Application framework |
| Maven | Dependency management and build |
| Spring WebMVC | REST API |
| Spring Data JPA | Database persistence |
| H2 Database | In-memory relational database |
| Jakarta Validation | Request validation |
| JUnit 5 | Automated testing |
| Mockito | Mocking dependencies in tests |

## Architecture

The application follows a layered architecture:

- **Controller:** Handles HTTP requests and responses.
- **Service:** Contains business logic and application rules.
- **Repository:** Handles database access using Spring Data JPA.
- **Entity:** Represents the domain model and database entities.
- **DTO:** Defines API request and response structures using Java records.
- **Exception:** Contains custom exceptions and centralized exception handling.
- **Config:** Contains application configuration and sample data initialization.

Constructor injection is used for dependency management.

The application uses DTOs to separate its external API contract from its internal persistence model.

## Domain Model

The application uses five main domain entities:

| Entity | Description |
|---|---|
| Book | Represents a book title in the catalogue. |
| Author | Represents an author. |
| BookCopy | Represents an individual physical copy of a book. |
| Member | Represents a registered library member. |
| Loan | Represents a borrowing transaction. |

### Entity relationships

- A book can have multiple authors.
- An author can write multiple books.
- A book can have multiple physical copies.
- Each physical copy belongs to one book.
- A member can have multiple loans.
- Each loan references one member and one physical book copy.

### Important design decision: Book vs. BookCopy

A book and a physical book copy are separate entities.

For example, a library catalogue might contain one record for *The Hobbit*, but the library could own several physical copies.

Each copy has its own availability status. This allows the application to track borrowing at the individual-copy level rather than treating an entire book title as unavailable when just one copy is borrowed.

## REST API

All endpoints are available under `/api`.

### Books

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/books` | Retrieve all books |
| GET | `/api/books/{id}` | Retrieve a book by ID |
| POST | `/api/books` | Create a book |
| PUT | `/api/books/{id}` | Update a book |
| DELETE | `/api/books/{id}` | Delete a book |

Example request:

```http
POST /api/books
Content-Type: application/json

{
  "title": "The Hobbit",
  "isbn": "9780547928227"
}
```

### Members

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/members` | Retrieve all members |
| GET | `/api/members/{id}` | Retrieve a member by ID |
| POST | `/api/members` | Register a member |
| PUT | `/api/members/{id}` | Update a member |
| DELETE | `/api/members/{id}` | Delete a member |

Example request:

```http
POST /api/members
Content-Type: application/json

{
  "firstName": "John",
  "lastName": "Doe",
  "email": "john@example.com"
}
```

### Loans

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/loans` | Borrow a book copy |
| PUT | `/api/loans/{loanId}/return` | Return a borrowed book |
| GET | `/api/loans` | Retrieve all loans |
| GET | `/api/loans/member/{memberId}` | Retrieve loans for a member |

Example borrowing request:

```http
POST /api/loans
Content-Type: application/json

{
  "memberId": 1,
  "bookCopyId": 2
}
```

The default loan period is 21 days.

When a book copy is borrowed, its status changes to `ON_LOAN`. When returned, its status changes to `AVAILABLE`.

## Validation and Error Handling

The application uses Jakarta Validation to validate incoming request data.

Examples include:

- Required book titles.
- Valid email addresses.
- ISBN values containing exactly 13 digits when provided.
- Positive member and book copy IDs.

A global exception handler provides consistent JSON error responses.

### HTTP status codes

| Status | Description |
|---|---|
| 200 | Request successful |
| 201 | Resource created |
| 204 | Resource deleted |
| 400 | Invalid request or validation error |
| 404 | Resource not found |
| 409 | Business rule conflict |

Example error response:

```json
{
  "timestamp": "2026-12-05T12:00:00",
  "status": 404,
  "error": "Not Found",
  "message": "Book not found with id: 999",
  "path": "/api/books/999"
}
```

## Getting Started

### Prerequisites

- Java 21
- Git

### Clone the repository

```bash
git clone https://github.com/RobynBlignaut/library.git
cd library
```

### Run the application

Using the Maven wrapper:

```bash
./mvnw spring-boot:run
```

The application starts at:

`http://localhost:8080`

### Database

The application uses an H2 in-memory database.

Sample data is automatically initialized when the application starts.

The database console is available at:

`http://localhost:8080/h2-console`

Connection details:

| Property | Value |
|---|---|
| JDBC URL | `jdbc:h2:mem:librarydb` |
| Username | `sa` |
| Password | Empty |

**Note:** The database is in-memory, so data is reset when the application restarts.

## Running Tests

Run the complete automated test suite:

```bash
./mvnw clean test
```

The tests cover:

- Service-layer business logic.
- Repository and database integration.
- REST controller behaviour.
- Request validation.
- Exception handling.
- Loan and return workflows.

## Design Decisions

Some of the key technical decisions made during development:

- **Layered architecture:** Separates HTTP handling, business logic, and persistence responsibilities.
- **Separate Book and BookCopy entities:** Allows multiple physical copies of the same catalogue title to be tracked independently.
- **DTOs using Java records:** Provides concise, immutable request and response structures.
- **Constructor injection:** Makes dependencies explicit and improves testability.
- **Custom exceptions:** Separates missing resources from business rule violations.
- **Centralized exception handling:** Keeps error responses consistent across the API.
- **H2 database:** Provides a lightweight development and testing environment without requiring an external database.
- **Automated tests:** Helps verify business rules and API behaviour throughout development.

## Scope and Limitations

This project focuses on the core library management backend.

- Authentication and authorization are not implemented.
- The H2 database is in-memory and does not provide persistent storage.
- Author and physical book copy management are represented in the domain model but do not have dedicated CRUD endpoints.
- No frontend application is included.

## Future Improvements

Potential extensions include:

- Dedicated author management endpoints.
- Physical book copy management endpoints.
- Pagination and sorting.
- Search and filtering improvements.
- API documentation using OpenAPI/Swagger.
- Persistent database storage.

## Project Status

The core backend implementation and automated testing are complete.

The project was developed incrementally using Git commits to represent logical development milestones.
