# Library Management System

Library Management System with a Spring Boot backend and Angular frontend for managing books, members, and issue/return transactions.

## Tech Stack

- Backend: Java 17, Spring Boot 3.2, Spring Web, Spring Data JPA, Bean Validation
- Frontend: Angular, TypeScript, Bootstrap
- Database: PostgreSQL
- Documentation: Swagger UI / OpenAPI 3
- Deployment: Docker, Docker Compose, Nginx

## Project Structure

```text
schoolValut_Assignment/
|- backend/    Spring Boot REST API
|- frontend/   Angular client
|- README.md
```

## Architecture

The backend follows a layered architecture:

- `controller`: exposes REST endpoints under `/api/*`
- `service`: contains business rules such as issuing books, returning books, and overdue handling
- `repository`: Spring Data JPA repositories for persistence
- `entity`: database-mapped domain models
- `dto`: request/response objects used by the API
- `exception`: centralized business and not-found exception handling
- `config`: web and OpenAPI configuration

Request flow:

`Client -> Controller -> Service -> Repository -> PostgreSQL`

This keeps HTTP concerns, business logic, and persistence concerns separated and makes the backend easier to test and maintain.

## Backend API

Base URL:

```text
http://localhost:8090
```

Main resource groups:

- Books: `/api/books`
- Members: `/api/members`
- Transactions: `/api/transactions`

### Endpoint Summary

#### Books

- `POST /api/books` create a book
- `PUT /api/books/{id}` update a book
- `DELETE /api/books/{id}` delete a book
- `GET /api/books/{id}` get a book by id
- `GET /api/books?search=term` list/search books

#### Members

- `POST /api/members` create a member
- `PUT /api/members/{id}` update a member
- `PUT /api/members/{id}/deactivate` deactivate a member
- `GET /api/members/{id}` get a member by id
- `GET /api/members` list members

#### Transactions

- `POST /api/transactions/issue` issue a book
- `POST /api/transactions/{id}/return` return a book
- `POST /api/transactions/mark-overdue` mark overdue transactions
- `GET /api/transactions/{id}` get a transaction by id
- `GET /api/transactions` list transactions

## API Documentation

Swagger/OpenAPI is enabled in the backend.

After starting the Spring Boot application, open:

- Swagger UI: `http://localhost:8090/swagger-ui/index.html`
- OpenAPI JSON: `http://localhost:8090/v3/api-docs`

This is the preferred way to explore and test the API during development.

## Backend Configuration

Current backend defaults:

- Port: `8090`
- Database: PostgreSQL
- Hibernate DDL: `update`
- Time zone: UTC

Configuration is defined in [backend/src/main/resources/application.properties](/C:/Users/abhis/Documents/Java/schoolValut_Assignment/backend/src/main/resources/application.properties).

## Local Development

### Backend

```bash
cd backend
mvn spring-boot:run
```

### Frontend

```bash
cd frontend
npm install
npm start
```

## Docker Deployment

## Prerequisites

Install on VPS:

```bash
docker
docker compose
git
maven
node
npm
```
