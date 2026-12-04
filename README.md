
# Library

A RESTful library management application built with Java 21 and Spring Boot. The project aims to provide a simple backend for managing a library's book catalogue, members, and borrowing processes.

This project is being developed as a learning project, with a focus on clean architecture, object-oriented design, REST API development, and automated testing.

## Tech Stack

- **Java 21**
- **Spring Boot 4.2.0**
- **Maven**
- **Spring WebMVC** – REST API
- **Spring Data JPA** – Persistence layer
- **H2 Database** – In-memory database
- **Jakarta Validation** – Input validation
- **JUnit 5** – Automated testing

## Planned Features

- [ ] Book catalogue management
- [ ] Author management
- [ ] Physical book copy management
- [ ] Library member management
- [ ] Borrowing and returning books
- [ ] Book availability tracking
- [ ] Input validation and centralized exception handling
- [ ] Automated tests
- [ ] REST API documentation

## Architecture

The backend follows a layered architecture:

- **Controller:** Handles incoming HTTP requests and responses.
- **Service:** Contains business logic and application rules.
- **Repository:** Handles database access through Spring Data JPA.
- **Entity:** Represents the domain model and database entities.
- **DTO:** Defines request and response structures using Java records.

## Project Structure

The Java application uses the following base package:

`nl.robynproject.library`

## Getting Started

### Prerequisites

- Java 21
- Git

### Running the application

Clone the repository:

```bash
git clone <repository-url>
cd library
```

Run the application using the Maven wrapper:

```bash
./mvnw spring-boot:run
```

The application will start at:

`http://localhost:8080`

### H2 Database Console

The project uses an in-memory H2 database for development.

Once the application is running, the database console is available at:

`http://localhost:8080/h2-console`

Database connection details:

| Property | Value |
|---|---|
| JDBC URL | `jdbc:h2:mem:librarydb` |
| Username | `sa` |
| Password | *(empty)* |

## Development Status

The project is currently under development. Features will be implemented incrementally, with individual commits representing logical development milestones.
