# Spring Cloud Gateway + Eureka Sample

A minimal microservices setup for an e-commerce-style system:

- **Eureka Server** (Service Discovery) on port **8761**
- **API Gateway** (Spring Cloud Gateway) on port **8080**
- **User Service** on port **8081**
- **Order Service** on port **8082**

Gateway routes external traffic to services registered in Eureka and includes a custom global filter that logs requests and adds a header to proxied requests.

## Components & Ports
- Eureka Server: http://localhost:8761
- API Gateway: http://localhost:8080
- User Service (behind gateway):
  - `GET /user-service/users`
- Order Service (behind gateway):
  - `GET /order-service/orders`

## How routing works
The API Gateway defines two routes:
- `/user-service/**` → `lb://user-service` (prefix stripped)
- `/order-service/**` → `lb://order-service` (prefix stripped)

Requests are load-balanced via `lb://` using the service instances from Eureka.

## Custom filter
A `GlobalFilter` bean in the gateway:
- Logs method, path, and a timestamp.
- Adds `X-Gateway-Request-Start` header to the outgoing request to backend services.

## Run (Terminal 1 → Eureka)
```bash
cd eureka-server
./mvnw spring-boot:run   # or: mvn spring-boot:run
```

## Run (Terminal 2 → User Service)
```bash
cd user-service
./mvnw spring-boot:run   # or: mvn spring-boot:run
```

## Run (Terminal 3 → Order Service)
```bash
cd order-service
./mvnw spring-boot:run   # or: mvn spring-boot:run
```

## Run (Terminal 4 → API Gateway)
```bash
cd api-gateway
./mvnw spring-boot:run   # or: mvn spring-boot:run
```

> Wait until each service registers with Eureka (Eureka dashboard should show `UP`).

## Test via Gateway
```bash
# Users
curl -s http://localhost:8080/user-service/users | jq .

# Orders
curl -s http://localhost:8080/order-service/orders | jq .
```

If `jq` is not installed, just run `curl` without it.

## Build jars (optional)
```bash
# From each module directory
mvn -q -DskipTests package
```

## Notes
- Java 17+, Spring Boot 3.3.x, Spring Cloud 2023.0.x
- Services auto-register with Eureka using `spring-cloud-starter-netflix-eureka-client`.
- Gateway uses Spring Cloud Gateway (`spring-cloud-starter-gateway`).

