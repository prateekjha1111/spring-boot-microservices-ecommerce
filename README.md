@"
# Spring Boot E-Commerce Microservices Platform

End-to-end event-driven microservices system built with **Java 17**, **Spring Boot 4.0.9**, and **Spring Cloud**, orchestrated via Docker Compose.

## Architecture & Tech Stack
- **Service Discovery:** Netflix Eureka (`discovery-server` - port `8761`)
- **API Gateway & Security:** Spring Cloud Gateway + Keycloak `26.8.2` OAuth2/OIDC JWT (`api-gateway` - port `9000`)
- **Core Services:**
    - `product-service` (MongoDB `7.0`)
    - `inventory-service` (MySQL `8.0`)
    - `order-service` (MySQL `8.0`, `@LoadBalanced RestClient`, Resilience4j Circuit Breaker / TimeLimiter / Retry, Apache Kafka Producer)
    - `notification-service` (Apache Kafka Consumer)
- **Event Streaming:** Apache Kafka in KRaft mode (no Zookeeper)
- **Observability:** Micrometer Tracing, Zipkin (`9411`), Spring Boot Actuator, Prometheus (`9090`), and Grafana (`3000`)

## Quick Start
1. Package all services:
   ```powershell
   foreach (`$svc in @("discovery-server","api-gateway","product-service","inventory-service","order-service","notification-service")) {
       Push-Location `$svc; .\mvnw.cmd clean package -DskipTests; Pop-Location
   }