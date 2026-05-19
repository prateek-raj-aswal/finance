# Tech Stack

## Backend

| Layer | Technology | Version | Notes |
|-------|-----------|---------|-------|
| Framework | Spring Boot | 3.3.x | Modular monolith architecture |
| Language | Java | 21 LTS | |
| Build Tool | Gradle | 8.x | |
| Auth | Spring Security + JWT + OAuth2 | — | Stateless auth |
| Validation | Jakarta Validation | — | |
| Mapping | MapStruct | — | DTO mapping |
| Scheduler | Quartz / Spring Scheduler | — | Financial jobs and reminders |
| AI Integration | Spring AI | — | AI finance assistant |
| API Style | REST | — | URL-versioned (`/api/v1`) |
| API Docs | OpenAPI + Swagger | — | |

---

## Frontend

| Layer | Technology | Version | Notes |
|-------|-----------|---------|-------|
| Framework | Next.js | 14.x | App Router |
| Language | TypeScript | 5.x | |
| State Mgmt | Zustand | 4.x | Dashboard and auth state |
| Data Fetching | TanStack Query | 5.x | API synchronization and caching |
| Styling | Tailwind CSS | 3.x | Dashboard-oriented UI |
| Animations | Framer Motion | 11.x | Financial dashboard transitions |
| Charts | Recharts | 2.x | Analytics visualizations |
| Tables | TanStack Table | 8.x | Transaction grids |
| Forms | React Hook Form + Zod | — | Validation and performance |
| Icons | Lucide React | — | |
| Testing | Vitest + RTL | — | |

---

## Database

| Type | Technology | Version | Notes |
|------|-----------|---------|-------|
| Primary DB | PostgreSQL | 16.x | Financial records |
| Migrations | Flyway | 10.x | |
| Caching | Redis | 7.x | Session and analytics caching |
| Object Storage | MinIO | — | Statement uploads |
| Vector Storage | pgvector (future) | — | Semantic finance memory |

---

## Infrastructure

| Component | Technology | Notes |
|-----------|-----------|-------|
| Containerization | Docker + Docker Compose | Dev and production |
| Reverse Proxy | NGINX | |
| CI/CD | GitHub Actions | |
| Monitoring | Prometheus + Grafana | |
| Logging | Loki + Grafana | Structured JSON logs |
| Tracing | OpenTelemetry | Future observability |
| Message Broker | Kafka (future-ready) | Event-driven workflows |

---

## AI & Automation

| Component | Technology | Notes |
|-----------|-----------|-------|
| Agent Framework | Claude Sub-agents | Workflow orchestration |
| Prompt Management | Structured Prompt Registry | Versioned prompts |
| AI Context Layer | Workspace Memory Architecture | Persistent finance context |
| Embeddings | pgvector | Semantic search and memory |
| Automation Engine | Temporal (future) | Financial workflows |

---

## Testing

| Type | Technology | Notes |
|------|-----------|-------|
| Unit (Backend) | JUnit 5 + Mockito | |
| Integration | Spring Boot Test | Testcontainers |
| Unit (Frontend) | Vitest + React Testing Library | |
| E2E | Playwright | Dashboard workflows |
| Performance | k6 | API and dashboard load testing |

---