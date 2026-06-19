# Inventory Commerce API

A production-minded Spring Boot backend project built for a fresher Java developer resume: MySQL persistence, JWT authentication, role-based access, cart checkout, inventory locking, Flyway migrations, tests, Actuator health checks, and Docker deployment.

## Resume Pitch

Built a Spring Boot e-commerce backend with JWT authentication, MySQL/JPA persistence, Flyway migrations, role-based admin APIs, cart checkout, transactional order placement, and pessimistic inventory locking to prevent overselling.

## What Makes It Stand Out

- **Spring Boot 3 + Java 21** with clean controller, service, repository, entity layering.
- **JWT authentication flow**: register, login, authenticated profile, protected cart and order APIs.
- **Role-based authorization**: public product browsing, admin-only product creation.
- **MySQL integration** through Spring Data JPA and Flyway schema migrations.
- **Production-style checkout** using transactions and pessimistic product row locks.
- **Docker-ready** with `Dockerfile` and `docker-compose.yml`.
- **Cloud-friendly config** through environment variables.
- **Actuator health endpoints** for deployment checks.
- **Test profile** using H2 so tests do not require MySQL.

## Tech Stack

- Java 21
- Spring Boot 3.5
- Spring Web, Spring Security, Spring Data JPA, Bean Validation
- MySQL 8
- Flyway
- JJWT
- Docker
- JUnit 5

## Run With Docker

Install Docker Desktop, then:

```powershell
docker compose up --build
```

API:

```text
http://localhost:8080
```

Health:

```text
http://localhost:8080/actuator/health
```

## Run Locally

This project uses Maven. After Maven is installed:

```powershell
mvn test
mvn spring-boot:run
```

MySQL settings are read from environment variables. See [.env.example](.env.example).

## Seeded Admin User

```text
email: admin@commerce.dev
password: Admin@12345
```

Use this account to create products through the admin-only product endpoint.

## Important Endpoints

- `POST /api/auth/register`
- `POST /api/auth/login`
- `GET /api/auth/me`
- `GET /api/products`
- `POST /api/products` - admin only
- `GET /api/cart`
- `POST /api/cart/items`
- `DELETE /api/cart`
- `POST /api/orders/checkout`
- `GET /api/orders`
- `GET /api/orders/{orderNumber}`

Example requests are in [docs/API_EXAMPLES.md](docs/API_EXAMPLES.md).

## How To Explain It In An Interview

The application separates HTTP controllers from business services and persistence repositories. Authentication is stateless: users login once, receive a JWT, and send it as a Bearer token for protected APIs. During checkout, the service opens a transaction, locks each product row, verifies stock, reduces inventory, creates order records, and clears the cart. That prevents two users from buying the last item at the same time.

## Cloud Deployment Notes

For cloud platforms such as Render, Railway, Fly.io, AWS, or Azure:

- Build the Docker image from `Dockerfile`.
- Provision a MySQL database.
- Set `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, and a strong `JWT_SECRET`.
- Expose port `8080` or set `PORT`.
- Use `/actuator/health` as the health check path.
