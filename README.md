# Axiom Bookstore API

A complete, production-style backend built with [Axiom](https://github.com/matrixjnr/axiom): HTTP Basic auth with reader/admin roles, validated JSON DTOs, a layered domain/service/repository design, a real H2 database behind HikariCP and Axiom's JDBC gate, OpenAPI 3.1 plus Swagger UI, request logging, health probes and Prometheus metrics on a separate management listener.

It is deliberately a *complete* application, not a hello-world: it has entities, DTOs with builders, repositories outside the services, controllers that only map HTTP to service calls, and unit plus live integration tests.

## Layout

```
src/main/java/example/backend/
  BookstoreApi.java          entry point and H2 DataSource factory
  config/BookstoreApplication.java  composition root: security, JDBC gate, health, metrics, controllers
  domain/Book.java, Order.java      persistent entities with builders
  dto/*.java                 request/response records with builders
  repository/*.java          BookRepository / OrderRepository interfaces and JDBC implementations
  service/BookstoreService.java     business rules and validation, no HTTP types
  security/BookstoreAuth.java       Basic auth: reader, admin, docs identities
  web/*.java                 controllers, OpenAPI/Swagger docs, request logging
src/test/java/...            builder/entity unit tests, service tests on real H2, live HTTP test
```

## Prerequisites and build

JDK 21. Before Axiom 0.1.0 is published to Maven Central, install the framework locally:

```sh
git clone https://github.com/matrixjnr/axiom.git ../axiom
cd ../axiom && ./gradlew publishToMavenLocal && cd -
./gradlew test        # 8 tests: builders, entities, services on H2, and the live HTTP API
./gradlew run         # starts on http://127.0.0.1:8080
```

Once the release is on Central, remove `mavenLocal()` from `build.gradle.kts` and the same coordinates resolve normally.

Credentials (override with environment variables before `run`):

| User | Password (default) | Can |
| --- | --- | --- |
| `reader` | `read-dev` | browse books, place orders |
| `admin` | `admin-dev` | everything a reader can, plus writes and `/orders` |
| `docs` | `docs-dev` | OpenAPI document and Swagger UI |

`BOOKSTORE_READER_PASSWORD`, `BOOKSTORE_ADMIN_PASSWORD` and `BOOKSTORE_DOCS_PASSWORD` set them.

## API

| Method | Path | Role | Body | Result |
| --- | --- | --- | --- | --- |
| `POST` | `/books` | admin | `NewBookRequest` JSON | 201 book + `Location` |
| `GET` | `/books` | reader | – | 200 list, optional `?author=` |
| `GET` | `/books/:id` | reader | – | 200 book or 404 |
| `POST` | `/books/:id/orders` | reader | `NewOrderRequest` JSON | 201 order, 409 when out of stock |
| `GET` | `/orders` | admin | – | 200 list of orders |
| `GET` | `/openapi.json`, `/swagger.json`, `/docs` | docs | – | OpenAPI document and UI |

`GET /health/live`, `/health/ready` and `GET /metrics` are on the separate management port printed at startup (loopback by default).

## Try it

```sh
# Add a book (admin)
curl -u admin:admin-dev -H 'Content-Type: application/json' \
  -d '{"title":"Dune","author":"Herbert","year":1965,"price":12.50,"stock":2}' \
  http://127.0.0.1:8080/books

# Browse and order (reader)
curl -u reader:read-dev http://127.0.0.1:8080/books
curl -u reader:read-dev -H 'Content-Type: application/json' \
  -d '{"quantity":1}' http://127.0.0.1:8080/books/1/orders

# Documentation (docs)
curl -u docs:docs-dev http://127.0.0.1:8080/openapi.json
```

Requests are logged through the JDK platform logger with request id, method, route, status and duration, and the duration is echoed in `Server-Timing`.
