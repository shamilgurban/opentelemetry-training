# Microservices with OpenTelemetry Demo

This project demonstrates a microservices architecture with OpenTelemetry integration for distributed tracing, metrics, and logging.

## Services Overview

### Product Service (Port: 8181)
- Standalone service for product management
- Capabilities:
  - Create new products
  - Modify existing products
  - Search products
- No dependencies on other services
- Swagger UI: http://localhost:8181/swagger-ui.html

### Inventory Service (Port: 8186)
- Acts as a warehouse management system
- Identifies products by skuCode (uses Product Service's ID as skuCode)
- Capabilities:
  - Check product availability
  - Add stock manually
- Swagger UI: http://localhost:8186/swagger-ui.html

### Order Service (Port: 8080)
- Handles order creation
- Workflow:
  1. Receives order request
  2. Verifies product availability with Inventory Service
  3. Creates order if all products are in stock
  4. Returns exception if any product is unavailable
- Swagger UI: http://localhost:8080/swagger-ui.html

## Monitoring & Observability

### Grafana (Port: 3000)
- URL: http://localhost:3000
- Default credentials: admin/admin
- Preconfigured dashboards for:
  - Traces (Tempo)
  - Metrics (Prometheus)
  - Logs (Loki)

### Other Observability Components
- Tempo (Traces): Port 4318
- Prometheus (Metrics): Port 9090
- Loki (Logs): Port 3100

## Docker Commands

### Basic Operations

#### Prerequisites
- Docker and Docker Compose installed
- Ports 8080, 8181, 8186, 3000, 9090, 4318, 3100, 27017, and 5432 available

#### First Time Setup
```bash
# Clone the repository
git clone https://gitlab.kapitalbank.az/public-projects/sre/opentelemetry-training
cd opentelemetry-training

# Build all services
docker compose build
```

#### Environment Health Check
```bash
# Check status of all services
docker compose ps

# Check container logs
docker compose logs

# Check container resource usage
docker stats
```

#### Cleanup Operations
```bash
# Stop all services
docker compose down

# Remove all containers and networks
docker compose down --remove-orphans

# Clean up unused images and volumes
docker system prune -f
docker volume prune -f
```

## Docker Compose Commands

### Start all services
```bash
docker compose up -d
```

### Rebuild and start a specific service
```bash
docker compose up -d --build <service-name>
```
**Example:**
```bash
docker compose up -d --build inventory-service
```

### View service logs
```bash
docker compose logs -f <service-name>
```
**Example:**
```bash
docker compose logs -f inventory-service
```

### Restart a service
```bash
docker compose restart <service-name>
```
**Example:**
```bash
docker compose restart inventory-service
```

## Service Dependencies
- Product Service: MongoDB
- Inventory Service: PostgreSQL
- Order Service: PostgreSQL

## Development Notes
- All services include OpenTelemetry integration for observability
- Each service has its own Swagger UI for API documentation
- Service identification in traces is handled through OTEL_SERVICE_NAME environment variable
- Grafana dashboards are automatically provisioned on startup

## Architecture Flow
1. Product creation through Product Service
2. Manual inventory update in Inventory Service using product ID as skuCode
3. Order creation through Order Service, which verifies stock availability
4. All operations are traced through OpenTelemetry

## Ports Reference
- Product Service: 8181
- Inventory Service: 8186
- Order Service: 8080
- MongoDB: 27017
- PostgreSQL: 5432
- Grafana: 3000
- Prometheus: 9090
- Tempo: 4318
- Loki: 3100