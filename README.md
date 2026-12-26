# Ecom Microservices – Angular + Spring Boot + API Gateway + Docker

A beginner-friendly learning project based on the Ecom application. It separates the backend into four Spring Boot microservices and places Spring Cloud Gateway in front of them.

## Architecture

```text
Browser
  |
  | http://localhost:4200
  v
Angular static files served by Nginx (ecom-frontend container)
  |
  | /api/** proxied internally by Nginx
  v
Spring Cloud API Gateway (api-gateway:8080)
  |                 |                 |                 |
  v                 v                 v                 v
Product Service  Customer Service  Order Service    Payment Service
  :8080             :8080             :8080             :8080
  |                 |                 |                 |
  v                 v                 v                 v
H2 file DB       H2 file DB        H2 file DB        H2 file DB
```

The backend services all listen on container port `8080`. They do not publish that port to Windows. Docker Compose DNS lets the Gateway and other services call them by service name, for example `http://product-service:8080`.

Only these ports are published to your Windows machine:

- Angular UI: `http://localhost:4200`
- API Gateway (for direct API testing): `http://localhost:8081`

## Services and API routes

| Service | Gateway route | Main operations |
|---|---|---|
| Product | `/api/products` | GET, GET by id, POST, PUT, DELETE |
| Customer | `/api/customers` | GET, GET by id, POST, PUT, DELETE |
| Order | `/api/orders` | GET, GET by id, POST |
| Payment | `/api/payments` | GET, POST |

The Order Service calls Product Service and Customer Service before creating an order. The Payment Service calls Order Service to get the order amount. These calls use Docker's internal service names, not container IP addresses.

Payment is simulated for learning; it does not connect to a real payment provider or move money. The sample Order Service checks stock but does not reserve/decrement inventory. A production system would need transactional/saga handling and stronger validation.

## Requirements

- JDK 21
- Maven 3.9+
- Docker Desktop using its WSL 2 backend
- Node.js 22.12+ and npm (for running Angular locally; Docker builds the frontend itself)

Versions used in the project:

- Spring Boot `4.2.1`
- Spring Cloud `2026.0.1` (compatible release train for Boot 4.2.1)
- Angular `21.x`
- Node.js `22.x`
- Java `21`

Spring Cloud / Spring Boot compatibility: https://spring.io/projects/spring-cloud
Angular / Node compatibility: https://angular.dev/reference/versions

## Run everything with Docker Compose (recommended)

Open CMD or PowerShell in the extracted project root – the folder containing `compose.yaml`.

### 1. Build and start all containers

```powershell
docker compose up -d --build
```

The first build downloads base images and Maven/npm dependencies, so it can take a while.

### 2. Check containers

```powershell
docker compose ps
```

### 3. View logs

```powershell
docker compose logs -f
```

Or one service at a time:

```powershell
docker compose logs -f api-gateway
docker compose logs -f product-service
docker compose logs -f order-service
```

Stop following logs with `Ctrl+C`; that does not stop the containers.

### 4. Open the application

- Angular UI: http://localhost:4200
- Gateway health/info route: http://localhost:8081/actuator/health is not enabled in this starter; test an API instead.
- Products API: http://localhost:8081/api/products
- Customers API: http://localhost:8081/api/customers
- Orders API: http://localhost:8081/api/orders
- Payments API: http://localhost:8081/api/payments

### 5. Stop the project

```powershell
docker compose down
```

This removes containers and the Compose network but keeps the named database volumes.

To delete the containers, network, **and all four H2 databases**, run:

```powershell
docker compose down -v
```

## Run backend services locally (without Docker)

For local development, start the dependent services first, each in a separate terminal. Each service uses port `8080` by default, so override the port for local processes.

Example PowerShell commands:

```powershell
# Product service
cd backend/product-service
mvn spring-boot:run -Dspring-boot.run.arguments=--server.port=8082

# Customer service (new terminal)
cd backend/customer-service
mvn spring-boot:run -Dspring-boot.run.arguments=--server.port=8083
```

The inter-service URLs and Gateway routes in the default configuration are intended for Docker Compose. For a full local non-Docker run, set `PRODUCT_SERVICE_URL`, `CUSTOMER_SERVICE_URL`, and `ORDER_SERVICE_URL` to the local ports and edit Gateway route URIs accordingly. For the easiest full-stack run, use Compose.

## Run Angular locally

```powershell
cd frontend
npm install
npm start
```

The Angular dev server uses `proxy.conf.json` to forward `/api` requests to `http://localhost:8081`. Start the Docker Compose backend first, or start the API Gateway locally with the backend services configured.

Open http://localhost:4200.

## Suggested demo sequence

1. Open Products and add a product (for example, `Laptop`, price `55000`, stock `10`).
2. Open Customers and add a customer.
3. Open Orders and select that customer and product. The Order Service calls the Product and Customer services to validate the IDs and reads the product price.
4. Open Payments and pay the order. The Payment Service calls the Order Service to retrieve the order amount. Payment is marked `SUCCESS` as a simulation.

## Useful Docker commands

```powershell
docker compose ps
docker compose logs -f product-service
docker compose restart product-service
docker compose build product-service
docker compose up -d --no-deps product-service
docker compose down
docker volume ls
```

## Notes

- Each service owns its own H2 database file and Docker named volume. This is intentional: microservices should own their data rather than sharing one database schema.
- H2 web consoles are disabled by default. This avoids exposing database administration consoles from the containers.
- The frontend calls `/api/...` on the same origin. Nginx forwards those requests to the API Gateway using the internal Docker DNS name `api-gateway`.
- The Gateway is the only backend component published to Windows, on `127.0.0.1:8081`. The UI is published on `127.0.0.1:4200`.
- `depends_on` starts dependencies first, but does not itself wait until a service is healthy. If a dependent service starts before another has finished initializing, retry the request after all containers are ready.
- This is a local learning project, not a production-ready security, payment, or distributed-transaction implementation.
