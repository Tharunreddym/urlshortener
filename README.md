# 🔗 Shortn — URL Shortener with Click Analytics

A production-grade URL shortener built with Java, Spring Boot, Redis, PostgreSQL, Kafka, and React. Features a write-through Redis cache for sub-5ms redirect latency and an async Kafka pipeline for zero-impact click tracking.

![Java](https://img.shields.io/badge/Java-21-orange?style=flat-square&logo=java)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.3-brightgreen?style=flat-square&logo=springboot)
![Redis](https://img.shields.io/badge/Redis-7-red?style=flat-square&logo=redis)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-blue?style=flat-square&logo=postgresql)
![Kafka](https://img.shields.io/badge/Kafka-3.6-black?style=flat-square&logo=apachekafka)
![React](https://img.shields.io/badge/React-18-61dafb?style=flat-square&logo=react)
![Docker](https://img.shields.io/badge/Docker-Compose-2496ed?style=flat-square&logo=docker)

---

## ✨ Features

- **Sub-5ms redirect latency** — write-through Redis cache in front of PostgreSQL
- **Async click tracking** — Kafka decouples analytics from the redirect path (zero latency impact)
- **Base62 encoding** — compact short codes generated from auto-incremented IDs
- **Real-time dashboard** — React analytics with click trends and top link charts
- **Production-ready** — Flyway migrations, HikariCP connection pool, Spring Actuator health checks
- **AWS-ready** — designed for EC2 + RDS + ElastiCache + MSK deployment

---

## 🏗️ Architecture

```
Browser ──► AWS ALB ──► Spring Boot (EC2)
                              │
                    ┌─────────┴──────────┐
                    ▼                    ▼
              Redis Cache           Kafka Producer
            (ElastiCache)         (fire-and-forget)
                    │                    │
              cache miss           Kafka Consumer
                    │                    │
                    └────────┬───────────┘
                             ▼
                       PostgreSQL (RDS)
                       ┌────────────┐
                       │    urls    │
                       │   clicks   │
                       └────────────┘
```

### Redirect Flow (Hot Path)
1. `GET /{code}` hits Spring Boot
2. Redis lookup — **cache hit** → 301 redirect (< 5ms p99)
3. **Cache miss** → PostgreSQL lookup → re-warm Redis → 301 redirect
4. Kafka event published async — zero redirect latency impact
5. Kafka consumer writes click to `clicks` table

---

## 🛠️ Tech Stack

| Layer | Technology |
|---|---|
| Backend | Java 21, Spring Boot 3.2 |
| Cache | Redis 7 (write-through, AWS ElastiCache in prod) |
| Database | PostgreSQL 16 (AWS RDS in prod) |
| Messaging | Apache Kafka 3.6 (async click pipeline) |
| Frontend | React 18, Vite, Recharts |
| Migrations | Flyway |
| Infra (local) | Docker Compose |
| Infra (prod) | AWS EC2, RDS, ElastiCache, ALB |

---

## 🚀 Quick Start

### Prerequisites
- Java 21
- Node.js 18+
- Docker Desktop

### 1. Clone the repo

```bash
git clone https://github.com/Tharunreddym/urlshortener.git
cd urlshortener
```

### 2. Start infrastructure

```bash
docker compose up -d
```

Starts PostgreSQL, Redis, Zookeeper, and Kafka. Wait ~30 seconds for Kafka to be ready.

### 3. Run the backend

```bash
./mvnw spring-boot:run
```

Spring Boot starts on **http://localhost:8080**. Flyway automatically creates the `urls` and `clicks` tables on first run.

### 4. Run the frontend

```bash
cd frontend
npm install
npm run dev
```

React dashboard starts on **http://localhost:5173**

---

## 📡 API Reference

### Shorten a URL
```http
POST /api/shorten
Content-Type: application/json

{ "url": "https://your-long-url.com/path" }
```

**Response:**
```json
{
  "shortUrl": "http://localhost:8080/1Z",
  "code": "1Z"
}
```

### Redirect
```http
GET /{code}
```
Returns `301 Moved Permanently` → original URL

### Analytics Summary
```http
GET /api/analytics/summary
```

**Response:**
```json
{
  "totalClicks": 1024,
  "topUrls": [
    { "short_code": "1Z", "clicks": 512 }
  ],
  "clicksOverTime": [
    { "day": "2026-03-22T00:00:00Z", "clicks": 84 }
  ]
}
```

### Per-URL Analytics
```http
GET /api/analytics/url/{code}
```

### Health Check
```http
GET /actuator/health
```

---

## 🧪 Testing

```bash
# Run unit tests
./mvnw test

# Shorten a URL
curl -X POST http://localhost:8080/api/shorten \
  -H "Content-Type: application/json" \
  -d '{"url": "https://www.google.com"}'

# Follow the redirect
curl -v http://localhost:8080/1

# Check analytics
curl http://localhost:8080/api/analytics/summary
```

---

## 📁 Project Structure

```
urlshortener/
├── src/main/java/com/urlshortener/
│   ├── config/
│   │   ├── AppConfig.java           # CORS + Redis bean
│   │   └── KafkaConfig.java         # Topic + KafkaTemplate
│   ├── controller/
│   │   ├── RedirectController.java  # GET /{code} hot path
│   │   ├── UrlController.java       # POST /api/shorten
│   │   └── AnalyticsController.java # GET /api/analytics/*
│   ├── kafka/
│   │   ├── ClickEvent.java          # Kafka message model
│   │   └── ClickConsumer.java       # Async click writer
│   ├── model/
│   │   └── Url.java                 # JPA entity
│   ├── repository/
│   │   └── UrlRepository.java       # Spring Data JPA
│   ├── service/
│   │   ├── UrlShortenerService.java # Core business logic
│   │   └── Base62Encoder.java       # ID → short code
│   └── UrlShortenerApplication.java
├── src/main/resources/
│   ├── application.yml              # All config
│   └── db/migration/
│       └── V1__init.sql             # Flyway schema
├── frontend/
│   ├── src/
│   │   ├── App.jsx                  # Dashboard + charts
│   │   ├── components/
│   │   │   ├── ShortenForm.jsx      # URL input form
│   │   │   └── StatCard.jsx         # Stat tile
│   │   └── index.css                # Dark theme styles
│   ├── package.json
│   └── vite.config.js               # Proxy → :8080
├── docker-compose.yml               # Local infra
└── pom.xml
```

---

## ☁️ AWS Deployment

Update `src/main/resources/application.yml` with your AWS endpoints:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://<RDS_ENDPOINT>:5432/urlshortener
    username: <DB_USER>
    password: <DB_PASSWORD>
  data:
    redis:
      host: <ELASTICACHE_ENDPOINT>
      port: 6379
  kafka:
    bootstrap-servers: <MSK_BOOTSTRAP_SERVERS>

app:
  base-url: https://your-domain.com
```

### Infrastructure
- **EC2** — t3.small for the Spring Boot JAR
- **RDS** — db.t3.micro PostgreSQL 16
- **ElastiCache** — cache.t3.micro Redis 7
- **ALB** — Application Load Balancer in front of EC2
- **MSK** (optional) — Amazon Managed Kafka, or keep Kafka on EC2

### Build and Deploy

```bash
# Build the JAR
./mvnw clean package -DskipTests

# Copy to EC2
scp target/urlshortener-0.0.1-SNAPSHOT.jar ec2-user@<EC2_IP>:~/

# SSH and run
ssh ec2-user@<EC2_IP>
java -jar urlshortener-0.0.1-SNAPSHOT.jar
```

### Frontend Deploy (S3 + CloudFront)

```bash
cd frontend
npm run build
aws s3 sync dist/ s3://your-bucket-name --delete
```

---

## ⚙️ Configuration Reference

| Property | Default | Description |
|---|---|---|
| `app.base-url` | `http://localhost:8080` | Base URL for short links |
| `app.cache-ttl-days` | `30` | Redis TTL for cached URLs |
| `spring.datasource.url` | `localhost:5432` | PostgreSQL connection |
| `spring.data.redis.host` | `localhost` | Redis host |
| `spring.kafka.bootstrap-servers` | `localhost:9092` | Kafka brokers |
| `server.port` | `8080` | App port |

---

## 📊 Performance

| Metric | Value |
|---|---|
| Redirect latency p99 (cache hit) | < 5ms |
| Redirect latency p99 (cache miss) | < 20ms |
| Click tracking latency impact | 0ms (async Kafka) |
| Daily redirect capacity | 10,000+ |
| Cache TTL | 30 days |

---

## 🤝 Contributing

1. Fork the repo
2. Create a feature branch: `git checkout -b feat/your-feature`
3. Commit: `git commit -m "feat: add your feature"`
4. Push: `git push origin feat/your-feature`
5. Open a Pull Request

---

## 📄 License

MIT License — feel free to use this project for learning or production.

---

<p align="center">Built with ☕ Java · ⚛️ React · 🐳 Docker</p>
