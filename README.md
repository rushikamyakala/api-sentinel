# 🛡️ API Sentinel

> **Production-Grade API Monitoring & Failure Analytics Platform**

API Sentinel is a full-stack monitoring platform that continuously tracks your APIs, measures performance, generates real-time analytics, and alerts you the moment something goes wrong — inspired by Datadog, UptimeRobot, and New Relic.

---

## ✨ Features

| Feature | Details |
|---|---|
| 🔌 API Management | Register, update, delete, pause/resume any HTTP endpoint |
| ⚡ Concurrent Monitoring | ThreadPoolExecutor — all APIs checked in parallel, never sequential |
| 📊 Real-time Dashboard | Availability %, avg response time, open alerts, top slow/failed APIs |
| 📈 Analytics | Daily/weekly/monthly uptime, MTBF, MTTR, error distribution, time-series charts |
| 🔔 Alert Engine | Auto-generates alerts for DOWN, HIGH_LATENCY, TIMEOUT, SSL_FAILURE; auto-resolves on recovery |
| 🔐 Auth | JWT + Refresh Token, BCrypt passwords, role-based access (ADMIN / DEVELOPER / VIEWER) |
| 🗄️ Caching | Redis caches dashboard metrics, API statuses, analytics — invalidated on every check cycle |
| 📜 Audit Logs | Every action recorded for traceability |
| 🐳 Docker | One command deployment: `docker compose up` |
| 🔄 CI/CD | GitHub Actions — build, test, package, push Docker image, deploy |

---

## 🏗️ Architecture

```
┌─────────────────────────────────────────────────────────┐
│                        Nginx (Port 80)                   │
│              Reverse Proxy + Static Files + Rate Limit   │
└──────────────────────┬──────────────────────────────────┘
                       │
         ┌─────────────┴──────────────┐
         │                            │
  ┌──────▼──────┐             ┌───────▼───────┐
  │   React 18  │             │  Spring Boot   │
  │  TypeScript │             │    (Port 8080) │
  │  TailwindCSS│             │   Java 21      │
  │  Chart.js   │             └───────┬────────┘
  └─────────────┘                     │
                          ┌───────────┼───────────┐
                          │           │           │
                   ┌──────▼──┐  ┌─────▼──┐  ┌────▼───┐
                   │Postgres │  │ Redis  │  │Monitor │
                   │  (DB)   │  │(Cache) │  │Executor│
                   └─────────┘  └────────┘  └────────┘
```

### Backend Package Structure

```
com.apisentinel/
├── config/           # Security, Redis, JPA, OpenAPI, ThreadPool configs
├── security/         # JWT provider, filter, UserDetailsService
├── controller/       # REST endpoints (Auth, API, Dashboard, Alerts, Analytics...)
├── service/impl/     # Business logic (AuthService, ApiService, DashboardService...)
├── repository/       # Spring Data JPA repositories with custom JPQL queries
├── entity/           # JPA entities (User, Api, Alert, ResponseHistory...)
├── dto/              # Request/Response DTOs with validation
├── monitoring/       # ApiHealthChecker, MonitoringService, AlertEngineService
├── analytics/        # AnalyticsService (MTBF, MTTR, time series)
├── notification/     # NotificationService
├── scheduler/        # MonitoringScheduler (concurrent, graceful shutdown)
├── exception/        # GlobalExceptionHandler + custom exceptions
└── enums/            # ApiStatus, AlertType, ErrorType, RoleType...
```

---

## 🗄️ Database ER Diagram

```
users ──────────── user_roles ──── roles
  │
  ├── apis ──────── response_history
  │     │
  │     └── api_tag_mapping ──── api_tags
  │
  ├── environments
  ├── alerts ──────── notifications
  ├── refresh_tokens
  └── audit_logs
```

---

## 🚀 Quick Start

### Prerequisites
- Docker 24+
- Docker Compose v2+

### One-Command Deployment

```bash
git clone https://github.com/yourname/api-sentinel.git
cd api-sentinel

# Copy environment config
cp .env.example .env

# Build frontend (first time)
cd frontend && npm install && npm run build && cd ..

# Launch everything
docker compose up --build
```

Access:
- **Frontend**: http://localhost
- **Backend API**: http://localhost:8080
- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **Health Check**: http://localhost:8080/actuator/health

Default credentials: `admin@apisentinel.com` / `Admin@123`

---

## 🔧 Local Development

### Backend

```bash
cd backend

# Requires: Java 21, PostgreSQL 16, Redis 7

# Start dependencies
docker compose up postgres redis -d

# Run Spring Boot
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

### Frontend

```bash
cd frontend
npm install
npm run dev     # http://localhost:3000
```

---

## 📡 API Documentation

All endpoints are documented via Swagger UI at `/swagger-ui.html`.

### Authentication

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/v1/auth/register` | Register new user |
| POST | `/api/v1/auth/login` | Login → JWT + refresh token |
| POST | `/api/v1/auth/refresh` | Refresh access token |
| POST | `/api/v1/auth/logout` | Revoke refresh token |

### API Management

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/v1/apis` | List all APIs (paginated) |
| POST | `/api/v1/apis` | Create API |
| PUT | `/api/v1/apis/{id}` | Update API |
| DELETE | `/api/v1/apis/{id}` | Delete API |
| PATCH | `/api/v1/apis/{id}/pause` | Pause monitoring |
| PATCH | `/api/v1/apis/{id}/resume` | Resume monitoring |

### Dashboard & Analytics

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/v1/dashboard` | Dashboard summary |
| GET | `/api/v1/analytics/apis/{id}` | Full analytics for an API |
| GET | `/api/v1/history/apis/{id}` | Response history |
| GET | `/api/v1/alerts` | All alerts (paginated) |
| PATCH | `/api/v1/alerts/{id}/acknowledge` | Acknowledge alert |
| PATCH | `/api/v1/alerts/{id}/resolve` | Resolve alert |

---

## 🏃 Monitoring Engine

The monitoring engine is built around `MonitoringScheduler` which runs every 30s:

1. Loads all active, non-paused APIs from DB
2. Submits each check as a `Future` to a `ThreadPoolExecutor` (default: 20 threads)
3. Each check: HTTP call → measure response time → classify status
4. Results collected with per-check timeout guard (30s max)
5. Each result processed: history saved → API status updated → uptime recalculated → alert engine triggered
6. Alert engine auto-resolves OPEN alerts when API recovers

**Error types detected:**
- `TIMEOUT` — Request exceeded configured timeout
- `DNS_FAILURE` — Unknown host / DNS resolution failed
- `SSL_FAILURE` — TLS/SSL handshake error
- `CONNECTION_FAILURE` — Connection refused
- `SOCKET_TIMEOUT` — Socket-level timeout
- `HTTP_ERROR` — Unexpected status code

---

## 🔐 Security

- JWT access tokens (configurable expiry, default 24h)
- Refresh tokens stored in DB, revocable
- Passwords hashed with BCrypt (cost factor 12)
- CORS configured per environment
- Security headers: X-Frame-Options, X-Content-Type-Options, HSTS
- Rate limiting via Nginx (60 req/min)
- SQL injection prevented by JPA/parameterized queries
- Input validation on all DTOs via `@Valid` + Bean Validation

---

## 🧪 Testing

```bash
cd backend
mvn test                    # Run all tests
mvn test jacoco:report      # Tests + coverage report
open target/site/jacoco/index.html
```

Tests include:
- `AuthServiceTest` — Registration, login, duplicate detection
- `ApiHealthCheckerTest` — DNS failure, timeout, result builders
- More tests for repositories, controllers (see `src/test/`)

---

## 🐳 Docker Services

| Service | Image | Port | Purpose |
|---|---|---|---|
| postgres | postgres:16-alpine | 5432 | Primary database |
| redis | redis:7-alpine | 6379 | Cache + metrics store |
| backend | custom build | 8080 | Spring Boot API |
| nginx | nginx:1.25-alpine | 80 | Reverse proxy + static files |

---

## 📈 Future Improvements

- [ ] Email / Slack / PagerDuty alert notifications
- [ ] SSL certificate expiry monitoring
- [ ] Multi-region monitoring probes
- [ ] API response body assertions
- [ ] Status page (public-facing)
- [ ] WebSocket real-time dashboard updates
- [ ] Custom alert rules engine
- [ ] Team collaboration (multiple users per workspace)
- [ ] Prometheus metrics export
- [ ] Kubernetes Helm chart

---

## 🛠️ Tech Stack

**Backend:** Java 21, Spring Boot 3.2, Spring Security, Spring Data JPA, Spring Scheduler, Flyway, Lombok, MapStruct, jjwt, Springdoc OpenAPI

**Database:** PostgreSQL 16

**Cache:** Redis 7 (Spring Cache + RedisTemplate)

**Frontend:** React 18, TypeScript, Vite, TailwindCSS, Chart.js, Axios, Zustand, React Router v6

**Infrastructure:** Docker, Docker Compose, Nginx, GitHub Actions

---

## 📄 License

MIT © API Sentinel
