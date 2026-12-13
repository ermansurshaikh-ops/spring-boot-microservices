# Spring Cloud Config Server – Centralized Configuration

## 1. Overview

Implemented Spring Cloud Config Server to manage configuration centrally for our e-commerce microservices.

Instead of maintaining separate configuration properties in every service, configurations are stored in a GitHub repository and loaded by each Config Client.

## 2. Microservices Architecture

| Service | Port | Responsibility |
|---|---:|---|
| Config Server | 8888 | Centralized configuration |
| Eureka Discovery Server | 8761 | Service registration and discovery |
| API Gateway | 8080 | Request routing and entry point |
| Order Service | 8082 | Order management |
| Product Service | 8083 | Product management |

## 3. Configuration Repository

**GitHub Repository:** `ermansurshaikh-ops/spring-boot-microservices`

**Branch:** `develop`

**Configuration directory:** `config-repo/`

Configuration files:

```text
config-repo/
├── discovery-server.properties
├── api-gateway.properties
├── order-service.properties
└── product-service.properties
```

## 4. Config Server Configuration

File: `config-server/src/main/resources/application.properties`

```properties
spring.application.name=config-server
server.port=8888

spring.cloud.config.server.git.uri=https://github.com/ermansurshaikh-ops/spring-boot-microservices.git
spring.cloud.config.server.git.default-label=develop
spring.cloud.config.server.git.search-paths=config-repo
spring.cloud.config.server.git.clone-on-start=true
```

### Explanation

- `spring.application.name`: Config Server application name.
- `server.port`: Config Server port.
- `git.uri`: GitHub repository containing configurations.
- `git.default-label`: Branch from which configurations are loaded.
- `git.search-paths`: Directory containing configuration files.
- `git.clone-on-start`: Clones the Git repository when Config Server starts.

## 5. Config Client Configuration

Added the following dependency to all four applications:

- Discovery Server
- API Gateway
- Order Service
- Product Service

```xml
<dependency>
    <groupId>org.springframework.cloud</groupId>
    <artifactId>spring-cloud-starter-config</artifactId>
</dependency>
```

Each application keeps its application name and Config Server import locally.

Example:

```properties
spring.application.name=product-service
spring.config.import=configserver:http://localhost:8888
```

The application name identifies which configuration file Config Server should load.

For example:

`product-service` → `product-service.properties`

## 6. Centralized Configuration

### A. Discovery Server

File: `discovery-server.properties`

```properties
spring.application.name=discovery-server
server.port=8761

eureka.client.register-with-eureka=false
eureka.client.fetch-registry=false
```

Eureka Server does not register itself as a client or fetch its own registry.

### B. API Gateway

File: `api-gateway.properties`

Centralized properties include:

- Server port: 8080
- Eureka client configuration
- Reactive application mode
- Product Service route
- Order Service route

Routes:

```properties
spring.cloud.gateway.server.webflux.routes[0].id=product-service
spring.cloud.gateway.server.webflux.routes[0].uri=lb://PRODUCT-SERVICE
spring.cloud.gateway.server.webflux.routes[0].predicates[0]=Path=/api/products/**

spring.cloud.gateway.server.webflux.routes[1].id=order-service
spring.cloud.gateway.server.webflux.routes[1].uri=lb://ORDER-SERVICE
spring.cloud.gateway.server.webflux.routes[1].predicates[0]=Path=/api/orders/**
```

### C. Order Service

File: `order-service.properties`

Centralized properties include:

- Server port: 8082
- Eureka client configuration
- Resilience4j Circuit Breaker configuration

Circuit Breaker settings:

```properties
resilience4j.circuitbreaker.instances.productService.sliding-window-size=5
resilience4j.circuitbreaker.instances.productService.failure-rate-threshold=50
resilience4j.circuitbreaker.instances.productService.wait-duration-in-open-state=10s
resilience4j.circuitbreaker.instances.productService.permitted-number-of-calls-in-half-open-state=2
resilience4j.circuitbreaker.instances.productService.minimum-number-of-calls=5
```

### D. Product Service

File: `product-service.properties`

Centralized properties include:

- Server port: 8083
- Eureka client configuration
- Service registration settings

## 7. How Configuration Loading Works

1. A microservice starts.
2. It identifies itself using `spring.application.name`.
3. Config Client connects to Config Server on port 8888.
4. Config Server fetches the relevant configuration from GitHub.
5. Config Server returns the properties.
6. The microservice starts using the loaded configuration.

Example:

`product-service` requests configuration from:

```text
http://localhost:8888/product-service/default
```

## 8. Verification

### Verify Config Server

```bash
curl http://localhost:8888/discovery-server/default
curl http://localhost:8888/api-gateway/default
curl http://localhost:8888/order-service/default
curl http://localhost:8888/product-service/default
```

### Verify API Gateway

Product API:

```bash
curl -i http://localhost:8080/api/products/1
```

Order API:

```bash
curl -i http://localhost:8080/api/orders/101
```

Both endpoints returned HTTP 200 OK.

### Expected Product Response

```json
{
  "id": 1,
  "name": "Laptop",
  "price": 75000
}
```

### Expected Order Response

```json
{
  "product": {
    "id": 1,
    "name": "Laptop",
    "price": 75000
  },
  "quantity": 2,
  "status": "CREATED",
  "orderId": 101
}
```

## 9. Benefits of Spring Cloud Config

- Centralized configuration management.
- Configuration stored and version-controlled in Git.
- Separation of application code and configuration.
- Consistent configuration across microservices.
- Easier maintenance across multiple environments.
- Reduced duplication of configuration properties.

## 10. Important Interview Questions

**Q1. What is Spring Cloud Config Server?**

It provides centralized external configuration management for distributed applications.

**Q2. What is a Config Client?**

A microservice that connects to Config Server and loads its external configuration.

**Q3. Why store configuration in Git?**

Git provides version control, configuration history and a centralized source of configuration.

**Q4. What is the purpose of `spring.application.name`?**

It identifies the application so Config Server can load the matching configuration file.

**Q5. Does changing Git configuration automatically update running services?**

No. Running services do not automatically reload configuration. Refresh mechanisms such as Actuator refresh or Spring Cloud Bus are required.

**Q6. What is the difference between Config Server and Eureka Server?**

Config Server manages application configuration, whereas Eureka Server manages service registration and discovery.

**Q7. Can Eureka Server also act as a Config Client?**

Yes. Eureka Server can connect to Config Server and load its own external configuration.

**Q8. What is the difference between Config Server and API Gateway?**

Config Server provides centralized configuration, while API Gateway routes incoming requests to the appropriate microservices.

## 11. Implementation Status

| Component | Status |
|---|---|
| Config Server | Completed |
| Eureka Discovery Server Config Client | Completed |
| API Gateway Config Client | Completed |
| Order Service Config Client | Completed |
| Product Service Config Client | Completed |
| GitHub configuration repository | Completed |
| Runtime API verification | Successful |

## 12. Next Learning Topics

- Spring Boot Actuator refresh
- `@RefreshScope`
- Dynamic configuration refresh
- Spring Cloud Bus
- Broadcasting configuration updates across service instances
