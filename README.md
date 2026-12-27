<div align="center">

<!-- Animated Wave Header -->
<img src="https://capsule-render.vercel.app/api?type=waving&color=0:0F172A,50:1E3A8A,100:0284C7&height=180&section=header&text=Spring%20Boot%20Microservices&fontSize=42&fontColor=FFFFFF&animation=fadeIn&fontAlignY=38&desc=Event-Driven%20E-Commerce%20Platform%20%7C%20Java%2017%20%7C%20Spring%20Cloud%20%7C%20Docker&descSize=16&descAlignY=60" width="100%" />

<!-- Animated Typing Banner -->
<a href="https://github.com/prateekjha1111/spring-boot-microservices-ecommerce">
  <img src="https://readme-typing-svg.demolab.com?font=Fira+Code&weight=600&size=21&duration=2800&pause=900&color=38BDF8&center=true&vCenter=true&multiline=true&repeat=true&width=860&height=80&lines=12-Container+Distributed+Architecture+Orchestrated+via+Docker+Compose;OAuth2+JWT+Security+%7C+Resilience4j+Fault+Tolerance+%7C+Kafka+KRaft+%7C+Zipkin+%26+Grafana" alt="Animated Typing Banner" />
</a>

<!-- Primary Stack Badges -->
<p align="center">
  <img src="https://img.shields.io/badge/Java-17-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white" alt="Java 17" />
  <img src="https://img.shields.io/badge/Spring_Boot-6DB33F?style=for-the-badge&logo=springboot&logoColor=white" alt="Spring Boot" />
  <img src="https://img.shields.io/badge/Spring_Cloud-6DB33F?style=for-the-badge&logo=spring&logoColor=white" alt="Spring Cloud" />
  <img src="https://img.shields.io/badge/Apache_Kafka-KRaft_Mode-231F20?style=for-the-badge&logo=apachekafka&logoColor=white" alt="Apache Kafka" />
  <img src="https://img.shields.io/badge/Keycloak-OAuth2%2FOIDC-4D4D4D?style=for-the-badge&logo=keycloak&logoColor=white" alt="Keycloak" />
  <img src="https://img.shields.io/badge/Docker-12_Containers-2496ED?style=for-the-badge&logo=docker&logoColor=white" alt="Docker" />
</p>

<!-- Secondary Infrastructure Badges -->
<p align="center">
  <img src="https://img.shields.io/badge/MySQL-8.0-4479A1?style=flat-square&logo=mysql&logoColor=white" alt="MySQL 8.0" />
  <img src="https://img.shields.io/badge/MongoDB-7.0-47A248?style=flat-square&logo=mongodb&logoColor=white" alt="MongoDB 7.0" />
  <img src="https://img.shields.io/badge/Resilience4j-Circuit_Breaker-FF6B6B?style=flat-square" alt="Resilience4j" />
  <img src="https://img.shields.io/badge/Zipkin-Distributed_Tracing-F59E0B?style=flat-square" alt="Zipkin" />
  <img src="https://img.shields.io/badge/Prometheus-Metrics-E6522C?style=flat-square&logo=prometheus&logoColor=white" alt="Prometheus" />
  <img src="https://img.shields.io/badge/Grafana-APM_Dashboard-F46800?style=flat-square&logo=grafana&logoColor=white" alt="Grafana" />
</p>

</div>

---

## 🏗️ Interactive System Architecture

> *Rendered natively via Mermaid.js — zoom or inspect any service boundary directly on GitHub.*

```mermaid
flowchart TB
    Client(["👤 Client / Postman"])

    subgraph AuthEdge["🔐 Edge, Security & Service Discovery"]
        KC["🛡️ Keycloak 26.8.2<br/>OAuth2 / OIDC Provider<br/>Port: 8181"]
        GW["🌐 API Gateway<br/>Spring Cloud Gateway<br/>Port: 9000"]
        EU["🧭 Eureka Server<br/>Service Registry<br/>Port: 8761"]
    end

    subgraph CoreServices["⚙️ Core Microservices & Polyglot Persistence"]
        PS["📦 product-service<br/>Port: 8080"]
        OS["🛒 order-service<br/>Resilience4j + RestClient<br/>Port: 8081"]
        IS["📊 inventory-service<br/>Port: 8082"]

        MONGO[("🍃 MongoDB 7.0<br/>product-service<br/>Port: 27017")]
        MYSQL_O[("🐬 MySQL 8.0<br/>orders_db<br/>Port: 3306")]
        MYSQL_I[("🐬 MySQL 8.0<br/>inventory_db<br/>Port: 3306")]
    end

    subgraph AsyncBus["⚡ Event-Driven Messaging (KRaft Mode)"]
        KAFKA{{"📨 Apache Kafka<br/>No Zookeeper<br/>Ports: 9092 / 29092"}}
        NS["🔔 notification-service<br/>@KafkaListener<br/>Port: 8083"]
    end

    subgraph Observability["📈 Full-Stack Observability & APM"]
        ZIP["🔍 Zipkin<br/>W3C Trace IDs<br/>Port: 9411"]
        PROM["🎯 Prometheus<br/>/actuator/prometheus<br/>Port: 9090"]
        GRAF["📊 Grafana<br/>JVM & HTTP Dashboards<br/>Port: 3000"]
    end

    Client -- "1. Fetch JWT Token" --> KC
    Client -- "2. HTTP + Bearer JWT" --> GW
    GW -. "Validate Token" .-> KC
    GW <--> EU
    PS & OS & IS <--> EU

    GW -- "Route /api/product" --> PS
    GW -- "Route /api/order" --> OS
    GW -- "Route /api/inventory" --> IS

    PS --> MONGO
    OS --> MYSQL_O
    IS --> MYSQL_I

    OS -- "3. Sync Stock Check<br/>(CircuitBreaker + TimeLimiter + Retry)" --> IS
    OS -. "4. Async OrderPlacedEvent" .-> KAFKA
    KAFKA -. "5. Consume Event" .-> NS

    GW & PS & OS & IS & NS -. "Traces" .-> ZIP
    PROM -- "Scrape Metrics" --> GW & PS & OS & IS & NS
    GRAF -- "Query Time-Series" --> PROM
```

---

## 🔄 Order Placement Sequence Flow

```mermaid
sequenceDiagram
    autonumber
    actor User as Client / Postman
    participant KC as Keycloak (:8181)
    participant GW as API Gateway (:9000)
    participant OS as Order Service (:8081)
    participant IS as Inventory Service (:8082)
    participant DB as MySQL (:3306)
    participant KF as Kafka KRaft (:29092)
    participant NS as Notification Service (:8083)

    User->>KC: POST /token (client_credentials)
    KC-->>User: Signed JWT Access Token

    User->>GW: POST /api/order + Bearer JWT
    GW->>GW: Verify JWT Signature & Route via Eureka
    GW->>OS: Forward OrderRequest

    rect rgba(56, 189, 248, 0.1)
        Note over OS,IS: Protected by Resilience4j (@CircuitBreaker, @TimeLimiter, @Retry)
        OS->>IS: GET /api/inventory?skuCode=...&quantity=...
        alt Stock Available
            IS-->>OS: 200 OK (true)
        else Timeout / Service Down
            OS-->>GW: 503 Service Unavailable (Fallback Triggered)
        end
    end

    OS->>DB: Persist Order Record (orders_db)
    OS-)KF: Publish OrderPlacedEvent (notificationTopic)
    OS-->>GW: 201 Created ("Order Placed Successfully")
    GW-->>User: 201 Created

    KF-)NS: Consume OrderPlacedEvent asynchronously
    NS->>NS: Process & Log Order Notification
```

---

## 🧩 12-Container Topology & Port Map

```text
┌──────────────────────────────────────────────────────────────────────────────────────┐
│                        DOCKER BRIDGE NETWORK (WSL2 TUNED)                            │
│                                                                                      │
│  [EDGE & IDENTITY]                                                                   │
│   ├── api-gateway          :9000  ──► Spring Cloud Gateway + OAuth2 JWT Filter       │
│   ├── discovery-server     :8761  ──► Netflix Eureka Service Registry                │
│   └── keycloak             :8181  ──► OAuth2 / OIDC Identity Provider                │
│                                                                                      │
│  [CORE BUSINESS SERVICES - JVM HEAP CAPPED AT -Xmx256m]                              │
│   ├── product-service      :8080  ──► MongoDB (:27017) | Product Catalog API         │
│   ├── order-service        :8081  ──► MySQL   (:3306)  | Resilience4j + RestClient   │
│   ├── inventory-service    :8082  ──► MySQL   (:3306)  | SKU Stock Verification      │
│   └── notification-service :8083  ──► Kafka Consumer   | Async Event Processor       │
│                                                                                      │
│  [MESSAGING & DATA STORES]                                                           │
│   ├── broker               :9092 (Host) / :29092 (Internal) ──► Apache Kafka (KRaft) │
│   ├── mysql                :3306  ──► Named Volume: mysql_data                       │
│   └── mongodb              :27017 ──► Named Volume: mongo_data                       │
│                                                                                      │
│  [OBSERVABILITY & APM]                                                               │
│   ├── zipkin               :9411  ──► Distributed Trace Span Visualization           │
│   ├── prometheus           :9090  ──► Scrapes /actuator/prometheus every 15s         │
│   └── grafana              :3000  ──► Named Volume: grafana_data | APM Dashboards    │
└──────────────────────────────────────────────────────────────────────────────────────┘
```

| Service / Container | Port | Stack & Persistence | Core Responsibility |
| :--- | :---: | :--- | :--- |
| **`api-gateway`** | `9000` | Spring Cloud Gateway, WebFlux Security | Single entry point, JWT signature verification, dynamic routing |
| **`discovery-server`** | `8761` | Netflix Eureka Server | Service registration, heartbeat tracking, client-side discovery |
| **`product-service`** | `8080` | Spring Boot, MongoDB `7.0` | Product catalog creation and lookup (polyglot NoSQL store) |
| **`order-service`** | `8081` | Spring Boot, MySQL `8.0`, Resilience4j | Order persistence, resilient inventory calls, Kafka event producer |
| **`inventory-service`** | `8082` | Spring Boot, MySQL `8.0` | Real-time SKU availability validation |
| **`notification-service`** | `8083` | Spring Boot, Spring Kafka | Background consumer listening to `notificationTopic` |
| **`keycloak`** | `8181` | Keycloak `26.8.2` | Issues OAuth2/OIDC JWT tokens for gateway authentication |
| **`broker`** | `9092` / `29092` | Apache Kafka (KRaft Mode) | Zookeeper-free distributed event streaming |
| **`zipkin`** | `9411` | OpenZipkin + Micrometer | End-to-end W3C trace correlation across HTTP and Kafka |
| **`prometheus`** | `9090` | Prometheus | Scrapes JVM, HTTP, and Resilience4j metrics |
| **`grafana`** | `3000` | Grafana | Live APM visualizations and alerting dashboards |

---

## 🛠️ Key Engineering Highlights

- **Polyglot Persistence (Database-per-Service):** Paired **MongoDB** with `product-service` for schema-flexible catalog items and **MySQL** with `order-service` and `inventory-service` for transactional integrity.
- **Zookeeper-Free Kafka (KRaft Mode):** Configured dual listeners (`PLAINTEXT://broker:29092` for container-to-container traffic and `PLAINTEXT_HOST://localhost:9092` for local inspection) using headerless JSON serialization.
- **Thread Context Propagation under `@TimeLimiter`:** Resolved `ClassNotFoundException` and trace ID drops inside `CompletableFuture` worker pools by capturing and restoring the caller thread's `ContextClassLoader` and Micrometer observation scope.
- **Resource-Tuned Local Orchestration:** Configured `-Xmx256m` JVM limits and pinned container ports via `application-docker.properties` so all 12 containers run reliably on local Windows/WSL2 Docker Desktop setups.

---

## 🚀 Quick Start Guide

### Prerequisites
- **Java 17** (JDK 17)
- **Maven** (or included `./mvnw` wrapper)
- **Docker Desktop**

### 1️⃣ Clone the Repository
```bash
git clone [https://github.com/prateekjha1111/spring-boot-microservices-ecommerce.git](https://github.com/prateekjha1111/spring-boot-microservices-ecommerce.git)
cd spring-boot-microservices-ecommerce
```

### 2️⃣ Build All Microservice JARs
**Windows (PowerShell):**
```powershell
foreach ($svc in @("discovery-server","api-gateway","product-service","inventory-service","order-service","notification-service")) {
    Push-Location $svc
    .\mvnw.cmd clean package -DskipTests
    Pop-Location
}
```

**Linux / macOS (Bash):**
```bash
for svc in discovery-server api-gateway product-service inventory-service order-service notification-service; do
    (cd "$svc" && ./mvnw clean package -DskipTests)
done
```

### 3️⃣ Start the 12-Container Stack
```bash
docker compose up -d --build --scale kafka-ui=0
```
Wait ~45 seconds for services to register with Eureka (`http://localhost:8761`).

---

## 🔌 API Testing Flow

### Step 1: Request a Bearer Token from Keycloak
```http
POST http://localhost:8181/realms/spring-microservices-security-realm/protocol/openid-connect/token
Content-Type: application/x-www-form-urlencoded

grant_type=client_credentials
&client_id=spring-cloud-client
&client_secret=<YOUR_CLIENT_SECRET>
```

### Step 2: Send Authenticated Requests (`Authorization: Bearer <TOKEN>`)

| Method | Gateway Endpoint | Target Service | Sample Payload / Query |
| :---: | :--- | :--- | :--- |
| `POST` | `http://localhost:9000/api/product` | `product-service` | `{"name":"iPhone 15","description":"Apple","price":79999}` |
| `GET` | `http://localhost:9000/api/product` | `product-service` | Fetch all catalog products from MongoDB |
| `GET` | `http://localhost:9000/api/inventory` | `inventory-service` | `?skuCode=iphone_15&quantity=1` |
| `POST` | `http://localhost:9000/api/order` | `order-service` | `{"skuCode":"iphone_15","price":79999,"quantity":1}` |

---

## 📊 Observability Dashboards

| Tool | Local URL | Quick Notes |
| :--- | :--- | :--- |
| **Eureka Dashboard** | `http://localhost:8761` | Confirm all 5 services show status `UP` |
| **Zipkin Tracing** | `http://localhost:9411` | Click **Run Query** to inspect multi-service trace spans |
| **Prometheus Targets** | `http://localhost:9090/targets` | Verify all `/actuator/prometheus` scrape targets are `UP` |
| **Grafana APM** | `http://localhost:3000` | Login: `admin` / `admin` (Import Dashboard ID `19004`) |

---

## 👨‍💻 Author

<div align="center">

**Prateek Jha**  
Backend Software Engineer — Java | Spring Boot | Microservices | Distributed Systems

[![GitHub](https://img.shields.io/badge/GitHub-prateekjha1111-181717?style=for-the-badge&logo=github)](https://github.com/prateekjha1111)
[![LinkedIn](https://img.shields.io/badge/LinkedIn-prateekjha1111-0A66C2?style=for-the-badge&logo=linkedin)](https://www.linkedin.com/in/prateekjha1111)
[![LeetCode](https://img.shields.io/badge/LeetCode-prateek7781-FFA116?style=for-the-badge&logo=leetcode&logoColor=black)](https://leetcode.com/u/prateek7781)

<img src="https://capsule-render.vercel.app/api?type=waving&color=0:0284C7,50:1E3A8A,100:0F172A&height=100&section=footer" width="100%" />

</div>
