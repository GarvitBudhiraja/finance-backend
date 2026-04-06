# Finance Data Processing and Access Control Backend

A Spring Boot REST API for a finance dashboard system with role-based access control.  
Built for the **Zorvyn Backend Developer Intern** screening assignment.

---

## Tech Stack

| Layer          | Technology                          |
|----------------|-------------------------------------|
| Language       | Java 17                             |
| Framework      | Spring Boot 3.2                     |
| Security       | Spring Security + JWT (jjwt 0.12)   |
| ORM            | Spring Data JPA (Hibernate)         |
| Database       | H2 (dev) / PostgreSQL (prod)        |
| Validation     | Jakarta Bean Validation             |
| API Docs       | Springdoc OpenAPI (Swagger UI)      |
| Build          | Maven                               |
| Testing        | JUnit 5 + Mockito                   |

---

## Project Structure

```
src/main/java/com/finance/backend/
├── config/                   # SecurityConfig, OpenApiConfig
├── controller/               # AuthController, UserController,
│                             #   TransactionController, DashboardController
├── dto/
│   ├── request/              # LoginRequest, RegisterRequest,
│   │                         #   CreateTransactionRequest, UpdateTransactionRequest,
│   │                         #   UpdateUserStatusRequest
│   └── response/             # AuthResponse, UserResponse, TransactionResponse,
│                             #   DashboardSummaryResponse, CategorySummaryResponse,
│                             #   TrendResponse, ApiResponse<T>
├── exception/                # GlobalExceptionHandler, ResourceNotFoundException,
│                             #   BadRequestException
├── model/
│   ├── enums/                # Role, UserStatus, TransactionType
│   ├── User.java             # JPA entity + implements UserDetails
│   └── Transaction.java      # JPA entity
├── repository/               # UserRepository, TransactionRepository (JPQL queries)
├── security/                 # JwtUtil, JwtAuthFilter, UserDetailsServiceImpl
└── service/                  # AuthService, UserService,
                              #   TransactionService, DashboardService
```

---

## Getting Started

### Prerequisites

- Java 17+
- Maven 3.8+
- (Optional) PostgreSQL 14+ for production profile

### Run locally (H2 in-memory — zero setup)

```bash
git clone <your-repo-url>
cd finance-backend
mvn spring-boot:run
```

The app starts on **http://localhost:8080** with an H2 in-memory database.  
The active profile is `dev` by default (set in `application.yml`).

### Run with PostgreSQL

1. Create a database:
   ```sql
   CREATE DATABASE financedb;
   ```

2. Set environment variables:
   ```bash
   export DB_USERNAME=your_user
   export DB_PASSWORD=your_password
   ```

3. Run with the prod profile:
   ```bash
   mvn spring-boot:run -Dspring-boot.run.profiles=prod
   ```

---

## API Documentation

Swagger UI is available at:  
**http://localhost:8080/swagger-ui.html**

To authenticate in Swagger:
1. Call `POST /api/auth/register` or `POST /api/auth/login`
2. Copy the `token` from the response
3. Click **Authorize** in Swagger UI and paste: `Bearer <token>`

---

## API Reference

### Authentication (public)

| Method | Endpoint              | Description            |
|--------|-----------------------|------------------------|
| POST   | `/api/auth/register`  | Register a new user    |
| POST   | `/api/auth/login`     | Login and receive JWT  |

**Register body:**
```json
{
  "name": "Alice",
  "email": "alice@example.com",
  "password": "secret123",
  "role": "ADMIN"
}
```
> Valid roles: `VIEWER`, `ANALYST`, `ADMIN`

---

### Users (requires JWT)

| Method | Endpoint                  | Role    | Description              |
|--------|---------------------------|---------|--------------------------|
| GET    | `/api/users`              | ADMIN   | List all users           |
| GET    | `/api/users/me`           | Any     | Get own profile          |
| GET    | `/api/users/{id}`         | ADMIN   | Get user by ID           |
| PATCH  | `/api/users/{id}/status`  | ADMIN   | Activate / deactivate    |
| DELETE | `/api/users/{id}`         | ADMIN   | Delete user              |

---

### Transactions (requires JWT)

| Method | Endpoint                    | Role    | Description                          |
|--------|-----------------------------|---------|--------------------------------------|
| GET    | `/api/transactions`         | VIEWER+ | List with filters + pagination       |
| GET    | `/api/transactions/{id}`    | VIEWER+ | Get single transaction               |
| POST   | `/api/transactions`         | ADMIN   | Create new transaction               |
| PUT    | `/api/transactions/{id}`    | ADMIN   | Update transaction (partial OK)      |
| DELETE | `/api/transactions/{id}`    | ADMIN   | Delete transaction                   |

**Filter query params for `GET /api/transactions`:**

| Param      | Type           | Example                  |
|------------|----------------|--------------------------|
| `type`     | INCOME/EXPENSE | `?type=EXPENSE`          |
| `category` | String         | `?category=Salary`       |
| `from`     | ISO date       | `?from=2024-01-01`       |
| `to`       | ISO date       | `?to=2024-03-31`         |
| `page`     | int            | `?page=0`                |
| `size`     | int            | `?size=20`               |
| `sort`     | field,dir      | `?sort=date,desc`        |

---

### Dashboard (requires JWT)

| Method | Endpoint                      | Role     | Description                          |
|--------|-------------------------------|----------|--------------------------------------|
| GET    | `/api/dashboard/summary`      | VIEWER+  | Total income, expenses, net balance, recent activity |
| GET    | `/api/dashboard/by-category`  | ANALYST+ | Category totals by type              |
| GET    | `/api/dashboard/trends`       | ANALYST+ | Monthly income/expense trend         |

**Example: `GET /api/dashboard/trends?months=6`** returns the last 6 months of data.

---

## Role Permissions Matrix

| Endpoint / Action              | VIEWER | ANALYST | ADMIN |
|-------------------------------|--------|---------|-------|
| Login / Register               | ✅     | ✅      | ✅    |
| View own profile               | ✅     | ✅      | ✅    |
| List / view transactions       | ✅     | ✅      | ✅    |
| Dashboard summary              | ✅     | ✅      | ✅    |
| Category breakdown             | ❌     | ✅      | ✅    |
| Monthly trends                 | ❌     | ✅      | ✅    |
| Create / update / delete txns  | ❌     | ❌      | ✅    |
| Manage users / change status   | ❌     | ❌      | ✅    |

---

## Standard Response Format

All endpoints return a consistent envelope:

```json
{
  "success": true,
  "message": "Login successful",
  "data": { ... },
  "timestamp": "2024-04-06T10:30:00"
}
```

Validation errors include field-level detail:

```json
{
  "success": false,
  "message": "Validation failed",
  "data": {
    "email": "Must be a valid email",
    "amount": "Amount must be greater than 0"
  }
}
```

---

## Running Tests

```bash
mvn test
```

Tests cover `AuthService` and `TransactionService` using JUnit 5 + Mockito with no Spring context needed (fast unit tests).

---

## Assumptions & Design Decisions

- **JWT over sessions** — stateless, fits a dashboard API well and is easy to test via Swagger
- **H2 default profile** — evaluators can run the project instantly without any DB setup
- **`@PreAuthorize` on services, not controllers** — access control lives in the business layer, not the HTTP layer, which is more robust and testable
- **Partial updates via PUT** — `UpdateTransactionRequest` fields are all optional; only non-null values are applied, avoiding the need for a separate PATCH
- **Generic `ApiResponse<T>` wrapper** — consistent shape across all endpoints makes frontend integration straightforward
- **Soft delete not implemented** — chosen to keep the implementation clean; `DELETE` is a hard delete. Soft delete can be added with `@SQLDelete` and `@Where` annotations on the entity
- **No rate limiting** — out of scope for this assignment but would use `Bucket4j` in production

---

## H2 Console (dev mode)

Access the in-memory database browser at:  
**http://localhost:8080/h2-console**

| Field    | Value                                              |
|----------|----------------------------------------------------|
| JDBC URL | `jdbc:h2:mem:financedb`                            |
| Username | `sa`                                               |
| Password | `password`                                         |
