# ProductService

Spring Boot product API with MySQL persistence, Redis, OAuth2 resource-server
security, and Eureka service discovery.

## Service dependencies and URLs

ProductService runs at `http://localhost:7010` by default. Local addresses below
refer to services running on the same host as ProductService.

| Dependency | Address | Purpose |
| --- | --- | --- |
| MySQL | `jdbc:mysql://localhost:3306/productservice` | Product persistence; `MYSQL_HOST` changes the host. |
| Redis | `127.0.0.1:6379` | Cache used when retrieving a product by ID. |
| [SpringEurekaServer](https://github.com/pankajy-dev/SpringEurekaServer) | `http://localhost:8761/eureka` | Service registration and discovery; dashboard at `http://localhost:8761/`. |
| [UserService](https://github.com/pankajy-dev/UserService) | `http://localhost:6010/oauth2/jwks` | JWT signing keys used by the resource server. |
| UserService via Eureka | `http://UserService/users/eureka` | Discovery-based call made by `GET /products/eureka`; UserService must be registered with Eureka. |
| Fake Store API | `https://fakestoreapi.com/products` | Used by the alternative `FakeStoreProductService`; the default product implementation uses MySQL and Redis instead. |

The JWT decoder's key URL is hard-coded in `SecurityConfig`; changing
UserService's port also requires updating that URL. An older token-validation
helper points to `http://localhost:3030/users/validate/{token}`, but its call
in the product controller is commented out and the current UserService does not
expose that endpoint.

## Requirements and configuration

- JDK 17 and Maven or the included Maven Wrapper
- MySQL with a `productservice` database and the configured database user
- Redis at `127.0.0.1:6379`
- The sibling SpringEurekaServer project on port `8761`
- UserService on port `6010` for the JWT signing keys

Create the ProductService database and local MySQL user:

```sql
CREATE DATABASE productservice;
CREATE USER 'productserviceuser'@'localhost' IDENTIFIED BY 'change-me';
GRANT ALL PRIVILEGES ON productservice.* TO 'productserviceuser'@'localhost';
```

Set the datasource username and password in
`src/main/resources/application.properties` to match this user. Replace
`change-me` with a secure password.

Set `MYSQL_HOST` if MySQL is not on localhost, set the datasource credentials in
`src/main/resources/application.properties`, and set `SERVER_PORT` (for example,
`7010`). Do not commit real credentials. The JWT key URL and Redis and Eureka
addresses are currently configured in the project for local use.

For example, start a local Redis instance with Docker:

```bash
docker run -d --name productservice-redis -p 127.0.0.1:6379:6379 redis:7
```

## Run locally

Start MySQL, Redis, SpringEurekaServer and UserService, then run:

```bash
SERVER_PORT=7010 bash ./mvnw spring-boot:run
```

Alternatively, run `ProductServiceApplication` in IntelliJ with `SERVER_PORT`
set in its run configuration. Endpoints under `/products` require authentication;
the listing endpoint accepts `page`, `size`, and `sort` query parameters.

## Tests

```bash
SERVER_PORT=7010 bash ./mvnw test
```

The context tests require the configured external services. The project uses
Spring Boot 4.2 and Spring Cloud 2026.0. Back up existing databases before
upgrading; Flyway and Hibernate versions have changed.
