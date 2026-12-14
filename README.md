# NexBank: Digital Banking Microservices Platform

A production-style banking backend built with Java 21 and Spring Boot 3, using microservices, JWT security, Kafka events and the Saga pattern.

## Architecture

```
            Client (Postman / Angular)
                      |
                API Gateway :8080   (JWT check, rate limit, CORS)
                      |
   ---------------------------------------------------------------
   |         |           |            |             |            |
 auth     customer    account    transaction   notification    loan
 :8081     :8082       :8083       :8084          :8086        :8085
   |         |           |            |  (Kafka)     ^           |
   |         |           |            +--------------+           |
   +---------+-----------+--------- PostgreSQL (DB per service) --+

 Service Registry (Eureka) :8761     Config Server :8888     Redis (rate limit)
```

## Services

| Service | Port | Responsibility |
|---|---|---|
| service-registry | 8761 | Eureka service discovery |
| config-server | 8888 | Central configuration (Basic Auth protected) |
| api-gateway | 8080 | Routing, JWT validation, Redis rate limiting, CORS |
| auth-service | 8081 | Register, login, refresh token rotation, roles |
| customer-service | 8082 | Profile, KYC upload and admin review |
| account-service | 8083 | Accounts, balance, statement (optimistic locking) |
| transaction-service | 8084 | Deposit, withdraw, transfer, idempotency, Saga |
| notification-service | 8086 | Consumes Kafka events, email, notification history |
| loan-service | 8085 | Loan application, EMI, admin approval, repayment schedule |

## Key design decisions

- **JWT (HS256)** access (15 min) and refresh (7 days) tokens; refresh tokens are stored hashed and rotated on every use.
- **Defense in depth:** the gateway validates JWTs and each service validates them again.
- **Idempotency-Key** header on money operations, backed by a unique constraint, so retries never move money twice.
- **Saga (orchestration)** for transfers with a compensating refund if the credit step fails.
- **Kafka** event `transfer-events`; notification-service consumes it, ignores duplicates and sends email (MailHog in development).
- **Money is `BigDecimal`**, never floating point. Loan EMI schedule clears the balance to exactly 0.00.
- **Database per service**, UUID ids, audit fields, optimistic locking (`@Version`) on accounts.
- **Secrets only via environment variables**, never committed.
- Consistent error JSON and bean validation on every input.

## Tech stack

Java 21, Spring Boot 3.4, Spring Cloud (Gateway, Eureka, Config, OpenFeign), Spring Security, Spring Data JPA, PostgreSQL, Apache Kafka, Redis, Docker Compose, JUnit 5, Mockito, Maven.

## Run locally

Prerequisites: JDK 21, Maven, Docker Desktop.

1. Create a `.env` file in the project root (never commit it):

```
REDIS_PASSWORD=your_redis_password
CONFIG_USER=config
CONFIG_PASSWORD=your_config_password
DB_USERNAME=nexbank
DB_PASSWORD=your_db_password
JWT_SECRET=a_random_string_of_at_least_32_characters
```

2. Start infrastructure:

```
docker compose up -d redis postgres kafka mailhog
```

3. Start services in this order, each in its own terminal, with the same variables set:
   registry, config-server, auth, customer, account, transaction, notification, loan, gateway:

```
mvn -pl service-registry spring-boot:run
mvn -pl config-server spring-boot:run
mvn -pl auth-service spring-boot:run
... and so on
```

4. Open Eureka at http://localhost:8761 and call the APIs through the gateway at http://localhost:8080.

## Main API (through the gateway)

| Method | Path | Notes |
|---|---|---|
| POST | /api/v1/auth/register, /login, /refresh, /logout | public |
| GET | /api/v1/auth/me | JWT |
| POST/GET | /api/v1/customers/me | profile |
| POST | /api/v1/kyc | upload (multipart) |
| GET/PATCH | /api/v1/kyc/pending, /{id}/decision | ADMIN |
| POST/GET | /api/v1/accounts, /{id}, /{id}/statement | JWT |
| POST | /api/v1/transactions/deposit, /withdraw, /transfer | needs `Idempotency-Key` |
| GET | /api/v1/transactions | history |
| GET | /api/v1/notifications, PATCH /{id}/read | JWT |
| GET | /api/v1/loans/emi | EMI calculator |
| POST/GET | /api/v1/loans, /{id}/schedule | JWT |
| GET/PATCH | /api/v1/loans/pending, /{id}/decision | ADMIN |

## Known limitations and next steps

- Transfers are between a user's own accounts; third-party transfers need an account-number lookup.
- Internal endpoints need service-to-service authentication.
- Outbox pattern for guaranteed event delivery; Flyway migrations instead of `ddl-auto`.
- Planned: circuit breakers (Resilience4j), distributed tracing, Testcontainers integration tests, AI service, Angular frontend.

## Author

Dipak, Java Spring Boot developer in the making.